package com.example.data.local

import com.example.domain.GardenPlotState
import com.example.domain.NusaCatalog
import com.example.domain.PetAndGardenEngine
import com.example.domain.PetCareAction
import com.example.domain.PetCareOutcome
import com.example.domain.PetOption
import com.example.domain.RegionProgressEngine
import com.example.domain.SessionEvaluation
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class PetAdoptionResult(
    val success: Boolean,
    val pet: PetOption?,
    val isDuplicate: Boolean,
    val message: String
)

data class BossUnlockSummary(
    val unlockedNextGrade: Int?,
    val unlockedArtifactName: String?,
    val bossGateJustUnlocked: Boolean = false,
    val bossGateRegionBossName: String? = null,
    val entityMarkedCompleted: Boolean = false
)

class NusaRepository(private val dao: NusaDao) {

    val allProfiles: Flow<List<SaveProfileEntity>> = dao.observeAllProfiles()

    fun observeProfile(profileId: Long): Flow<SaveProfileEntity?> = dao.observeProfile(profileId)
    fun observeTopicMastery(profileId: Long): Flow<List<TopicMasteryEntity>> = dao.observeTopicMastery(profileId)
    fun observeSessionLogs(profileId: Long): Flow<List<SessionLogEntity>> = dao.observeSessionLogs(profileId)

    suspend fun getMostRecentProfile(): SaveProfileEntity? = dao.getMostRecentProfile()

    suspend fun createProfile(playerName: String, startingGrade: Int): SaveProfileEntity {
        val grade = startingGrade.coerceIn(1, 6)
        val cleanName = playerName.trim().ifEmpty { "Syaafi" }
        val region = NusaCatalog.regionForGrade(grade)
        val newEntity = SaveProfileEntity(
            playerName = cleanName,
            startingGrade = grade,
            currentRegionGrade = grade,
            unlockedMaxGrade = grade,
            koinIlmu = 0,
            posX = region.spawnX,
            posY = region.spawnY,
            lastPlayedMillis = System.currentTimeMillis()
        )
        val newId = dao.upsertProfile(newEntity)
        return newEntity.copy(profileId = newId)
    }

    suspend fun deleteProfile(profileId: Long) {
        dao.deleteSessionLogsForProfile(profileId)
        dao.deleteTopicMasteryForProfile(profileId)
        dao.deleteProfile(profileId)
    }

    suspend fun saveWorldState(
        profileId: Long,
        regionGrade: Int,
        posX: Float,
        posY: Float
    ) {
        val current = dao.getProfileOnce(profileId) ?: return
        dao.upsertProfile(
            current.copy(
                currentRegionGrade = regionGrade.coerceIn(1, current.unlockedMaxGrade.coerceAtLeast(1)),
                posX = posX,
                posY = posY,
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordSessionResult(
        profileId: Long,
        evaluation: SessionEvaluation,
        encounterType: String, // "NPC", "MONSTER", "BOSS"
        posX: Float,
        posY: Float,
        entityId: String = ""
    ): BossUnlockSummary {
        val current = dao.getProfileOnce(profileId) ?: return BossUnlockSummary(null, null)
        val topicSpec = NusaCatalog.topicById(evaluation.topicId)
        val region = NusaCatalog.regionForGrade(evaluation.grade)

        val newExp = current.exp + evaluation.expEarned
        val newLevel = (newExp / 100) + 1
        val newCoins = current.koinIlmu + evaluation.coinsEarned

        var newUnlockedMax = current.unlockedMaxGrade
        var unlockedNextGrade: Int? = null
        var unlockedArtifactName: String? = null
        val artifactSet = parseCsv(current.unlockedArtifactIds).toMutableSet()

        // Track completed NPC/Monster/Boss entity IDs when player earns >= 2 stars
        val prevGate = RegionProgressEngine.evaluateRegionStatus(region, current.completedEntityIds, current.unlockedArtifactIds)
        val completedEntitySet = parseCsv(current.completedEntityIds).toMutableSet()
        var entityMarkedCompleted = false
        if (entityId.isNotBlank() && evaluation.stars >= RegionProgressEngine.MIN_STARS_FOR_COMPLETION) {
            entityMarkedCompleted = completedEntitySet.add(entityId)
        }
        val updatedCompletedCsv = completedEntitySet.joinToString(",")
        val nextGate = RegionProgressEngine.evaluateRegionStatus(region, updatedCompletedCsv, current.unlockedArtifactIds)
        val bossGateJustUnlocked = !prevGate.isBossUnlocked && nextGate.isBossUnlocked

        if (encounterType == "BOSS" && evaluation.stars >= RegionProgressEngine.MIN_STARS_FOR_COMPLETION) {
            if (artifactSet.add(region.artifact.id)) {
                unlockedArtifactName = region.artifact.name
            }
            if (evaluation.grade >= newUnlockedMax && evaluation.grade < 6) {
                newUnlockedMax = evaluation.grade + 1
                unlockedNextGrade = newUnlockedMax
            }
        }

        // Active Pet grows slightly from adventuring & feels gentle natural hunger/energy wear
        val livePet = PetAndGardenEngine.computeLiveCondition(
            storedHunger = current.petHunger,
            storedHappiness = current.petHappiness,
            storedEnergy = current.petEnergy,
            carePoints = current.petCarePoints,
            lastCareMillis = if (current.petLastCareMillis == 0L) System.currentTimeMillis() else current.petLastCareMillis
        )
        val hasPet = current.activePetId.isNotBlank()
        val updatedHunger = if (hasPet) (livePet.hunger - 7).coerceAtLeast(25) else current.petHunger
        val updatedEnergy = if (hasPet) (livePet.energy - 8).coerceAtLeast(25) else current.petEnergy
        val updatedHappy = if (hasPet) (livePet.happiness + 4).coerceAtMost(100) else current.petHappiness
        val updatedCarePts = if (hasPet) current.petCarePoints + 6 else current.petCarePoints

        dao.upsertProfile(
            current.copy(
                exp = newExp,
                level = newLevel,
                koinIlmu = newCoins,
                unlockedMaxGrade = newUnlockedMax,
                unlockedArtifactIds = artifactSet.joinToString(","),
                posX = posX,
                posY = posY,
                totalSessions = current.totalSessions + 1,
                totalCorrect = current.totalCorrect + evaluation.correctCount,
                totalAttempted = current.totalAttempted + evaluation.totalCount,
                petHunger = updatedHunger,
                petHappiness = updatedHappy,
                petEnergy = updatedEnergy,
                petCarePoints = updatedCarePts,
                petLastCareMillis = System.currentTimeMillis(),
                completedEntityIds = updatedCompletedCsv,
                lastPlayedMillis = System.currentTimeMillis()
            )
        )

        val prevMastery = dao.getTopicMasteryOnce(profileId, evaluation.topicId)
        val bestSpeed = when {
            prevMastery == null || prevMastery.bestAvgSeconds == 0f -> evaluation.avgSecondsPerQuestion
            else -> minOf(prevMastery.bestAvgSeconds, evaluation.avgSecondsPerQuestion)
        }
        dao.upsertTopicMastery(
            TopicMasteryEntity(
                profileId = profileId,
                topicId = evaluation.topicId,
                grade = evaluation.grade,
                attempts = (prevMastery?.attempts ?: 0) + 1,
                bestStars = maxOf(prevMastery?.bestStars ?: 0, evaluation.stars),
                bestAccuracyPct = maxOf(prevMastery?.bestAccuracyPct ?: 0, evaluation.accuracyPct),
                bestAvgSeconds = bestSpeed,
                mastered = (prevMastery?.mastered == true) || evaluation.mastered,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )

        dao.insertSessionLog(
            SessionLogEntity(
                profileId = profileId,
                grade = evaluation.grade,
                topicId = evaluation.topicId,
                topicLabel = topicSpec.title,
                encounterType = encounterType,
                correctCount = evaluation.correctCount,
                totalCount = evaluation.totalCount,
                avgSecondsPerQuestion = evaluation.avgSecondsPerQuestion,
                targetSctSeconds = evaluation.effectiveSctSeconds,
                starsEarned = evaluation.stars,
                mastered = evaluation.mastered,
                expEarned = evaluation.expEarned,
                coinsEarned = evaluation.coinsEarned
            )
        )

        return BossUnlockSummary(
            unlockedNextGrade = unlockedNextGrade,
            unlockedArtifactName = unlockedArtifactName,
            bossGateJustUnlocked = bossGateJustUnlocked,
            bossGateRegionBossName = if (bossGateJustUnlocked) region.bossName else null,
            entityMarkedCompleted = entityMarkedCompleted
        )
    }

    suspend fun selectOrBuyHijab(profileId: Long, hijabId: String): Pair<Boolean, String> {
        val current = dao.getProfileOnce(profileId) ?: return false to "Profil tidak ditemukan."
        val option = NusaCatalog.hijabById(hijabId)
        val unlocked = parseCsv(current.unlockedHijabIds).toMutableSet()
        if (unlocked.contains(option.id)) {
            dao.upsertProfile(current.copy(selectedHijabId = option.id, lastPlayedMillis = System.currentTimeMillis()))
            return true to "Hijab ${option.name} dikenakan!"
        }
        if (current.koinIlmu < option.price) {
            return false to "Butuh ${option.price} Koin Ilmu untuk membuka ${option.name}."
        }
        unlocked.add(option.id)
        dao.upsertProfile(
            current.copy(
                koinIlmu = current.koinIlmu - option.price,
                selectedHijabId = option.id,
                unlockedHijabIds = unlocked.joinToString(","),
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
        return true to "Hijab ${option.name} berhasil dibeli & dipakai!"
    }

    suspend fun selectOrBuyAccessory(profileId: Long, accessoryId: String): Pair<Boolean, String> {
        val current = dao.getProfileOnce(profileId) ?: return false to "Profil tidak ditemukan."
        val option = NusaCatalog.accessoryById(accessoryId)
        val unlocked = parseCsv(current.unlockedAccessoryIds).toMutableSet()
        if (unlocked.contains(option.id)) {
            dao.upsertProfile(current.copy(selectedAccessoryId = option.id, lastPlayedMillis = System.currentTimeMillis()))
            return true to "Aksesoris ${option.name} dipakai!"
        }
        if (current.koinIlmu < option.price) {
            return false to "Butuh ${option.price} Koin Ilmu untuk ${option.name}."
        }
        unlocked.add(option.id)
        dao.upsertProfile(
            current.copy(
                koinIlmu = current.koinIlmu - option.price,
                selectedAccessoryId = option.id,
                unlockedAccessoryIds = unlocked.joinToString(","),
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
        return true to "${option.name} berhasil dibeli & langsung terpasang!"
    }

    suspend fun adoptRandomPet(profileId: Long): PetAdoptionResult {
        val current = dao.getProfileOnce(profileId)
            ?: return PetAdoptionResult(false, null, false, "Profil tidak ditemukan.")
        if (current.koinIlmu < NusaCatalog.PET_ADOPT_COST) {
            return PetAdoptionResult(
                false,
                null,
                false,
                "Koin Ilmu belum cukup (butuh ${NusaCatalog.PET_ADOPT_COST} Koin)."
            )
        }
        val rolled = NusaCatalog.pets[Random.nextInt(NusaCatalog.pets.size)]
        val owned = parseCsv(current.ownedPetIds).toMutableSet()
        val isDup = owned.contains(rolled.id)
        val bonusExp = if (isDup) NusaCatalog.PET_DUPLICATE_EXP else 0
        val newExp = current.exp + bonusExp
        val newLevel = (newExp / 100) + 1
        owned.add(rolled.id)

        dao.upsertProfile(
            current.copy(
                koinIlmu = current.koinIlmu - NusaCatalog.PET_ADOPT_COST,
                exp = newExp,
                level = newLevel,
                ownedPetIds = owned.joinToString(","),
                activePetId = if (current.activePetId.isBlank()) rolled.id else current.activePetId,
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
        val msg = if (isDup) {
            "Bertemu ${rolled.name} lagi! Bonus +${NusaCatalog.PET_DUPLICATE_EXP} EXP untuk Syaafi!"
        } else {
            "Selamat! ${rolled.name} bergabung sebagai Pet Companion barumu!"
        }
        return PetAdoptionResult(true, rolled, isDup, msg)
    }

    suspend fun equipPet(profileId: Long, petId: String): Pair<Boolean, String> {
        val current = dao.getProfileOnce(profileId) ?: return false to "Profil tidak ditemukan."
        val owned = parseCsv(current.ownedPetIds)
        if (petId.isNotBlank() && !owned.contains(petId)) {
            return false to "Pet ini belum diadopsi."
        }
        dao.upsertProfile(current.copy(activePetId = petId, lastPlayedMillis = System.currentTimeMillis()))
        val name = NusaCatalog.petById(petId)?.name ?: "Tanpa Pet"
        return true to "$name sekarang berjalan menemani Syaafi!"
    }

    suspend fun careForPet(profileId: Long, action: PetCareAction): PetCareOutcome {
        val current = dao.getProfileOnce(profileId)
            ?: return PetCareOutcome(false, 80, 80, 80, 0, 0, null, "Profil tidak ditemukan.")
        val petName = NusaCatalog.petById(current.activePetId)?.name ?: NusaCatalog.pets.first().name
        val live = PetAndGardenEngine.computeLiveCondition(
            storedHunger = current.petHunger,
            storedHappiness = current.petHappiness,
            storedEnergy = current.petEnergy,
            carePoints = current.petCarePoints,
            lastCareMillis = if (current.petLastCareMillis == 0L) System.currentTimeMillis() else current.petLastCareMillis
        )
        val outcome = PetAndGardenEngine.applyCareAction(
            current = live,
            petName = petName,
            action = action,
            harvestBasketCount = current.harvestBasketCount
        )
        if (!outcome.success) return outcome

        val bonusExp = if (outcome.evolvedToStage != null) 15 else 2
        val newExp = current.exp + bonusExp
        val newLevel = (newExp / 100) + 1
        dao.upsertProfile(
            current.copy(
                exp = newExp,
                level = newLevel,
                petHunger = outcome.newHunger,
                petHappiness = outcome.newHappiness,
                petEnergy = outcome.newEnergy,
                petCarePoints = outcome.newCarePoints,
                petLastCareMillis = System.currentTimeMillis(),
                harvestBasketCount = (current.harvestBasketCount - outcome.consumedHarvest).coerceAtLeast(0),
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
        return outcome
    }

    suspend fun interactGardenPlot(
        profileId: Long,
        plotIndex: Int,
        selectedCropId: String
    ): Pair<Boolean, String> {
        val current = dao.getProfileOnce(profileId) ?: return false to "Profil tidak ditemukan."
        val plots = PetAndGardenEngine.parseGardenPlots(current.gardenPlotsCsv).toMutableList()
        if (plotIndex !in plots.indices) return false to "Petak kebun tidak ditemukan."

        val plot = plots[plotIndex]
        val crop = PetAndGardenEngine.cropById(if (plot.stage == 0) selectedCropId else plot.cropId)
        var addedHarvest = 0
        var addedExp = 0
        val message = when (plot.stage) {
            0 -> {
                plots[plotIndex] = GardenPlotState(crop.id, 1)
                "🌱 Bibit ${crop.name} ditanam! Ketuk lagi untuk menyiram."
            }
            1 -> {
                plots[plotIndex] = GardenPlotState(crop.id, 2)
                "💧 ${crop.name} disiram dan mulai tumbuh subur!"
            }
            2 -> {
                plots[plotIndex] = GardenPlotState(crop.id, 3)
                "${crop.bloomEmoji} ${crop.name} mekar sempurna & siap dipanen!"
            }
            else -> {
                plots[plotIndex] = GardenPlotState(selectedCropId, 0)
                addedHarvest = 1
                addedExp = 4
                "🧺 Panen ${crop.bloomEmoji} ${crop.name} masuk Keranjang! Tukar jadi Koin atau beri ke Pet!"
            }
        }

        val newExp = current.exp + addedExp
        val newLevel = (newExp / 100) + 1
        dao.upsertProfile(
            current.copy(
                exp = newExp,
                level = newLevel,
                gardenPlotsCsv = PetAndGardenEngine.serializeGardenPlots(plots),
                harvestBasketCount = current.harvestBasketCount + addedHarvest,
                totalHarvested = current.totalHarvested + addedHarvest,
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
        return (addedHarvest > 0) to message
    }

    suspend fun exchangeHarvestForCoins(profileId: Long, sellAll: Boolean): Pair<Boolean, String> {
        val current = dao.getProfileOnce(profileId) ?: return false to "Profil tidak ditemukan."
        if (current.harvestBasketCount <= 0) {
            return false to "Keranjang Panen kosong! Tanam, siram, dan panen kebunmu dulu ya 🌻"
        }
        val countToSell = if (sellAll) current.harvestBasketCount else 1
        val coinsEarned = countToSell * PetAndGardenEngine.DEFAULT_HARVEST_COIN_VALUE
        dao.upsertProfile(
            current.copy(
                harvestBasketCount = (current.harvestBasketCount - countToSell).coerceAtLeast(0),
                koinIlmu = current.koinIlmu + coinsEarned,
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
        return true to "🪙 Menukar $countToSell hasil kebun → +$coinsEarned Koin Ilmu!"
    }

    suspend fun rewardPlayBreak(profileId: Long, posX: Float, posY: Float) {
        val current = dao.getProfileOnce(profileId) ?: return
        val newExp = current.exp + 6
        val newLevel = (newExp / 100) + 1
        dao.upsertProfile(
            current.copy(
                exp = newExp,
                level = newLevel,
                posX = posX,
                posY = posY,
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun buildParentExportText(profileId: Long): String {
        val profile = dao.getProfileOnce(profileId) ?: return "Profil tidak ditemukan."
        val masteries = dao.getAllTopicMasteryOnce(profileId)
        val logs = dao.getAllSessionLogsOnce(profileId)
        val accuracy = if (profile.totalAttempted > 0) (profile.totalCorrect * 100) / profile.totalAttempted else 0
        val masteredCount = masteries.count { it.mastered }
        val sdf = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())

        return buildString {
            appendLine("=== LAPORAN BELAJAR NUSAHITUNG (OFFLINE) ===")
            appendLine("Nama Pemain   : ${profile.playerName}")
            appendLine("Level / EXP   : Level ${profile.level} (${profile.exp} EXP)")
            appendLine("Koin Ilmu     : ${profile.koinIlmu}")
            appendLine("Wilayah Buka  : Kelas 1 s.d. Kelas ${profile.unlockedMaxGrade}")
            appendLine("Topik Tuntas  : $masteredCount / ${NusaCatalog.topics.size} topik")
            appendLine("Akurasi Total : $accuracy% (${profile.totalCorrect}/${profile.totalAttempted} soal)")
            appendLine("Artefak Buka  : ${parseCsv(profile.unlockedArtifactIds).size} / 6")
            appendLine()
            appendLine("--- PENGUASAAN PER TOPIK VS TARGET SCT ---")
            if (masteries.isEmpty()) {
                appendLine("Belum ada topik yang diselesaikan.")
            } else {
                masteries.forEach { m ->
                    val spec = NusaCatalog.topicById(m.topicId)
                    val status = if (m.mastered) "TUNTAS" else "PROSES"
                    appendLine(
                        "[K${m.grade}] ${spec.title}: ★${m.bestStars}/3 | Akurasi ${m.bestAccuracyPct}% | " +
                            "Waktu ${String.format(Locale.US, "%.1f", m.bestAvgSeconds)}d (SCT ${spec.sctSecondsPerQuestion.toInt()}d) [$status]"
                    )
                }
            }
            appendLine()
            appendLine("--- 10 SESI TERAKHIR ---")
            logs.take(10).forEach { l ->
                appendLine(
                    "${sdf.format(Date(l.timestampMillis))} | K${l.grade} ${l.topicLabel} (${l.encounterType}) " +
                        "Skor ${l.correctCount}/${l.totalCount} ★${l.starsEarned}"
                )
            }
        }
    }

    suspend fun buildParentExportJson(profileId: Long): String {
        val profile = dao.getProfileOnce(profileId) ?: return "{}"
        val masteries = dao.getAllTopicMasteryOnce(profileId)
        val logs = dao.getAllSessionLogsOnce(profileId)

        val root = JSONObject().apply {
            put("app", "NusaHitung")
            put("playerName", profile.playerName)
            put("level", profile.level)
            put("exp", profile.exp)
            put("koinIlmu", profile.koinIlmu)
            put("unlockedMaxGrade", profile.unlockedMaxGrade)
            put("totalSessions", profile.totalSessions)
            put("totalCorrect", profile.totalCorrect)
            put("totalAttempted", profile.totalAttempted)
            put("unlockedArtifacts", JSONArray(parseCsv(profile.unlockedArtifactIds)))
            put("topicMastery", JSONArray().apply {
                masteries.forEach { m ->
                    put(JSONObject().apply {
                        put("topicId", m.topicId)
                        put("grade", m.grade)
                        put("bestStars", m.bestStars)
                        put("bestAccuracyPct", m.bestAccuracyPct)
                        put("bestAvgSeconds", m.bestAvgSeconds.toDouble())
                        put("mastered", m.mastered)
                    })
                }
            })
            put("recentSessions", JSONArray().apply {
                logs.take(20).forEach { l ->
                    put(JSONObject().apply {
                        put("grade", l.grade)
                        put("topicId", l.topicId)
                        put("encounterType", l.encounterType)
                        put("correctCount", l.correctCount)
                        put("totalCount", l.totalCount)
                        put("avgSeconds", l.avgSecondsPerQuestion.toDouble())
                        put("stars", l.starsEarned)
                        put("timestampMillis", l.timestampMillis)
                    })
                }
            })
        }
        return root.toString(2)
    }

    companion object {
        fun parseCsv(raw: String): List<String> =
            raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}

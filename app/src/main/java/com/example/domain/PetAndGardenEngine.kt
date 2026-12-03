package com.example.domain

import androidx.compose.ui.graphics.Color
import kotlin.math.max

/**
 * 4-stage Pet Companion Life Cycle (Siklus Hidup Pet).
 * Grows as Syaafi feeds, plays, gardens, and adventures with their Pet!
 */
enum class PetGrowthStage(
    val levelIndex: Int,
    val title: String,
    val badgeEmoji: String,
    val minCarePoints: Int,
    val nextStagePoints: Int?,
    val spriteScale: Float,
    val bonusHint: String
) {
    BAYI(0, "Bayi", "🥚", 0, 20, 0.86f, "Masih mungil! Rawat & beri makan agar cepat tumbuh."),
    KECIL(1, "Kecil", "🌱", 20, 60, 0.96f, "Mulai lincah menemani Syaafi berpetualang!"),
    REMAJA(2, "Remaja", "✨", 60, 120, 1.07f, "Ceria & kuat! Bonus sesi aktif penuh saat bahagia."),
    DEWASA(3, "Dewasa Hebat", "👑", 120, null, 1.18f, "Tumbuh sempurna bermahkota! Sahabat setia Nusantara!");

    companion object {
        fun fromCarePoints(points: Int): PetGrowthStage = when {
            points >= DEWASA.minCarePoints -> DEWASA
            points >= REMAJA.minCarePoints -> REMAJA
            points >= KECIL.minCarePoints -> KECIL
            else -> BAYI
        }
    }
}

/**
 * Dynamic Pet Emotions shown both in World Map bubbles and the Pet Care Hub.
 * Always child-friendly (gentle nudges, never harsh or punishing).
 */
enum class PetMood(
    val emoji: String,
    val label: String,
    val tipText: String,
    val tint: Color
) {
    SANGAT_SENANG("🥰", "Sangat Bahagia", "Pet penuh semangat! Bonus petualangan aktif 100%!", Color(0xFF2E9985)),
    SENANG("😊", "Ceria", "Pet senang menemani Syaafi belajar!", Color(0xFF53A867)),
    LAPAR("🍽️", "Lapar", "Perut Pet keroncongan! Beri camilan atau hasil kebun ya.", Color(0xFFE08C3E)),
    LELAH("💤", "Mengantuk", "Pet lelah setelah berpetualang. Ajak istirahat sebentar ya!", Color(0xFF7B63A8)),
    SEDIH_RINDU("💧", "Rindu Main", "Pet kangen diajak elus & lempar bola bersama Syaafi!", Color(0xFF4F98C7))
}

enum class PetCareAction {
    STROKE,
    PLAY_BALL,
    FEED_SNACK,
    FEED_GARDEN_HARVEST,
    REST
}

data class PetLiveCondition(
    val hunger: Int,
    val happiness: Int,
    val energy: Int,
    val carePoints: Int,
    val stage: PetGrowthStage,
    val mood: PetMood
) {
    val stageProgressFraction: Float
        get() {
            val next = stage.nextStagePoints ?: return 1f
            val span = (next - stage.minCarePoints).coerceAtLeast(1)
            return ((carePoints - stage.minCarePoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
}

data class PetCareOutcome(
    val success: Boolean,
    val newHunger: Int,
    val newHappiness: Int,
    val newEnergy: Int,
    val newCarePoints: Int,
    val consumedHarvest: Int,
    val evolvedToStage: PetGrowthStage?,
    val message: String
)

// =========================================================================
// PERSISTENT PLAYER GARDEN (KEBUN MILIK PEMAIN) & HARVEST EXCHANGE
// =========================================================================

data class GardenCropSpec(
    val id: String,
    val name: String,
    val bloomEmoji: String,
    val coinValue: Int,
    val accentColor: Color
)

data class GardenPlotState(
    val cropId: String,
    val stage: Int // 0 = Tanah Kosong, 1 = Bibit, 2 = Tumbuh, 3 = Siap Panen!
)

object PetAndGardenEngine {
    const val DEFAULT_HARVEST_COIN_VALUE = 4
    const val DEFAULT_GARDEN_CSV = "matahari:1,melati:0,padi:0,jeruk:0,stroberi:0,anggrek:0"

    val crops: List<GardenCropSpec> = listOf(
        GardenCropSpec("matahari", "Bunga Matahari", "🌻", 4, Color(0xFFF2B705)),
        GardenCropSpec("melati", "Melati Nusantara", "🌸", 4, Color(0xFFF29CB0)),
        GardenCropSpec("padi", "Padi Emas", "🌾", 4, Color(0xFFD9953B)),
        GardenCropSpec("jeruk", "Jeruk Kebun", "🍊", 4, Color(0xFFE87E35)),
        GardenCropSpec("stroberi", "Stroberi Manis", "🍓", 4, Color(0xFFE05A6D)),
        GardenCropSpec("anggrek", "Anggrek Bulan", "🌺", 4, Color(0xFF9B84C7))
    )

    fun cropById(id: String): GardenCropSpec = crops.firstOrNull { it.id == id } ?: crops.first()

    /**
     * Computes live pet condition applying gentle real-time decay since [lastCareMillis].
     * Decay is softly capped at 25 floor so a child returning after school never feels punished.
     */
    fun computeLiveCondition(
        storedHunger: Int,
        storedHappiness: Int,
        storedEnergy: Int,
        carePoints: Int,
        lastCareMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): PetLiveCondition {
        val elapsedHours = max(0L, nowMillis - lastCareMillis) / (1000f * 60f * 60f)
        val hungerDrop = (elapsedHours * 5f).toInt().coerceIn(0, 55)
        val happyDrop = (elapsedHours * 4f).toInt().coerceIn(0, 50)
        val energyDrop = (elapsedHours * 3f).toInt().coerceIn(0, 45)

        val h = (storedHunger - hungerDrop).coerceIn(20, 100)
        val hap = (storedHappiness - happyDrop).coerceIn(20, 100)
        val en = (storedEnergy - energyDrop).coerceIn(25, 100)

        val mood = when {
            h < 45 -> PetMood.LAPAR
            en < 45 -> PetMood.LELAH
            hap < 45 -> PetMood.SEDIH_RINDU
            h >= 75 && hap >= 75 && en >= 75 -> PetMood.SANGAT_SENANG
            else -> PetMood.SENANG
        }

        return PetLiveCondition(
            hunger = h,
            happiness = hap,
            energy = en,
            carePoints = carePoints.coerceAtLeast(0),
            stage = PetGrowthStage.fromCarePoints(carePoints),
            mood = mood
        )
    }

    fun applyCareAction(
        current: PetLiveCondition,
        petName: String,
        action: PetCareAction,
        harvestBasketCount: Int
    ): PetCareOutcome {
        val prevStage = current.stage
        var h = current.hunger
        var hap = current.happiness
        var en = current.energy
        var pts = current.carePoints
        var usedHarvest = 0

        val baseMsg = when (action) {
            PetCareAction.STROKE -> {
                hap = (hap + 18).coerceAtMost(100)
                en = (en + 6).coerceAtMost(100)
                pts += 4
                "$petName mendengkur senang dielus lembut! (+4 Poin Tumbuh)"
            }
            PetCareAction.PLAY_BALL -> {
                if (en < 30) {
                    return PetCareOutcome(
                        success = false,
                        newHunger = h,
                        newHappiness = hap,
                        newEnergy = en,
                        newCarePoints = pts,
                        consumedHarvest = 0,
                        evolvedToStage = null,
                        message = "$petName sedang mengantuk 💤 Ajak istirahat sebentar dulu ya!"
                    )
                }
                hap = (hap + 24).coerceAtMost(100)
                en = (en - 10).coerceAtLeast(25)
                h = (h - 6).coerceAtLeast(20)
                pts += 7
                "Wuuush! $petName melompat ceria menangkap bola! (+7 Poin Tumbuh)"
            }
            PetCareAction.FEED_SNACK -> {
                h = (h + 22).coerceAtMost(100)
                hap = (hap + 8).coerceAtMost(100)
                pts += 5
                "Nyam-nyam! $petName lahap makan camilan sehat! (+5 Poin Tumbuh)"
            }
            PetCareAction.FEED_GARDEN_HARVEST -> {
                if (harvestBasketCount <= 0) {
                    return PetCareOutcome(
                        success = false,
                        newHunger = h,
                        newHappiness = hap,
                        newEnergy = en,
                        newCarePoints = pts,
                        consumedHarvest = 0,
                        evolvedToStage = null,
                        message = "Keranjang Panen masih kosong! Yuk panen dulu di tab Kebun Milikku 🌻"
                    )
                }
                usedHarvest = 1
                h = (h + 38).coerceAtMost(100)
                hap = (hap + 22).coerceAtMost(100)
                en = (en + 14).coerceAtMost(100)
                pts += 14
                "Lezat sekali! $petName suka hasil kebun segar Syaafi! (+14 Poin Tumbuh!)"
            }
            PetCareAction.REST -> {
                en = (en + 34).coerceAtMost(100)
                hap = (hap + 6).coerceAtMost(100)
                pts += 3
                "Zzz... $petName tidur nyenyak dan segar kembali! (+3 Poin Tumbuh)"
            }
        }

        val newStage = PetGrowthStage.fromCarePoints(pts)
        val evolved = if (newStage.levelIndex > prevStage.levelIndex) newStage else null
        val finalMsg = if (evolved != null) {
            "🎉 EVOLUSI! $petName tumbuh menjadi tahap ${evolved.title} ${evolved.badgeEmoji}!"
        } else {
            baseMsg
        }

        return PetCareOutcome(
            success = true,
            newHunger = h,
            newHappiness = hap,
            newEnergy = en,
            newCarePoints = pts,
            consumedHarvest = usedHarvest,
            evolvedToStage = evolved,
            message = finalMsg
        )
    }

    fun parseGardenPlots(csv: String): List<GardenPlotState> {
        val raw = csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return List(6) { idx ->
            val token = raw.getOrNull(idx)
            if (token != null && token.contains(":")) {
                val parts = token.split(":")
                val cropId = cropById(parts[0]).id
                val stage = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 3) ?: 0
                GardenPlotState(cropId, stage)
            } else {
                GardenPlotState(crops[idx % crops.size].id, 0)
            }
        }
    }

    fun serializeGardenPlots(plots: List<GardenPlotState>): String =
        plots.take(6).joinToString(",") { "${it.cropId}:${it.stage.coerceIn(0, 3)}" }
}


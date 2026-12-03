package com.example

import com.example.data.local.SaveProfileEntity
import com.example.domain.GardenPlotState
import com.example.domain.MasteryEvaluator
import com.example.domain.NusaCatalog
import com.example.domain.PedagogyEngine
import com.example.domain.PetAndGardenEngine
import com.example.domain.PetCareAction
import com.example.domain.PetGrowthStage
import com.example.domain.PetMood
import com.example.domain.RegionProgressEngine
import com.example.domain.WorldEntityKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun all26CurriculumTopicsGenerateValidProceduralQuestions() {
        assertEquals(26, NusaCatalog.topics.size)
        assertEquals(6, NusaCatalog.regions.size)
        assertEquals(5, NusaCatalog.hijabs.size)
        assertEquals(6, NusaCatalog.accessories.size)
        assertEquals(6, NusaCatalog.pets.size)
        assertEquals(6, NusaCatalog.artifacts.size)

        for (topic in NusaCatalog.topics) {
            val questions = PedagogyEngine.generateSessionQuestions(topic.id, count = 4, seed = topic.id.hashCode())
            assertEquals("Topic ${topic.id} must generate 4 questions", 4, questions.size)
            for (q in questions) {
                assertTrue("Choices for ${topic.id} must contain correct answer", q.choices.contains(q.correctChoice))
                assertTrue("Choices for ${topic.id} must have at least 3 options", q.choices.size >= 3)
                if (topic.isSakamotoBoss) {
                    assertNotNull("Boss topic ${topic.id} must provide Sakamoto Bar Model", q.sakamotoModel)
                    val model = q.sakamotoModel!!
                    assertTrue(model.correctChoiceIndex in model.choices.indices)
                }
            }
        }
    }

    @Test
    fun eachRegionHas2Npcs3Monsters1BossAnd1Portal() {
        for (region in NusaCatalog.regions) {
            val npcs = region.entities.count { it.kind == WorldEntityKind.NPC_QUEST }
            val monsters = region.entities.count { it.kind == WorldEntityKind.MONSTER_KABUT }
            val bosses = region.entities.count { it.kind == WorldEntityKind.BOSS_SAKAMOTO }
            val portals = region.entities.count { it.kind == WorldEntityKind.PORTAL }
            val playBreaks = region.entities.count { it.kind == WorldEntityKind.PLAY_BREAK }
            assertEquals("Region ${region.name} NPC count", 2, npcs)
            assertEquals("Region ${region.name} Monster count", 3, monsters)
            assertEquals("Region ${region.name} Boss count", 1, bosses)
            assertEquals("Region ${region.name} Portal count", 1, portals)
            assertEquals("Region ${region.name} PlayBreak count", 1, playBreaks)
        }
    }

    @Test
    fun masteryEvaluatorRespectsPhaseThresholdsAndPetPerks() {
        val k1Topic = NusaCatalog.topicById("K1_ADD_1_10")
        val rabbitPet = NusaCatalog.petById("kelinci_putih")!!
        val dragonPet = NusaCatalog.petById("naga_hijau")!!

        val evalWithRabbit = MasteryEvaluator.evaluate(
            topicSpec = k1Topic,
            correctCount = 5,
            totalCount = 5,
            totalElapsedSeconds = 85f,
            activePet = rabbitPet,
            isBoss = false
        )
        assertEquals(20f, evalWithRabbit.effectiveSctSeconds, 0.01f)
        assertEquals(3, evalWithRabbit.stars)
        assertTrue(evalWithRabbit.mastered)

        val evalNoPet = MasteryEvaluator.evaluate(k1Topic, 5, 5, 30f, activePet = null, isBoss = false)
        val evalDragon = MasteryEvaluator.evaluate(k1Topic, 5, 5, 30f, activePet = dragonPet, isBoss = false)
        assertEquals(evalNoPet.expEarned + 8, evalDragon.expEarned)
        assertEquals(evalNoPet.coinsEarned + 4, evalDragon.coinsEarned)
    }

    @Test
    fun hitboxCollisionDetectsObstaclesAndAllowsOpenPaths() {
        val region1 = NusaCatalog.regionForGrade(1)
        assertFalse(PedagogyEngine.collidesWithAnyObstacle(800f, 540f, 24f, region1.obstacles))
        assertTrue(PedagogyEngine.collidesWithAnyObstacle(250f, 220f, 24f, region1.obstacles))
    }

    @Test
    fun newProfileDefaultsToSyaafiWithZeroCoins() {
        val fresh = SaveProfileEntity()
        assertEquals("Default character name must be Syaafi", "Syaafi", fresh.playerName)
        assertEquals("New player must start with 0 Koin Ilmu", 0, fresh.koinIlmu)
    }

    @Test
    fun placementTestGeneratesQuestionsStrictlyFromOneGradeBelow() {
        for (targetGrade in 2..6) {
            val expectedPrereqGrade = targetGrade - 1
            val questions = PedagogyEngine.generatePlacementTestQuestions(
                targetGrade = targetGrade,
                count = 4,
                seed = targetGrade * 101
            )
            assertEquals("Placement test for Kelas $targetGrade must have 4 questions", 4, questions.size)
            for (q in questions) {
                assertEquals(expectedPrereqGrade, q.grade)
                assertTrue(q.choices.contains(q.correctChoice))
                assertTrue(q.choices.size >= 3)
            }
        }
    }

    @Test
    fun bossUnlockGateRequiresAllAreaNpcsAndMonstersCompleted() {
        val region1 = NusaCatalog.regionForGrade(1)

        val emptyStatus = RegionProgressEngine.evaluateRegionStatus(region1, "")
        assertFalse(emptyStatus.isBossUnlocked)
        assertEquals(0, emptyStatus.completedNpcCount)
        assertEquals(0, emptyStatus.completedMonsterCount)
        assertEquals(5, emptyStatus.remainingAllNames.size)

        // Complete all 3 monsters + only 1 of 2 NPCs -> Boss must remain LOCKED
        val partialStatus = RegionProgressEngine.evaluateRegionStatus(
            region = region1,
            completedEntityIdsCsv = "k1_npc1,k1_m1,k1_m2,k1_m3"
        )
        assertFalse(partialStatus.isBossUnlocked)
        assertEquals(1, partialStatus.completedNpcCount)
        assertEquals(3, partialStatus.completedMonsterCount)
        assertEquals(listOf("Bu Ani"), partialStatus.remainingAllNames)

        // Complete remaining NPC -> Boss UNLOCKS!
        val unlockedStatus = RegionProgressEngine.evaluateRegionStatus(
            region = region1,
            completedEntityIdsCsv = "k1_npc1,k1_npc2,k1_m1,k1_m2,k1_m3"
        )
        assertTrue(unlockedStatus.isBossUnlocked)
        assertFalse(unlockedStatus.isBossDefeated)
        assertTrue(unlockedStatus.remainingAllNames.isEmpty())

        // Defeating boss marks boss defeated
        val defeatedStatus = RegionProgressEngine.evaluateRegionStatus(
            region = region1,
            completedEntityIdsCsv = "k1_npc1,k1_npc2,k1_m1,k1_m2,k1_m3,k1_boss"
        )
        assertTrue(defeatedStatus.isBossDefeated)
    }

    @Test
    fun petLifecycleStagesMoodsAndGardenHarvestExchangeWorkCorrectly() {
        assertEquals(PetGrowthStage.BAYI, PetGrowthStage.fromCarePoints(0))
        assertEquals(PetGrowthStage.KECIL, PetGrowthStage.fromCarePoints(20))
        assertEquals(PetGrowthStage.REMAJA, PetGrowthStage.fromCarePoints(60))
        assertEquals(PetGrowthStage.DEWASA, PetGrowthStage.fromCarePoints(120))

        // Gentle real-time decay triggers hungry mood after several hours without dropping below child-friendly floor
        val now = 1_000_000_000L
        val tenHoursEarlier = now - (10L * 60L * 60L * 1000L)
        val hungryCond = PetAndGardenEngine.computeLiveCondition(
            storedHunger = 80,
            storedHappiness = 80,
            storedEnergy = 85,
            carePoints = 15,
            lastCareMillis = tenHoursEarlier,
            nowMillis = now
        )
        assertEquals(PetMood.LAPAR, hungryCond.mood)
        assertTrue(hungryCond.hunger >= 20)

        // Feeding fresh garden harvest consumes 1 harvest and triggers evolution from BAYI (15 pts) -> KECIL (29 pts)!
        val outcome = PetAndGardenEngine.applyCareAction(
            current = hungryCond,
            petName = "Kucing Oren",
            action = PetCareAction.FEED_GARDEN_HARVEST,
            harvestBasketCount = 2
        )
        assertTrue(outcome.success)
        assertEquals(1, outcome.consumedHarvest)
        assertEquals(PetGrowthStage.KECIL, outcome.evolvedToStage)

        // Garden CSV roundtrip + coin value
        val customPlots = listOf(
            GardenPlotState("matahari", 3),
            GardenPlotState("melati", 2),
            GardenPlotState("padi", 1),
            GardenPlotState("jeruk", 0),
            GardenPlotState("stroberi", 3),
            GardenPlotState("anggrek", 1)
        )
        val serialized = PetAndGardenEngine.serializeGardenPlots(customPlots)
        val parsed = PetAndGardenEngine.parseGardenPlots(serialized)
        assertEquals(customPlots, parsed)
        assertEquals(4, PetAndGardenEngine.DEFAULT_HARVEST_COIN_VALUE)
    }

    @Test
    fun allNpcAndMonsterSessionsGenerateDiverseStoryAndPuzzleQuestions() {
        for (region in NusaCatalog.regions) {
            val targets = region.entities.filter {
                it.kind == WorldEntityKind.NPC_QUEST || it.kind == WorldEntityKind.MONSTER_KABUT
            }
            for (entity in targets) {
                for (topicId in entity.assignedTopicIds) {
                    val session = PedagogyEngine.generateSessionQuestions(
                        topicId = topicId,
                        count = 5,
                        seed = 1000 + region.grade * 31 + entity.id.hashCode(),
                        entity = entity
                    )
                    assertEquals(5, session.size)
                    // All 5 slots must rotate distinct challenge styles (Story, Mystery, Pattern, Strategy, Finale)
                    val uniqueTags = session.map { it.challengeTag }.toSet()
                    assertTrue(
                        "Expected >= 4 distinct challenge styles for ${entity.name} ($topicId), got $uniqueTags",
                        uniqueTags.size >= 4
                    )
                    session.forEach { q ->
                        assertEquals("Expected 4 unique choices for $topicId", 4, q.choices.toSet().size)
                        assertTrue("Correct choice '${q.correctChoice}' missing in ${q.choices}", q.correctChoice in q.choices)
                        assertTrue("Prompt should be engaging and non-empty", q.promptText.length >= 25)
                    }
                }
            }
        }
    }

    @Test
    fun allSixRegionsHaveDistinctCollisionFreeLayoutsSpawnsAndEntities() {
        val spawnPoints = mutableSetOf<Pair<Float, Float>>()
        val bossPoints = mutableSetOf<Pair<Float, Float>>()
        val portalPoints = mutableSetOf<Pair<Float, Float>>()
        val obstacleSignatures = mutableSetOf<String>()
        val entityLayoutSignatures = mutableSetOf<String>()

        for (region in NusaCatalog.regions) {
            // 1. Spawn point must not collide with any obstacle or boundary
            assertFalse(
                "Spawn of ${region.name} (${region.spawnX}, ${region.spawnY}) collides with an obstacle!",
                PedagogyEngine.collidesWithAnyObstacle(region.spawnX, region.spawnY, 28f, region.obstacles)
            )
            spawnPoints.add(region.spawnX to region.spawnY)

            // 2. Every entity in the region must not collide with any obstacle or boundary
            for (entity in region.entities) {
                assertFalse(
                    "Entity ${entity.name} in ${region.name} (${entity.x}, ${entity.y}) collides with an obstacle!",
                    PedagogyEngine.collidesWithAnyObstacle(entity.x, entity.y, 28f, region.obstacles)
                )
                if (entity.kind == WorldEntityKind.BOSS_SAKAMOTO) {
                    bossPoints.add(entity.x to entity.y)
                }
                if (entity.kind == WorldEntityKind.PORTAL) {
                    portalPoints.add(entity.x to entity.y)
                }
            }

            // 3. Layout signatures must be unique per region
            obstacleSignatures.add(
                region.obstacles.joinToString("|") { "${it.x.toInt()},${it.y.toInt()},${it.width.toInt()},${it.height.toInt()},${it.kind}" }
            )
            entityLayoutSignatures.add(
                region.entities.joinToString("|") { "${it.kind}:${it.x.toInt()},${it.y.toInt()}" }
            )
        }

        assertEquals("All 6 regions must have unique Spawn points", 6, spawnPoints.size)
        assertEquals("All 6 regions must have unique Boss positions", 6, bossPoints.size)
        assertEquals("All 6 regions must have unique Portal positions", 6, portalPoints.size)
        assertEquals("All 6 regions must have unique Obstacle layouts", 6, obstacleSignatures.size)
        assertEquals("All 6 regions must have unique Entity layouts", 6, entityLayoutSignatures.size)
    }

    @Test
    fun compassDirectionHelperPointsAccuratelyInEightDirections() {
        assertEquals("→ Timur", RegionProgressEngine.compassDirectionFrom(500f, 500f, 900f, 500f))
        assertEquals("← Barat", RegionProgressEngine.compassDirectionFrom(500f, 500f, 100f, 500f))
        assertEquals("↑ Utara", RegionProgressEngine.compassDirectionFrom(500f, 500f, 500f, 100f))
        assertEquals("↓ Selatan", RegionProgressEngine.compassDirectionFrom(500f, 500f, 500f, 900f))
        assertEquals("↗ Timur Laut", RegionProgressEngine.compassDirectionFrom(500f, 500f, 800f, 200f))
        assertEquals("↘ Tenggara", RegionProgressEngine.compassDirectionFrom(500f, 500f, 800f, 800f))
        assertEquals("↙ Barat Daya", RegionProgressEngine.compassDirectionFrom(500f, 500f, 200f, 800f))
        assertEquals("↖ Barat Laut", RegionProgressEngine.compassDirectionFrom(500f, 500f, 200f, 200f))
        assertEquals("📍 Di Dekatmu", RegionProgressEngine.compassDirectionFrom(500f, 500f, 540f, 530f))
    }
}

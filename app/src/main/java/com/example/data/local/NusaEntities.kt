package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Multi-slot local save profile (supports siblings like Kakak & Adik on one device).
 */
@Entity(tableName = "save_profiles")
data class SaveProfileEntity(
    @PrimaryKey(autoGenerate = true) val profileId: Long = 0L,
    val playerName: String = "Syaafi",
    val startingGrade: Int = 1,
    val currentRegionGrade: Int = 1,
    val unlockedMaxGrade: Int = 1,
    val posX: Float = 800f,
    val posY: Float = 560f,
    val level: Int = 1,
    val exp: Int = 0,
    val koinIlmu: Int = 0,
    val selectedHijabId: String = "teal",
    val unlockedHijabIds: String = "teal",
    val selectedAccessoryId: String = "polos",
    val unlockedAccessoryIds: String = "polos",
    val activePetId: String = "",
    val ownedPetIds: String = "",
    val unlockedArtifactIds: String = "",
    val totalSessions: Int = 0,
    val totalCorrect: Int = 0,
    val totalAttempted: Int = 0,
    val lastPlayedMillis: Long = System.currentTimeMillis(),
    // Pet Companion Life Cycle & Needs (persisted per profile)
    val petHunger: Int = 82,
    val petHappiness: Int = 82,
    val petEnergy: Int = 86,
    val petCarePoints: Int = 0,
    val petLastCareMillis: Long = System.currentTimeMillis(),
    // Persistent Player Garden (6 plots + Harvest Basket exchangeable for Koin Ilmu)
    val gardenPlotsCsv: String = "matahari:1,melati:0,padi:0,jeruk:0,stroberi:0,anggrek:0",
    val harvestBasketCount: Int = 0,
    val totalHarvested: Int = 0,
    // Completed NPC Quest & Monster IDs (min ★2) per region for Boss Unlock Gate & Region Atlas
    val completedEntityIds: String = ""
)

@Entity(
    tableName = "topic_mastery",
    primaryKeys = ["profileId", "topicId"]
)
data class TopicMasteryEntity(
    val profileId: Long,
    val topicId: String,
    val grade: Int,
    val attempts: Int = 0,
    val bestStars: Int = 0,
    val bestAccuracyPct: Int = 0,
    val bestAvgSeconds: Float = 0f,
    val mastered: Boolean = false,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "session_logs")
data class SessionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long,
    val grade: Int,
    val topicId: String,
    val topicLabel: String,
    val encounterType: String, // "NPC", "MONSTER", "BOSS"
    val correctCount: Int,
    val totalCount: Int,
    val avgSecondsPerQuestion: Float,
    val targetSctSeconds: Float,
    val starsEarned: Int,
    val mastered: Boolean,
    val expEarned: Int,
    val coinsEarned: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)

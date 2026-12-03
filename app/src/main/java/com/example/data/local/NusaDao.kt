package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NusaDao {

    @Query("SELECT * FROM save_profiles ORDER BY lastPlayedMillis DESC")
    fun observeAllProfiles(): Flow<List<SaveProfileEntity>>

    @Query("SELECT * FROM save_profiles WHERE profileId = :profileId")
    fun observeProfile(profileId: Long): Flow<SaveProfileEntity?>

    @Query("SELECT * FROM save_profiles WHERE profileId = :profileId")
    suspend fun getProfileOnce(profileId: Long): SaveProfileEntity?

    @Query("SELECT * FROM save_profiles ORDER BY lastPlayedMillis DESC LIMIT 1")
    suspend fun getMostRecentProfile(): SaveProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: SaveProfileEntity): Long

    @Query("DELETE FROM save_profiles WHERE profileId = :profileId")
    suspend fun deleteProfile(profileId: Long)

    @Query("DELETE FROM topic_mastery WHERE profileId = :profileId")
    suspend fun deleteTopicMasteryForProfile(profileId: Long)

    @Query("DELETE FROM session_logs WHERE profileId = :profileId")
    suspend fun deleteSessionLogsForProfile(profileId: Long)

    @Query("SELECT * FROM topic_mastery WHERE profileId = :profileId ORDER BY grade ASC, topicId ASC")
    fun observeTopicMastery(profileId: Long): Flow<List<TopicMasteryEntity>>

    @Query("SELECT * FROM topic_mastery WHERE profileId = :profileId AND topicId = :topicId")
    suspend fun getTopicMasteryOnce(profileId: Long, topicId: String): TopicMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopicMastery(mastery: TopicMasteryEntity)

    @Query("SELECT * FROM session_logs WHERE profileId = :profileId ORDER BY timestampMillis DESC LIMIT 50")
    fun observeSessionLogs(profileId: Long): Flow<List<SessionLogEntity>>

    @Query("SELECT * FROM session_logs WHERE profileId = :profileId ORDER BY timestampMillis DESC")
    suspend fun getAllSessionLogsOnce(profileId: Long): List<SessionLogEntity>

    @Query("SELECT * FROM topic_mastery WHERE profileId = :profileId ORDER BY grade ASC, topicId ASC")
    suspend fun getAllTopicMasteryOnce(profileId: Long): List<TopicMasteryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionLog(log: SessionLogEntity)
}

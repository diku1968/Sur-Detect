package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.PracticeRecordEntity
import com.example.data.model.SongAnalysisEntity
import com.example.data.model.SwarPracticeStatEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SurDetectDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM practice_records ORDER BY timestamp DESC")
    fun getAllPracticeRecords(): Flow<List<PracticeRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPracticeRecord(record: PracticeRecordEntity)

    @Query("DELETE FROM practice_records WHERE id = :recordId")
    suspend fun deletePracticeRecord(recordId: Long)

    @Query("SELECT * FROM song_analyses ORDER BY timestamp DESC")
    fun getAllSongAnalyses(): Flow<List<SongAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongAnalysis(analysis: SongAnalysisEntity): Long

    @Query("DELETE FROM song_analyses WHERE id = :id")
    suspend fun deleteSongAnalysis(id: Long)

    @Query("DELETE FROM song_analyses")
    suspend fun deleteAllSongAnalyses()

    @Query("SELECT * FROM swar_practice_stats ORDER BY timestamp DESC")
    fun getAllSwarStats(): Flow<List<SwarPracticeStatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwarStat(stat: SwarPracticeStatEntity)

    @Query("SELECT * FROM raga_practice_attempts ORDER BY practiceTimestamp DESC")
    fun getAllRagaAttempts(): Flow<List<com.example.data.model.RagaPracticeAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRagaAttempt(attempt: com.example.data.model.RagaPracticeAttemptEntity)

    @Query("SELECT * FROM alankar_practice_attempts ORDER BY practiceTimestamp DESC")
    fun getAllAlankarAttempts(): Flow<List<com.example.data.model.AlankarPracticeAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlankarAttempt(attempt: com.example.data.model.AlankarPracticeAttemptEntity)

    @Query("SELECT * FROM song_riyaz_plans ORDER BY timestamp DESC")
    fun getAllSongRiyazPlans(): Flow<List<com.example.data.model.SongRiyazPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongRiyazPlan(plan: com.example.data.model.SongRiyazPlanEntity)

    @Query("SELECT * FROM vocal_expression_attempts ORDER BY timestamp DESC")
    fun getAllVocalExpressionAttempts(): Flow<List<com.example.data.model.VocalExpressionAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocalExpressionAttempt(attempt: com.example.data.model.VocalExpressionAttemptEntity)
}

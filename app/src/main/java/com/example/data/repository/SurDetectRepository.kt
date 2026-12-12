package com.example.data.repository

import com.example.data.local.SurDetectDao
import com.example.data.model.PracticeRecordEntity
import com.example.data.model.SongAnalysisEntity
import com.example.data.model.SwarPracticeStatEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

class SurDetectRepository(private val dao: SurDetectDao) {
    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()
    val practiceRecords: Flow<List<PracticeRecordEntity>> = dao.getAllPracticeRecords()
    val songAnalyses: Flow<List<SongAnalysisEntity>> = dao.getAllSongAnalyses()
    val swarStats: Flow<List<SwarPracticeStatEntity>> = dao.getAllSwarStats()
    val ragaAttempts: Flow<List<com.example.data.model.RagaPracticeAttemptEntity>> = dao.getAllRagaAttempts()
    val alankarAttempts: Flow<List<com.example.data.model.AlankarPracticeAttemptEntity>> = dao.getAllAlankarAttempts()
    val songRiyazPlans: Flow<List<com.example.data.model.SongRiyazPlanEntity>> = dao.getAllSongRiyazPlans()
    val vocalExpressionAttempts: Flow<List<com.example.data.model.VocalExpressionAttemptEntity>> = dao.getAllVocalExpressionAttempts()

    suspend fun saveProfile(profile: UserProfileEntity) {
        dao.upsertUserProfile(profile)
    }

    suspend fun addPracticeRecord(record: PracticeRecordEntity) {
        dao.insertPracticeRecord(record)
    }

    suspend fun deleteRecord(id: Long) {
        dao.deletePracticeRecord(id)
    }

    suspend fun addSongAnalysis(analysis: SongAnalysisEntity): Long {
        return dao.insertSongAnalysis(analysis)
    }

    suspend fun deleteSongAnalysis(id: Long) {
        dao.deleteSongAnalysis(id)
    }

    suspend fun clearAllSongAnalyses() {
        dao.deleteAllSongAnalyses()
    }

    suspend fun addSwarStat(stat: SwarPracticeStatEntity) {
        dao.insertSwarStat(stat)
    }

    suspend fun addRagaAttempt(attempt: com.example.data.model.RagaPracticeAttemptEntity) {
        dao.insertRagaAttempt(attempt)
    }

    suspend fun addAlankarAttempt(attempt: com.example.data.model.AlankarPracticeAttemptEntity) {
        dao.insertAlankarAttempt(attempt)
    }

    suspend fun addSongRiyazPlan(plan: com.example.data.model.SongRiyazPlanEntity) {
        dao.insertSongRiyazPlan(plan)
    }

    suspend fun addVocalExpressionAttempt(attempt: com.example.data.model.VocalExpressionAttemptEntity) {
        dao.insertVocalExpressionAttempt(attempt)
    }
}

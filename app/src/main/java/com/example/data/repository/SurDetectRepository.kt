package com.example.data.repository

import com.example.data.local.SurDetectDao
import com.example.data.model.PracticeRecordEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

class SurDetectRepository(private val dao: SurDetectDao) {
    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()
    val practiceRecords: Flow<List<PracticeRecordEntity>> = dao.getAllPracticeRecords()

    suspend fun saveProfile(profile: UserProfileEntity) {
        dao.upsertUserProfile(profile)
    }

    suspend fun addPracticeRecord(record: PracticeRecordEntity) {
        dao.insertPracticeRecord(record)
    }

    suspend fun deleteRecord(id: Long) {
        dao.deletePracticeRecord(id)
    }
}

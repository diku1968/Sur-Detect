package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "raga_practice_attempts")
data class RagaPracticeAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long = 0L,
    val ragaId: String,
    val ragaVersion: String,
    val tonicHz: Float,
    val practiceTimestamp: Long = System.currentTimeMillis(),
    val scaleComplianceScore: Float,
    val phraseComplianceScore: Float,
    val pakadMatchConfidence: Float,
    val overallAssessment: String
)

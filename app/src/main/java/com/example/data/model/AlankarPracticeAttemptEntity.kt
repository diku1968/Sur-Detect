package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alankar_practice_attempts")
data class AlankarPracticeAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long = 0L,
    val alankarId: String,
    val alankarTitle: String,
    val tonicHz: Float,
    val practiceTimestamp: Long = System.currentTimeMillis(),
    val overallScore: Float,
    val sequenceAccuracyScore: Float,
    val swarPitchAccuracyScore: Float,
    val pitchStabilityScore: Float,
    val averageCentsDeviation: Float
)

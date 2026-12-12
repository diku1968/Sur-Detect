package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocal_expression_attempts")
data class VocalExpressionAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long = 0L,
    val overallExpressionScore: Float,
    val sustainedStabilityScore: Float,
    val meendSmoothnessScore: Float,
    val gamakRegularityScore: Float,
    val vibratoStabilityScore: Float,
    val timestamp: Long = System.currentTimeMillis()
)

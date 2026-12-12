package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "swar_practice_stats")
data class SwarPracticeStatEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long = 0L,
    val swarName: String, // "Sa", "Re", "Ga", "Ma", "Pa", "Dha", "Ni"
    val swarCategory: String, // "Shuddha", "Komal", "Tivra"
    val tonicHz: Float = 261.63f,
    val deviationCents: Int = 0,
    val classification: String, // "Correct", "Slight Deviation", "Significant Deviation"
    val timestamp: Long = System.currentTimeMillis()
)

package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "practice_records")
data class PracticeRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val category: String, // "Indian Classical", "Western", "Bollywood Song"
    val accuracyScore: Float, // 0.0 to 100.0
    val weakSwaras: String, // comma separated e.g. "Ga, Ni"
    val timestamp: Long = System.currentTimeMillis()
)

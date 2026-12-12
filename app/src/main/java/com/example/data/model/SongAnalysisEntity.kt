package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "song_analyses")
data class SongAnalysisEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val fileName: String,
    val uriString: String,
    val overallAccuracy: Float,
    val summaryReport: String,
    val timestamp: Long = System.currentTimeMillis()
)

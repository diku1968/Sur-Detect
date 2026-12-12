package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "song_riyaz_plans")
data class SongRiyazPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val songTitle: String,
    val summary: String,
    val weakSwaras: String,
    val recommendedAlankar: String,
    val recommendedRaga: String,
    val timestamp: Long = System.currentTimeMillis()
)

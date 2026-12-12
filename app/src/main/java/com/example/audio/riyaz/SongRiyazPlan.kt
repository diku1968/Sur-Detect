package com.example.audio.riyaz

data class SongRiyazPlan(
    val title: String,
    val summary: String,
    val weakSwaras: List<String>,
    val difficultTransitions: List<String>,
    val recommendedAlankarId: String,
    val recommendedAlankarTitle: String,
    val recommendedRagaId: String,
    val recommendedRagaName: String,
    val dailySchedule: List<String>,
    val timestamp: Long = System.currentTimeMillis()
)

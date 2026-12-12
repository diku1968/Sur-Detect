package com.example.audio.pitch

data class PitchAnalysisResult(
    val frames: List<PitchFrame>,
    val durationMs: Long,
    val overallConfidence: Float,
    val voicedPercentage: Float
)

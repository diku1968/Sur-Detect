package com.example.audio.ornament

data class OrnamentAnalysisResult(
    val timestampMs: Long,
    val ornamentType: OrnamentType,
    val confidence: Float,
    val description: String
)

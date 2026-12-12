package com.example.audio.pitch

data class PitchAnalysisConfig(
    val sampleRate: Int = 44100,
    val frameSize: Int = 2048,
    val hopSize: Int = 512,
    val threshold: Float = 0.15f,
    val minFreq: Float = 65.0f,
    val maxFreq: Float = 2000.0f
)

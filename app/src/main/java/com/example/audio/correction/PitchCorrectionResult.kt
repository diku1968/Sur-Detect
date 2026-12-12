package com.example.audio.correction

data class PitchCorrectionResult(
    val correctedBuffer: FloatArray,
    val sampleRate: Int,
    val channels: Int,
    val durationMs: Long
)

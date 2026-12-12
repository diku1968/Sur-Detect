package com.example.audio.separation

data class VocalSeparationResult(
    val vocalBuffer: FloatArray,
    val instrumentalBuffer: FloatArray,
    val sampleRate: Int,
    val channels: Int,
    val methodUsed: String // "Offline HPSS" or "Cloud API"
)

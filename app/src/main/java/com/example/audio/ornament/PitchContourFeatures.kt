package com.example.audio.ornament

data class PitchContourFeatures(
    val meanFrequency: Float,
    val frequencySlope: Float,
    val variance: Float,
    val oscillationRateHz: Float
)

package com.example.audio.correction

data class PitchCorrectionConfig(
    val correctionAmount: Float = 0.75f, // 0.0 to 1.0
    val retuneSpeed: Float = 0.5f,       // 0.0 to 1.0
    val preserveVibrato: Boolean = true,
    val preserveMeend: Boolean = true,
    val preserveGamak: Boolean = true,
    val formantPreservation: Boolean = true
)

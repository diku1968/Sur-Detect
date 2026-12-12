package com.example.audio.pitch

data class PitchFrame(
    val timestampMs: Long,
    val frequency: Float,
    val midiNote: Int,
    val noteName: String,
    val octave: Int,
    val cents: Int,
    val confidence: Float,
    val isVoiced: Boolean
)

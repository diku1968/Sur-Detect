package com.example.audio.alignment

enum class NoteClassification {
    CORRECT,
    SLIGHT_DEVIATION,
    SIGNIFICANT_DEVIATION,
    UNCERTAIN,
    SILENCE
}

data class PitchComparisonResult(
    val timestampMs: Long,
    val expectedNote: String,
    val detectedNote: String,
    val expectedFreq: Float,
    val detectedFreq: Float,
    val centsDifference: Int,
    val confidence: Float,
    val classification: NoteClassification
)

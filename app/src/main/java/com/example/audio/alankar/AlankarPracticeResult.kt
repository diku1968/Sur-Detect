package com.example.audio.alankar

data class AlankarPracticeResult(
    val alankarId: String,
    val alankarTitle: String,
    val tonicHz: Float,
    val practiceTimestamp: Long = System.currentTimeMillis(),
    val detectedSwaras: List<String>,
    val sequenceAccuracyScore: Float, // 0.0 to 100.0
    val swarPitchAccuracyScore: Float, // 0.0 to 100.0
    val pitchStabilityScore: Float, // 0.0 to 100.0
    val overallScore: Float, // 0.0 to 100.0
    val averageCentsDeviation: Float,
    val stabilityVariance: Float,
    val missingNotes: List<String>,
    val extraNotes: List<String>,
    val feedbackMessage: String,
    val recommendations: List<String>
)

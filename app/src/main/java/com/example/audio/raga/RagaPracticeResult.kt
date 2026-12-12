package com.example.audio.raga

data class RagaPracticeResult(
    val ragaId: String,
    val ragaVersion: String,
    val tonicHz: Float,
    val practiceTimestamp: Long = System.currentTimeMillis(),
    val detectedSwarSequence: List<String>,
    val arohaAssessment: String,
    val avarohaAssessment: String,
    val unexpectedSwarObservations: List<String>,
    val missingExpectedSwarObservations: List<String>,
    val pakadMatches: List<String>,
    val pakadMatchConfidence: Float, // 0.0 to 1.0
    val vadiObservations: String,
    val samvadiObservations: String,
    val ornamentExceptions: List<String>,
    val uncertainRegionsCount: Int,
    val scaleComplianceScore: Float, // 0.0 to 100.0
    val phraseComplianceScore: Float, // 0.0 to 100.0
    val overallAssessment: String,
    val improvementRecommendations: List<String>
)

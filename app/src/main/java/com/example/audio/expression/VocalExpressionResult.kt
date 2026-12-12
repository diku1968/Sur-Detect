package com.example.audio.expression

data class MeendAnalysisResult(
    val transitionCount: Int,
    val smoothnessScore: Float, // 0.0 to 100.0
    val averageSlopeHzPerSec: Float,
    val confidence: Float,
    val explanation: String
)

data class GamakAnalysisResult(
    val oscillationCount: Int,
    val regularityScore: Float, // 0.0 to 100.0
    val averageExcursionCents: Float,
    val confidence: Float,
    val explanation: String
)

data class VibratoAnalysisResult(
    val detected: Boolean,
    val rateHz: Float,
    val excursionCents: Float,
    val stabilityScore: Float, // 0.0 to 100.0
    val confidence: Float,
    val explanation: String
)

data class SustainedSwarStabilityResult(
    val averageCentsDeviation: Float,
    val pitchVariance: Float,
    val stabilityScore: Float, // 0.0 to 100.0
    val validVoicedFramesCount: Int,
    val confidence: Float,
    val explanation: String
)

data class PhraseExpressionResult(
    val overallExpressionScore: Float, // 0.0 to 100.0
    val strongAreas: List<String>,
    val areasNeedingImprovement: List<String>,
    val confidence: Float,
    val isInsufficientData: Boolean,
    val summary: String
)

data class VocalExpressionResult(
    val timestamp: Long = System.currentTimeMillis(),
    val sustainedStability: SustainedSwarStabilityResult,
    val meendAnalysis: MeendAnalysisResult,
    val gamakAnalysis: GamakAnalysisResult,
    val vibratoAnalysis: VibratoAnalysisResult,
    val phraseExpression: PhraseExpressionResult,
    val recommendations: List<String>
)

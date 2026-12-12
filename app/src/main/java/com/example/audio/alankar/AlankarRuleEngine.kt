package com.example.audio.alankar

import com.example.audio.pitch.PitchFrame
import com.example.audio.raga.PakadRecognitionEngine
import kotlin.math.abs

class AlankarRuleEngine {
    private val normalizationEngine = PakadRecognitionEngine()

    fun evaluateAlankar(
        alankarId: String,
        tonicHz: Float,
        pitchFrames: List<PitchFrame>,
        detectedSwaras: List<String>
    ): AlankarPracticeResult {
        val alankar = AlankarCatalog.getAlankar(alankarId) ?: AlankarCatalog.alankarList.first()

        if (detectedSwaras.isEmpty() || pitchFrames.isEmpty()) {
            return AlankarPracticeResult(
                alankarId = alankar.id,
                alankarTitle = alankar.title,
                tonicHz = tonicHz,
                detectedSwaras = emptyList(),
                sequenceAccuracyScore = 0f,
                swarPitchAccuracyScore = 0f,
                pitchStabilityScore = 0f,
                overallScore = 0f,
                averageCentsDeviation = 0f,
                stabilityVariance = 0f,
                missingNotes = alankar.patternSwaras,
                extraNotes = emptyList(),
                feedbackMessage = "No audio or swaras detected for Alankar evaluation.",
                recommendations = listOf("Check microphone permission and sing clearly into the microphone.")
            )
        }

        // 1. Sequence Correctness
        val expectedCanonical = alankar.patternSwaras.map { normalizationEngine.canonicalizeNote(it, true) }
        val detectedCanonical = detectedSwaras.map { normalizationEngine.canonicalizeNote(it, true) }

        val matchingCount = detectedCanonical.count { it in expectedCanonical }
        val sequenceScore = ((matchingCount.toFloat() / maxOf(1, expectedCanonical.size)) * 100f).coerceIn(0f, 100f)

        val missing = alankar.patternSwaras.filter { exp ->
            detectedCanonical.none { det -> det == normalizationEngine.canonicalizeNote(exp, true) }
        }
        val extra = detectedSwaras.filter { det ->
            expectedCanonical.none { exp -> exp == normalizationEngine.canonicalizeNote(det, true) }
        }.distinct()

        // 2. Pitch Stability & Cents Deviation from PitchFrames
        val voicedFrames = pitchFrames.filter { it.isVoiced }
        val centsValues = voicedFrames.map { abs(it.cents).toFloat() }
        val avgCents = if (centsValues.isNotEmpty()) centsValues.average().toFloat() else 25f
        val pitchAccuracyScore = (100f - (avgCents / 50f) * 100f).coerceIn(0f, 100f)

        // Stability variance
        val meanCents = if (centsValues.isNotEmpty()) centsValues.average().toFloat() else 0f
        val variance = if (centsValues.size > 1) {
            centsValues.map { (it - meanCents) * (it - meanCents) }.average().toFloat()
        } else {
            10f
        }
        val stabilityScore = (100f - (variance / 100f)).coerceIn(0f, 100f)

        // 3. Overall Score
        val overall = ((sequenceScore * 0.4f) + (pitchAccuracyScore * 0.4f) + (stabilityScore * 0.2f)).coerceIn(0f, 100f)

        val recommendations = mutableListOf<String>()
        if (avgCents > 20f) {
            recommendations.add("Work on centering pitch precisely on note targets (average deviation: ${avgCents.toInt()} cents).")
        }
        if (sequenceScore < 70f) {
            recommendations.add("Practice the Alankar pattern slowly note-by-note: ${alankar.patternSwaras.take(6).joinToString(" ")}...")
        }
        if (variance > 50f) {
            recommendations.add("Improve pitch stability and reduce wobble during sustained notes.")
        }
        if (recommendations.isEmpty()) {
            recommendations.add("Excellent execution! Try practicing at a faster tempo or higher octave.")
        }

        val feedback = when {
            overall >= 85f -> "Outstanding performance! Very accurate sequence and stable pitch."
            overall >= 65f -> "Good practice session. Maintain steady pitch control across all notes."
            else -> "Needs more practice. Focus on hitting the correct swara intervals cleanly."
        }

        return AlankarPracticeResult(
            alankarId = alankar.id,
            alankarTitle = alankar.title,
            tonicHz = tonicHz,
            detectedSwaras = detectedSwaras,
            sequenceAccuracyScore = sequenceScore,
            swarPitchAccuracyScore = pitchAccuracyScore,
            pitchStabilityScore = stabilityScore,
            overallScore = overall,
            averageCentsDeviation = avgCents,
            stabilityVariance = variance,
            missingNotes = missing,
            extraNotes = extra,
            feedbackMessage = feedback,
            recommendations = recommendations
        )
    }
}

package com.example.audio.alignment

import kotlin.math.abs

class WrongNoteDetector(private val config: AlignmentConfig = AlignmentConfig()) {

    fun detectWrongNotes(alignmentResult: AlignmentResult): List<PitchComparisonResult> {
        return alignmentResult.alignedPairs.map { pair ->
            val userFrame = pair.userFrame
            val refFrame = pair.referenceFrame

            if (!userFrame.isVoiced || userFrame.confidence < config.minVoicedConfidence) {
                PitchComparisonResult(
                    timestampMs = userFrame.timestampMs,
                    expectedNote = refFrame?.let { "${it.noteName}${it.octave}" } ?: "--",
                    detectedNote = "--",
                    expectedFreq = refFrame?.frequency ?: 0f,
                    detectedFreq = 0f,
                    centsDifference = 0,
                    confidence = userFrame.confidence,
                    classification = NoteClassification.SILENCE
                )
            } else if (refFrame == null || !refFrame.isVoiced) {
                PitchComparisonResult(
                    timestampMs = userFrame.timestampMs,
                    expectedNote = "--",
                    detectedNote = "${userFrame.noteName}${userFrame.octave}",
                    expectedFreq = 0f,
                    detectedFreq = userFrame.frequency,
                    centsDifference = 0,
                    confidence = userFrame.confidence,
                    classification = NoteClassification.UNCERTAIN
                )
            } else {
                val semitoneDiff = (userFrame.midiNote - refFrame.midiNote) * 100
                val totalCentsDiff = semitoneDiff + (userFrame.cents - refFrame.cents)
                val absCents = abs(totalCentsDiff)

                val classification = when {
                    absCents <= 25 -> NoteClassification.CORRECT
                    absCents <= config.centsDeviationThreshold -> NoteClassification.SLIGHT_DEVIATION
                    else -> NoteClassification.SIGNIFICANT_DEVIATION
                }

                PitchComparisonResult(
                    timestampMs = userFrame.timestampMs,
                    expectedNote = "${refFrame.noteName}${refFrame.octave}",
                    detectedNote = "${userFrame.noteName}${userFrame.octave}",
                    expectedFreq = refFrame.frequency,
                    detectedFreq = userFrame.frequency,
                    centsDifference = totalCentsDiff,
                    confidence = minOf(refFrame.confidence, userFrame.confidence),
                    classification = classification
                )
            }
        }
    }
}

package com.example.audio.pipeline

import com.example.audio.expression.VocalExpressionEngine
import com.example.audio.pitch.PitchFrame
import org.junit.Assert.*
import org.junit.Test

class SyntheticPipelineTest {

    private val expressionEngine = VocalExpressionEngine()

    @Test
    fun testSyntheticPipelineWithStableSineWaveFrames() {
        val frames = (0..10).map { i ->
            PitchFrame(
                timestampMs = i * 50L,
                frequency = 261.63f,
                midiNote = 60,
                noteName = "C",
                octave = 4,
                cents = 2,
                confidence = 0.98f,
                isVoiced = true
            )
        }
        val result = expressionEngine.analyzePerformance(frames)
        assertNotNull(result)
        assertTrue(result.sustainedStability.stabilityScore > 90f)
        assertEquals(0, result.meendAnalysis.transitionCount)
    }

    @Test
    fun testSyntheticPipelineWithShortOrUnvoicedFrames() {
        val frames = listOf(
            PitchFrame(0L, 0f, 0, "", 0, 0, 0.1f, false),
            PitchFrame(50L, 0f, 0, "", 0, 0, 0.1f, false)
        )
        val result = expressionEngine.analyzePerformance(frames)
        assertTrue(result.phraseExpression.isInsufficientData)
    }
}

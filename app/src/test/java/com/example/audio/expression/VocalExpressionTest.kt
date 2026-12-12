package com.example.audio.expression

import com.example.audio.pitch.PitchFrame
import org.junit.Assert.*
import org.junit.Test

class VocalExpressionTest {

    private val engine = VocalExpressionEngine()

    @Test
    fun testZeroDeviationStability() {
        val frames = listOf(
            PitchFrame(0L, 261.63f, 60, "C", 4, 0, 0.95f, true),
            PitchFrame(50L, 261.63f, 60, "C", 4, 0, 0.95f, true),
            PitchFrame(100L, 261.63f, 60, "C", 4, 0, 0.95f, true),
            PitchFrame(150L, 261.63f, 60, "C", 4, 0, 0.95f, true),
            PitchFrame(200L, 261.63f, 60, "C", 4, 0, 0.95f, true)
        )
        val result = engine.analyzePerformance(frames)
        assertEquals(100.0f, result.sustainedStability.stabilityScore, 0.1f)
        assertEquals(0.0f, result.sustainedStability.averageCentsDeviation, 0.1f)
        assertTrue(result.phraseExpression.overallExpressionScore in 0f..100f)
    }

    @Test
    fun testPositiveAndNegativeDeviationsDoNotCancel() {
        val framesPos = listOf(
            PitchFrame(0L, 264.87f, 60, "C", 4, 20, 0.95f, true),
            PitchFrame(50L, 264.87f, 60, "C", 4, 20, 0.95f, true),
            PitchFrame(100L, 264.87f, 60, "C", 4, 20, 0.95f, true),
            PitchFrame(150L, 264.87f, 60, "C", 4, 20, 0.95f, true),
            PitchFrame(200L, 264.87f, 60, "C", 4, 20, 0.95f, true)
        )
        val framesNeg = listOf(
            PitchFrame(0L, 258.43f, 60, "C", 4, -20, 0.95f, true),
            PitchFrame(50L, 258.43f, 60, "C", 4, -20, 0.95f, true),
            PitchFrame(100L, 258.43f, 60, "C", 4, -20, 0.95f, true),
            PitchFrame(150L, 258.43f, 60, "C", 4, -20, 0.95f, true),
            PitchFrame(200L, 258.43f, 60, "C", 4, -20, 0.95f, true)
        )
        val resPos = engine.analyzePerformance(framesPos)
        val resNeg = engine.analyzePerformance(framesNeg)

        assertEquals(resPos.sustainedStability.averageCentsDeviation, resNeg.sustainedStability.averageCentsDeviation, 0.1f)
        assertEquals(resPos.sustainedStability.stabilityScore, resNeg.sustainedStability.stabilityScore, 0.1f)
        assertTrue(resPos.phraseExpression.overallExpressionScore in 0f..100f)
    }

    @Test
    fun testAlternatingDeviationsAreCaughtByRms() {
        val framesAlt = listOf(
            PitchFrame(0L, 264.87f, 60, "C", 4, 20, 0.95f, true),
            PitchFrame(50L, 258.43f, 60, "C", 4, -20, 0.95f, true),
            PitchFrame(100L, 264.87f, 60, "C", 4, 20, 0.95f, true),
            PitchFrame(150L, 258.43f, 60, "C", 4, -20, 0.95f, true),
            PitchFrame(200L, 264.87f, 60, "C", 4, 20, 0.95f, true)
        )
        val result = engine.analyzePerformance(framesAlt)
        assertEquals(20.0f, result.sustainedStability.averageCentsDeviation, 0.1f)
        assertTrue("Stability score should reflect deviation", result.sustainedStability.stabilityScore < 90f)
        assertTrue(result.phraseExpression.overallExpressionScore in 0f..100f)
    }

    @Test
    fun testEmptyInputHandling() {
        val result = engine.analyzePerformance(emptyList())
        assertTrue(result.phraseExpression.isInsufficientData)
        assertEquals(0.0f, result.phraseExpression.overallExpressionScore, 0.1f)
    }

    @Test
    fun testAvailabilityAwareNormalizationCombinations() {
        // Case: Only stability available (plain sustained notes without Meend, Gamak, Vibrato)
        val plainFrames = listOf(
            PitchFrame(0L, 261.63f, 60, "C", 4, 2, 0.95f, true),
            PitchFrame(50L, 261.63f, 60, "C", 4, 3, 0.95f, true),
            PitchFrame(100L, 261.63f, 60, "C", 4, 1, 0.95f, true),
            PitchFrame(150L, 261.63f, 60, "C", 4, 2, 0.95f, true),
            PitchFrame(200L, 261.63f, 60, "C", 4, 0, 0.95f, true)
        )
        val result = engine.analyzePerformance(plainFrames)
        assertTrue("Overall score must be bounded between 0 and 100", result.phraseExpression.overallExpressionScore in 0f..100f)
        assertTrue("Plain sustained note without ornaments should rely on high stability score", result.phraseExpression.overallExpressionScore > 80f)
    }
}

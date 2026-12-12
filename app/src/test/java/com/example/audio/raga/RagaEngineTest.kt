package com.example.audio.raga

import org.junit.Assert.*
import org.junit.Test

class RagaEngineTest {

    private val engine = PakadRecognitionEngine()
    private val arohaValidator = ArohaAvarohaValidator()
    private val vadiAnalyzer = VadiSamvadiAnalyzer()
    private val yaman = RagaCatalog.getRaga("yaman")!!

    @Test
    fun testPakadNormalizationAndDistinctions() {
        val canonicalMa = engine.canonicalizeNote("Ma", true)
        val canonicalTivraMa = engine.canonicalizeNote("Ma'", true)
        assertNotEquals("Shuddha Ma and Tivra Ma must not be identical", canonicalMa, canonicalTivraMa)

        val canonicalGa = engine.canonicalizeNote("Ga", true)
        val canonicalKomalGa = engine.canonicalizeNote("ga(k)", true)
        assertNotEquals("Shuddha Ga and Komal Ga must not be identical", canonicalGa, canonicalKomalGa)

        val canonicalRe = engine.canonicalizeNote("Re", true)
        val canonicalKomalRe = engine.canonicalizeNote("re(k)", true)
        assertNotEquals("Shuddha Re and Komal Re must not be identical", canonicalRe, canonicalKomalRe)
    }

    @Test
    fun testPakadRecognitionMatchingAndRejection() {
        // Yaman pakad includes: Ni(low) Re Ga
        val correctSequence = listOf("Ni(low)", "Re", "Ga", "Ma'", "Ga", "Re", "Sa")
        val matchResult = engine.recognizePakad(correctSequence, yaman)
        assertTrue("Should recognize valid Yaman pakad phrase", matchResult.matchConfidence > 0f)

        // Incorrect sequence with wrong swaras
        val incorrectSequence = listOf("Sa", "ga(k)", "Ma", "dha(k)")
        val incorrectResult = engine.recognizePakad(incorrectSequence, yaman)
        assertEquals("Should reject incorrect pakad", 0f, incorrectResult.matchConfidence)
    }

    @Test
    fun testArohaAvarohaValidation() {
        val validAscending = listOf("Ni(low)", "Re", "Ga", "Ma'", "Dha", "Ni", "Sa'")
        val validation = arohaValidator.validate(validAscending, yaman)
        assertTrue("Scale compliance should be high for valid ascending notes", validation.scaleComplianceScore > 50f)
        assertTrue("Phrase rule compliance should be positive", validation.phraseRuleCompliance > 0f)

        // Invalid unexpected swara
        val invalidNotes = listOf("Sa", "re(k)", "ga(k)") // Bhairav notes tested against Yaman
        val invalidValidation = arohaValidator.validate(invalidNotes, yaman)
        assertTrue("Should detect unexpected notes", invalidValidation.unexpectedNotes.isNotEmpty())
    }

    @Test
    fun testVadiSamvadiAnalysis() {
        val sequence = listOf("Ga", "Ni", "Ga", "Re", "Ga", "Ni", "Sa'", "Ga")
        val analysis = vadiAnalyzer.analyze(sequence, yaman)
        assertFalse("Should not be flagged as insufficient data for 8 notes", analysis.isInsufficientData)
        assertTrue("Vadi observations should mention Vadi (Ga)", analysis.vadiObservations.contains("Ga"))

        val shortSequence = listOf("Sa", "Re")
        val shortAnalysis = vadiAnalyzer.analyze(shortSequence, yaman)
        assertTrue("Should flag insufficient data for very short sequence", shortAnalysis.isInsufficientData)
    }
}

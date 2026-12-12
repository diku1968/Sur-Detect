package com.example.audio.riyaz

import org.junit.Assert.*
import org.junit.Test

class SongRiyazEngineTest {

    private val engine = SongRiyazEngine()

    @Test
    fun testUnknownRagaWithWeakKomalReRemainsUnknown() {
        val plan = engine.generatePlan("Song 1", null, listOf("re(k)"), selectedRagaId = null)
        assertEquals("unknown", plan.recommendedRagaId)
    }

    @Test
    fun testUnknownRagaWithWeakKomalDhaRemainsUnknown() {
        val plan = engine.generatePlan("Song 2", null, listOf("dha(k)"), selectedRagaId = null)
        assertEquals("unknown", plan.recommendedRagaId)
    }

    @Test
    fun testUnknownRagaWithWeakKomalGaRemainsUnknown() {
        val plan = engine.generatePlan("Song 3", null, listOf("ga(k)"), selectedRagaId = null)
        assertEquals("unknown", plan.recommendedRagaId)
    }

    @Test
    fun testUnknownRagaWithWeakKomalNiRemainsUnknown() {
        val plan = engine.generatePlan("Song 4", null, listOf("ni(k)"), selectedRagaId = null)
        assertEquals("unknown", plan.recommendedRagaId)
    }

    @Test
    fun testUnknownRagaWithWeakShuddhaMaRemainsUnknown() {
        val plan = engine.generatePlan("Song 5", null, listOf("Ma"), selectedRagaId = null)
        assertEquals("unknown", plan.recommendedRagaId)
    }

    @Test
    fun testUnknownRagaWithMultipleWeakSwarasRemainsUnknown() {
        val plan = engine.generatePlan("Song 6", null, listOf("re(k)", "ga(k)", "Ma"), selectedRagaId = null)
        assertEquals("unknown", plan.recommendedRagaId)
    }

    @Test
    fun testKnownYamanSongPreservesYaman() {
        val plan = engine.generatePlan("Yaman Song", null, listOf("Ga"), selectedRagaId = "yaman")
        assertEquals("yaman", plan.recommendedRagaId)
        assertEquals("Raag Yaman", plan.recommendedRagaName)
    }

    @Test
    fun testUserSelectedBhairavPreservesBhairav() {
        val plan = engine.generatePlan("Bhairav Song", null, emptyList(), selectedRagaId = "bhairav")
        assertEquals("bhairav", plan.recommendedRagaId)
        assertEquals("Raag Bhairav", plan.recommendedRagaName)
    }

    @Test
    fun testUserSelectedKafiPreservesKafi() {
        val plan = engine.generatePlan("Kafi Song", null, emptyList(), selectedRagaId = "kafi")
        assertEquals("kafi", plan.recommendedRagaId)
        assertEquals("Raag Kafi", plan.recommendedRagaName)
    }

    @Test
    fun testUserSelectedBageshriPreservesBageshri() {
        val plan = engine.generatePlan("Bageshri Song", null, emptyList(), selectedRagaId = "bageshri")
        assertEquals("bageshri", plan.recommendedRagaId)
        assertEquals("Raag Bageshri", plan.recommendedRagaName)
    }

    @Test
    fun testNoHistoricalPracticeDataFallback() {
        val plan = engine.generatePlan("New Song", null, emptyList(), selectedRagaId = null)
        assertEquals("unknown", plan.recommendedRagaId)
        assertTrue(plan.weakSwaras.isEmpty())
    }

    @Test
    fun testInsufficientSongAnalysisConfidenceFallback() {
        val plan = engine.generatePlan("Low Confidence Song", null, emptyList(), selectedRagaId = "invalid_raga")
        assertEquals("unknown", plan.recommendedRagaId)
        assertEquals("General Practice (No Raga Set)", plan.recommendedRagaName)
    }
}

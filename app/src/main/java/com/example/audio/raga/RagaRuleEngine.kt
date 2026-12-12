package com.example.audio.raga

import com.example.audio.ornament.OrnamentAnalysisEngine
import com.example.audio.ornament.OrnamentType
import com.example.audio.pitch.PitchFrame

class RagaRuleEngine {
    private val arohaValidator = ArohaAvarohaValidator()
    private val pakadEngine = PakadRecognitionEngine()
    private val vadiAnalyzer = VadiSamvadiAnalyzer()
    private val ornamentEngine = OrnamentAnalysisEngine()

    fun evaluatePractice(
        ragaId: String,
        tonicHz: Float,
        pitchFrames: List<PitchFrame>,
        detectedSwaras: List<String>
    ): RagaPracticeResult {
        val raga = RagaCatalog.getRaga(ragaId) ?: RagaCatalog.ragaList.first()

        // 1. Scale & Directional Validation
        val scaleResult = arohaValidator.validate(detectedSwaras, raga)

        // 2. Pakad Recognition
        val pakadResult = pakadEngine.recognizePakad(detectedSwaras, raga)

        // 3. Vadi / Samvadi Analysis
        val vadiResult = vadiAnalyzer.analyze(detectedSwaras, raga)

        // 4. Ornament Analysis
        val ornaments = ornamentEngine.analyzeOrnaments(pitchFrames)
        val ornamentExceptions = ornaments.filter { it.ornamentType != OrnamentType.STABLE }.map {
            "${it.ornamentType.name}: ${it.description} at ${it.timestampMs}ms"
        }

        val uncertainCount = ornaments.count { it.confidence < 0.6f }

        // 5. Overall Phrase Compliance & Assessment
        val phraseCompliance = ((scaleResult.scaleComplianceScore * 0.5f) + (pakadResult.matchConfidence * 50f)).coerceIn(0f, 100f)

        val recommendations = mutableListOf<String>()
        if (scaleResult.missingNotes.isNotEmpty()) {
            recommendations.add("Incorporate missing notes: ${scaleResult.missingNotes.joinToString(", ")}.")
        }
        if (pakadResult.matchConfidence < 0.5f) {
            recommendations.add("Practice the characteristic Pakad phrases for ${raga.name}: ${raga.pakad.firstOrNull()?.joinToString(" ") ?: ""}.")
        }
        if (ornamentExceptions.isEmpty()) {
            recommendations.add("Add expressive Meends and Gamaks to enrich classical expression.")
        } else {
            recommendations.add("Good integration of ornaments detected (${ornamentExceptions.size} instances).")
        }

        val overallAssessment = if (phraseCompliance >= 75f) {
            "Excellent performance in ${raga.name}. Strong adherence to Aroha, Avaroha, and Pakad."
        } else if (phraseCompliance >= 50f) {
            "Good effort in ${raga.name}. Focus on precise intervals and phrase phrasing."
        } else {
            "Developing performance. Practice foundational Swaras and Pakad patterns slowly."
        }

        return RagaPracticeResult(
            ragaId = raga.id,
            ragaVersion = raga.versionId,
            tonicHz = tonicHz,
            detectedSwarSequence = detectedSwaras,
            arohaAssessment = scaleResult.arohaAssessment,
            avarohaAssessment = scaleResult.avarohaAssessment,
            unexpectedSwarObservations = scaleResult.unexpectedNotes,
            missingExpectedSwarObservations = scaleResult.missingNotes,
            pakadMatches = pakadResult.matchedPhrases,
            pakadMatchConfidence = pakadResult.matchConfidence,
            vadiObservations = vadiResult.vadiObservations,
            samvadiObservations = vadiResult.samvadiObservations,
            ornamentExceptions = ornamentExceptions,
            uncertainRegionsCount = uncertainCount,
            scaleComplianceScore = scaleResult.scaleComplianceScore,
            phraseComplianceScore = phraseCompliance,
            overallAssessment = overallAssessment,
            improvementRecommendations = recommendations
        )
    }
}

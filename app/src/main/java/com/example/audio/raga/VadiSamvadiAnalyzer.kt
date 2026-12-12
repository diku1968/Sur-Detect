package com.example.audio.raga

class VadiSamvadiAnalyzer {

    data class VadiAnalysisResult(
        val vadiObservations: String,
        val samvadiObservations: String,
        val confidence: Float,
        val isInsufficientData: Boolean
    )

    fun analyze(detectedSwaras: List<String>, raga: RagaDefinition): VadiAnalysisResult {
        if (detectedSwaras.size < 3) {
            return VadiAnalysisResult(
                vadiObservations = "Insufficient data (< 3 notes) to evaluate Vadi (${raga.vadi}).",
                samvadiObservations = "Insufficient data (< 3 notes) to evaluate Samvadi (${raga.samvadi}).",
                confidence = 0.2f,
                isInsufficientData = true
            )
        }

        val totalNotes = detectedSwaras.size.toFloat()
        val engine = PakadRecognitionEngine()

        val vadiCount = detectedSwaras.count { engine.canonicalizeNote(it, true) == engine.canonicalizeNote(raga.vadi, true) }
        val samvadiCount = detectedSwaras.count { engine.canonicalizeNote(it, true) == engine.canonicalizeNote(raga.samvadi, true) }

        val vadiRatio = vadiCount / totalNotes
        val samvadiRatio = samvadiCount / totalNotes

        val confidence = (totalNotes / 10f).coerceIn(0.3f, 1.0f)

        val vadiText = if (vadiRatio >= 0.1f) {
            "Strong emphasis on Vadi (${raga.vadi}) observed (occurrence ratio: ${(vadiRatio * 100).toInt()}%)."
        } else {
            "Vadi (${raga.vadi}) occurrence is low (${(vadiRatio * 100).toInt()}%). Consider emphasizing it more."
        }

        val samvadiText = if (samvadiRatio >= 0.08f) {
            "Good resonance on Samvadi (${raga.samvadi}) observed (occurrence ratio: ${(samvadiRatio * 100).toInt()}%)."
        } else {
            "Samvadi (${raga.samvadi}) occurrence is moderate (${(samvadiRatio * 100).toInt()}%)."
        }

        return VadiAnalysisResult(
            vadiObservations = vadiText,
            samvadiObservations = samvadiText,
            confidence = confidence,
            isInsufficientData = totalNotes < 5
        )
    }
}

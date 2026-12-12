package com.example.audio.raga

class ArohaAvarohaValidator {

    data class ValidationResult(
        val arohaAssessment: String,
        val avarohaAssessment: String,
        val unexpectedNotes: List<String>,
        val missingNotes: List<String>,
        val scaleComplianceScore: Float,
        val phraseRuleCompliance: Float
    )

    fun validate(detectedSwaras: List<String>, raga: RagaDefinition): ValidationResult {
        if (detectedSwaras.isEmpty()) {
            return ValidationResult(
                arohaAssessment = "No notes detected for Aroha evaluation.",
                avarohaAssessment = "No notes detected for Avaroha evaluation.",
                unexpectedNotes = emptyList(),
                missingNotes = raga.aroha,
                scaleComplianceScore = 0f,
                phraseRuleCompliance = 0f
            )
        }

        val uniqueDetected = detectedSwaras.distinct()
        val allowedNotes = (raga.aroha + raga.avaroha).distinct()

        val unexpected = uniqueDetected.filter { note ->
            allowedNotes.none { allowed -> canonicalEquals(note, allowed) }
        }
        val missing = raga.aroha.filter { arohaNote ->
            uniqueDetected.none { detected -> canonicalEquals(detected, arohaNote) }
        }

        // Ascending vs descending tendencies with Vakra / repeat tolerance
        val ranks = detectedSwaras.map { noteRank(it) }
        val ascendingCount = ranks.zipWithNext().count { (a, b) -> a <= b }
        val descendingCount = ranks.zipWithNext().count { (a, b) -> a > b }
        val totalTransitions = maxOf(1, ranks.size - 1)

        val arohaRatio = ascendingCount.toFloat() / totalTransitions
        val avarohaRatio = descendingCount.toFloat() / totalTransitions

        val arohaText = if (arohaRatio >= 0.35f) {
            "Ascending (Aroha) progression observed consistently (Vakra/repeat tolerant)."
        } else {
            "Ascending progression is weak or fragmented."
        }

        val avarohaText = if (avarohaRatio >= 0.35f) {
            "Descending (Avaroha) progression observed consistently."
        } else {
            "Descending progression is weak or fragmented."
        }

        val matchCount = uniqueDetected.count { detected ->
            allowedNotes.any { allowed -> canonicalEquals(detected, allowed) }
        }
        val scaleScore = ((matchCount.toFloat() / maxOf(1, allowedNotes.size)) * 100f).coerceIn(0f, 100f)
        val phraseScore = (((arohaRatio + avarohaRatio) / 2f) * 100f).coerceIn(0f, 100f)

        return ValidationResult(
            arohaAssessment = arohaText,
            avarohaAssessment = avarohaText,
            unexpectedNotes = unexpected,
            missingNotes = missing,
            scaleComplianceScore = scaleScore,
            phraseRuleCompliance = phraseScore
        )
    }

    private fun canonicalEquals(n1: String, n2: String): Boolean {
        val engine = PakadRecognitionEngine()
        return engine.canonicalizeNote(n1, true) == engine.canonicalizeNote(n2, true)
    }

    private fun noteRank(note: String): Int {
        val clean = note.trim().lowercase()
        val scale = listOf("sa", "re", "ga", "ma", "pa", "dha", "ni")
        val base = scale.indexOfFirst { clean.contains(it) }
        val modifier = when {
            clean.contains("k") -> -0.5f
            clean.contains("'") || clean.contains("’") || clean.contains("m'") -> 0.5f
            else -> 0f
        }
        return if (base < 0) 0 else (base * 2 + modifier).toInt()
    }
}

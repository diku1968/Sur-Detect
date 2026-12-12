package com.example.audio.raga

class PakadRecognitionEngine {

    data class PakadMatchResult(
        val matchedPhrases: List<String>,
        val matchConfidence: Float,
        val details: String
    )

    fun recognizePakad(
        detectedSwaras: List<String>,
        raga: RagaDefinition,
        ignoreOctave: Boolean = true
    ): PakadMatchResult {
        if (detectedSwaras.isEmpty() || raga.pakad.isEmpty()) {
            return PakadMatchResult(emptyList(), 0f, "No detected swaras or empty pakad definitions.")
        }

        val matched = mutableListOf<String>()
        var totalMatches = 0

        for (phrase in raga.pakad) {
            if (isSubsequencePresent(detectedSwaras, phrase, ignoreOctave)) {
                matched.add(phrase.joinToString(" "))
                totalMatches++
            }
        }

        val confidence = if (raga.pakad.isNotEmpty()) {
            (totalMatches.toFloat() / raga.pakad.size).coerceIn(0f, 1f)
        } else {
            0f
        }

        val details = if (matched.isNotEmpty()) {
            "Matched ${matched.size} of ${raga.pakad.size} characteristic Pakad phrases."
        } else {
            "No characteristic Pakad phrase matched reliably."
        }

        return PakadMatchResult(
            matchedPhrases = matched,
            matchConfidence = confidence,
            details = details
        )
    }

    fun canonicalizeNote(note: String, ignoreOctave: Boolean): String {
        val clean = note.trim().lowercase()
        val isKomal = clean.contains("(k)") || (clean.contains("k") && !clean.contains("ka"))
        val isTivra = clean.contains("'") || clean.contains("’") || clean.contains("m'")
        val baseName = clean.replace("(k)", "").replace("'", "").replace("’", "").replace("(low)", "").replace("low", "").trim()
        
        val suffix = buildString {
            if (isKomal) append("_k")
            if (isTivra) append("_t")
        }
        
        val octave = if (!ignoreOctave) {
            when {
                clean.contains("low") || clean.contains("(low)") -> "_low"
                clean.contains("'") || clean.contains("’") -> "_high"
                else -> "_mid"
            }
        } else ""

        return baseName + suffix + octave
    }

    private fun isSubsequencePresent(sequence: List<String>, pattern: List<String>, ignoreOctave: Boolean): Boolean {
        if (pattern.isEmpty()) return true
        if (sequence.size < pattern.size) return false

        for (i in 0..(sequence.size - pattern.size)) {
            var match = true
            for (j in pattern.indices) {
                val seqNote = canonicalizeNote(sequence[i + j], ignoreOctave)
                val patNote = canonicalizeNote(pattern[j], ignoreOctave)
                if (seqNote != patNote) {
                    match = false
                    break
                }
            }
            if (match) return true
        }
        return false
    }
}

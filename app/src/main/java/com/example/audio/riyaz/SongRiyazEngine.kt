package com.example.audio.riyaz

import com.example.audio.alignment.AlignmentResult
import com.example.audio.raga.RagaCatalog

class SongRiyazEngine {

    fun generatePlan(
        songTitle: String,
        alignmentResult: AlignmentResult?,
        historicalWeakSwaras: List<String>,
        selectedRagaId: String? = null
    ): SongRiyazPlan {
        val songWeakSwaras = if (alignmentResult != null) {
            alignmentResult.alignedPairs.mapNotNull { it.referenceFrame?.noteName }.distinct()
        } else {
            emptyList()
        }

        val combinedWeakSwaras = (songWeakSwaras + historicalWeakSwaras).distinct()

        val difficultTransitions = mutableListOf<String>()
        if (alignmentResult != null && alignmentResult.alignmentConfidence < 0.7f) {
            difficultTransitions.add("Melody interval alignment in Chorus / High register")
        }
        if (combinedWeakSwaras.isNotEmpty()) {
            difficultTransitions.add("Transitions involving weak swaras: ${combinedWeakSwaras.take(3).joinToString(", ")}")
        } else {
            difficultTransitions.add("Smooth pitch sliding across sustained notes")
        }

        val recommendedAlankar = if (combinedWeakSwaras.size > 2) {
            Pair("alankar_jumps", "Skipping Interval Alankar")
        } else {
            Pair("alankar_groups_3", "Triad Group Alankar (3 Notes)")
        }

        // Raga recommendation correction: NEVER infer Raga from isolated weak swaras.
        // Preserve explicit selectedRagaId if valid, otherwise keep as UNKNOWN / General Practice.
        val resolvedRaga = if (!selectedRagaId.isNullOrBlank() && selectedRagaId != "unknown") {
            val catalogRaga = RagaCatalog.getRaga(selectedRagaId)
            if (catalogRaga != null) {
                Pair(catalogRaga.id, catalogRaga.name)
            } else {
                Pair("unknown", "General Practice (No Raga Set)")
            }
        } else {
            Pair("unknown", "General Practice (No Raga Set)")
        }

        val schedule = listOf(
            "1. Tanpura & Swar Pitch Warmup (5 mins) - Tune to C tonic with sustained Sa and Pa.",
            "2. Targeted Alankar Practice (10 mins) - Practice ${recommendedAlankar.second} focusing on weak swaras: ${if (combinedWeakSwaras.isNotEmpty()) combinedWeakSwaras.joinToString(", ") else "Ga, Ni"}.",
            "3. Raga Foundation (10 mins) - ${if (resolvedRaga.first != "unknown") "Explore ${resolvedRaga.second} Aroha and Pakad phrases." else "General Swar and Scale exercises."}",
            "4. Song Riyaz & Melody Drill (15 mins) - Practice '$songTitle', focusing on detected weak note sections and interval transitions."
        )

        val summary = if (alignmentResult != null) {
            "Personalized plan generated for '$songTitle' (Alignment Confidence: ${String.format("%.1f", alignmentResult.alignmentConfidence * 100f)}%). Focus on flagged interval transitions."
        } else {
            "Personalized Riyaz plan generated based on historical practice statistics."
        }

        return SongRiyazPlan(
            title = "Personalized Riyaz Plan for $songTitle",
            summary = summary,
            weakSwaras = combinedWeakSwaras,
            difficultTransitions = difficultTransitions,
            recommendedAlankarId = recommendedAlankar.first,
            recommendedAlankarTitle = recommendedAlankar.second,
            recommendedRagaId = resolvedRaga.first,
            recommendedRagaName = resolvedRaga.second,
            dailySchedule = schedule
        )
    }
}

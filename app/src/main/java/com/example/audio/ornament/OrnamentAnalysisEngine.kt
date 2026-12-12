package com.example.audio.ornament

import com.example.audio.pitch.PitchFrame
import kotlin.math.abs

class OrnamentAnalysisEngine {

    fun analyzeOrnaments(frames: List<PitchFrame>): List<OrnamentAnalysisResult> {
        if (frames.size < 5) return emptyList()

        val results = mutableListOf<OrnamentAnalysisResult>()
        val windowSize = 5

        for (i in 0..frames.size - windowSize) {
            val window = frames.subList(i, i + windowSize)
            val centerFrame = window[windowSize / 2]

            if (!centerFrame.isVoiced) {
                continue
            }

            val freqs = window.map { it.frequency }
            val meanFreq = freqs.average().toFloat()
            val slope = (freqs.last() - freqs.first()) / (window.size * 0.03f) // approx Hz per sec
            val variance = freqs.map { (it - meanFreq) * (it - meanFreq) }.average().toFloat()

            val ornamentType: OrnamentType
            val desc: String

            when {
                abs(slope) > 15.0f -> {
                    ornamentType = OrnamentType.MEEND
                    desc = "Continuous pitch slide (Meend) detected."
                }
                variance > 25.0f -> {
                    ornamentType = OrnamentType.GAMAK
                    desc = "Rapid oscillatory pattern (Gamak) detected."
                }
                variance in 5.0f..25.0f -> {
                    ornamentType = OrnamentType.VIBRATO
                    desc = "Periodic pitch modulation (Vibrato) detected."
                }
                else -> {
                    ornamentType = OrnamentType.STABLE
                    desc = "Stable sustained note."
                }
            }

            results.add(
                OrnamentAnalysisResult(
                    timestampMs = centerFrame.timestampMs,
                    ornamentType = ornamentType,
                    confidence = centerFrame.confidence,
                    description = desc
                )
            )
        }

        return results
    }
}

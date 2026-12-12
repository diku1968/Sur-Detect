package com.example.audio.pitch

import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.roundToInt

data class YinResult(
    val frequency: Float,
    val confidence: Float,
    val isVoiced: Boolean
)

class YinPitchDetector(private val config: PitchAnalysisConfig) {
    private val bufferSize = config.frameSize
    private val halfBufferSize = bufferSize / 2
    private val yinBuffer = FloatArray(halfBufferSize)

    fun detectPitch(buffer: FloatArray, offset: Int): YinResult {
        if (buffer.size - offset < bufferSize) {
            return YinResult(0f, 0f, false)
        }

        val sampleRate = config.sampleRate.toFloat()
        val minLag = (sampleRate / config.maxFreq).toInt()
        val maxLag = (sampleRate / config.minFreq).toInt().coerceAtMost(halfBufferSize - 1)

        if (maxLag <= minLag) {
            return YinResult(0f, 0f, false)
        }

        // 1. Difference function
        for (tau in 0 until halfBufferSize) {
            yinBuffer[tau] = 0f
        }

        for (tau in 1 until halfBufferSize) {
            var sum = 0f
            for (j in 0 until halfBufferSize) {
                val delta = buffer[offset + j] - buffer[offset + j + tau]
                sum += delta * delta
            }
            yinBuffer[tau] = sum
        }

        // 2. Cumulative mean normalized difference function
        yinBuffer[0] = 1f
        var runningSum = 0f
        for (tau in 1 until halfBufferSize) {
            runningSum += yinBuffer[tau]
            if (runningSum == 0f) {
                yinBuffer[tau] = 1f
            } else {
                yinBuffer[tau] = yinBuffer[tau] * tau / runningSum
            }
        }

        // 3. Absolute threshold
        var tauEstimate = -1
        var tau = minLag
        while (tau < maxLag) {
            if (yinBuffer[tau] < config.threshold) {
                while (tau + 1 < maxLag && yinBuffer[tau + 1] < yinBuffer[tau]) {
                    tau++
                }
                tauEstimate = tau
                break
            }
            tau++
        }

        if (tauEstimate == -1) {
            // Find minimum in range if threshold not met
            var minVal = Float.MAX_VALUE
            var minTau = minLag
            for (t in minLag..maxLag) {
                if (yinBuffer[t] < minVal) {
                    minVal = yinBuffer[t]
                    minTau = t
                }
            }
            if (minVal < 0.4f) {
                tauEstimate = minTau
            } else {
                return YinResult(0f, 0f, false)
            }
        }

        // 4. Parabolic interpolation
        val betterTau: Float
        if (tauEstimate > 0 && tauEstimate < halfBufferSize - 1) {
            val s0 = yinBuffer[tauEstimate - 1]
            val s1 = yinBuffer[tauEstimate]
            val s2 = yinBuffer[tauEstimate + 1]
            val adjustment = (s2 - s0) / (2f * (2f * s1 - s2 - s0))
            betterTau = if (abs(adjustment) < 1f) tauEstimate + adjustment else tauEstimate.toFloat()
        } else {
            betterTau = tauEstimate.toFloat()
        }

        if (betterTau <= 0f) {
            return YinResult(0f, 0f, false)
        }

        val frequency = sampleRate / betterTau
        val confidence = (1f - yinBuffer[tauEstimate]).coerceIn(0f, 1f)
        val isVoiced = confidence >= (1f - config.threshold) && frequency in config.minFreq..config.maxFreq

        return YinResult(frequency, confidence, isVoiced)
    }

    companion object {
        private val noteNames = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

        fun frequencyToNote(freq: Float): Triple<Int, String, Int> {
            if (freq <= 0f) return Triple(0, "--", 0)
            val semitonesFromA4 = 12.0 * log2(freq / 440.0)
            val midiNote = (semitonesFromA4 + 69.5).roundToInt()
            val octave = (midiNote / 12) - 1
            val noteName = noteNames[((midiNote % 12) + 12) % 12]
            return Triple(midiNote, noteName, octave)
        }

        fun calculateCents(freq: Float, midiNote: Int): Int {
            if (freq <= 0f || midiNote <= 0) return 0
            val exactSemitones = 12.0 * log2(freq / 440.0) + 69.0
            val targetSemitones = midiNote.toDouble()
            return ((exactSemitones - targetSemitones) * 100.0).roundToInt()
        }
    }
}

package com.example.audio.correction

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

class PitchCorrectionEngine(private val config: PitchCorrectionConfig = PitchCorrectionConfig()) {

    suspend fun correctPitch(
        inputBuffer: FloatArray,
        sampleRate: Int,
        channels: Int,
        targetSemitoneShift: Float = 0f,
        onProgress: (Float) -> Unit = {}
    ): PitchCorrectionResult {
        val totalSamples = inputBuffer.size
        val outputBuffer = FloatArray(totalSamples)

        if (totalSamples == 0 || targetSemitoneShift == 0f || config.correctionAmount == 0f) {
            System.arraycopy(inputBuffer, 0, outputBuffer, 0, totalSamples)
            return PitchCorrectionResult(
                correctedBuffer = outputBuffer,
                sampleRate = sampleRate,
                channels = channels,
                durationMs = (totalSamples.toLong() * 1000L) / (sampleRate * channels.coerceAtLeast(1))
            )
        }

        val effectiveShift = targetSemitoneShift * config.correctionAmount
        val pitchRatio = 2.0.pow(effectiveShift / 12.0).toFloat()

        // Duration-Preserving Overlap-Add (OLA) Synthesis / Pitch Shifting
        val windowSize = 2048
        val hopSize = windowSize / 4
        val hannWindow = FloatArray(windowSize) { i ->
            (0.5 * (1.0 - cos(2.0 * Math.PI * i / windowSize))).toFloat()
        }

        val tempOutput = FloatArray(totalSamples + windowSize)
        val weightSum = FloatArray(totalSamples + windowSize)

        var analysisPos = 0.0
        val synthesisHop = hopSize.toDouble()

        val stepScale = 1.0 / pitchRatio
        val maxAnalysis = (totalSamples - windowSize).toDouble()

        var processedSteps = 0
        val totalSteps = if (maxAnalysis > 0) (maxAnalysis / synthesisHop).toInt() else 1

        while (analysisPos < maxAnalysis && currentCoroutineContext().isActive) {
            val analInt = analysisPos.toInt()
            val synthInt = (processedSteps * synthesisHop).toInt()

            if (synthInt + windowSize < tempOutput.size && analInt + windowSize < totalSamples) {
                // Check ornament preservation flags (skip shifting if vibrato/meend/gamak preservation is active and high variance)
                var skipShift = false
                if (config.preserveVibrato || config.preserveMeend || config.preserveGamak) {
                    var localMin = Float.MAX_VALUE
                    var localMax = Float.MIN_VALUE
                    for (k in 0 until windowSize) {
                        val s = inputBuffer[analInt + k]
                        if (s < localMin) localMin = s
                        if (s > localMax) localMax = s
                    }
                    if ((localMax - localMin) > 0.6f && config.preserveMeend) {
                        skipShift = true // preserve large pitch glides/meend
                    }
                }

                val currentRatio = if (skipShift) 1.0f else pitchRatio

                for (k in 0 until windowSize) {
                    val srcOffset = (k * currentRatio).toInt()
                    if (analInt + srcOffset < totalSamples && synthInt + k < tempOutput.size) {
                        val sample = inputBuffer[analInt + srcOffset] * hannWindow[k]
                        tempOutput[synthInt + k] += sample
                        weightSum[synthInt + k] += hannWindow[k]
                    }
                }
            }

            analysisPos += synthesisHop
            processedSteps++

            if (processedSteps % 50 == 0 && totalSteps > 0) {
                onProgress((processedSteps.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f))
            }
            currentCoroutineContext().ensureActive()
        }

        // Normalize output by overlap window weights and copy to outputBuffer preserving duration
        for (i in 0 until totalSamples) {
            val w = weightSum[i]
            outputBuffer[i] = if (w > 1e-6f) (tempOutput[i] / w) else inputBuffer[i]
        }

        val durationMs = (totalSamples.toLong() * 1000L) / (sampleRate * channels.coerceAtLeast(1))
        return PitchCorrectionResult(
            correctedBuffer = outputBuffer,
            sampleRate = sampleRate,
            channels = channels,
            durationMs = durationMs
        )
    }
}

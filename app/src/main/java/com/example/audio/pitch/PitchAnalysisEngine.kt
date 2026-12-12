package com.example.audio.pitch

import android.util.Log
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive

class PitchAnalysisEngine(private val config: PitchAnalysisConfig = PitchAnalysisConfig()) {
    private val detector = YinPitchDetector(config)

    suspend fun analyzeAudio(
        floatBuffer: FloatArray,
        sampleRate: Int,
        channels: Int,
        onProgress: (Float) -> Unit = {}
    ): PitchAnalysisResult {
        val effectiveConfig = if (sampleRate > 0 && sampleRate != config.sampleRate) {
            config.copy(sampleRate = sampleRate)
        } else {
            config
        }

        // Handle stereo to mono downmix if necessary
        val monoBuffer: FloatArray = if (channels > 1) {
            val numFrames = floatBuffer.size / channels
            val downmixed = FloatArray(numFrames)
            for (i in 0 until numFrames) {
                var sum = 0f
                for (c in 0 until channels) {
                    sum += floatBuffer[i * channels + c]
                }
                downmixed[i] = sum / channels
            }
            downmixed
        } else {
            floatBuffer
        }

        val frames = mutableListOf<PitchFrame>()
        val hopSize = effectiveConfig.hopSize
        val frameSize = effectiveConfig.frameSize
        val totalSamples = monoBuffer.size

        if (totalSamples < frameSize) {
            return PitchAnalysisResult(emptyList(), 0L, 0f, 0f)
        }

        val totalFrames = (totalSamples - frameSize) / hopSize + 1
        var processedFrames = 0
        var voicedCount = 0
        var totalConfidenceSum = 0f

        var offset = 0
        while (offset + frameSize <= totalSamples && currentCoroutineContext().isActive) {
            val timestampMs = (offset.toLong() * 1000L) / effectiveConfig.sampleRate
            val result = detector.detectPitch(monoBuffer, offset)

            val (midiNote, noteName, octave) = YinPitchDetector.frequencyToNote(result.frequency)
            val cents = YinPitchDetector.calculateCents(result.frequency, midiNote)

            frames.add(
                PitchFrame(
                    timestampMs = timestampMs,
                    frequency = result.frequency,
                    midiNote = midiNote,
                    noteName = noteName,
                    octave = octave,
                    cents = cents,
                    confidence = result.confidence,
                    isVoiced = result.isVoiced
                )
            )

            if (result.isVoiced) {
                voicedCount++
                totalConfidenceSum += result.confidence
            }

            processedFrames++
            if (processedFrames % 50 == 0 && totalFrames > 0) {
                onProgress(processedFrames.toFloat() / totalFrames.toFloat())
            }

            offset += hopSize
            currentCoroutineContext().ensureActive()
        }

        val durationMs = (totalSamples.toLong() * 1000L) / effectiveConfig.sampleRate
        val voicedPercentage = if (processedFrames > 0) (voicedCount.toFloat() / processedFrames.toFloat()) * 100f else 0f
        val overallConfidence = if (voicedCount > 0) totalConfidenceSum / voicedCount else 0f

        return PitchAnalysisResult(
            frames = frames,
            durationMs = durationMs,
            overallConfidence = overallConfidence,
            voicedPercentage = voicedPercentage
        )
    }
}

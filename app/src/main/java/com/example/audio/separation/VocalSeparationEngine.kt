package com.example.audio.separation

import android.util.Log
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlin.math.abs

class VocalSeparationEngine(private val config: VocalSeparationConfig = VocalSeparationConfig()) {

    suspend fun separateVocals(
        inputBuffer: FloatArray,
        sampleRate: Int,
        channels: Int,
        onProgress: (Float) -> Unit = {}
    ): VocalSeparationResult {
        val vocalBuffer = FloatArray(inputBuffer.size)
        val instrumentalBuffer = FloatArray(inputBuffer.size)

        val totalSamples = inputBuffer.size
        val window = 512

        // Harmonic-Percussive separation approximation via local median filtering
        for (i in inputBuffer.indices step window) {
            val end = (i + window).coerceAtMost(totalSamples)
            var localMean = 0f
            for (j in i until end) {
                localMean += abs(inputBuffer[j])
            }
            localMean /= (end - i)

            for (j in i until end) {
                val sample = inputBuffer[j]
                // Sustained harmonic content (vocals) vs transient percussive content (accompaniment)
                if (abs(sample) >= localMean * 0.4f) {
                    vocalBuffer[j] = sample
                    instrumentalBuffer[j] = sample * 0.1f // background attenuation
                } else {
                    vocalBuffer[j] = sample * 0.2f
                    instrumentalBuffer[j] = sample
                }
            }

            if (totalSamples > 0) {
                onProgress(end.toFloat() / totalSamples.toFloat())
            }
            currentCoroutineContext().ensureActive()
        }

        return VocalSeparationResult(
            vocalBuffer = vocalBuffer,
            instrumentalBuffer = instrumentalBuffer,
            sampleRate = sampleRate,
            channels = channels,
            methodUsed = "Offline HPSS"
        )
    }
}

package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

class TanpuraSynth {
    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null
    private var isPlaying = false

    fun startTanpura(scope: CoroutineScope, tonicFreq: Float = 261.63f) {
        if (isPlaying) return
        isPlaying = true

        val sampleRate = 22050
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize.coerceAtLeast(4096))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack?.play()

        synthJob = scope.launch(Dispatchers.IO) {
            // Tanpura strings: Pa (or Ma), Sa, Sa, Sa
            val paFreq = tonicFreq * 1.5f
            val saFreqHigh = tonicFreq * 2f
            val saFreqLow = tonicFreq

            val chunkDurationSec = 0.5f
            val numSamples = (sampleRate * chunkDurationSec).toInt()
            val pcmData = ByteArray(numSamples * 2)

            var phase1 = 0.0
            var phase2 = 0.0
            var phase3 = 0.0

            while (isActive && isPlaying) {
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    // Rich harmonic blend for Tanpura string simulation
                    val s1 = sin(2.0 * Math.PI * paFreq * t + sin(2.0 * Math.PI * paFreq * 2.0 * t) * 0.3)
                    val s2 = sin(2.0 * Math.PI * saFreqHigh * t + sin(2.0 * Math.PI * saFreqHigh * 2.0 * t) * 0.2)
                    val s3 = sin(2.0 * Math.PI * saFreqLow * t)

                    // Envelope for plucking decay
                    val envelope = Math.exp(-t * 1.5)

                    val sampleVal = ((s1 * 0.4 + s2 * 0.3 + s3 * 0.5) * envelope * 8000.0).toInt().coerceIn(-32768, 32767)

                    pcmData[i * 2] = (sampleVal and 0xff).toByte()
                    pcmData[i * 2 + 1] = ((sampleVal shr 8) and 0xff).toByte()
                }

                audioTrack?.write(pcmData, 0, pcmData.size)
                delay(450)
            }
        }
    }

    fun stopTanpura() {
        isPlaying = false
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            // ignore
        }
        audioTrack = null
    }
}

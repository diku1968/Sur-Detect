package com.example.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.sqrt

data class PitchState(
    val frequency: Float = 0f,
    val noteName: String = "--",
    val swaraName: String = "--",
    val cents: Int = 0,
    val status: PitchStatus = PitchStatus.SILENT,
    val amplitude: Float = 0f
)

enum class PitchStatus {
    SILENT, FLAT, CORRECT, SHARP
}

class AudioPitchAnalyzer(private val context: Context) {
    private val sampleRate = 44100
    private val bufferSize = AudioRecord.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    ).let { if (it > 0) it else 4096 }

    private var audioRecord: AudioRecord? = null
    private var analysisJob: Job? = null

    private val _pitchState = MutableStateFlow(PitchState())
    val pitchState: StateFlow<PitchState> = _pitchState.asStateFlow()

    private var currentTonicHz: Float = 261.63f // Default C4

    fun setTonic(tonicHz: Float) {
        currentTonicHz = tonicHz
    }

    fun startListening(scope: CoroutineScope) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            Log.w("AudioPitchAnalyzer", "RECORD_AUDIO permission not granted")
            return
        }

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )
            audioRecord?.startRecording()
        } catch (e: Exception) {
            Log.e("AudioPitchAnalyzer", "Failed to start AudioRecord", e)
            return
        }

        analysisJob = scope.launch(Dispatchers.IO) {
            val shortBuffer = ShortArray(bufferSize / 2)
            while (isActive) {
                val record = audioRecord ?: break
                val readCount = record.read(shortBuffer, 0, shortBuffer.size)
                if (readCount > 0) {
                    var sum = 0.0
                    for (i in 0 until readCount) {
                        sum += (shortBuffer[i] * shortBuffer[i]).toDouble()
                    }
                    val rms = sqrt(sum / readCount) / 32768.0
                    val amplitude = rms.toFloat()

                    if (amplitude < 0.015f) {
                        _pitchState.value = PitchState(amplitude = amplitude, status = PitchStatus.SILENT)
                        delay(50)
                        continue
                    }

                    val freq = estimateFrequency(shortBuffer, readCount, sampleRate)
                    if (freq in 65f..2000f) {
                        val mapping = mapFrequencyToNotes(freq, currentTonicHz)
                        _pitchState.value = PitchState(
                            frequency = freq,
                            noteName = mapping.noteName,
                            swaraName = mapping.swaraName,
                            cents = mapping.cents,
                            status = mapping.status,
                            amplitude = amplitude
                        )
                    } else {
                        _pitchState.value = PitchState(amplitude = amplitude, status = PitchStatus.SILENT)
                    }
                }
                delay(30)
            }
        }
    }

    fun stopListening() {
        analysisJob?.cancel()
        analysisJob = null
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            Log.e("AudioPitchAnalyzer", "Error stopping audioRecord", e)
        }
        audioRecord = null
        _pitchState.value = PitchState()
    }

    private fun estimateFrequency(buffer: ShortArray, size: Int, sampleRate: Int): Float {
        val minFreq = 65.0
        val maxFreq = 2000.0
        val minLag = (sampleRate / maxFreq).toInt()
        val maxLag = (sampleRate / minFreq).toInt().coerceAtMost(size / 2)

        if (maxLag <= minLag) return 0f

        var bestLag = -1
        var maxCorr = -1.0

        for (lag in minLag..maxLag) {
            var corr = 0.0
            var norm1 = 0.0
            var norm2 = 0.0
            val limit = size - lag
            for (i in 0 until limit) {
                val s1 = buffer[i].toDouble()
                val s2 = buffer[i + lag].toDouble()
                corr += s1 * s2
                norm1 += s1 * s1
                norm2 += s2 * s2
            }
            val denom = sqrt(norm1 * norm2)
            if (denom > 0) {
                val valCorr = corr / denom
                if (valCorr > maxCorr) {
                    maxCorr = valCorr
                    bestLag = lag
                }
            }
        }

        if (bestLag > 0 && maxCorr > 0.3) {
            return sampleRate.toFloat() / bestLag
        }
        return 0f
    }

    private data class NoteMapping(
        val noteName: String,
        val swaraName: String,
        val cents: Int,
        val status: PitchStatus
    )

    private fun mapFrequencyToNotes(freq: Float, tonicHz: Float): NoteMapping {
        val semitonesFromA4 = 12 * log2(freq / 440.0)
        val midiNote = Math.round(semitonesFromA4).toInt() + 69
        val exactSemitones = 12 * log2(freq / 440.0) + 69
        val diffSemitones = exactSemitones - midiNote
        val cents = (diffSemitones * 100).toInt()

        val noteNames = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        val noteName = noteNames[((midiNote % 12) + 12) % 12] + (midiNote / 12 - 1)

        val ratio = freq / tonicHz
        val semitonesFromTonic = 12 * log2(ratio.toDouble())
        val normalizedSemitones = ((semitonesFromTonic % 12) + 12) % 12
        val roundedSwaraIdx = Math.round(normalizedSemitones).toInt() % 12
        val swaraCents = ((normalizedSemitones - roundedSwaraIdx) * 100).toInt()

        val swaraNames = arrayOf("Sa", "re (Komal)", "Re (Shuddha)", "ga (Komal)", "Ga (Shuddha)", "Ma (Shuddha)", "Miv (Teevra)", "Pa", "dha (Komal)", "Dha (Shuddha)", "ni (Komal)", "Ni (Shuddha)")
        val swaraName = swaraNames[roundedSwaraIdx]

        val status = when {
            abs(swaraCents) <= 15 -> PitchStatus.CORRECT
            swaraCents > 15 -> PitchStatus.SHARP
            else -> PitchStatus.FLAT
        }

        return NoteMapping(noteName, swaraName, swaraCents, status)
    }
}

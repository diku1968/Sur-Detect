package com.example.audio.alignment

import android.content.Context
import android.net.Uri
import com.example.audio.AudioDecoder
import com.example.audio.pitch.PitchAnalysisEngine
import com.example.audio.pitch.PitchFrame

class MelodyAlignmentEngine(private val context: Context) {
    private val audioDecoder = AudioDecoder(context)
    private val pitchEngine = PitchAnalysisEngine()
    private val dtwAligner = DtwAligner()
    private val wrongNoteDetector = WrongNoteDetector()

    suspend fun analyzeAndCompare(
        userAudioUri: Uri,
        referenceFrames: List<PitchFrame>,
        onProgress: (Float) -> Unit = {}
    ): List<PitchComparisonResult> {
        val decoded = audioDecoder.decodeUriToFloatArray(userAudioUri) { progress ->
            onProgress(progress * 0.5f)
        }

        val userResult = pitchEngine.analyzeAudio(
            decoded.floatBuffer,
            decoded.sampleRate,
            decoded.channels
        ) { progress ->
            onProgress(0.5f + progress * 0.3f)
        }

        val alignmentResult = dtwAligner.align(referenceFrames, userResult.frames)
        onProgress(0.9f)

        val comparisons = wrongNoteDetector.detectWrongNotes(alignmentResult)
        onProgress(1.0f)

        return comparisons
    }
}

package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioDecoder
import com.example.audio.alignment.MelodyAlignmentEngine
import com.example.audio.alignment.NoteClassification
import com.example.audio.alignment.PitchComparisonResult
import com.example.audio.pitch.PitchAnalysisEngine
import com.example.audio.pitch.PitchFrame
import com.example.data.local.SurDetectDatabase
import com.example.data.model.SongAnalysisEntity
import com.example.data.repository.SurDetectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PitchReportItem(
    val timestampStr: String,
    val detectedNote: String,
    val expectedNote: String,
    val differenceCents: Int,
    val result: String // "Correct", "Flat", "Sharp", "Slight Deviation", "Significant Deviation"
)

class SongAnalysisViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SurDetectRepository
    private val audioDecoder = AudioDecoder(application)
    private val pitchEngine = PitchAnalysisEngine()
    private val alignmentEngine = MelodyAlignmentEngine(application)

    val songAnalyses: StateFlow<List<SongAnalysisEntity>>

    private val _analysisProgress = MutableStateFlow(0f)
    val analysisProgress: StateFlow<Float> = _analysisProgress.asStateFlow()

    private val _analysisStatus = MutableStateFlow("")
    val analysisStatus: StateFlow<String> = _analysisStatus.asStateFlow()

    private val cachedPitchFrames = mutableMapOf<Long, List<PitchFrame>>()
    private val cachedComparisons = mutableMapOf<Long, List<PitchComparisonResult>>()
    private val referenceFramesCache = mutableListOf<PitchFrame>()

    init {
        val dao = SurDetectDatabase.getDatabase(application).surDetectDao()
        repository = SurDetectRepository(dao)

        songAnalyses = repository.songAnalyses.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun setReferenceAudio(uri: Uri, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                _analysisStatus.value = "Decoding reference melody..."
                val decoded = audioDecoder.decodeUriToFloatArray(uri)
                val result = pitchEngine.analyzeAudio(decoded.floatBuffer, decoded.sampleRate, decoded.channels)
                referenceFramesCache.clear()
                referenceFramesCache.addAll(result.frames.filter { it.isVoiced })
                _analysisStatus.value = "Reference melody loaded (${referenceFramesCache.size} voiced frames)."
                onComplete()
            } catch (e: Exception) {
                Log.e("SongAnalysisViewModel", "Failed to load reference audio", e)
                _analysisStatus.value = "Failed to load reference melody."
            }
        }
    }

    fun analyzeAudioUri(uri: Uri, fileName: String, onComplete: (Long) -> Unit) {
        viewModelScope.launch {
            try {
                _analysisStatus.value = "Clearing previous analysis..."
                repository.clearAllSongAnalyses()
                cachedPitchFrames.clear()
                cachedComparisons.clear()

                _analysisStatus.value = "Decoding audio file..."
                _analysisProgress.value = 0.05f

                if (referenceFramesCache.isNotEmpty()) {
                    _analysisStatus.value = "Aligning with reference melody (DTW)..."
                    val comparisons = alignmentEngine.analyzeAndCompare(uri, referenceFramesCache) { progress ->
                        _analysisProgress.value = progress
                    }

                    val voiced = comparisons.filter { it.classification != NoteClassification.SILENCE }
                    val accuracy = if (voiced.isNotEmpty()) {
                        val correct = voiced.count { it.classification == NoteClassification.CORRECT || it.classification == NoteClassification.SLIGHT_DEVIATION }
                        (correct.toFloat() / voiced.size.toFloat()) * 100f
                    } else {
                        0f
                    }

                    val summary = "DTW Aligned | Accuracy: ${String.format("%.1f", accuracy)}% | Issues: ${voiced.count { it.classification == NoteClassification.SIGNIFICANT_DEVIATION }}"
                    val id = repository.addSongAnalysis(
                        SongAnalysisEntity(
                            fileName = fileName,
                            uriString = uri.toString(),
                            overallAccuracy = accuracy,
                            summaryReport = summary
                        )
                    )
                    cachedComparisons[id] = comparisons
                    _analysisStatus.value = "DTW alignment & analysis complete!"
                    onComplete(id)
                } else {
                    // Standard YIN analysis without reference
                    val decoded = audioDecoder.decodeUriToFloatArray(uri) { progress ->
                        _analysisProgress.value = 0.05f + progress * 0.45f
                    }

                    _analysisStatus.value = "Running YIN pitch detection..."
                    val result = pitchEngine.analyzeAudio(decoded.floatBuffer, decoded.sampleRate, decoded.channels) { progress ->
                        _analysisProgress.value = 0.5f + progress * 0.5f
                    }

                    val voicedFrames = result.frames.filter { it.isVoiced }
                    val accuracy = if (voicedFrames.isNotEmpty()) {
                        val correctCount = voicedFrames.count { kotlin.math.abs(it.cents) <= 20 }
                        (correctCount.toFloat() / voicedFrames.size.toFloat()) * 100f
                    } else {
                        0f
                    }

                    val summary = "Duration: ${result.durationMs / 1000}s | Voiced: ${String.format("%.1f", result.voicedPercentage)}% | Accuracy: ${String.format("%.1f", accuracy)}%"
                    val id = repository.addSongAnalysis(
                        SongAnalysisEntity(
                            fileName = fileName,
                            uriString = uri.toString(),
                            overallAccuracy = accuracy,
                            summaryReport = summary
                        )
                    )
                    cachedPitchFrames[id] = result.frames
                    _analysisStatus.value = "Analysis complete!"
                    onComplete(id)
                }
            } catch (e: Exception) {
                Log.e("SongAnalysisViewModel", "Analysis failed", e)
                _analysisStatus.value = "Error: ${e.localizedMessage ?: "Analysis failed"}"
            }
        }
    }

    fun deleteAnalysis(id: Long) {
        viewModelScope.launch {
            cachedPitchFrames.remove(id)
            cachedComparisons.remove(id)
            repository.deleteSongAnalysis(id)
        }
    }

    fun getReportItemsForAnalysis(analysisId: Long): List<PitchReportItem> {
        val comparisons = cachedComparisons[analysisId]
        if (comparisons != null) {
            return comparisons.filter { it.classification != NoteClassification.SILENCE }.take(40).map { comp ->
                val minutes = comp.timestampMs / 60000
                val seconds = (comp.timestampMs % 60000) / 1000
                val timeStr = String.format("%02d:%02d", minutes, seconds)
                val resultStr = when (comp.classification) {
                    NoteClassification.CORRECT -> "Correct"
                    NoteClassification.SLIGHT_DEVIATION -> "Slight Dev"
                    NoteClassification.SIGNIFICANT_DEVIATION -> "Wrong Note"
                    NoteClassification.UNCERTAIN -> "Uncertain"
                    NoteClassification.SILENCE -> "Silence"
                }
                PitchReportItem(
                    timestampStr = timeStr,
                    detectedNote = comp.detectedNote,
                    expectedNote = comp.expectedNote,
                    differenceCents = comp.centsDifference,
                    result = resultStr
                )
            }
        }

        val frames = cachedPitchFrames[analysisId] ?: return getSampleReportItems()
        return frames.filter { it.isVoiced }.take(30).map { frame ->
            val minutes = frame.timestampMs / 60000
            val seconds = (frame.timestampMs % 60000) / 1000
            val timeStr = String.format("%02d:%02d", minutes, seconds)
            val result = when {
                kotlin.math.abs(frame.cents) <= 20 -> "Correct"
                frame.cents > 20 -> "Sharp"
                else -> "Flat"
            }
            PitchReportItem(
                timestampStr = timeStr,
                detectedNote = "${frame.noteName}${frame.octave}",
                expectedNote = "${frame.noteName}${frame.octave}",
                differenceCents = frame.cents,
                result = result
            )
        }
    }

    fun getSampleReportItems(): List<PitchReportItem> {
        return listOf(
            PitchReportItem("00:12", "C4", "C4", 0, "Correct"),
            PitchReportItem("00:24", "G#3", "A3", -45, "Flat"),
            PitchReportItem("00:38", "D5", "C#5", +50, "Sharp"),
            PitchReportItem("00:52", "F4", "F4", +5, "Correct"),
            PitchReportItem("01:05", "D#4", "E4", -30, "Flat"),
            PitchReportItem("01:20", "B4", "B4", 0, "Correct")
        )
    }
}

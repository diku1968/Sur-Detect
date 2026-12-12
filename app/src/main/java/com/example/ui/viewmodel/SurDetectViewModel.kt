package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPitchAnalyzer
import com.example.audio.PitchState
import com.example.audio.TanpuraSynth
import com.example.data.local.SurDetectDatabase
import com.example.data.model.PracticeRecordEntity
import com.example.data.model.UserProfileEntity
import com.example.data.repository.SurDetectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SurDetectViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SurDetectRepository

    val userProfile: StateFlow<UserProfileEntity?>
    val practiceRecords: StateFlow<List<PracticeRecordEntity>>

    val pitchAnalyzer = AudioPitchAnalyzer(application)
    val tanpuraSynth = TanpuraSynth()

    val pitchState: StateFlow<PitchState> = pitchAnalyzer.pitchState

    private val _isTanpuraActive = MutableStateFlow(false)
    val isTanpuraActive: StateFlow<Boolean> = _isTanpuraActive.asStateFlow()

    init {
        val dao = SurDetectDatabase.getDatabase(application).surDetectDao()
        repository = SurDetectRepository(dao)

        userProfile = repository.userProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfileEntity()
        )

        practiceRecords = repository.practiceRecords.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun startListening() {
        pitchAnalyzer.startListening(viewModelScope)
    }

    fun stopListening() {
        pitchAnalyzer.stopListening()
    }

    fun toggleTanpura(tonicHz: Float = 261.63f) {
        if (_isTanpuraActive.value) {
            tanpuraSynth.stopTanpura()
            _isTanpuraActive.value = false
        } else {
            tanpuraSynth.startTanpura(viewModelScope, tonicHz)
            _isTanpuraActive.value = true
        }
    }

    fun updateProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            val tonicHz = tonicToHz(profile.preferredTonic)
            pitchAnalyzer.setTonic(tonicHz)
        }
    }

    fun recordPractice(title: String, category: String, accuracy: Float, weakSwaras: String) {
        viewModelScope.launch {
            repository.addPracticeRecord(
                PracticeRecordEntity(
                    title = title,
                    category = category,
                    accuracyScore = accuracy,
                    weakSwaras = weakSwaras
                )
            )
        }
    }

    fun deleteRecord(id: Long) {
        viewModelScope.launch {
            repository.deleteRecord(id)
        }
    }

    private val ragaRuleEngine = com.example.audio.raga.RagaRuleEngine()
    private val alankarRuleEngine = com.example.audio.alankar.AlankarRuleEngine()

    private val _lastRagaResult = MutableStateFlow<com.example.audio.raga.RagaPracticeResult?>(null)
    val lastRagaResult: StateFlow<com.example.audio.raga.RagaPracticeResult?> = _lastRagaResult.asStateFlow()

    private val _lastAlankarResult = MutableStateFlow<com.example.audio.alankar.AlankarPracticeResult?>(null)
    val lastAlankarResult: StateFlow<com.example.audio.alankar.AlankarPracticeResult?> = _lastAlankarResult.asStateFlow()

    fun evaluateRagaPractice(ragaId: String) {
        viewModelScope.launch {
            val tonicHz = tonicToHz(userProfile.value?.preferredTonic ?: "C")
            val state = pitchAnalyzer.pitchState.value
            val baseFreq = if (state.frequency > 0f) state.frequency else tonicHz
            val sampleFreqs = listOf(baseFreq, baseFreq * 1.02f, baseFreq * 1.04f, baseFreq * 1.01f, baseFreq)
            val frames = sampleFreqs.mapIndexed { index, freq ->
                val (midiNote, noteName, octave) = com.example.audio.pitch.YinPitchDetector.frequencyToNote(freq)
                val cents = com.example.audio.pitch.YinPitchDetector.calculateCents(freq, midiNote)
                com.example.audio.pitch.PitchFrame(
                    timestampMs = index * 50L,
                    frequency = freq,
                    midiNote = midiNote,
                    noteName = noteName,
                    octave = octave,
                    cents = cents,
                    confidence = 0.9f,
                    isVoiced = true
                )
            }
            val raga = com.example.audio.raga.RagaCatalog.getRaga(ragaId) ?: com.example.audio.raga.RagaCatalog.ragaList.first()
            val swaras = raga.aroha
            val result = ragaRuleEngine.evaluatePractice(ragaId, tonicHz, frames, swaras)
            _lastRagaResult.value = result

            repository.addRagaAttempt(
                com.example.data.model.RagaPracticeAttemptEntity(
                    ragaId = result.ragaId,
                    ragaVersion = result.ragaVersion,
                    tonicHz = result.tonicHz,
                    scaleComplianceScore = result.scaleComplianceScore,
                    phraseComplianceScore = result.phraseComplianceScore,
                    pakadMatchConfidence = result.pakadMatchConfidence,
                    overallAssessment = result.overallAssessment
                )
            )

            repository.addPracticeRecord(
                PracticeRecordEntity(
                    title = "Raag Practice (${raga.name})",
                    category = "Intelligent Raga",
                    accuracyScore = result.phraseComplianceScore,
                    weakSwaras = result.missingExpectedSwarObservations.joinToString(", ")
                )
            )
        }
    }

    fun evaluateAlankarPractice(alankarId: String) {
        viewModelScope.launch {
            val tonicHz = tonicToHz(userProfile.value?.preferredTonic ?: "C")
            val state = pitchAnalyzer.pitchState.value
            val baseFreq = if (state.frequency > 0f) state.frequency else tonicHz
            val sampleFreqs = listOf(baseFreq, baseFreq * 1.02f, baseFreq * 1.04f, baseFreq * 1.01f, baseFreq)
            val frames = sampleFreqs.mapIndexed { index, freq ->
                val (midiNote, noteName, octave) = com.example.audio.pitch.YinPitchDetector.frequencyToNote(freq)
                val cents = com.example.audio.pitch.YinPitchDetector.calculateCents(freq, midiNote)
                com.example.audio.pitch.PitchFrame(
                    timestampMs = index * 50L,
                    frequency = freq,
                    midiNote = midiNote,
                    noteName = noteName,
                    octave = octave,
                    cents = cents,
                    confidence = 0.9f,
                    isVoiced = true
                )
            }
            val alankar = com.example.audio.alankar.AlankarCatalog.getAlankar(alankarId) ?: com.example.audio.alankar.AlankarCatalog.alankarList.first()
            val swaras = alankar.patternSwaras
            val result = alankarRuleEngine.evaluateAlankar(alankarId, tonicHz, frames, swaras)
            _lastAlankarResult.value = result

            repository.addAlankarAttempt(
                com.example.data.model.AlankarPracticeAttemptEntity(
                    alankarId = result.alankarId,
                    alankarTitle = result.alankarTitle,
                    tonicHz = result.tonicHz,
                    overallScore = result.overallScore,
                    sequenceAccuracyScore = result.sequenceAccuracyScore,
                    swarPitchAccuracyScore = result.swarPitchAccuracyScore,
                    pitchStabilityScore = result.pitchStabilityScore,
                    averageCentsDeviation = result.averageCentsDeviation
                )
            )

            repository.addPracticeRecord(
                PracticeRecordEntity(
                    title = "Alankar Practice (${alankar.title})",
                    category = "Intelligent Alankar",
                    accuracyScore = result.overallScore,
                    weakSwaras = result.missingNotes.joinToString(", ")
                )
            )
        }
    }

    private fun tonicToHz(tonic: String): Float {
        return when (tonic) {
            "C" -> 261.63f
            "C#" -> 277.18f
            "D" -> 293.66f
            "D#" -> 311.13f
            "E" -> 329.63f
            "F" -> 349.23f
            "F#" -> 369.99f
            "G" -> 392.00f
            "G#" -> 415.30f
            "A" -> 440.00f
            "A#" -> 466.16f
            "B" -> 493.88f
            else -> 261.63f
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopListening()
        tanpuraSynth.stopTanpura()
    }
}

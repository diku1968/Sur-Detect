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

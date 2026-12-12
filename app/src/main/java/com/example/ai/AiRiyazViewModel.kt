package com.example.ai

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiRiyazViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val advice: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class AiRiyazViewModel(application: Application) : AndroidViewModel(application) {
    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("English")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    fun setLanguage(lang: String) {
        _selectedLanguage.value = lang
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Primary model error: ${e.message}; falling back")
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun askTeacher(customQuery: String, recentAccuracy: Float, weakSwaras: String, experience: String) {
        viewModelScope.launch {
            if (FirebaseApp.getApps(getApplication()).isEmpty()) {
                _uiState.value = AiUiState.Error("AI Riyaz Teacher is currently offline / unavailable because Firebase configuration is not present.")
                return@launch
            }

            _uiState.value = AiUiState.Loading
            try {
                val langInstruction = when (_selectedLanguage.value) {
                    "Hindi" -> "Please respond entirely in Hindi (Devanagari script)."
                    "Gujarati" -> "Please respond entirely in Gujarati script."
                    else -> "Please respond in clear English."
                }

                val prompt = """
                    You are an expert Indian Classical, Western Music and Bollywood Riyaz Teacher.
                    The student has an experience level of '$experience'.
                    Their recent practice accuracy score is ${recentAccuracy}%.
                    Their identified weak notes/swaras are: '$weakSwaras'.
                    
                    Student Question / Request: "$customQuery"
                    
                    Provide a personalized, encouraging, and detailed response including:
                    1. Direct answer to the student's question.
                    2. Specific corrective exercises (Alankars, scale drills, or interval training).
                    3. A structured 20-minute daily practice schedule.
                    $langInstruction
                """.trimIndent()

                val response = runWithFallback { model ->
                    model.generateContent(prompt)
                }
                val text = response.text
                if (!text.isNullOrBlank()) {
                    _uiState.value = AiUiState.Success(text)
                } else {
                    _uiState.value = AiUiState.Error("AI teacher returned empty advice.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "AI Riyaz query failed", e)
                _uiState.value = AiUiState.Error(e.localizedMessage ?: "Failed to generate AI advice.")
            }
        }
    }
}

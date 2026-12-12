package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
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

class AiRiyazViewModel : ViewModel() {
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

    fun analyzePractice(recentAccuracy: Float, weakSwaras: String, experience: String) {
        viewModelScope.launch {
            _uiState.value = AiUiState.Loading
            try {
                val prompt = """
                    You are an expert Indian Classical and Western Music Riyaz Teacher.
                    The student has an experience level of '$experience'.
                    Their recent practice accuracy score is ${recentAccuracy}%.
                    Their identified weak notes/swaras are: '$weakSwaras'.
                    Provide a personalized, encouraging, and detailed Riyaz feedback report:
                    1. Analysis of their pitch accuracy and weak notes.
                    2. Specific corrective vocal warm-up exercises (Alankars or intervals).
                    3. A structured 15-minute daily practice plan.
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
                Log.e(TAG, "AI Riyaz analysis failed", e)
                _uiState.value = AiUiState.Error(e.localizedMessage ?: "Failed to generate AI advice.")
            }
        }
    }
}

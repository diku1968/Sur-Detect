package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiRiyazViewModel
import com.example.ai.AiUiState
import com.example.ui.viewmodel.SurDetectViewModel

@Composable
fun AiTeacherScreen(viewModel: SurDetectViewModel, aiViewModel: AiRiyazViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val records by viewModel.practiceRecords.collectAsState()
    val aiState by aiViewModel.uiState.collectAsState()
    val selectedLanguage by aiViewModel.selectedLanguage.collectAsState()

    var customQuestion by remember { mutableStateOf("") }

    val avgAccuracy = if (records.isNotEmpty()) records.map { it.accuracyScore }.average().toFloat() else 85.0f
    val weakSwaras = records.map { it.weakSwaras }.filter { it.isNotBlank() }.distinct().joinToString(", ").ifBlank { "Ga, Ni" }

    val languages = listOf("English", "Hindi", "Gujarati")
    val suggestedQuestions = listOf(
        "What should I practice for the next 20 minutes?",
        "How can I improve my weak swaras?",
        "How do I practice Meend and Gamak correctly?",
        "Which Alankar should I practice today?"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Riyaz Teacher",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Personalized Practice Intelligence",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp
                )
            }
            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
        }

        // Language Selector
        Text(text = "Response Language", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            languages.forEach { lang ->
                FilterChip(
                    selected = selectedLanguage == lang,
                    onClick = { aiViewModel.setLanguage(lang) },
                    label = { Text(lang) }
                )
            }
        }

        // Student Profile & Progress Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Student Progress Summary", fontWeight = FontWeight.Bold)
                Text(text = "Experience: ${profile?.experienceLevel ?: "Beginner"} | Total Sessions: ${records.size}")
                Text(text = "Average Accuracy: ${String.format("%.1f", avgAccuracy)}%")
                Text(text = "Identified Weak Notes: $weakSwaras")
            }
        }

        // Suggested Questions & Custom Query Input
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Chat, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(text = "Ask AI Riyaz Teacher", fontWeight = FontWeight.Bold)
                }

                OutlinedTextField(
                    value = customQuestion,
                    onValueChange = { customQuestion = it },
                    label = { Text("Ask a question about your singing...") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val query = if (customQuestion.isNotBlank()) customQuestion else "What should I practice for 20 minutes?"
                        aiViewModel.askTeacher(
                            customQuery = query,
                            recentAccuracy = avgAccuracy,
                            weakSwaras = weakSwaras,
                            experience = profile?.experienceLevel ?: "Beginner"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Get Personalized AI Guidance")
                }

                Text(text = "Quick Questions:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                suggestedQuestions.take(3).forEach { q ->
                    TextButton(
                        onClick = {
                            customQuestion = q
                            aiViewModel.askTeacher(
                                customQuery = q,
                                recentAccuracy = avgAccuracy,
                                weakSwaras = weakSwaras,
                                experience = profile?.experienceLevel ?: "Beginner"
                            )
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(text = "• $q", fontSize = 13.sp)
                    }
                }
            }
        }

        when (val state = aiState) {
            is AiUiState.Idle -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Ask a question or tap a quick question above to start.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            is AiUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is AiUiState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "AI Riyaz Teacher Response", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = state.advice, fontSize = 15.sp)
                    }
                }
            }
            is AiUiState.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Error: ${state.message}", color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }
    }
}

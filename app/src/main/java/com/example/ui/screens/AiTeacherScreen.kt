package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiUiState
import com.example.ai.AiRiyazViewModel
import com.example.ui.viewmodel.SurDetectViewModel

@Composable
fun AiTeacherScreen(viewModel: SurDetectViewModel, aiViewModel: AiRiyazViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val records by viewModel.practiceRecords.collectAsState()
    val aiState by aiViewModel.uiState.collectAsState()

    val avgAccuracy = if (records.isNotEmpty()) records.map { it.accuracyScore }.average().toFloat() else 85.0f
    val weakSwaras = records.map { it.weakSwaras }.filter { it.isNotBlank() }.distinct().joinToString(", ").ifBlank { "Ga, Ni" }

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
                    text = "Powered by Gemini AI",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp
                )
            }
            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Student Profile Summary", fontWeight = FontWeight.Bold)
                Text(text = "Experience: ${profile?.experienceLevel ?: "Beginner"}")
                Text(text = "Recent Accuracy: ${String.format("%.1f", avgAccuracy)}%")
                Text(text = "Detected Weak Notes: $weakSwaras")

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        aiViewModel.analyzePractice(
                            recentAccuracy = avgAccuracy,
                            weakSwaras = weakSwaras,
                            experience = profile?.experienceLevel ?: "Beginner"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Get AI Analysis & Riyaz Plan")
                }
            }
        }

        when (val state = aiState) {
            is AiUiState.Idle -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Tap the button above to receive personalized AI guidance.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "AI Riyaz Teacher Advice", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = state.advice, fontSize = 15.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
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

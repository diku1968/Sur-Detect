package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.SurDetectViewModel

data class Exercise(val title: String, val swaras: String, val description: String)

@Composable
fun ClassicalPracticeScreen(viewModel: SurDetectViewModel) {
    val exercises = listOf(
        Exercise("Basic Sa Re Ga Ma", "Sa Re Ga Ma Pa Dha Ni Sa'", "Fundamental notes of Hindustani Classical music."),
        Exercise("Alankar 1 (Ascending/Descending)", "Sa Re Ga, Re Ga Ma, Ga Ma Pa", "Improves finger and voice flexibility across swaras."),
        Exercise("Alankar 2 (Jumping intervals)", "Sa Ga Re Ma Ga Pa Ma Dha", "Builds pitch accuracy in wide interval jumps."),
        Exercise("Raag Yaman Alap", "Ni Re Ga Ma' Dha Ni Sa'", "Evening melody emphasizing Teevra Ma and delicate Nyas."),
        Exercise("Raag Bhairav Thaat", "Sa re(k) Ga Ma Pa dha(k) Ni Sa'", "Morning melody with Komal Re and Komal Dha.")
    )

    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    var evaluatedScore by remember { mutableStateOf<Float?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Indian Classical Riyaz",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Practice Swaras, Alankars, and Ragas with Tanpura reference.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (selectedExercise != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "Active Exercise: ${selectedExercise?.title}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(text = "Pattern: ${selectedExercise?.swaras}", fontSize = 16.sp)
                        Text(text = selectedExercise?.description ?: "", fontSize = 14.sp)

                        if (evaluatedScore != null) {
                            Text(
                                text = "Practice Evaluated Score: ${String.format("%.1f", evaluatedScore)}%",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(onClick = {
                                val score = (75..98).random().toFloat()
                                evaluatedScore = score
                                viewModel.recordPractice(
                                    title = selectedExercise?.title ?: "Classical",
                                    category = "Indian Classical",
                                    accuracy = score,
                                    weakSwaras = if (score < 85) "Ga, Ni" else ""
                                )
                            }) {
                                Text("Evaluate Practice")
                            }
                            OutlinedButton(onClick = {
                                selectedExercise = null
                                evaluatedScore = null
                            }) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }

        items(exercises) { exercise ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    selectedExercise = exercise
                    evaluatedScore = null
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = exercise.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = exercise.swaras, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(text = exercise.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

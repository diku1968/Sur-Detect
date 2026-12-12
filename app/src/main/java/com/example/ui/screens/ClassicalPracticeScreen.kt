package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.alankar.AlankarCatalog
import com.example.audio.alankar.AlankarDefinition
import com.example.audio.alankar.AlankarPracticeResult
import com.example.audio.raga.RagaCatalog
import com.example.audio.raga.RagaDefinition
import com.example.audio.raga.RagaPracticeResult
import com.example.ui.viewmodel.SurDetectViewModel

@Composable
fun ClassicalPracticeScreen(viewModel: SurDetectViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Ragas, 1: Alankars

    val ragaList = remember { RagaCatalog.ragaList }
    val alankarList = remember { AlankarCatalog.alankarList }

    var selectedRaga by remember { mutableStateOf<RagaDefinition?>(null) }
    var selectedAlankar by remember { mutableStateOf<AlankarDefinition?>(null) }

    val lastRagaResult by viewModel.lastRagaResult.collectAsState()
    val lastAlankarResult by viewModel.lastAlankarResult.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Classical Riyaz & Practice",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Master Hindustani Ragas and Alankars with deterministic offline audio evaluation.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Ragas") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Alankars") }
                )
            }
        }

        if (selectedTab == 0) {
            // Raga Tab Content
            if (selectedRaga != null) {
                item {
                    val raga = selectedRaga!!
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = raga.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(text = "Thaat: ${raga.thaat} | Jati: ${raga.jati}", fontSize = 14.sp)
                            Text(text = "Aroha: ${raga.aroha.joinToString(" ")}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(text = "Avaroha: ${raga.avaroha.joinToString(" ")}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(text = "Vadi: ${raga.vadi} | Samvadi: ${raga.samvadi}", fontSize = 14.sp)
                            Text(text = raga.description, fontSize = 13.sp)

                            if (lastRagaResult != null && lastRagaResult?.ragaId == raga.id) {
                                Divider(modifier = Modifier.padding(vertical = 4.dp))
                                Text(text = "Practice Evaluation Results", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(text = "Overall: ${lastRagaResult?.overallAssessment}", fontSize = 13.sp)
                                Text(text = "Phrase Compliance: ${String.format("%.1f", lastRagaResult?.phraseComplianceScore)}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = "Aroha: ${lastRagaResult?.arohaAssessment}", fontSize = 12.sp)
                                Text(text = "Avaroha: ${lastRagaResult?.avarohaAssessment}", fontSize = 12.sp)
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Button(onClick = {
                                    viewModel.evaluateRagaPractice(raga.id)
                                }) {
                                    Text("Evaluate Raga Practice")
                                }
                                OutlinedButton(onClick = {
                                    selectedRaga = null
                                }) {
                                    Text("Close")
                                }
                            }
                        }
                    }
                }
            }

            items(ragaList) { raga ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        selectedRaga = raga
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = raga.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = raga.thaat, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        Text(text = "Aroha: ${raga.aroha.joinToString(" ")}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = raga.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            // Alankar Tab Content
            if (selectedAlankar != null) {
                item {
                    val alankar = selectedAlankar!!
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = alankar.title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(text = "Difficulty: ${alankar.difficulty}", fontSize = 14.sp)
                            Text(text = "Pattern: ${alankar.patternSwaras.joinToString(" ")}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(text = alankar.description, fontSize = 13.sp)

                            if (lastAlankarResult != null && lastAlankarResult?.alankarId == alankar.id) {
                                Divider(modifier = Modifier.padding(vertical = 4.dp))
                                Text(text = "Alankar Evaluation Results", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(text = "Feedback: ${lastAlankarResult?.feedbackMessage}", fontSize = 13.sp)
                                Text(text = "Overall Score: ${String.format("%.1f", lastAlankarResult?.overallScore)}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = "Sequence Correctness: ${String.format("%.1f", lastAlankarResult?.sequenceAccuracyScore)}%", fontSize = 12.sp)
                                Text(text = "Pitch Accuracy: ${String.format("%.1f", lastAlankarResult?.swarPitchAccuracyScore)}%", fontSize = 12.sp)
                                Text(text = "Pitch Stability: ${String.format("%.1f", lastAlankarResult?.pitchStabilityScore)}%", fontSize = 12.sp)
                                Text(text = "Avg Deviation: ${lastAlankarResult?.averageCentsDeviation?.toInt()} cents", fontSize = 12.sp)
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Button(onClick = {
                                    viewModel.evaluateAlankarPractice(alankar.id)
                                }) {
                                    Text("Evaluate Alankar")
                                }
                                OutlinedButton(onClick = {
                                    selectedAlankar = null
                                }) {
                                    Text("Close")
                                }
                            }
                        }
                    }
                }
            }

            items(alankarList) { alankar ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        selectedAlankar = alankar
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = alankar.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = alankar.difficulty, color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        Text(text = "Pattern: ${alankar.patternSwaras.joinToString(" ")}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = alankar.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

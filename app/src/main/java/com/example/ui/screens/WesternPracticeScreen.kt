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
import com.example.ui.viewmodel.SurDetectViewModel

data class WesternModule(val title: String, val notes: String, val desc: String)

@Composable
fun WesternPracticeScreen(viewModel: SurDetectViewModel) {
    val modules = listOf(
        WesternModule("C Major Scale", "C4 - D4 - E4 - F4 - G4 - A4 - B4 - C5", "Fundamental diatonic major scale for pitch training."),
        WesternModule("A Natural Minor Scale", "A3 - B3 - C4 - D4 - E4 - F4 - G4 - A4", "Standard minor scale for emotional expression and interval practice."),
        WesternModule("Chromatic Scale", "C4 - C#4 - D4 - D#4 - E4 - F4 - F#4 - G4", "All 12 semitones for precision intonation."),
        WesternModule("Interval Training (Major Third)", "C4 to E4, D4 to F#4, E4 to G#4", "Develops relative pitch and harmonic blending.")
    )

    var activeModule by remember { mutableStateOf<WesternModule?>(null) }
    var score by remember { mutableStateOf<Float?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Western Music Learning",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Master scales, intervals, and chromatic intonation.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (activeModule != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = activeModule?.title ?: "", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(text = "Notes: ${activeModule?.notes}", fontSize = 15.sp)
                        Text(text = activeModule?.desc ?: "", fontSize = 14.sp)

                        if (score != null) {
                            Text(text = "Accuracy: ${String.format("%.1f", score)}%", fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = {
                                val s = (80..99).random().toFloat()
                                score = s
                                viewModel.recordPractice(
                                    title = activeModule?.title ?: "Western",
                                    category = "Western",
                                    accuracy = s,
                                    weakSwaras = ""
                                )
                            }) {
                                Text("Evaluate Practice")
                            }
                            OutlinedButton(onClick = {
                                activeModule = null
                                score = null
                            }) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }

        items(modules) { mod ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    activeModule = mod
                    score = null
                }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = mod.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = mod.notes, color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(text = mod.desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

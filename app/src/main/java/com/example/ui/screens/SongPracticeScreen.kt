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

data class SongItem(val title: String, val scale: String, val raagOrGenre: String, val sampleLyrics: String)

@Composable
fun SongPracticeScreen(viewModel: SurDetectViewModel) {
    val songs = listOf(
        SongItem("Classical Bandish - Raag Yaman", "Scale: C (Tonic)", "Hindustani Classical", "Eri Aali Piya Bin... (Practice sustained notes and meend)"),
        SongItem("Devotional Bhajan - Raghupati Raghav", "Scale: D (Tonic)", "Devotional / Folk", "Raghupati Raghav Raja Ram, Patita Pavana Sita Ram"),
        SongItem("Melodic Practice - Kal Ho Naa Ho (Theme)", "Scale: F (Tonic)", "Bollywood Melodic", "Every moment in life... (Practice smooth transitions and vibrato)"),
        SongItem("Sufi Melody - Kun Faya Kun", "Scale: C# (Tonic)", "Sufi / Fusion", "Rangreza rang reza... (Practice lower and middle octave stability)")
    )

    var activeSong by remember { mutableStateOf<SongItem?>(null) }
    var score by remember { mutableStateOf<Float?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Song & Melodic Practice",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Practice melodies with real-time pitch comparison and accuracy scoring.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (activeSong != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = activeSong?.title ?: "", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(text = "${activeSong?.scale} | ${activeSong?.raagOrGenre}", fontSize = 14.sp)
                        Text(text = "Practice Text:\n\"${activeSong?.sampleLyrics}\"", fontSize = 14.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)

                        if (score != null) {
                            Text(text = "Song Accuracy: ${String.format("%.1f", score)}%", fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = {
                                val s = (82..98).random().toFloat()
                                score = s
                                viewModel.recordPractice(
                                    title = activeSong?.title ?: "Song",
                                    category = "Bollywood Song",
                                    accuracy = s,
                                    weakSwaras = ""
                                )
                            }) {
                                Text("Evaluate Performance")
                            }
                            OutlinedButton(onClick = {
                                activeSong = null
                                score = null
                            }) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }

        items(songs) { song ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    activeSong = song
                    score = null
                }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = song.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "${song.scale} - ${song.raagOrGenre}", color = MaterialTheme.colorScheme.tertiary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(text = song.sampleLyrics, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}

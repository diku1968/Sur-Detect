package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.viewmodel.SongAnalysisViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedReportScreen(analysisId: Long, viewModel: SongAnalysisViewModel, navController: NavController) {
    val reportItems = remember(analysisId) { viewModel.getReportItemsForAnalysis(analysisId) }
    var activeItemDialog by remember { mutableStateOf<com.example.ui.viewmodel.PitchReportItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detailed Sur Report (YIN)") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "YIN Pitch Analysis Summary", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Total Detected Pitch Frames: ${reportItems.size}", fontSize = 14.sp)
                    Text(text = "Tap any point on the graphical view or row to inspect note deviations.", fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { navController.navigate("sur_repair/$analysisId") },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open AI Sur Repair")
                    }
                }
            }

            Text(text = "Newtone-Style Pitch Contour & Scale View", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            com.example.ui.components.NewtonePitchView(
                reportItems = reportItems,
                onItemSelected = { item -> activeItemDialog = item }
            )

            Text(text = "Pitch Timeline & Deviation Table", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Time", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Detected", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Expected", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Diff", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Result", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }

            HorizontalDivider()

            if (reportItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No voiced pitch segments detected in this recording.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(reportItems) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { activeItemDialog = item }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.timestampStr, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Text(item.detectedNote, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(item.expectedNote, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Text("${item.differenceCents}c", modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = when (item.result) {
                                        "Correct" -> Color(0xFFC8E6C9)
                                        "Flat" -> Color(0xFFFFCDD2)
                                        else -> Color(0xFFFFE0B2)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = item.result,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeItemDialog != null) {
        val item = activeItemDialog!!
        AlertDialog(
            onDismissRequest = { activeItemDialog = null },
            title = { Text("Note Issue at ${item.timestampStr}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Detected Note: ${item.detectedNote}")
                    Text("Expected Note: ${item.expectedNote}")
                    Text("Deviation: ${item.differenceCents} cents (${item.result})")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Practice Tip: Focus on matching the tonic Sa. Sustain the note with diaphragmatic support to prevent pitch sag.")
                }
            },
            confirmButton = {
                Button(onClick = { activeItemDialog = null }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play Audio Segment")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { activeItemDialog = null }) {
                    Text("Close")
                }
            }
        )
    }
}

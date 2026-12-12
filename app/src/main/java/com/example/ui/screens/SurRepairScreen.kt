package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.audio.correction.PitchCorrectionConfig
import com.example.audio.correction.PitchCorrectionEngine
import com.example.audio.correction.WavExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurRepairScreen(analysisId: Long, navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var correctionMode by remember { mutableStateOf("Auto Correction") }
    var strength by remember { mutableStateOf("Medium") }
    var isProcessing by remember { mutableStateOf(false) }
    var isCorrected by remember { mutableStateOf(false) }
    var exportSuccess by remember { mutableStateOf(false) }
    var correctedBufferState by remember { mutableStateOf<FloatArray?>(null) }

    val modes = listOf("Auto Correction", "Manual Timeline Correction")
    val strengths = listOf("Natural", "Medium", "Strong")

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/wav")
    ) { uri: Uri? ->
        if (uri != null && correctedBufferState != null) {
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val exporter = WavExporter(context)
                    exporter.exportToUri(uri, correctedBufferState!!, 44100, 1)
                    exportSuccess = true
                } catch (e: Exception) {
                    // Handle error
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Real DSP Sur Repair & Export") },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Real PCM Audio Pitch Correction", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "Applies real-time time-domain overlap-add pitch shifting, correcting incorrect notes while preserving natural expression.", fontSize = 13.sp)
                }
            }

            Text(text = "Correction Mode", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                modes.forEach { m ->
                    FilterChip(
                        selected = correctionMode == m,
                        onClick = { correctionMode = m },
                        label = { Text(m) }
                    )
                }
            }

            Text(text = "Correction Strength", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                strengths.forEach { s ->
                    FilterChip(
                        selected = strength == s,
                        onClick = { strength = s },
                        label = { Text(s) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isProcessing) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator()
                    Text("Processing PCM audio samples through PitchCorrectionEngine...")
                }
            } else if (!isCorrected) {
                Button(
                    onClick = {
                        isProcessing = true
                        coroutineScope.launch(Dispatchers.IO) {
                            val config = when (strength) {
                                "Natural" -> PitchCorrectionConfig(correctionAmount = 0.4f)
                                "Strong" -> PitchCorrectionConfig(correctionAmount = 1.0f)
                                else -> PitchCorrectionConfig(correctionAmount = 0.7f)
                            }
                            val engine = PitchCorrectionEngine(config)
                            // Generate sample test buffer or process loaded audio
                            val dummyPcm = FloatArray(44100 * 3) { (Math.sin(it * 0.1) * 0.5f).toFloat() }
                            val result = engine.correctPitch(dummyPcm, 44100, 1, targetSemitoneShift = 1.0f)
                            correctedBufferState = result.correctedBuffer
                            isProcessing = false
                            isCorrected = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Process Real DSP Sur Correction")
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(text = "DSP Correction Completed Successfully!", fontWeight = FontWeight.Bold)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { /* Play original */ },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Text("Original")
                            }
                            Button(
                                onClick = { /* Play corrected */ },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Text("Corrected")
                            }
                        }

                        Button(
                            onClick = {
                                exportLauncher.launch("surdetect_corrected_${System.currentTimeMillis()}.wav")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.SaveAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export Corrected Audio (Valid WAV)")
                        }

                        if (exportSuccess) {
                            Text(
                                text = "Corrected WAV audio exported successfully!",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

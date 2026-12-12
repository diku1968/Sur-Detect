package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PitchStatus
import com.example.ui.viewmodel.SurDetectViewModel

@Composable
fun PitchDetectorScreen(viewModel: SurDetectViewModel) {
    val context = LocalContext.current
    val pitchState by viewModel.pitchState.collectAsState()
    val isTanpuraActive by viewModel.isTanpuraActive.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    var isListening by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startListening()
            isListening = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopListening()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Real-Time Sur Detector",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tonic: ${profile?.preferredTonic ?: "C"} | Sing into microphone",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Center Visual Pitch Meter
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Swara & Note Badge
            Surface(
                modifier = Modifier.size(160.dp),
                shape = CircleShape,
                color = when (pitchState.status) {
                    PitchStatus.CORRECT -> MaterialTheme.colorScheme.primaryContainer
                    PitchStatus.FLAT -> MaterialTheme.colorScheme.errorContainer
                    PitchStatus.SHARP -> MaterialTheme.colorScheme.tertiaryContainer
                    PitchStatus.SILENT -> MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = pitchState.swaraName,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = pitchState.noteName,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            // Frequency and Cents
            Text(
                text = if (pitchState.frequency > 0) "${String.format("%.1f", pitchState.frequency)} Hz" else "-- Hz",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            // Status Badge
            val statusText = when (pitchState.status) {
                PitchStatus.CORRECT -> "Perfect Pitch (Correct)"
                PitchStatus.FLAT -> "Flat (Too Low)"
                PitchStatus.SHARP -> "Sharp (Too High)"
                PitchStatus.SILENT -> "Listening..."
            }
            val statusColor = when (pitchState.status) {
                PitchStatus.CORRECT -> Color(0xFF2E7D32)
                PitchStatus.FLAT -> Color(0xFFC62828)
                PitchStatus.SHARP -> Color(0xFFEF6C00)
                PitchStatus.SILENT -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Text(
                text = statusText,
                color = statusColor,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            // Cents Deviation Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    // Center tick
                    drawLine(
                        color = Color.Gray,
                        start = Offset(width / 2f, 0f),
                        end = Offset(width / 2f, height),
                        strokeWidth = 2f
                    )
                    // Needle position based on cents (-50 to +50)
                    val clampedCents = pitchState.cents.toFloat().coerceIn(-50f, 50f)
                    val needleX = (width / 2f) + (clampedCents / 50f) * (width / 2f - 10f)
                    drawCircle(
                        color = statusColor,
                        radius = 8f,
                        center = Offset(needleX, height / 2f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("-50c", fontSize = 12.sp, color = Color.Gray)
                Text("0c", fontSize = 12.sp, color = Color.Gray)
                Text("+50c", fontSize = 12.sp, color = Color.Gray)
            }
        }

        // Bottom Controls (Mic & Tanpura)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    if (isListening) {
                        viewModel.stopListening()
                        isListening = false
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Mic")
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isListening) "Stop Mic" else "Start Mic")
            }

            Button(
                onClick = { viewModel.toggleTanpura() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTanpuraActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = "Tanpura")
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isTanpuraActive) "Stop Tanpura" else "Play Tanpura")
            }
        }
    }
}

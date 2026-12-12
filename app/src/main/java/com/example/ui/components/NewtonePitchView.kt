package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.PitchReportItem

@Composable
fun NewtonePitchView(
    reportItems: List<PitchReportItem>,
    modifier: Modifier = Modifier,
    onItemSelected: (PitchReportItem) -> Unit = {}
) {
    if (reportItems.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(Color(0xFF1E222B)),
            contentAlignment = Alignment.Center
        ) {
            Text("No pitch contour data available for graphical view.", color = Color.LightGray, fontSize = 13.sp)
        }
        return
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1A1D24)
    ) {
        var selectedItem by remember { mutableStateOf<PitchReportItem?>(null) }

        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(reportItems) {
                        detectTapGestures { offset ->
                            val width = size.width.toFloat()
                            val clickedIdx = ((offset.x / width) * reportItems.size).toInt().coerceIn(0, reportItems.size - 1)
                            val item = reportItems[clickedIdx]
                            selectedItem = item
                            onItemSelected(item)
                        }
                    }
            ) {
                val width = size.width
                val height = size.height

                // Draw piano roll horizontal scale lines (Notes C, B, A, G, F, E, D)
                val notes = listOf("C5", "B4", "A4", "G4", "F4", "E4", "D4", "C4", "B3", "A3", "G3")
                val rowHeight = height / notes.size

                notes.forEachIndexed { index, _ ->
                    val y = index * rowHeight
                    drawLine(
                        color = Color(0xFF2C313C),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f
                    )
                }

                // Draw time grid vertical lines
                val timeSteps = 6
                for (t in 0..timeSteps) {
                    val x = (width / timeSteps) * t
                    drawLine(
                        color = Color(0xFF2C313C),
                        start = Offset(x, 0f),
                        end = Offset(x, height),
                        strokeWidth = 1f
                    )
                }

                // Draw Newtone-style pitch contour and note blocks
                val stepX = width / maxOf(1, reportItems.size - 1)
                val path = Path()

                reportItems.forEachIndexed { index, item ->
                    val x = index * stepX
                    
                    val noteBase = item.detectedNote.take(2).uppercase()
                    val noteIndex = notes.indexOfFirst { it.startsWith(noteBase.take(1)) }
                    val basePosY = if (noteIndex >= 0) noteIndex * rowHeight + (rowHeight / 2) else height / 2f
                    
                    val centsOffset = (item.differenceCents / 100f) * rowHeight
                    val y = (basePosY - centsOffset).coerceIn(10f, height - 10f)

                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)

                    val blockColor = when (item.result) {
                        "Correct" -> Color(0xFF00E676) // Bright Green
                        "Flat", "Sharp" -> Color(0xFFFF9100) // Orange
                        else -> Color(0xFFFF1744) // Red for Wrong Note
                    }

                    drawRect(
                        color = blockColor.copy(alpha = 0.25f),
                        topLeft = Offset(x - (stepX / 2).coerceAtLeast(2f), y - (rowHeight / 2)),
                        size = Size(stepX.coerceAtLeast(4f), rowHeight)
                    )

                    drawCircle(
                        color = blockColor,
                        radius = 3.5f,
                        center = Offset(x, y)
                    )
                }

                // Draw main pitch contour line (Newtone orange-brown pitch curve)
                drawPath(
                    path = path,
                    color = Color(0xFFFF9800),
                    style = Stroke(width = 2.5f)
                )
            }

            if (selectedItem != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xDD000000)
                ) {
                    Text(
                        text = "Time: ${selectedItem?.timestampStr} | Detected: ${selectedItem?.detectedNote} | Expected: ${selectedItem?.expectedNote} | Diff: ${selectedItem?.differenceCents}c (${selectedItem?.result})",
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

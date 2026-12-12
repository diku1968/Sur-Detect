package com.example.audio.alignment

import com.example.audio.pitch.PitchFrame

data class AlignedPair(
    val referenceFrame: PitchFrame?,
    val userFrame: PitchFrame,
    val timeWarpCost: Float
)

data class AlignmentResult(
    val alignedPairs: List<AlignedPair>,
    val totalCost: Float,
    val alignmentConfidence: Float
)

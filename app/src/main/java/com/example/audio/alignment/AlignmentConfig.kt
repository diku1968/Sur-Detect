package com.example.audio.alignment

data class AlignmentConfig(
   val sakoeChibaWindow: Int = 30,
   val centsDeviationThreshold: Int = 35,
   val minVoicedConfidence: Float = 0.5f
)

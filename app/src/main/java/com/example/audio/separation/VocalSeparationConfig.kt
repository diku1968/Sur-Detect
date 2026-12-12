package com.example.audio.separation

data class VocalSeparationConfig(
    val useCloudFallback: Boolean = false,
    val hpMaskThreshold: Float = 0.5f
)

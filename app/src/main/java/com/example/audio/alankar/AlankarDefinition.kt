package com.example.audio.alankar

data class AlankarDefinition(
    val id: String,
    val title: String,
    val patternSwaras: List<String>,
    val description: String,
    val difficulty: String // "Beginner", "Intermediate", "Advanced"
)

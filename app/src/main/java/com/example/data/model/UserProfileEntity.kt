package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val name: String = "Sangeet Sadhak",
    val experienceLevel: String = "Beginner", // Beginner, Intermediate, Advanced
    val preferredTonic: String = "C", // C, C#, D, D#, E, F, F#, G, G#, A, Bb, B
    val preferredCategory: String = "Indian Classical",
    val email: String = "sadhak@surdetect.com"
)

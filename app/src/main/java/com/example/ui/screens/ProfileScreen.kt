package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfileEntity
import com.example.ui.viewmodel.SurDetectViewModel

@Composable
fun ProfileScreen(viewModel: SurDetectViewModel) {
    val profile by viewModel.userProfile.collectAsState()

    var name by remember(profile) { mutableStateOf(profile?.name ?: "Sangeet Sadhak") }
    var experience by remember(profile) { mutableStateOf(profile?.experienceLevel ?: "Beginner") }
    var tonic by remember(profile) { mutableStateOf(profile?.preferredTonic ?: "C") }

    var savedMessage by remember { mutableStateOf(false) }

    val tonics = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "Bb", "B")
    val experiences = listOf("Beginner", "Intermediate", "Advanced")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "User Profile & Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Sadhak Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = "Experience Level", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            experiences.forEach { exp ->
                FilterChip(
                    selected = experience == exp,
                    onClick = { experience = exp },
                    label = { Text(exp) }
                )
            }
        }

        Text(text = "Preferred Tonic / Sa Frequency", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tonics.chunked(4).forEach { rowTonics ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowTonics.forEach { t ->
                        FilterChip(
                            selected = tonic == t,
                            onClick = { tonic = t },
                            label = { Text(t) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.updateProfile(
                    UserProfileEntity(
                        id = 1,
                        name = name,
                        experienceLevel = experience,
                        preferredTonic = tonic,
                        preferredCategory = profile?.preferredCategory ?: "Indian Classical"
                    )
                )
                savedMessage = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Profile & Settings")
        }

        if (savedMessage) {
            Text(
                text = "Profile successfully updated!",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

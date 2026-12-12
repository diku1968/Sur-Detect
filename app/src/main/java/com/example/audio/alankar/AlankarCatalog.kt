package com.example.audio.alankar

object AlankarCatalog {
    val alankarList = listOf(
        AlankarDefinition(
            id = "basic_sargam",
            title = "Basic Sargam Aroha-Avaroha",
            patternSwaras = listOf("Sa", "Re", "Ga", "Ma", "Pa", "Dha", "Ni", "Sa'", "Ni", "Dha", "Pa", "Ma", "Ga", "Re", "Sa"),
            description = "Fundamental ascending and descending scale practice.",
            difficulty = "Beginner"
        ),
        AlankarDefinition(
            id = "alankar_groups_3",
            title = "Triad Group Alankar (3 Notes)",
            patternSwaras = listOf("Sa", "Re", "Ga", "Re", "Ga", "Ma", "Ga", "Ma", "Pa", "Ma", "Pa", "Dha", "Pa", "Dha", "Ni", "Dha", "Ni", "Sa'"),
            description = "Practicing groups of three consecutive notes to build finger/voice agility.",
            difficulty = "Intermediate"
        ),
        AlankarDefinition(
            id = "alankar_groups_4",
            title = "Tetrad Group Alankar (4 Notes)",
            patternSwaras = listOf("Sa", "Re", "Ga", "Ma", "Re", "Ga", "Ma", "Pa", "Ga", "Ma", "Pa", "Dha", "Ma", "Pa", "Dha", "Ni", "Pa", "Dha", "Ni", "Sa'"),
            description = "Group of four notes ascending pattern for advanced vocal control.",
            difficulty = "Intermediate"
        ),
        AlankarDefinition(
            id = "alankar_jumps",
            title = "Skipping Interval Alankar",
            patternSwaras = listOf("Sa", "Ga", "Re", "Ma", "Ga", "Pa", "Ma", "Dha", "Pa", "Ni", "Dha", "Sa'"),
            description = "Wide interval jumps to master accurate pitch targeting across notes.",
            difficulty = "Advanced"
        )
    )

    fun getAlankar(id: String): AlankarDefinition? {
        return alankarList.find { it.id.equals(id, ignoreCase = true) }
    }
}

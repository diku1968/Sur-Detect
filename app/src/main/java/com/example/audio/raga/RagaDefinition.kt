package com.example.audio.raga

data class RagaDefinition(
    val id: String,
    val name: String,
    val alternativeNames: List<String>,
    val thaat: String,
    val jati: String,
    val aroha: List<String>,
    val avaroha: List<String>,
    val vadi: String,
    val samvadi: String,
    val pakad: List<List<String>>,
    val varjyaSwaras: List<String>,
    val characteristicPhrases: List<String>,
    val ornamentGuidance: String,
    val description: String,
    val sourceReference: String,
    val versionId: String = "standard_v1"
)

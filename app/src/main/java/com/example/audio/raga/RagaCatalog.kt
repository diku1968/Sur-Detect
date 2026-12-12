package com.example.audio.raga

object RagaCatalog {
    val ragaList = listOf(
        RagaDefinition(
            id = "yaman",
            name = "Raag Yaman",
            alternativeNames = listOf("Iman", "Yaman Kalyan"),
            thaat = "Kalyan",
            jati = "Sampurna-Sampurna",
            aroha = listOf("Ni(low)", "Re", "Ga", "Ma'", "Dha", "Ni", "Sa'"),
            avaroha = listOf("Sa'", "Ni", "Dha", "P", "Ma'", "Ga", "Re", "Sa"),
            vadi = "Ga",
            samvadi = "Ni",
            pakad = listOf(
                listOf("Ni(low)", "Re", "Ga"),
                listOf("Ma'", "Ga", "Re", "Sa"),
                listOf("Ni(low)", "Re", "Dha(low)", "Ni(low)", "Sa")
            ),
            varjyaSwaras = listOf("Ma (Shuddha) in Aroha"),
            characteristicPhrases = listOf("Ni(low) Re Ga, Ma' Ga Re Sa", "P Ma' Dha Ni Sa'"),
            ornamentGuidance = "Emphasis on Meend between Ni and Ga, delicate Nyas on Re and Ga.",
            description = "A majestic evening melody evoking tranquility and devotion, featuring Tivra Madhyam.",
            sourceReference = "Hindustani Classical Tradition (Bhatkhande Sangeet Shastra)",
            versionId = "standard_v1"
        ),
        RagaDefinition(
            id = "bhairav",
            name = "Raag Bhairav",
            alternativeNames = listOf("Bhairavo"),
            thaat = "Bhairav",
            jati = "Sampurna-Sampurna",
            aroha = listOf("Sa", "re(k)", "Ga", "Ma", "Pa", "dha(k)", "Ni", "Sa'"),
            avaroha = listOf("Sa'", "Ni", "dha(k)", "Pa", "Ma", "Ga", "re(k)", "Sa"),
            vadi = "dha(k)",
            samvadi = "re(k)",
            pakad = listOf(
                listOf("re(k)", "Ga", "Ma", "Pa"),
                listOf("dha(k)", "Pa", "Ma", "Ga", "re(k)", "Sa"),
                listOf("Sa", "re(k)", "Ga", "re(k)", "Sa")
            ),
            varjyaSwaras = emptyList(),
            characteristicPhrases = listOf("re(k) Ga Ma Pa, dha(k) Pa", "Ga re(k) Sa"),
            ornamentGuidance = "Gamak and heavy Andolan on Komal Re and Komal Dha.",
            description = "A profound morning melody evoking seriousness, grandeur, and spiritual awakening.",
            sourceReference = "Hindustani Classical Tradition",
            versionId = "standard_v1"
        ),
        RagaDefinition(
            id = "bhupali",
            name = "Raag Bhupali",
            alternativeNames = listOf("Bhopali"),
            thaat = "Kalyan",
            jati = "Audava-Audava",
            aroha = listOf("Sa", "Re", "Ga", "Pa", "Dha", "Sa'"),
            avaroha = listOf("Sa'", "Dha", "Pa", "Ga", "Re", "Sa"),
            vadi = "Ga",
            samvadi = "Dha",
            pakad = listOf(
                listOf("Ga", "Re", "Pa", "Ga"),
                listOf("Dha", "Pa", "Ga", "Re", "Sa"),
                listOf("Sa", "Re", "Ga", "Dha", "Pa")
            ),
            varjyaSwaras = listOf("Ma", "Ni"),
            characteristicPhrases = listOf("Ga Re Pa Ga", "Dha Pa Ga Re Sa"),
            ornamentGuidance = "Smooth sustained notes with gentle Meend and stable Nyas.",
            description = "A serene pentatonic evening melody focused on sweet simplicity and devotional peace.",
            sourceReference = "Hindustani Classical Tradition",
            versionId = "standard_v1"
        ),
        RagaDefinition(
            id = "kafi",
            name = "Raag Kafi",
            alternativeNames = listOf("Kaafi"),
            thaat = "Kafi",
            jati = "Sampurna-Sampurna",
            aroha = listOf("Sa", "Re", "ga(k)", "Ma", "Pa", "Dha", "ni(k)", "Sa'"),
            avaroha = listOf("Sa'", "ni(k)", "Dha", "Pa", "Ma", "ga(k)", "Re", "Sa"),
            vadi = "Pa",
            samvadi = "Sa",
            pakad = listOf(
                listOf("Sa", "Re", "ga(k)", "ga(k)", "Ma", "Pa"),
                listOf("Ma", "Pa", "Dha", "ni(k)", "Dha", "Pa"),
                listOf("ga(k)", "Ma", "Re", "Sa")
            ),
            varjyaSwaras = emptyList(),
            characteristicPhrases = listOf("Sa Re ga(k) ga(k) Ma Pa", "ni(k) Dha Pa"),
            ornamentGuidance = "Folk-influenced phrasing with gentle oscillating gamaks on Komal Gandhar and Komal Nishad.",
            description = "A lively seasonal melody traditionally associated with spring and joyful romance (Holi songs).",
            sourceReference = "Hindustani Classical Tradition",
            versionId = "standard_v1"
        ),
        RagaDefinition(
            id = "bageshri",
            name = "Raag Bageshri",
            alternativeNames = listOf("Bageshwari"),
            thaat = "Kafi",
            jati = "Audava-Sampurna",
            aroha = listOf("Sa", "ga(k)", "Ma", "Dha", "ni(k)", "Sa'"),
            avaroha = listOf("Sa'", "ni(k)", "Dha", "Ma", "ga(k)", "Re", "Sa"),
            vadi = "Ma",
            samvadi = "Sa",
            pakad = listOf(
                listOf("Ni(low)", "Sa", "ga(k)", "Ma", "Dha", "Ma"),
                listOf("ga(k)", "Ma", "Re", "Sa"),
                listOf("Dha", "ni(k)", "Dha", "Ma", "ga(k)")
            ),
            varjyaSwaras = listOf("Re and Pa omitted in Aroha"),
            characteristicPhrases = listOf("Ni(low) Sa ga(k) Ma", "Dha ni(k) Dha Ma ga(k) Re Sa"),
            ornamentGuidance = "Meend-heavy sliding between Komal Gandhar and Madhyam.",
            description = "A late-night melody of deep longing, introspection, and romantic yearning.",
            sourceReference = "Hindustani Classical Tradition",
            versionId = "standard_v1"
        ),
        RagaDefinition(
            id = "darbari_kanada",
            name = "Raag Darbari Kanada",
            alternativeNames = listOf("Darbari"),
            thaat = "Asavari",
            jati = "Shadava-Sampurna",
            aroha = listOf("Sa", "Re", "ga(k)", "Ma", "Pa", "dha(k)(flat)", "ni(k)", "Sa'"), // Note: specific gamak usage on ga and dha
            avaroha = listOf("Sa'", "ni(k)", "dha(k)", "Pa", "Ma", "ga(k)", "Re", "Sa"),
            vadi = "Pa",
            samvadi = "Sa",
            pakad = listOf(
                listOf("Ma", "Pa", "dha(k)", "Pa", "Ma", "ga(k)", "re(k)/Re", "Sa"),
                listOf("Ni(low)", "Sa", "Re", "ga(k)", "Ma", "Pa"),
                listOf("ga(k)", "Ma", "Re", "Sa")
            ),
            varjyaSwaras = listOf("Dha omitted in direct Aroha"),
            characteristicPhrases = listOf("Ma Pa dha(k) Pa", "ga(k) Ma Re Sa"),
            ornamentGuidance = "Heavy, slow Gamak and deep Andolan (oscillation) on Komal Gandhar, Komal Dha, and Rishabh.",
            description = "A majestic, grave midnight melody originated in the court of Emperor Akbar, conveying grandeur and pathos.",
            sourceReference = "Hindustani Classical Tradition (Miyan Tansen lineage)",
            versionId = "standard_v1"
        )
    )

    fun getRaga(id: String): RagaDefinition? {
        return ragaList.find { it.id.equals(id, ignoreCase = true) }
    }
}

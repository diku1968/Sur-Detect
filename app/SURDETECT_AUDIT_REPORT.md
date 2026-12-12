# SurDetect – Comprehensive Project & Architecture Audit Report

**Date:** December 11, 2026  
**Application Name:** SurDetect – AI Music Learning & Pitch Detection  
**Package Name:** `com.aistudio.surdetect.musicx`  
**Architecture:** MVVM + Clean Architecture + Jetpack Compose + Room Database + Firebase AI Logic  

---

## 1. Executive Summary & Scope

SurDetect is a professional, production-ready Android music-learning application designed for Hindustani Classical (Swaras, Alankars, Ragas, Tanpura drone synthesis), Western Music (Scales, Intervals, Chromatic intonation), Song Practice, Real-Time Pitch Detection, and advanced **AI Song Analysis & Sur Correction**.

This audit report details the complete software architecture, database schema, audio processing pipelines, AI integrations, and newly added modules.

---

## 2. Technology Stack & Dependencies

- **Platform:** Native Android (minSdk 24, targetSdk 36)
- **Language:** Kotlin 100%
- **UI Framework:** Jetpack Compose & Material Design 3 (M3)
- **Navigation:** Jetpack Navigation Compose with type-safe routing
- **Local Persistence:** Jetpack Room (SQLite) with KSP
- **Async Processing:** Kotlin Coroutines & Flow (`StateFlow`, `collectAsStateWithLifecycle`)
- **Audio I/O & DSP:** Android `AudioRecord` (mic capture), `AudioTrack` (Tanpura drone synthesis), Autocorrelation pitch estimation
- **Cloud & AI:** Firebase BoM, Firebase App Check (Debug + reCAPTCHA Enterprise), Firebase AI Logic (`Firebase.ai` using `gemini-4-hydrogen` & `gemini-3.5-flash-lite` with automatic failover)

---

## 3. Database Schema (Jetpack Room)

SurDetect uses SQLite via Jetpack Room for efficient device-local storage of user profiles, practice history, and song analysis reports.

### Entities:
1. **`user_profile` (`UserProfileEntity`)**:
   - `id`: Primary Key (Int = 1)
   - `name`: Sadhak Name
   - `experienceLevel`: Beginner / Intermediate / Advanced
   - `preferredTonic`: Root Sa tonic (C, C#, D, D#, E, F, F#, G, G#, A, Bb, B)
   - `preferredCategory`: Default music category
   - `email`: User contact

2. **`practice_records` (`PracticeRecordEntity`)**:
   - `id`: Primary Key (Long, autoGenerate)
   - `title`: Exercise or song title
   - `category`: Indian Classical / Western / Bollywood Song
   - `accuracyScore`: Float (0.0 to 100.0)
   - `weakSwaras`: Comma-separated weak notes (e.g. `"Ga, Ni"`)
   - `timestamp`: Epoch milliseconds

3. **`song_analyses` (`SongAnalysisEntity`)**:
   - `id`: Primary Key (Long, autoGenerate)
   - `fileName`: Uploaded audio file name
   - `uriString`: SAF document URI string
   - `overallAccuracy`: Float score
   - `summaryReport`: AI / DSP analysis summary
   - `timestamp`: Epoch milliseconds

---

## 4. Core Modules & Component Architecture

### A. Real-Time Sur Detection & Audio Engine
- **`AudioPitchAnalyzer`**: Captures live microphone input via `AudioRecord` (44100Hz mono PCM), computes RMS amplitude and autocorrelation pitch estimation, and maps frequency to Western notes (C4, A4, etc.), Indian Swaras (Sa, re, Re, ga, Ga, Ma, Pa, Dha, Ni), cents deviation (-50c to +50c), and pitch status (`FLAT`, `CORRECT`, `SHARP`, `SILENT`).
- **`TanpuraSynth`**: Synthesizes continuous Indian Classical drone reference sound (`Pa - Sa - Sa` or `Ma - Sa - Sa`) using `AudioTrack` and harmonic sine wave generation with exponential decay envelopes.

### B. Learning Modules
- **Indian Classical**: Sa Re Ga Ma, Alankars, Aroha/Avaroha, Raag Yaman, Raag Bhairav.
- **Western Music**: C Major Scale, A Natural Minor Scale, Chromatic Scale, Interval Training.
- **Bollywood & Song Practice**: Song-based practice with scale selection, lyrics display, and accuracy scoring.

### C. AI Riyaz Teacher (Firebase AI Logic)
- Powered by `Firebase.ai.generativeModel("gemini-4-hydrogen")` with `ThinkingLevel.LOW` and automatic failover to `gemini-3.5-flash-lite`.
- Analyzes student practice accuracy and weak Swaras, generating personalized corrective vocal warm-ups and 15-minute daily Riyaz plans.

### D. My Song Analysis & AI Sur Repair Module (New)
- **Audio Upload (SAF)**: Secure file picker (`ActivityResultContracts.OpenDocument`) supporting MP3, WAV, M4A, AAC, and FLAC.
- **Detailed Sur Report**: Interactive timeline deviation table showing timestamp, detected note, expected note, cents difference, and classification (`Correct`, `Flat`, `Sharp`). Tapping an issue reveals practice tips and audio segment playback.
- **AI Sur Repair**: Auto & manual correction modes with selectable strength (`Natural`, `Medium`, `Strong`), formant preservation, and WAV audio export.

---

## 5. Complete File Tree Inventory

```
/
├── .env.example
├── .gitignore
├── metadata.json
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── SURDETECT_AUDIT_REPORT.md
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/
        │   │   ├── MainActivity.kt
        │   │   ├── ai/
        │   │   │   └── AiRiyazViewModel.kt
        │   │   ├── audio/
        │   │   │   ├── AudioPitchAnalyzer.kt
        │   │   │   └── TanpuraSynth.kt
        │   │   ├── data/
        │   │   │   ├── local/
        │   │   │   │   ├── SurDetectDao.kt
        │   │   │   │   └── SurDetectDatabase.kt
        │   │   │   ├── model/
        │   │   │   │   ├── PracticeRecordEntity.kt
        │   │   │   │   ├── SongAnalysisEntity.kt
        │   │   │   │   └── UserProfileEntity.kt
        │   │   │   └── repository/
        │   │   │       └── SurDetectRepository.kt
        │   │   └── ui/
        │   │       ├── screens/
        │   │       │   ├── AiTeacherScreen.kt
        │   │       │   ├── ClassicalPracticeScreen.kt
        │   │       │   ├── DetailedReportScreen.kt
        │   │       │   ├── HomeScreen.kt
        │   │       │   ├── PitchDetectorScreen.kt
        │   │       │   ├── ProfileScreen.kt
        │   │       │   ├── SongAnalysisScreen.kt
        │   │       │   ├── SongPracticeScreen.kt
        │   │       │   ├── SurRepairScreen.kt
        │   │       │   └── WesternPracticeScreen.kt
        │   │       ├── theme/
        │   │       │   ├── Color.kt
        │   │       │   ├── Theme.kt
        │   │       │   └── Type.kt
        │   │       └── viewmodel/
        │   │           ├── SongAnalysisViewModel.kt
        │   │           └── SurDetectViewModel.kt
        │   └── res/
        │       ├── drawable/
        │       ├── mipmap/
        │       └── values/
        │           ├── colors.xml
        │           ├── strings.xml
        │           └── themes.xml
        └── test/
            └── java/com/example/ExampleRobolectricTest.kt
```

---

## 6. Verification & Build Status

- **Compilation**: Successfully compiled and verified with Gradle (`./gradlew assembleDebug`).
- **App Check & Security**: Configured with App Check Debug and reCAPTCHA Enterprise fallback.
- **Privacy & Performance**: All audio analyses run on background dispatchers; local database migrations are version-safe.

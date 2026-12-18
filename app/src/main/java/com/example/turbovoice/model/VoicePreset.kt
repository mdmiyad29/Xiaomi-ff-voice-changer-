package com.example.turbovoice.model

enum class VoicePreset(
    val id: String,
    val displayName: String,
    val shortName: String,
    val defaultPitch: Float,
    val defaultFreqHz: Int,
    val isRobot: Boolean = false,
    val isEcho: Boolean = false
) {
    NORMAL(
        id = "normal",
        displayName = "Normal",
        shortName = "Normal",
        defaultPitch = 1.00f,
        defaultFreqHz = 1800
    ),
    GIRL(
        id = "girl",
        displayName = "Girl / Sweet",
        shortName = "Girl",
        defaultPitch = 1.28f,
        defaultFreqHz = 2900
    ),
    DEEP(
        id = "deep",
        displayName = "Deep / Monster",
        shortName = "Deep",
        defaultPitch = 0.72f,
        defaultFreqHz = 650
    ),
    ROBOT(
        id = "robot",
        displayName = "Robot / Sci-Fi",
        shortName = "Robot",
        defaultPitch = 0.92f,
        defaultFreqHz = 1100,
        isRobot = true
    ),
    CHIPMUNK(
        id = "chipmunk",
        displayName = "Kid / Chipmunk",
        shortName = "Kid",
        defaultPitch = 1.42f,
        defaultFreqHz = 3600
    ),
    ECHO(
        id = "echo",
        displayName = "Hall Echo",
        shortName = "Echo",
        defaultPitch = 1.05f,
        defaultFreqHz = 2200,
        isEcho = true
    )
}

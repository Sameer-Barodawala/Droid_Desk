package com.example.drioddesk.voice.models

data class VoiceSettings(
    var enabled: Boolean = true,
    var pitch: Float = 1.0f,
    var speed: Float = 1.0f,
    var accent: String = "US"
)

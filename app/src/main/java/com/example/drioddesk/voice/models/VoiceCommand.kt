package com.example.drioddesk.voice.models

data class VoiceCommand(
    val rawText: String,
    val intentMatched: Boolean = false,
    val commandType: String = "unknown"
)

package com.example.drioddesk.ai.models

/**
 * Represents a single conversation turn between user and pet
 */
data class Conversation(
    val id: String = System.currentTimeMillis().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val userMessage: String,
    val petResponse: String,
    val intentType: String? = null,
    val wasSuccessful: Boolean = true
)
package com.example.drioddesk.ai.models

/**
 * User's intent parsed from their message
 * Represents what the user wants the pet to do
 */
data class UserIntent(
    val type: IntentType,                           // What kind of action
    val confidence: Float,                          // Confidence score (0.0 to 1.0)
    val entities: Map<String, String> = emptyMap(), // Extracted parameters
    val requiresAction: Boolean = false             // Does this need task execution?
)
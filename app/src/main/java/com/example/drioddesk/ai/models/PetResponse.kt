package com.example.drioddesk.ai.models

/**
 * Pet's response to user
 * Contains what the pet says and what actions it wants the UI to perform
 */
data class PetResponse(
    val message: String,                        // What the pet says
    val mood: String = "happy",                 // Pet's emotional state
    val action: String? = null,                 // UI action to trigger (optional)
    val data: Map<String, Any>? = null         // Additional data for the action
) {
    companion object {
        // Mood constants
        const val MOOD_HAPPY = "happy"
        const val MOOD_SAD = "sad"
        const val MOOD_ALERT = "alert"
        const val MOOD_WORKING = "working"
        const val MOOD_CONFUSED = "confused"
        const val MOOD_SLEEPY = "sleepy"
        const val MOOD_EXCITED = "excited"

        // Action constants
        const val ACTION_SHOW_EMAILS = "show_email_summary"
        const val ACTION_SHOW_SECURITY = "show_security_report"
        const val ACTION_SHOW_STORAGE = "show_cleanup_options"
        const val ACTION_SHOW_STATUS = "show_system_report"
    }
}
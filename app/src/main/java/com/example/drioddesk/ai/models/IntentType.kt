package com.example.drioddesk.ai.models

/**
 * Types of intents the pet can understand
 * Each represents a different type of user request
 */
enum class IntentType {
    CHECK_EMAILS,      // User wants to see/check emails
    SCAN_SECURITY,     // User wants security scan
    CLEAN_STORAGE,     // User wants to free up space
    SYSTEM_STATUS,     // User wants overall system health
    HELP,              // User needs help/guidance
    CHAT,              // Casual conversation
    UNKNOWN;           // Couldn't determine intent

    /**
     * Does this intent require executing a task?
     */
    fun needsExecution(): Boolean {
        return when (this) {
            CHECK_EMAILS, SCAN_SECURITY, CLEAN_STORAGE, SYSTEM_STATUS -> true
            HELP, CHAT, UNKNOWN -> false
        }
    }

    /**
     * Get friendly name for UI display
     */
    fun getDisplayName(): String {
        return when (this) {
            CHECK_EMAILS -> "Email Check"
            SCAN_SECURITY -> "Security Scan"
            CLEAN_STORAGE -> "Storage Cleanup"
            SYSTEM_STATUS -> "System Status"
            HELP -> "Help & Guide"
            CHAT -> "Chat"
            UNKNOWN -> "Unknown"
        }
    }
}
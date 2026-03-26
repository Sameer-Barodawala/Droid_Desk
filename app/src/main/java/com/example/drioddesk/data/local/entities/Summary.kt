package com.example.drioddesk.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "summaries")
@TypeConverters(Converters::class)
data class Summary(
    @PrimaryKey(autoGenerate = true)
    val summaryId: Long = 0,

    val userId: String,

    val type: String, // "email", "document", "article"

    // Email-specific fields
    val emailId: String? = null,
    val emailSubject: String? = null,
    val emailSender: String? = null,

    // General fields
    val sourceTitle: String? = null, // For non-email content
    val sourceContent: String? = null, // Original content (can be null if too large)

    val summaryText: String, // The generated summary

    val importance: String, // "high", "medium", "low"

    val category: String? = null, // "work", "personal", "spam", etc.

    val keywords: List<String> = emptyList(), // Key topics/keywords

    val sentiment: String? = null, // "positive", "neutral", "negative"

    val actionRequired: Boolean = false, // Does this need user action?

    // Deadline fields
    val hasDeadline: Boolean = false,
    val deadlineDate: Long? = null,

    val isRead: Boolean = false,

    val isFavorite: Boolean = false,

    val createdAt: Long = System.currentTimeMillis(),

    val expiresAt: Long? = null // Optional expiration timestamp
) {
    // Helper function to get importance color
    fun getImportanceColor(): String = when (importance) {
        "high" -> "#F44336" // Red
        "medium" -> "#FF9800" // Orange
        else -> "#4CAF50" // Green
    }

    // Helper function to get importance icon
    fun getImportanceIcon(): String = when (importance) {
        "high" -> "⚠️"
        "medium" -> "⚡"
        else -> "ℹ️"
    }

    // Helper function to format timestamp
    fun getFormattedTime(): String {
        val now = System.currentTimeMillis()
        val diff = now - createdAt
        val minutes = diff / (60 * 1000)
        val hours = diff / (60 * 60 * 1000)
        val days = diff / (24 * 60 * 60 * 1000)

        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "$hours hour${if (hours > 1) "s" else ""} ago"
            else -> "$days day${if (days > 1) "s" else ""} ago"
        }
    }

    // Check if summary is expired
    fun isExpired(): Boolean {
        return expiresAt != null && System.currentTimeMillis() > expiresAt
    }

    // Get formatted keywords
    fun getFormattedKeywords(): String = keywords.joinToString(", ")

    // Get sentiment emoji
    fun getSentimentEmoji(): String = when (sentiment) {
        "positive" -> "😊"
        "negative" -> "😞"
        else -> "😐"
    }

    // Get type display name
    fun getTypeDisplayName(): String = when (type) {
        "email" -> "Email"
        "document" -> "Document"
        "article" -> "Article"
        else -> "Unknown"
    }

    // Get short summary (first 100 characters)
    fun getShortSummary(): String {
        return if (summaryText.length > 100) {
            summaryText.substring(0, 97) + "..."
        } else {
            summaryText
        }
    }

    // Get formatted deadline
    fun getFormattedDeadline(): String? {
        if (!hasDeadline || deadlineDate == null) return null

        val now = System.currentTimeMillis()
        val diff = deadlineDate - now
        val days = diff / (24 * 60 * 60 * 1000)

        return when {
            days < 0 -> "Overdue"
            days == 0L -> "Today"
            days == 1L -> "Tomorrow"
            days < 7 -> "In $days days"
            else -> "In ${days / 7} weeks"
        }
    }

    // Check if email
    fun isEmail(): Boolean = type == "email"
}
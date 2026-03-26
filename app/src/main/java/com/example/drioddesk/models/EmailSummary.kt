package com.example.drioddesk.models

data class EmailSummary(
    val subject: String,
    val sender: String,
    val summaryText: String,
    val importance: String, // "high", "medium", "low"
    val hasDeadline: Boolean,
    val sentiment: String = "neutral",
    val deadlineDate: Long? = null,
    val actionItems: List<String> = emptyList(),
    val extractedDates: List<String> = emptyList()
) {
    // Convert to database entity
    fun toEntity(userId: String, emailId: String? = null) =
        com.example.drioddesk.data.local.entities.Summary(
            userId = userId,
            type = "email", // ← Added this required parameter
            emailId = emailId,
            emailSubject = subject,
            emailSender = sender,
            summaryText = summaryText,
            importance = importance,
            hasDeadline = hasDeadline,
            deadlineDate = deadlineDate,
            isRead = false,
            createdAt = System.currentTimeMillis()
        )

    // Get importance icon
    fun getImportanceIcon(): String = when (importance) {
        "high" -> "🔴"
        "medium" -> "🟡"
        else -> "🟢"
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

    // Get action items as formatted string
    fun getFormattedActionItems(): String {
        return if (actionItems.isEmpty()) {
            "No action items"
        } else {
            actionItems.joinToString("\n• ", "• ")
        }
    }

    // Check if urgent (deadline within 24 hours)
    fun isUrgent(): Boolean {
        if (!hasDeadline || deadlineDate == null) return false
        val now = System.currentTimeMillis()
        val diff = deadlineDate - now
        val hours = diff / (60 * 60 * 1000)
        return hours in 0..24
    }
}
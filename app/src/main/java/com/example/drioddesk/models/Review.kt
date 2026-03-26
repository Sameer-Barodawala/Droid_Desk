package com.example.drioddesk.models

data class Review(
    val id: Long = 0,
    val userId: String = "",
    val updateVersion: String,
    val rating: Float, // 1.0 to 5.0
    val comment: String,
    val deviceModel: String,
    val androidVersion: String,
    val submittedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    // Validate rating
    fun isValidRating(): Boolean = rating in 1.0..5.0

    // Get rating emoji
    fun getRatingEmoji(): String = when {
        rating >= 4.5 -> "😍"
        rating >= 4.0 -> "😊"
        rating >= 3.0 -> "🙂"
        rating >= 2.0 -> "😐"
        else -> "😞"
    }

    // Get rating description
    fun getRatingDescription(): String = when {
        rating >= 4.5 -> "Excellent"
        rating >= 4.0 -> "Good"
        rating >= 3.0 -> "Average"
        rating >= 2.0 -> "Below Average"
        else -> "Poor"
    }

    // Format timestamp
    fun getFormattedDate(): String {
        val date = java.util.Date(submittedAt)
        val format = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        return format.format(date)
    }

    // Check if comment is helpful
    fun hasDetailedComment(): Boolean = comment.length >= 20

    // Convert to map for Firebase
    fun toMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "updateVersion" to updateVersion,
        "rating" to rating,
        "comment" to comment,
        "deviceModel" to deviceModel,
        "androidVersion" to androidVersion,
        "submittedAt" to submittedAt,
        "isSynced" to isSynced
    )

    // Check if positive review
    fun isPositive(): Boolean = rating >= 4.0f

    // Check if needs improvement
    fun needsImprovement(): Boolean = rating <= 2.0f

    // Get sentiment
    fun getSentiment(): String = when {
        rating >= 4.0f -> "positive"
        rating >= 3.0f -> "neutral"
        else -> "negative"
    }

    companion object {
        // Create from Firebase map
        fun fromMap(map: Map<String, Any>): Review {
            return Review(
                id = (map["id"] as? Long) ?: 0,
                userId = map["userId"] as? String ?: "",
                updateVersion = map["updateVersion"] as? String ?: "",
                rating = ((map["rating"] as? Number)?.toFloat()) ?: 0f,
                comment = map["comment"] as? String ?: "",
                deviceModel = map["deviceModel"] as? String ?: "",
                androidVersion = map["androidVersion"] as? String ?: "",
                submittedAt = (map["submittedAt"] as? Long) ?: System.currentTimeMillis(),
                isSynced = (map["isSynced"] as? Boolean) ?: false
            )
        }
    }
}
package com.example.drioddesk.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_logs")
data class ScanLog(
    @PrimaryKey(autoGenerate = true)
    val scanId: Long = 0,

    val userId: String,

    val scanType: String, // "app", "file", "storage"

    val targetName: String, // App name, file name, or "Storage Analysis"

    val riskLevel: String, // "low", "medium", "high"

    val details: String?, // Additional details about the scan

    val action: String?, // Action taken (e.g., "uninstalled", "deleted", "ignored")

    val scannedAt: Long = System.currentTimeMillis()
) {
    // Helper function to get risk color
    fun getRiskColor(): String = when (riskLevel) {
        "high" -> "#F44336" // Red
        "medium" -> "#FF9800" // Orange
        else -> "#4CAF50" // Green
    }

    // Helper function to get risk icon
    fun getRiskIcon(): String = when (riskLevel) {
        "high" -> "🔴"
        "medium" -> "🟡"
        else -> "🟢"
    }

    // Helper function to format timestamp
    fun getFormattedTime(): String {
        val now = System.currentTimeMillis()
        val diff = now - scannedAt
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

    // Check if action was taken
    fun hasAction(): Boolean = !action.isNullOrEmpty()

    // Get scan type display name
    fun getScanTypeDisplayName(): String = when (scanType) {
        "app" -> "App Scan"
        "file" -> "File Scan"
        "storage" -> "Storage Scan"
        else -> "Unknown Scan"
    }
}
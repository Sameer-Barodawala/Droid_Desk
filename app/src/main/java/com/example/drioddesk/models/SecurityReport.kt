package com.example.drioddesk.models

data class SecurityReport(
    val appName: String,
    val packageName: String,
    val riskLevel: String, // "low", "medium", "high"
    val riskyPermissions: List<String>,
    val totalPermissions: Int,
    val recommendations: List<String>,
    val isSystemApp: Boolean
) {
    // Convert to database entity
    fun toScanLog(userId: String) =
        com.example.drioddesk.data.local.entities.ScanLog(
            userId = userId,
            scanType = "app",
            targetName = appName,
            riskLevel = riskLevel,
            details = "Permissions: ${riskyPermissions.joinToString(", ")}",
            action = null,
            scannedAt = System.currentTimeMillis()
        )

    // Get risk icon
    fun getRiskIcon(): String = when (riskLevel) {
        "high" -> "🔴"
        "medium" -> "🟡"
        else -> "🟢"
    }

    // Get risk color (for UI)
    fun getRiskColor(): String = when (riskLevel) {
        "high" -> "#F44336" // Red
        "medium" -> "#FF9800" // Orange
        else -> "#4CAF50" // Green
    }

    // Get short description
    fun getShortDescription(): String = when (riskLevel) {
        "high" -> "High risk - Review immediately"
        "medium" -> "Medium risk - Monitor carefully"
        else -> "Low risk - Safe to use"
    }

    // Check if app should be reviewed
    fun shouldReview(): Boolean = riskLevel == "high" || riskyPermissions.size >= 3
}
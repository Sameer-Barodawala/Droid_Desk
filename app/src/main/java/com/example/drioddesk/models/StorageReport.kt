package com.example.drioddesk.models

data class StorageReport(
    val totalSpace: Long,
    val usedSpace: Long,
    val freeSpace: Long,
    val usagePercentage: Float,
    val storageStatus: String, // "Healthy", "Warning", "Critical"
    val largeFiles: List<Pair<String, Long>>,
    val duplicateFiles: List<List<String>>,
    val unusedApps: List<String>,
    val recommendations: List<String>
) {
    // Format bytes to readable format
    fun formatSize(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0

        return when {
            gb >= 1 -> String.format("%.2f GB", gb)
            mb >= 1 -> String.format("%.2f MB", mb)
            kb >= 1 -> String.format("%.2f KB", kb)
            else -> "$bytes B"
        }
    }

    // Get formatted total space
    fun getFormattedTotalSpace(): String = formatSize(totalSpace)

    // Get formatted used space
    fun getFormattedUsedSpace(): String = formatSize(usedSpace)

    // Get formatted free space
    fun getFormattedFreeSpace(): String = formatSize(freeSpace)

    // Get usage percentage as string
    fun getUsagePercentageString(): String = String.format("%.1f%%", usagePercentage * 100)

    // Get status icon
    fun getStatusIcon(): String = when (storageStatus) {
        "Critical" -> "🔴"
        "Warning" -> "🟡"
        else -> "🟢"
    }

    // Get status color
    fun getStatusColor(): String = when (storageStatus) {
        "Critical" -> "#F44336" // Red
        "Warning" -> "#FF9800" // Orange
        else -> "#4CAF50" // Green
    }

    // Calculate potential space to free
    fun getPotentialSpaceToFree(): Long {
        val largeFilesSize = largeFiles.sumOf { it.second }
        val duplicatesSize = duplicateFiles.sumOf { group ->
            // Calculate size of duplicates (keep one, delete others)
            // This is approximate - would need actual file sizes
            (group.size - 1) * 10L * 1024 * 1024 // Assume 10MB per duplicate
        }
        return largeFilesSize + duplicatesSize
    }

    // Get formatted potential space
    fun getFormattedPotentialSpace(): String = formatSize(getPotentialSpaceToFree())

    // Check if action is needed
    fun needsAction(): Boolean = storageStatus != "Healthy"

    // Get priority action
    fun getPriorityAction(): String? = when {
        storageStatus == "Critical" -> "Delete large files immediately"
        storageStatus == "Warning" -> "Consider cleaning up storage"
        largeFiles.size > 5 -> "Review large files"
        duplicateFiles.size > 3 -> "Remove duplicate files"
        unusedApps.size > 3 -> "Uninstall unused apps"
        else -> null
    }
}
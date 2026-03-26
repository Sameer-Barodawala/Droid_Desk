package com.example.drioddesk.utils.analyzers

import android.content.Context
import android.os.Environment
import android.os.StatFs
import com.example.drioddesk.models.StorageReport
import com.example.drioddesk.utils.helpers.Constants
import java.io.File

class StorageAnalyzer(private val context: Context) {

    /**
     * Get basic storage information
     */
    fun getStorageInfo(): StorageReport {
        val stat = StatFs(Environment.getDataDirectory().path)
        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availableBlocks = stat.availableBlocksLong

        val totalSpace = totalBlocks * blockSize
        val freeSpace = availableBlocks * blockSize
        val usedSpace = totalSpace - freeSpace
        val usagePercentage = usedSpace.toFloat() / totalSpace.toFloat()

        val storageStatus = when {
            usagePercentage >= Constants.STORAGE_CRITICAL_THRESHOLD -> "Critical"
            usagePercentage >= Constants.STORAGE_WARNING_THRESHOLD -> "Warning"
            else -> "Healthy"
        }

        return StorageReport(
            totalSpace = totalSpace,
            usedSpace = usedSpace,
            freeSpace = freeSpace,
            usagePercentage = usagePercentage,
            storageStatus = storageStatus,
            largeFiles = emptyList(),
            duplicateFiles = emptyList(),
            unusedApps = emptyList(),
            recommendations = emptyList()
        )
    }

    /**
     * Find large files (over 100MB by default)
     */
    fun findLargeFiles(): List<Pair<String, Long>> {
        val largeFiles = mutableListOf<Pair<String, Long>>()

        try {
            // Scan external storage directories
            val directories = listOf(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            )

            val minSizeBytes = Constants.LARGE_FILE_SIZE_MB * 1024 * 1024 // Convert MB to bytes

            for (directory in directories) {
                if (directory.exists() && directory.isDirectory) {
                    scanDirectoryForLargeFiles(directory, largeFiles, minSizeBytes)
                }
            }

            // Sort by size (largest first) and limit to top 50
            return largeFiles.sortedByDescending { it.second }.take(50)

        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }
    }

    /**
     * Recursively scan directory for large files
     */
    private fun scanDirectoryForLargeFiles(
        directory: File,
        largeFiles: MutableList<Pair<String, Long>>,
        minSize: Int,
        maxDepth: Int = 3,
        currentDepth: Int = 0
    ) {
        if (currentDepth >= maxDepth) return

        try {
            val files = directory.listFiles() ?: return

            for (file in files) {
                try {
                    if (file.isDirectory) {
                        scanDirectoryForLargeFiles(file, largeFiles, minSize, maxDepth, currentDepth + 1)
                    } else if (file.isFile && file.length() >= minSize) {
                        largeFiles.add(Pair(file.absolutePath, file.length()))
                    }
                } catch (e: Exception) {
                    // Skip files we can't access
                    continue
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Find duplicate files (simplified - based on file size and name)
     */
    fun findDuplicateFiles(): List<List<String>> {
        val duplicates = mutableListOf<List<String>>()

        try {
            val fileMap = mutableMapOf<String, MutableList<String>>()

            // Scan common directories
            val directories = listOf(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            )

            for (directory in directories) {
                if (directory.exists() && directory.isDirectory) {
                    scanForDuplicates(directory, fileMap)
                }
            }

            // Find groups with duplicates
            for (entry in fileMap) {
                if (entry.value.size > 1) {
                    duplicates.add(entry.value)
                }
            }

            return duplicates.take(20) // Limit to 20 groups

        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }
    }

    /**
     * Scan directory for potential duplicates
     */
    private fun scanForDuplicates(
        directory: File,
        fileMap: MutableMap<String, MutableList<String>>,
        maxDepth: Int = 2,
        currentDepth: Int = 0
    ) {
        if (currentDepth >= maxDepth) return

        try {
            val files = directory.listFiles() ?: return

            for (file in files) {
                try {
                    if (file.isDirectory) {
                        scanForDuplicates(file, fileMap, maxDepth, currentDepth + 1)
                    } else if (file.isFile) {
                        // Use file name + size as simple duplicate detection
                        val key = "${file.name}_${file.length()}"
                        fileMap.getOrPut(key) { mutableListOf() }.add(file.absolutePath)
                    }
                } catch (e: Exception) {
                    continue
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Get list of unused apps (mock implementation)
     * In a real implementation, this would check app usage stats
     */
    fun getUnusedApps(): List<String> {
        try {
            // Mock implementation - returns empty list
            // Real implementation would require PACKAGE_USAGE_STATS permission
            // and query UsageStatsManager for apps not used in X days

            return emptyList()

            /* Real implementation would look like:
            val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val endTime = System.currentTimeMillis()
            val startTime = endTime - (30 * 24 * 60 * 60 * 1000L) // 30 days ago

            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startTime,
                endTime
            )

            val packageManager = context.packageManager
            val installedApps = packageManager.getInstalledApplications(0)
            val unusedApps = mutableListOf<String>()

            for (app in installedApps) {
                val packageName = app.packageName
                val hasUsage = stats.any { it.packageName == packageName && it.totalTimeInForeground > 0 }

                if (!hasUsage && !isSystemApp(app)) {
                    val appName = packageManager.getApplicationLabel(app).toString()
                    unusedApps.add(appName)
                }
            }

            return unusedApps
            */

        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }
    }

    /**
     * Get storage breakdown by category
     */
    fun getStorageBreakdown(): Map<String, Long> {
        val breakdown = mutableMapOf<String, Long>()

        try {
            val categories = mapOf(
                "Images" to Environment.DIRECTORY_PICTURES,
                "Videos" to Environment.DIRECTORY_MOVIES,
                "Downloads" to Environment.DIRECTORY_DOWNLOADS,
                "Documents" to Environment.DIRECTORY_DOCUMENTS,
                "Music" to Environment.DIRECTORY_MUSIC
            )

            for ((category, directory) in categories) {
                val dir = Environment.getExternalStoragePublicDirectory(directory)
                if (dir.exists()) {
                    breakdown[category] = calculateDirectorySize(dir)
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return breakdown
    }

    /**
     * Calculate total size of a directory
     */
    private fun calculateDirectorySize(directory: File): Long {
        var size = 0L

        try {
            val files = directory.listFiles() ?: return 0L

            for (file in files) {
                size += if (file.isDirectory) {
                    calculateDirectorySize(file)
                } else {
                    file.length()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return size
    }

    /**
     * Clear cache for all apps (requires system permissions)
     */
    fun clearAppCaches(): Long {
        // This would require system-level permissions
        // Return 0 for now as it's not implementable in user apps
        return 0L
    }
}
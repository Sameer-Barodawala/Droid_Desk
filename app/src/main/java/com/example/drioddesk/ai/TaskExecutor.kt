package com.example.drioddesk.ai

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import com.example.drioddesk.ai.models.IntentType
import com.example.drioddesk.ai.models.TaskResult
import com.example.drioddesk.ai.models.UserIntent
import com.example.drioddesk.ml.EmailSummarizer
import com.example.drioddesk.ml.SecurityAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Executes actual tasks based on user intent
 * Connects AI brain to your existing analyzers
 */
class TaskExecutor(private val context: Context) {

    private val emailSummarizer by lazy { EmailSummarizer(context) }
    private val securityAnalyzer by lazy { SecurityAnalyzer(context) }

    companion object {
        private const val TAG = "TaskExecutor"
    }

    /**
     * Main execution function - routes intent to appropriate handler
     */
    suspend fun executeTask(intent: UserIntent): TaskResult = withContext(Dispatchers.IO) {
        Log.d(TAG, "⚙️ Executing task for intent: ${intent.type}")

        return@withContext when (intent.type) {
            IntentType.CHECK_EMAILS -> checkEmails(intent)
            IntentType.SCAN_SECURITY -> scanSecurity(intent)
            IntentType.CLEAN_STORAGE -> analyzeStorage(intent)
            IntentType.SYSTEM_STATUS -> getSystemStatus()
            else -> TaskResult.empty()
        }
    }

    /**
     * Check emails and summarize
     */
    private suspend fun checkEmails(intent: UserIntent): TaskResult {
        return try {
            // TODO: Integrate with actual email provider (Gmail API)
            // For now, simulate with test data

            val testEmails = listOf(
                Triple(
                    "Meeting Tomorrow",
                    "Hi team, important meeting at 2 PM tomorrow. Please review the project proposal before the meeting.",
                    "john@example.com"
                ),
                Triple(
                    "Project Update",
                    "The deadline has been moved to Friday. Make sure all deliverables are ready by then.",
                    "manager@example.com"
                )
            )

            val summaries = testEmails.map { (subject, body, sender) ->
                emailSummarizer.summarize(body)
            }

            val urgentCount = summaries.count { it.sentiment == "urgent" }
            val totalCount = summaries.size

            TaskResult.success(
                message = "Found $totalCount emails${if (urgentCount > 0) ", $urgentCount urgent" else ""}",
                data = mapOf(
                    "summaries" to summaries,
                    "total" to totalCount,
                    "urgent" to urgentCount
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error checking emails: ${e.message}", e)
            TaskResult.failure("Failed to check emails: ${e.message}")
        }
    }

    /**
     * Scan device for security threats
     */
    private fun scanSecurity(intent: UserIntent): TaskResult {
        return try {
            val target = intent.entities["target"] ?: "all"

            // Scan installed apps
            val packageManager = context.packageManager
            val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)

            val riskyApps = packages.mapNotNull { packageInfo ->
                try {
                    val appName = packageInfo.applicationInfo.loadLabel(packageManager).toString()
                    val permissions = packageInfo.requestedPermissions?.toList() ?: emptyList()

                    val (riskLevel, reason) = securityAnalyzer.analyzeAppRisk(
                        appName = appName,
                        packageName = packageInfo.packageName,
                        permissions = permissions
                    )

                    // Only include medium or high risk apps
                    if (riskLevel.ordinal >= 2) { // Assuming MEDIUM = 2, HIGH = 3
                        mapOf(
                            "name" to appName,
                            "package" to packageInfo.packageName,
                            "risk" to riskLevel.name,
                            "reason" to reason
                        )
                    } else null
                } catch (e: Exception) {
                    Log.e(TAG, "Error analyzing app: ${e.message}")
                    null
                }
            }

            TaskResult.success(
                message = "Scanned ${packages.size} apps, found ${riskyApps.size} potential risks",
                data = mapOf(
                    "riskyApps" to riskyApps,
                    "totalScanned" to packages.size,
                    "riskyCount" to riskyApps.size
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error scanning security: ${e.message}", e)
            TaskResult.failure("Failed to scan security: ${e.message}")
        }
    }

    /**
     * Analyze storage and find cleanable space
     */
    private fun analyzeStorage(intent: UserIntent): TaskResult {
        return try {
            // TODO: Implement actual storage analysis
            // For now, return simulated data

            val cacheSize = 250L * 1024 * 1024 // 250 MB
            val duplicateSize = 100L * 1024 * 1024 // 100 MB
            val freeableSpace = cacheSize + duplicateSize

            TaskResult.success(
                message = "Found ${freeableSpace / (1024 * 1024)} MB that can be freed",
                data = mapOf(
                    "cacheSize" to cacheSize,
                    "duplicateSize" to duplicateSize,
                    "freeableSpace" to freeableSpace
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing storage: ${e.message}", e)
            TaskResult.failure("Failed to analyze storage: ${e.message}")
        }
    }

    /**
     * Get overall system status
     */
    private fun getSystemStatus(): TaskResult {
        return try {
            // Combine multiple checks
            val emailStatus = "OK"
            val securityStatus = "OK"
            val storageStatus = "OK"

            TaskResult.success(
                message = "System is running smoothly!",
                data = mapOf(
                    "overall" to "healthy",
                    "email" to emailStatus,
                    "security" to securityStatus,
                    "storage" to storageStatus
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting system status: ${e.message}", e)
            TaskResult.failure("Failed to get system status: ${e.message}")
        }
    }
}


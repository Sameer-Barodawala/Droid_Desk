package com.example.drioddesk.service

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.IBinder
import android.util.Log
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.example.drioddesk.data.local.database.AppDatabase
import com.example.drioddesk.data.local.entities.NotificationEntity
import com.example.drioddesk.data.local.entities.ScanLog
import com.example.drioddesk.utils.helpers.Constants
import com.example.drioddesk.utils.helpers.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SecurityScanService : LifecycleService() {

    private lateinit var database: AppDatabase
    private lateinit var notificationHelper: NotificationHelper

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
        notificationHelper = NotificationHelper(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        // Start security scan
        performSecurityScan()

        return START_NOT_STICKY
    }

    private fun performSecurityScan() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                Log.d("SecurityScan", "Starting security scan...")

                // Get all installed apps
                val installedApps = getInstalledApps()
                val riskyApps = mutableListOf<AppInfo>()

                installedApps.forEach { appInfo ->
                    val riskyPermissions = getRiskyPermissions(appInfo.packageInfo)

                    if (riskyPermissions.isNotEmpty()) {
                        val riskLevel = calculateRiskLevel(riskyPermissions.size)

                        riskyApps.add(
                            AppInfo(
                                name = appInfo.name,
                                packageName = appInfo.packageName,
                                riskyPermissions = riskyPermissions,
                                riskLevel = riskLevel
                            )
                        )

                        // Log the scan
                        val scanLog = ScanLog(
                            userId = getUserId(),
                            scanType = Constants.SCAN_TYPE_APP,
                            targetName = appInfo.name,
                            riskLevel = riskLevel,
                            details = "Risky permissions: ${riskyPermissions.joinToString()}",
                            action = null,
                            scannedAt = System.currentTimeMillis()
                        )
                        database.scanLogDao().insertScanLog(scanLog)
                    }
                }

                // Show summary notification if risky apps found
                if (riskyApps.isNotEmpty()) {
                    showScanSummary(riskyApps)
                }

                Log.d("SecurityScan", "Security scan completed. Found ${riskyApps.size} risky apps")

            } catch (e: Exception) {
                Log.e("SecurityScan", "Error during security scan", e)
            } finally {
                stopSelf()
            }
        }
    }

    private fun getInstalledApps(): List<InstalledAppInfo> {
        val packageManager = packageManager
        val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)

        return packages.filter { packageInfo ->
            // Filter out system apps (optional - you can scan all)
            (packageInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0
        }.map { packageInfo ->
            InstalledAppInfo(
                name = packageManager.getApplicationLabel(packageInfo.applicationInfo).toString(),
                packageName = packageInfo.packageName,
                packageInfo = packageInfo
            )
        }
    }

    private fun getRiskyPermissions(packageInfo: PackageInfo): List<String> {
        val permissions = packageInfo.requestedPermissions ?: return emptyList()
        return permissions.filter { permission ->
            Constants.RISKY_PERMISSIONS.contains(permission)
        }
    }

    private fun calculateRiskLevel(riskyPermissionCount: Int): String {
        return when {
            riskyPermissionCount >= 4 -> Constants.RISK_HIGH
            riskyPermissionCount >= 2 -> Constants.RISK_MEDIUM
            else -> Constants.RISK_LOW
        }
    }

    private suspend fun showScanSummary(riskyApps: List<AppInfo>) {
        withContext(Dispatchers.Main) {
            val highRiskCount = riskyApps.count { it.riskLevel == Constants.RISK_HIGH }
            val mediumRiskCount = riskyApps.count { it.riskLevel == Constants.RISK_MEDIUM }

            val message = buildString {
                append("Security scan completed\n")
                if (highRiskCount > 0) append("⚠️ High risk: $highRiskCount apps\n")
                if (mediumRiskCount > 0) append("⚡ Medium risk: $mediumRiskCount apps")
            }

            // Save notification to database
            val notification = NotificationEntity(
                userId = getUserId(),
                type = "security",
                title = "🔒 Security Scan Complete",
                message = message,
                priority = if (highRiskCount > 0) Constants.IMPORTANCE_HIGH else Constants.IMPORTANCE_MEDIUM,
                actionUrl = "security_screen",
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
            database.notificationDao().insertNotification(notification)

            // Show system notification
            notificationHelper.showSecurityNotification(
                title = notification.title,
                message = notification.message,
                priority = notification.priority
            )
        }
    }

    private fun getUserId(): String {
        val prefs = getSharedPreferences("DroidDeskPrefs", MODE_PRIVATE)
        return prefs.getString(Constants.PREF_USER_ID, "1") ?: "1"
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    // Data classes
    private data class InstalledAppInfo(
        val name: String,
        val packageName: String,
        val packageInfo: PackageInfo
    )

    private data class AppInfo(
        val name: String,
        val packageName: String,
        val riskyPermissions: List<String>,
        val riskLevel: String
    )

    companion object {
        fun start(context: android.content.Context) {
            val intent = Intent(context, SecurityScanService::class.java)
            context.startService(intent)
        }
    }
}
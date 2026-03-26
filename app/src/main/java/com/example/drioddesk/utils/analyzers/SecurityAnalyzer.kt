package com.example.drioddesk.utils.analyzers

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.example.drioddesk.models.SecurityReport
import com.example.drioddesk.utils.helpers.Constants

class SecurityAnalyzer(private val context: Context) {

    private val packageManager = context.packageManager

    /**
     * Scan all installed apps for security risks
     */
    fun scanInstalledApps(): List<SecurityReport> {
        val reports = mutableListOf<SecurityReport>()

        try {
            // Get all installed packages
            val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            }

            // Analyze each package
            for (packageInfo in packages) {
                try {
                    val appName = packageInfo.applicationInfo.loadLabel(packageManager).toString()
                    val packageName = packageInfo.packageName
                    val permissions = packageInfo.requestedPermissions ?: emptyArray()
                    val isSystemApp = (packageInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0

                    // Find risky permissions
                    val riskyPermissions = permissions.filter { permission ->
                        Constants.RISKY_PERMISSIONS.contains(permission)
                    }

                    // Determine risk level
                    val riskLevel = when {
                        riskyPermissions.size >= 5 -> Constants.RISK_HIGH
                        riskyPermissions.size >= 3 -> Constants.RISK_MEDIUM
                        riskyPermissions.size >= 1 -> Constants.RISK_LOW
                        else -> Constants.RISK_LOW
                    }

                    // Generate recommendations
                    val recommendations = generateRecommendations(
                        appName,
                        riskyPermissions,
                        isSystemApp
                    )

                    // Create security report
                    val report = SecurityReport(
                        appName = appName,
                        packageName = packageName,
                        riskLevel = riskLevel,
                        riskyPermissions = riskyPermissions,
                        totalPermissions = permissions.size,
                        recommendations = recommendations,
                        isSystemApp = isSystemApp
                    )

                    reports.add(report)

                } catch (e: Exception) {
                    e.printStackTrace()
                    // Skip this package if there's an error
                }
            }

            // Sort by risk level (high risk first)
            return reports.sortedWith(compareBy(
                {
                    when (it.riskLevel) {
                        Constants.RISK_HIGH -> 0
                        Constants.RISK_MEDIUM -> 1
                        else -> 2
                    }
                },
                { -it.riskyPermissions.size }
            ))

        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }
    }

    /**
     * Generate recommendations based on app analysis
     */
    private fun generateRecommendations(
        appName: String,
        riskyPermissions: List<String>,
        isSystemApp: Boolean
    ): List<String> {
        val recommendations = mutableListOf<String>()

        if (isSystemApp) {
            recommendations.add("This is a system app. Exercise caution when modifying.")
        }

        when {
            riskyPermissions.size >= 5 -> {
                recommendations.add("High risk: $appName has ${riskyPermissions.size} sensitive permissions.")
                recommendations.add("Review if all these permissions are necessary for the app's functionality.")
                recommendations.add("Consider uninstalling if the app is not essential.")
            }
            riskyPermissions.size >= 3 -> {
                recommendations.add("Medium risk: Monitor this app's behavior.")
                recommendations.add("Review the permissions and ensure they align with the app's purpose.")
            }
            riskyPermissions.size >= 1 -> {
                recommendations.add("Low risk: App has some sensitive permissions.")
                recommendations.add("Keep the app updated to the latest version.")
            }
        }

        // Specific permission warnings
        if (riskyPermissions.any { it.contains("SMS") }) {
            recommendations.add("⚠️ Can read/send SMS messages - verify if necessary.")
        }
        if (riskyPermissions.any { it.contains("LOCATION") }) {
            recommendations.add("📍 Has access to your location - check privacy settings.")
        }
        if (riskyPermissions.any { it.contains("CAMERA") }) {
            recommendations.add("📷 Can access your camera - ensure legitimate use.")
        }
        if (riskyPermissions.any { it.contains("CONTACTS") }) {
            recommendations.add("👥 Can access your contacts - review if needed.")
        }
        if (riskyPermissions.any { it.contains("MICROPHONE") || it.contains("RECORD_AUDIO") }) {
            recommendations.add("🎤 Can record audio - verify this is expected.")
        }

        return recommendations
    }

    /**
     * Scan a specific app by package name
     */
    fun scanApp(packageName: String): SecurityReport? {
        try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            }

            val appName = packageInfo.applicationInfo.loadLabel(packageManager).toString()
            val permissions = packageInfo.requestedPermissions ?: emptyArray()
            val isSystemApp = (packageInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0

            val riskyPermissions = permissions.filter { permission ->
                Constants.RISKY_PERMISSIONS.contains(permission)
            }

            val riskLevel = when {
                riskyPermissions.size >= 5 -> Constants.RISK_HIGH
                riskyPermissions.size >= 3 -> Constants.RISK_MEDIUM
                else -> Constants.RISK_LOW
            }

            val recommendations = generateRecommendations(appName, riskyPermissions, isSystemApp)

            return SecurityReport(
                appName = appName,
                packageName = packageName,
                riskLevel = riskLevel,
                riskyPermissions = riskyPermissions,
                totalPermissions = permissions.size,
                recommendations = recommendations,
                isSystemApp = isSystemApp
            )

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    /**
     * Get summary statistics
     */
    fun getSecuritySummary(): Map<String, Int> {
        val reports = scanInstalledApps()
        return mapOf(
            "totalApps" to reports.size,
            "highRisk" to reports.count { it.riskLevel == Constants.RISK_HIGH },
            "mediumRisk" to reports.count { it.riskLevel == Constants.RISK_MEDIUM },
            "lowRisk" to reports.count { it.riskLevel == Constants.RISK_LOW }
        )
    }
}
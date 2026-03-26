package com.example.drioddesk.ml

import android.content.Context
import android.util.Log
import com.example.drioddesk.models.RiskLevel

/**
 * AI-powered security analyzer for apps and files
 * Uses pattern matching and heuristics for threat detection
 */
class SecurityAnalyzer(private val context: Context) {

    companion object {
        private const val TAG = "SecurityAnalyzer"
    }

    /**
     * Analyze an installed app for security risks
     * @return Pair of (RiskLevel, Reason)
     */
    fun analyzeAppRisk(
        appName: String,
        packageName: String = "",
        permissions: List<String>,
        description: String = ""
    ): Pair<RiskLevel, String> {

        var riskScore = 0
        val reasons = mutableListOf<String>()

        Log.d(TAG, "Analyzing app: $appName with ${permissions.size} permissions")

        // 1. Analyze permissions
        val permissionRisk = analyzePermissions(permissions)
        riskScore += permissionRisk.first
        if (permissionRisk.second.isNotEmpty()) {
            reasons.addAll(permissionRisk.second)
        }

        // 2. Analyze package name for suspicious patterns
        val packageRisk = analyzePackageName(packageName)
        riskScore += packageRisk.first
        if (packageRisk.second.isNotEmpty()) {
            reasons.add(packageRisk.second)
        }

        // 3. Analyze app description for red flags
        if (description.isNotEmpty()) {
            val descriptionRisk = analyzeDescription(description)
            riskScore += descriptionRisk.first
            if (descriptionRisk.second.isNotEmpty()) {
                reasons.add(descriptionRisk.second)
            }
        }

        // 4. Check for permission combinations that indicate spyware
        val spywareRisk = detectSpywareBehavior(permissions)
        riskScore += spywareRisk.first
        if (spywareRisk.second.isNotEmpty()) {
            reasons.add(spywareRisk.second)
        }

        // Determine final risk level
        val riskLevel = when {
            riskScore >= 50 -> RiskLevel.HIGH
            riskScore >= 30 -> RiskLevel.MEDIUM
            riskScore >= 10 -> RiskLevel.LOW
            else -> RiskLevel.LOW  // ✅ Changed from SAFE to LOW
        }

        val reasonText = if (reasons.isEmpty()) {
            "No security concerns detected"
        } else {
            reasons.joinToString("; ")
        }

        Log.d(TAG, "App $appName risk: $riskLevel (score: $riskScore)")

        return Pair(riskLevel, reasonText)
    }

    /**
     * Analyze downloaded file for threats
     */
    fun analyzeFile(
        fileName: String,
        fileSize: Long,
        filePath: String = ""
    ): Pair<RiskLevel, String> {

        var riskScore = 0
        val reasons = mutableListOf<String>()

        Log.d(TAG, "Analyzing file: $fileName (${fileSize / 1024}KB)")

        // 1. Check file extension
        val extensionRisk = analyzeFileExtension(fileName)
        riskScore += extensionRisk.first
        if (extensionRisk.second.isNotEmpty()) {
            reasons.add(extensionRisk.second)
        }

        // 2. Check file size anomalies
        val sizeRisk = analyzeFileSize(fileName, fileSize)
        riskScore += sizeRisk.first
        if (sizeRisk.second.isNotEmpty()) {
            reasons.add(sizeRisk.second)
        }

        // 3. Check filename for suspicious patterns
        val nameRisk = analyzeFileName(fileName)
        riskScore += nameRisk.first
        if (nameRisk.second.isNotEmpty()) {
            reasons.add(nameRisk.second)
        }

        // Determine risk level
        val riskLevel = when {
            riskScore >= 40 -> RiskLevel.HIGH
            riskScore >= 25 -> RiskLevel.MEDIUM
            riskScore >= 10 -> RiskLevel.LOW
            else -> RiskLevel.LOW  // ✅ Changed from SAFE to LOW
        }

        val reasonText = if (reasons.isEmpty()) {
            "File appears safe"
        } else {
            reasons.joinToString("; ")
        }

        Log.d(TAG, "File $fileName risk: $riskLevel (score: $riskScore)")

        return Pair(riskLevel, reasonText)
    }

    // ========== PRIVATE HELPER METHODS ==========

    private fun analyzePermissions(permissions: List<String>): Pair<Int, List<String>> {
        var score = 0
        val issues = mutableListOf<String>()

        val dangerousPermissions = mapOf(
            "READ_SMS" to 15,
            "SEND_SMS" to 15,
            "RECEIVE_SMS" to 15,
            "READ_CONTACTS" to 12,
            "WRITE_CONTACTS" to 12,
            "CAMERA" to 10,
            "RECORD_AUDIO" to 12,
            "ACCESS_FINE_LOCATION" to 10,
            "ACCESS_COARSE_LOCATION" to 8,
            "READ_CALL_LOG" to 15,
            "WRITE_CALL_LOG" to 15,
            "READ_PHONE_STATE" to 10,
            "PROCESS_OUTGOING_CALLS" to 12,
            "CALL_PHONE" to 10,
            "READ_EXTERNAL_STORAGE" to 5,
            "WRITE_EXTERNAL_STORAGE" to 8,
            "GET_ACCOUNTS" to 8,
            "INSTALL_PACKAGES" to 20,
            "REQUEST_INSTALL_PACKAGES" to 18,
            "SYSTEM_ALERT_WINDOW" to 10
        )

        permissions.forEach { permission ->
            dangerousPermissions.forEach { (dangerousPerm, riskPoints) ->
                if (permission.contains(dangerousPerm)) {
                    score += riskPoints
                    issues.add("Sensitive permission: $dangerousPerm")
                }
            }
        }

        return Pair(score, issues)
    }

    private fun analyzePackageName(packageName: String): Pair<Int, String> {
        if (packageName.isEmpty()) return Pair(0, "")

        val suspiciousPatterns = listOf(
            "fake", "crack", "mod", "hack", "cheat", "spy",
            "keylog", "hidden", "stealth", "ghost"
        )

        val lowerPackage = packageName.toLowerCase()
        suspiciousPatterns.forEach { pattern ->
            if (lowerPackage.contains(pattern)) {
                return Pair(15, "Suspicious package name contains: $pattern")
            }
        }

        // Check for very generic package names (often malware)
        if (packageName.split(".").size < 3) {
            return Pair(5, "Unusually simple package name")
        }

        return Pair(0, "")
    }

    private fun analyzeDescription(description: String): Pair<Int, String> {
        val lowerDescription = description.toLowerCase()

        val redFlags = listOf(
            "root" to 12,
            "hack" to 15,
            "crack" to 15,
            "bypass" to 12,
            "unlock" to 8,
            "jailbreak" to 15,
            "spy" to 18,
            "monitor" to 10,
            "track" to 10,
            "keylog" to 20,
            "hidden" to 12,
            "stealth" to 15
        )

        redFlags.forEach { (keyword, points) ->
            if (lowerDescription.contains(keyword)) {
                return Pair(points, "Suspicious keyword in description: $keyword")
            }
        }

        return Pair(0, "")
    }

    private fun detectSpywareBehavior(permissions: List<String>): Pair<Int, String> {
        val hasLocation = permissions.any {
            it.contains("LOCATION")
        }
        val hasContacts = permissions.any {
            it.contains("CONTACTS")
        }
        val hasMessages = permissions.any {
            it.contains("SMS") || it.contains("MMS")
        }
        val hasCalls = permissions.any {
            it.contains("CALL") || it.contains("PHONE")
        }
        val hasMicrophone = permissions.any {
            it.contains("RECORD_AUDIO")
        }
        val hasCamera = permissions.any {
            it.contains("CAMERA")
        }

        // Spyware typically needs multiple surveillance permissions
        val surveillanceCount = listOf(
            hasLocation, hasContacts, hasMessages,
            hasCalls, hasMicrophone, hasCamera
        ).count { it }

        return when {
            surveillanceCount >= 4 -> Pair(25, "⚠️ Excessive surveillance permissions (potential spyware)")
            surveillanceCount >= 3 -> Pair(15, "Multiple tracking permissions detected")
            else -> Pair(0, "")
        }
    }

    private fun analyzeFileExtension(fileName: String): Pair<Int, String> {
        val extension = fileName.substringAfterLast(".", "").toLowerCase()

        val dangerousExtensions = mapOf(
            "apk" to Pair(20, "Android package file - verify source before installing"),
            "exe" to Pair(25, "Windows executable - should not run on Android"),
            "bat" to Pair(20, "Batch script - suspicious on mobile"),
            "sh" to Pair(15, "Shell script - could modify system"),
            "deb" to Pair(15, "Debian package - not for Android"),
            "rpm" to Pair(15, "RPM package - not for Android"),
            "msi" to Pair(20, "Windows installer - not for Android"),
            "dmg" to Pair(15, "Mac disk image - not for Android"),
            "jar" to Pair(10, "Java archive - verify before running"),
            "vbs" to Pair(18, "Visual Basic script - suspicious"),
            "js" to Pair(8, "JavaScript file - verify source"),
            "scr" to Pair(20, "Screen saver - often malware disguise")
        )

        dangerousExtensions[extension]?.let {
            return Pair(it.first, it.second)
        }

        return Pair(0, "")
    }

    private fun analyzeFileSize(fileName: String, fileSize: Long): Pair<Int, String> {
        val extension = fileName.substringAfterLast(".", "").toLowerCase()
        val sizeMB = fileSize / (1024 * 1024)

        // Unusually large files
        if (sizeMB > 500) {
            return Pair(10, "Very large file (${sizeMB}MB) - verify before opening")
        }

        // Tiny executable files are suspicious
        if ((extension == "apk" || extension == "exe") && sizeMB < 1) {
            return Pair(15, "Unusually small executable - possible trojan")
        }

        return Pair(0, "")
    }

    private fun analyzeFileName(fileName: String): Pair<Int, String> {
        val lowerName = fileName.toLowerCase()

        val suspiciousPatterns = listOf(
            "crack" to 18,
            "keygen" to 18,
            "patch" to 12,
            "hack" to 15,
            "free" to 5,
            "premium" to 5,
            "unlocked" to 10,
            "mod" to 8,
            "cheat" to 10,
            "invoice" to 8,  // Common phishing
            "payment" to 8,  // Common phishing
            "urgent" to 8    // Social engineering
        )

        suspiciousPatterns.forEach { (pattern, points) ->
            if (lowerName.contains(pattern)) {
                return Pair(points, "Suspicious filename pattern: $pattern")
            }
        }

        // Check for double extensions (file.pdf.exe)
        val parts = fileName.split(".")
        if (parts.size > 2) {
            return Pair(12, "Double file extension detected - possible disguise")
        }

        return Pair(0, "")
    }
}
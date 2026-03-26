package com.example.drioddesk.data.repository.scan

import androidx.lifecycle.LiveData
import com.example.drioddesk.data.local.dao.ScanLogDao
import com.example.drioddesk.data.local.dao.NotificationDao
import com.example.drioddesk.data.local.entities.ScanLog
import com.example.drioddesk.data.local.entities.NotificationEntity
import java.util.concurrent.TimeUnit

class ScanRepository(
    private val scanLogDao: ScanLogDao,
    private val notificationDao: NotificationDao
) {

    // Get all scan logs
    fun getAllScanLogs(userId: String): LiveData<List<ScanLog>> {
        return scanLogDao.getAllScanLogs(userId)
    }

    // Get scan logs by type
    fun getScanLogsByType(userId: String, type: String): LiveData<List<ScanLog>> {
        return scanLogDao.getScanLogsByType(userId, type)
    }

    // Get high risk logs
    fun getHighRiskLogs(userId: String): LiveData<List<ScanLog>> {
        return scanLogDao.getHighRiskLogs(userId)
    }

    // Get recent scans (last 24 hours)
    fun getRecentScans(userId: String): LiveData<List<ScanLog>> {
        val timestamp = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24)
        return scanLogDao.getRecentScans(userId, timestamp)
    }

    // Insert scan log
    suspend fun insertScanLog(scanLog: ScanLog): Long {
        return scanLogDao.insertScanLog(scanLog)
    }

    // Update scan log
    suspend fun updateScanLog(scanLog: ScanLog) {
        scanLogDao.updateScanLog(scanLog)
    }

    // Delete scan log
    suspend fun deleteScanLog(scanLog: ScanLog) {
        scanLogDao.deleteScanLog(scanLog)
    }

    // Delete old logs (older than 30 days)
    suspend fun deleteOldLogs(userId: String) {
        val timestamp = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30)
        scanLogDao.deleteOldLogs(userId, timestamp)
    }

    // Get count by risk level
    fun getCountByRiskLevel(userId: String, riskLevel: String): LiveData<Int> {
        return scanLogDao.getCountByRiskLevel(userId, riskLevel)
    }

    // Insert scan log with notification
    suspend fun insertScanLogWithNotification(
        scanLog: ScanLog,
        showNotification: Boolean = true
    ): Long {
        val logId = insertScanLog(scanLog)

        if (showNotification && scanLog.riskLevel != "low") {
            val notification = NotificationEntity(
                userId = scanLog.userId,
                type = "security",
                title = getNotificationTitle(scanLog.scanType, scanLog.riskLevel),
                message = getNotificationMessage(scanLog),
                priority = if (scanLog.riskLevel == "high") "high" else "medium",
                actionUrl = "security_screen",
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
            notificationDao.insertNotification(notification)
        }

        return logId
    }

    private fun getNotificationTitle(scanType: String, riskLevel: String): String {
        return when (riskLevel) {
            "high" -> "⚠️ High Risk Detected"
            "medium" -> "⚡ Security Alert"
            else -> "ℹ️ Scan Complete"
        }
    }

    private fun getNotificationMessage(scanLog: ScanLog): String {
        return when (scanLog.scanType) {
            "app" -> "${scanLog.targetName} has risky permissions"
            "file" -> "Suspicious file detected: ${scanLog.targetName}"
            "storage" -> "Storage scan found issues"
            else -> "Security scan completed"
        }
    }

    // Get scan statistics
    suspend fun getScanStatistics(userId: String): ScanStatistics {
        val allLogs = scanLogDao.getAllScanLogs(userId).value ?: emptyList()

        return ScanStatistics(
            totalScans = allLogs.size,
            highRiskCount = allLogs.count { it.riskLevel == "high" },
            mediumRiskCount = allLogs.count { it.riskLevel == "medium" },
            lowRiskCount = allLogs.count { it.riskLevel == "low" },
            appScans = allLogs.count { it.scanType == "app" },
            fileScans = allLogs.count { it.scanType == "file" },
            storageScans = allLogs.count { it.scanType == "storage" }
        )
    }

    data class ScanStatistics(
        val totalScans: Int,
        val highRiskCount: Int,
        val mediumRiskCount: Int,
        val lowRiskCount: Int,
        val appScans: Int,
        val fileScans: Int,
        val storageScans: Int
    )
}
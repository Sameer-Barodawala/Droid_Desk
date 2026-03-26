package com.example.drioddesk.service

import android.content.Intent
import android.os.Environment
import android.os.FileObserver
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
import java.io.File

class FileMonitorService : LifecycleService() {

    private var fileObserver: FileObserver? = null
    private lateinit var database: AppDatabase
    private lateinit var notificationHelper: NotificationHelper
    private val downloadPath = Environment.getExternalStoragePublicDirectory(
        Environment.DIRECTORY_DOWNLOADS
    ).absolutePath

    override fun onCreate() {
        super.onCreate()

        database = AppDatabase.getDatabase(this)
        notificationHelper = NotificationHelper(this)

        startMonitoring()
    }

    private fun startMonitoring() {
        // Monitor Download folder for new files
        fileObserver = object : FileObserver(downloadPath, CREATE) {
            override fun onEvent(event: Int, path: String?) {
                if (path != null && event == CREATE) {
                    Log.d("FileMonitor", "New file detected: $path")
                    handleNewFile(File(downloadPath, path))
                }
            }
        }
        fileObserver?.startWatching()
    }

    private fun handleNewFile(file: File) {
        lifecycleScope.launch(Dispatchers.IO) {
            // Check if file is risky
            val isRisky = isFileRisky(file)
            val riskLevel = when {
                isRisky -> Constants.RISK_HIGH
                file.length() > Constants.LARGE_FILE_SIZE_MB * 1024 * 1024 -> Constants.RISK_MEDIUM
                else -> Constants.RISK_LOW
            }

            // Log the scan
            val scanLog = ScanLog(
                userId = getUserId(),
                scanType = Constants.SCAN_TYPE_FILE,
                targetName = file.name,
                riskLevel = riskLevel,
                details = "Size: ${formatFileSize(file.length())}, Extension: ${file.extension}",
                action = null,
                scannedAt = System.currentTimeMillis()
            )
            database.scanLogDao().insertScanLog(scanLog)

            // Show notification if risky
            if (riskLevel == Constants.RISK_HIGH || riskLevel == Constants.RISK_MEDIUM) {
                val notification = NotificationEntity(
                    userId = getUserId(),
                    type = "security",
                    title = if (isRisky) "⚠️ Risky File Detected" else "📦 Large File Downloaded",
                    message = "File: ${file.name}\n${if (isRisky) "This file type may be unsafe" else "Size: ${formatFileSize(file.length())}"}",
                    priority = if (isRisky) Constants.IMPORTANCE_HIGH else Constants.IMPORTANCE_MEDIUM,
                    actionUrl = null,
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
    }

    private fun isFileRisky(file: File): Boolean {
        val extension = ".${file.extension.lowercase()}"
        return Constants.RISKY_FILE_EXTENSIONS.contains(extension)
    }

    private fun formatFileSize(size: Long): String {
        val kb = size / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0

        return when {
            gb >= 1 -> String.format("%.2f GB", gb)
            mb >= 1 -> String.format("%.2f MB", mb)
            kb >= 1 -> String.format("%.2f KB", kb)
            else -> "$size B"
        }
    }

    private fun getUserId(): String {
        // Get current user ID from shared preferences or return default
        val prefs = getSharedPreferences("DroidDeskPrefs", MODE_PRIVATE)
        return prefs.getString(Constants.PREF_USER_ID, "1") ?: "1"
    }

    override fun onDestroy() {
        super.onDestroy()
        fileObserver?.stopWatching()
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    companion object {
        fun start(context: android.content.Context) {
            val intent = Intent(context, FileMonitorService::class.java)
            context.startService(intent)
        }

        fun stop(context: android.content.Context) {
            val intent = Intent(context, FileMonitorService::class.java)
            context.stopService(intent)
        }
    }
}
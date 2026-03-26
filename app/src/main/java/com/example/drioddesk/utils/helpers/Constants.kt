package com.example.drioddesk.utils.helpers

object Constants {

    // Notification Channels
    const val CHANNEL_SECURITY = "security_channel"
    const val CHANNEL_STORAGE = "storage_channel"
    const val CHANNEL_REMINDERS = "reminders_channel"
    const val CHANNEL_ASSISTANT = "assistant_channel"

    // Notification IDs
    const val NOTIFICATION_ASSISTANT = 1001
    const val NOTIFICATION_SECURITY = 1002
    const val NOTIFICATION_STORAGE = 1003
    const val NOTIFICATION_REMINDER = 1004

    // Risk Levels
    const val RISK_LOW = "low"
    const val RISK_MEDIUM = "medium"
    const val RISK_HIGH = "high"

    // Scan Types
    const val SCAN_TYPE_APP = "app"
    const val SCAN_TYPE_FILE = "file"
    const val SCAN_TYPE_STORAGE = "storage"

    // Pet Moods
    const val MOOD_HAPPY = "happy"
    const val MOOD_ALERT = "alert"
    const val MOOD_SLEEPY = "sleepy"
    const val MOOD_WORKING = "working"

    // Importance Levels
    const val IMPORTANCE_HIGH = "high"
    const val IMPORTANCE_MEDIUM = "medium"
    const val IMPORTANCE_LOW = "low"

    // Risky Permissions
    val RISKY_PERMISSIONS = setOf(
        "android.permission.READ_SMS",
        "android.permission.SEND_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.READ_CONTACTS",
        "android.permission.WRITE_CONTACTS",
        "android.permission.CAMERA",
        "android.permission.RECORD_AUDIO",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.READ_CALL_LOG",
        "android.permission.WRITE_CALL_LOG",
        "android.permission.CALL_PHONE"
    )

    // Risky File Extensions
    val RISKY_FILE_EXTENSIONS = setOf(
        ".exe", ".bat", ".cmd", ".com", ".scr",
        ".vbs", ".js", ".jar", ".apk", ".dex"
    )

    // Storage Thresholds
    const val LARGE_FILE_SIZE_MB = 100 // 100 MB
    const val STORAGE_WARNING_THRESHOLD = 0.8f // 80%
    const val STORAGE_CRITICAL_THRESHOLD = 0.9f // 90%

    // Time Intervals
    const val SCAN_INTERVAL_HOURS = 24L
    const val OLD_LOG_RETENTION_DAYS = 30L

    // SharedPreferences Keys
    const val PREF_USER_ID = "user_id"
    const val PREF_FIRST_LAUNCH = "first_launch"
    const val PREF_FLOATING_ENABLED = "floating_enabled"
    const val PREF_AUTO_SCAN = "auto_scan_enabled"
}
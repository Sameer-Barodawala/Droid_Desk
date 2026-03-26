package com.example.drioddesk.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import com.example.drioddesk.utils.helpers.Constants

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("DroidDeskPrefs", Context.MODE_PRIVATE)

    // User ID
    fun getUserId(): String {
        return prefs.getString(Constants.PREF_USER_ID, "1") ?: "1"
    }

    fun setUserId(userId: String) {
        prefs.edit().putString(Constants.PREF_USER_ID, userId).apply()
    }

    // First launch
    fun isFirstLaunch(): Boolean {
        return prefs.getBoolean(Constants.PREF_FIRST_LAUNCH, true)
    }

    fun setFirstLaunchComplete() {
        prefs.edit().putBoolean(Constants.PREF_FIRST_LAUNCH, false).apply()
    }

    // Floating assistant enabled
    fun isFloatingEnabled(): Boolean {
        return prefs.getBoolean(Constants.PREF_FLOATING_ENABLED, true)
    }

    fun setFloatingEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_FLOATING_ENABLED, enabled).apply()
    }

    // Auto scan enabled
    fun isAutoScanEnabled(): Boolean {
        return prefs.getBoolean(Constants.PREF_AUTO_SCAN, true)
    }

    fun setAutoScanEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_AUTO_SCAN, enabled).apply()
    }

    // Last scan timestamp
    fun getLastScanTimestamp(): Long {
        return prefs.getLong("last_scan_timestamp", 0L)
    }

    fun setLastScanTimestamp(timestamp: Long) {
        prefs.edit().putLong("last_scan_timestamp", timestamp).apply()
    }

    // App version (for tracking updates)
    fun getAppVersion(): String {
        return prefs.getString("app_version", "1.0.0") ?: "1.0.0"
    }

    fun setAppVersion(version: String) {
        prefs.edit().putString("app_version", version).apply()
    }

    // Onboarding completed
    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean("onboarding_completed", false)
    }

    fun setOnboardingCompleted() {
        prefs.edit().putBoolean("onboarding_completed", true).apply()
    }

    // Theme (dark mode)
    fun isDarkModeEnabled(): Boolean {
        return prefs.getBoolean("dark_mode", false)
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    // Notification settings
    fun areNotificationsEnabled(): Boolean {
        return prefs.getBoolean("notifications_enabled", true)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    // Pet customization
    fun getPetName(): String {
        return prefs.getString("pet_name", "Droid") ?: "Droid"
    }

    fun setPetName(name: String) {
        prefs.edit().putString("pet_name", name).apply()
    }

    fun getPetColor(): String {
        return prefs.getString("pet_color", "#4CAF50") ?: "#4CAF50"
    }

    fun setPetColor(color: String) {
        prefs.edit().putString("pet_color", color).apply()
    }

    // Review prompts
    fun shouldShowReviewPrompt(): Boolean {
        val lastPrompt = prefs.getLong("last_review_prompt", 0L)
        val daysSinceLastPrompt = (System.currentTimeMillis() - lastPrompt) / (24 * 60 * 60 * 1000)
        return daysSinceLastPrompt >= 7 // Show every 7 days
    }

    fun setReviewPromptShown() {
        prefs.edit().putLong("last_review_prompt", System.currentTimeMillis()).apply()
    }

    fun incrementAppLaunches(): Int {
        val launches = prefs.getInt("app_launches", 0) + 1
        prefs.edit().putInt("app_launches", launches).apply()
        return launches
    }

    fun getAppLaunches(): Int {
        return prefs.getInt("app_launches", 0)
    }

    // Clear all preferences
    fun clearAll() {
        prefs.edit().clear().apply()
    }

    // Generic methods for flexibility
    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return prefs.getBoolean(key, defaultValue)
    }

    fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun getString(key: String, defaultValue: String?): String? {
        return prefs.getString(key, defaultValue)
    }

    fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getLong(key: String, defaultValue: Long): Long {
        return prefs.getLong(key, defaultValue)
    }

    fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }

    fun getInt(key: String, defaultValue: Int): Int {
        return prefs.getInt(key, defaultValue)
    }

    fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun getFloat(key: String, defaultValue: Float): Float {
        return prefs.getFloat(key, defaultValue)
    }

    fun putFloat(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
    }
}
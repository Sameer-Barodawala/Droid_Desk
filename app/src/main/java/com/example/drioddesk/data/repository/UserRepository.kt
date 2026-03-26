package com.example.drioddesk.data.repository

import androidx.lifecycle.LiveData
import com.example.drioddesk.data.local.dao.UserDao
import com.example.drioddesk.data.local.entities.User
import com.example.drioddesk.data.local.entities.UserPreferences
import com.example.drioddesk.data.local.entities.UserStats

class UserRepository(private val userDao: UserDao) {

    // ── Read ─────────────────────────────────────────────────────────────

    fun getUserById(userId: String): LiveData<User> =
        userDao.getUserById(userId)

    fun getFirstUser(): LiveData<User?> =
        userDao.getFirstUser()

    // ── Write ─────────────────────────────────────────────────────────────

    suspend fun insertUser(user: User): Long =
        userDao.insertUser(user)

    suspend fun updateUser(user: User) =
        userDao.updateUser(user)

    suspend fun deleteUser(user: User) =
        userDao.deleteUser(user)

    // ── Convenience updaters ──────────────────────────────────────────────

    suspend fun updateLastActive(userId: String) {
        userDao.updateLastActive(userId, System.currentTimeMillis())
    }

    suspend fun updateNotificationSettings(userId: String, enabled: Boolean) {
        userDao.updateNotificationSettings(userId, enabled)
    }

    suspend fun updateRole(userId: String, role: String) {
        userDao.updateRole(userId, role)
    }

    suspend fun updateVoiceEnabled(userId: String, enabled: Boolean) {
        userDao.updateVoiceEnabled(userId, enabled)
    }

    suspend fun updateTheme(userId: String, theme: String) {
        userDao.updateTheme(userId, theme)
    }

    // ── Default user creation ─────────────────────────────────────────────

    suspend fun createDefaultUser(username: String, uid: String = "1"): Long {
        val user = User(
            userId      = uid,
            displayName = username,
            stats       = UserStats(),
            preferences = UserPreferences()
        )
        return insertUser(user)
    }
}
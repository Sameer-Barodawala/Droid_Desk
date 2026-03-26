package com.example.drioddesk.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.drioddesk.data.local.entities.User

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users WHERE userId = :userId")
    fun getUserById(userId: String): LiveData<User>

    @Query("SELECT * FROM users LIMIT 1")
    fun getFirstUser(): LiveData<User?>

    @Query("UPDATE users SET lastActiveAt = :timestamp WHERE userId = :userId")
    suspend fun updateLastActive(userId: String, timestamp: Long)

    // Note: column name is "pref_notificationsEnabled" due to @Embedded(prefix = "pref_") in User entity
    @Query("UPDATE users SET pref_notificationsEnabled = :enabled WHERE userId = :userId")
    suspend fun updateNotificationSettings(userId: String, enabled: Boolean)

    // Update role (user / developer / admin)
    @Query("UPDATE users SET role = :role WHERE userId = :userId")
    suspend fun updateRole(userId: String, role: String)

    // Update voice preference — column: pref_voiceEnabled
    @Query("UPDATE users SET pref_voiceEnabled = :enabled WHERE userId = :userId")
    suspend fun updateVoiceEnabled(userId: String, enabled: Boolean)

    // Update theme preference — column: pref_theme
    @Query("UPDATE users SET pref_theme = :theme WHERE userId = :userId")
    suspend fun updateTheme(userId: String, theme: String)
}
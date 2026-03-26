package com.example.drioddesk.data.local.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

data class UserStats(
    val votesGiven: Int = 0,
    val featuresSubmitted: Int = 0,
    val achievementPoints: Int = 0
)

data class UserPreferences(
    val voiceEnabled: Boolean = true,
    val theme: String = "system",
    val notificationsEnabled: Boolean = true
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val userId: String = "",

    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val role: String = "user",

    @Embedded(prefix = "stats_")
    val stats: UserStats = UserStats(),

    @Embedded(prefix = "pref_")
    val preferences: UserPreferences = UserPreferences(),

    val createdAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis()
)
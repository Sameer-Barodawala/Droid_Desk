package com.example.drioddesk.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val notifId: Long = 0,

    val userId: String,

    val type: String, // "security", "storage", "reminder", "email"

    val title: String,

    val message: String,

    val priority: String, // "high", "medium", "low"

    val actionUrl: String?, // Deep link to relevant screen

    val isRead: Boolean = false,

    val isDismissed: Boolean = false,

    val createdAt: Long = System.currentTimeMillis()
)
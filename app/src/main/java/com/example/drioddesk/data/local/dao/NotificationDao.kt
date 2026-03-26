package com.example.drioddesk.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.drioddesk.data.local.entities.NotificationEntity

@Dao
interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Update
    suspend fun updateNotification(notification: NotificationEntity)

    @Delete
    suspend fun deleteNotification(notification: NotificationEntity)

    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllNotifications(userId: String): LiveData<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE notifId = :notifId")
    fun getNotificationById(notifId: Long): LiveData<NotificationEntity?>

    @Query("SELECT * FROM notifications WHERE userId = :userId AND type = :type ORDER BY createdAt DESC")
    fun getNotificationsByType(userId: String, type: String): LiveData<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE userId = :userId AND isRead = 0 ORDER BY createdAt DESC")
    fun getUnreadNotifications(userId: String): LiveData<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE userId = :userId AND isDismissed = 0 ORDER BY createdAt DESC")
    fun getActiveNotifications(userId: String): LiveData<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE userId = :userId AND priority = :priority ORDER BY createdAt DESC")
    fun getNotificationsByPriority(userId: String, priority: String): LiveData<List<NotificationEntity>>

    @Query("UPDATE notifications SET isRead = 1 WHERE notifId = :notifId")
    suspend fun markAsRead(notifId: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllAsRead(userId: String)

    @Query("UPDATE notifications SET isDismissed = 1 WHERE notifId = :notifId")
    suspend fun dismissNotification(notifId: Long)

    @Query("UPDATE notifications SET isDismissed = 1 WHERE userId = :userId")
    suspend fun dismissAllNotifications(userId: String)

    @Query("DELETE FROM notifications WHERE userId = :userId AND createdAt < :timestamp")
    suspend fun deleteOldNotifications(userId: String, timestamp: Long)

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0")
    fun getUnreadCount(userId: String): LiveData<Int>

    @Query("DELETE FROM notifications WHERE userId = :userId")
    suspend fun deleteAllNotifications(userId: String)

    @Query("SELECT * FROM notifications WHERE userId = :userId AND createdAt > :timestamp ORDER BY createdAt DESC")
    fun getRecentNotifications(userId: String, timestamp: Long): LiveData<List<NotificationEntity>>
}
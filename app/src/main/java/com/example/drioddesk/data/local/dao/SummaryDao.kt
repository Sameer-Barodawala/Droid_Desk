package com.example.drioddesk.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.drioddesk.data.local.entities.Summary

@Dao
interface SummaryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSummary(summary: Summary): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSummaries(summaries: List<Summary>)

    @Update
    suspend fun updateSummary(summary: Summary)

    @Delete
    suspend fun deleteSummary(summary: Summary)

    @Query("SELECT * FROM summaries WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllSummaries(userId: String): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE summaryId = :summaryId")
    fun getSummaryById(summaryId: Long): LiveData<Summary?>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND type = :type ORDER BY createdAt DESC")
    fun getSummariesByType(userId: String, type: String): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND importance = :importance ORDER BY createdAt DESC")
    fun getSummariesByImportance(userId: String, importance: String): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND isRead = 0 ORDER BY createdAt DESC")
    fun getUnreadSummaries(userId: String): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteSummaries(userId: String): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND actionRequired = 1 ORDER BY createdAt DESC")
    fun getSummariesRequiringAction(userId: String): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND category = :category ORDER BY createdAt DESC")
    fun getSummariesByCategory(userId: String, category: String): LiveData<List<Summary>>

    @Query("UPDATE summaries SET isRead = 1 WHERE summaryId = :summaryId")
    suspend fun markAsRead(summaryId: Long)

    @Query("UPDATE summaries SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllAsRead(userId: String)

    @Query("UPDATE summaries SET isFavorite = :isFavorite WHERE summaryId = :summaryId")
    suspend fun toggleFavorite(summaryId: Long, isFavorite: Boolean)

    @Query("DELETE FROM summaries WHERE userId = :userId AND createdAt < :timestamp")
    suspend fun deleteOldSummaries(userId: String, timestamp: Long)

    @Query("DELETE FROM summaries WHERE userId = :userId")
    suspend fun deleteAllSummaries(userId: String)

    @Query("SELECT COUNT(*) FROM summaries WHERE userId = :userId AND isRead = 0")
    fun getUnreadCount(userId: String): LiveData<Int>

    @Query("SELECT COUNT(*) FROM summaries WHERE userId = :userId AND actionRequired = 1")
    fun getActionRequiredCount(userId: String): LiveData<Int>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND createdAt > :timestamp ORDER BY createdAt DESC")
    fun getRecentSummaries(userId: String, timestamp: Long): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId ORDER BY createdAt DESC LIMIT :limit")
    fun getLatestSummaries(userId: String, limit: Int): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND (sourceTitle LIKE '%' || :query || '%' OR summaryText LIKE '%' || :query || '%') ORDER BY createdAt DESC")
    fun searchSummaries(userId: String, query: String): LiveData<List<Summary>>

    @Query("DELETE FROM summaries WHERE expiresAt IS NOT NULL AND expiresAt < :currentTime")
    suspend fun deleteExpiredSummaries(currentTime: Long)

    @Query("SELECT * FROM summaries WHERE userId = :userId AND expiresAt IS NOT NULL AND expiresAt < :currentTime")
    fun getExpiredSummaries(userId: String, currentTime: Long): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND hasDeadline = 1 ORDER BY deadlineDate ASC")
    fun getSummariesWithDeadlines(userId: String): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND hasDeadline = 1 AND deadlineDate >= :currentTime ORDER BY deadlineDate ASC")
    fun getUpcomingDeadlines(userId: String, currentTime: Long): LiveData<List<Summary>>

    @Query("SELECT * FROM summaries WHERE userId = :userId AND type = 'email' ORDER BY createdAt DESC")
    fun getEmailSummaries(userId: String): LiveData<List<Summary>>
}
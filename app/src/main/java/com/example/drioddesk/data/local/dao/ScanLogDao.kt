package com.example.drioddesk.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.drioddesk.data.local.entities.ScanLog

@Dao
interface ScanLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanLog(scanLog: ScanLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanLogs(scanLogs: List<ScanLog>)

    @Update
    suspend fun updateScanLog(scanLog: ScanLog)

    @Delete
    suspend fun deleteScanLog(scanLog: ScanLog)

    // ✅ Changed userId from Long to String
    @Query("SELECT * FROM scan_logs WHERE userId = :userId ORDER BY scannedAt DESC")
    fun getAllScanLogs(userId: String): LiveData<List<ScanLog>>

    @Query("SELECT * FROM scan_logs WHERE scanId = :scanId")
    fun getScanLogById(scanId: Long): LiveData<ScanLog?>

    @Query("SELECT * FROM scan_logs WHERE userId = :userId AND scanType = :type ORDER BY scannedAt DESC")
    fun getScanLogsByType(userId: String, type: String): LiveData<List<ScanLog>>

    @Query("SELECT * FROM scan_logs WHERE userId = :userId AND riskLevel = :riskLevel ORDER BY scannedAt DESC")
    fun getScanLogsByRiskLevel(userId: String, riskLevel: String): LiveData<List<ScanLog>>

    @Query("SELECT * FROM scan_logs WHERE userId = :userId AND riskLevel = 'high' ORDER BY scannedAt DESC")
    fun getHighRiskLogs(userId: String): LiveData<List<ScanLog>>

    @Query("SELECT * FROM scan_logs WHERE userId = :userId AND scannedAt > :timestamp ORDER BY scannedAt DESC")
    fun getRecentScans(userId: String, timestamp: Long): LiveData<List<ScanLog>>

    @Query("SELECT COUNT(*) FROM scan_logs WHERE userId = :userId AND riskLevel = :riskLevel")
    fun getCountByRiskLevel(userId: String, riskLevel: String): LiveData<Int>

    @Query("SELECT COUNT(*) FROM scan_logs WHERE userId = :userId AND scanType = :type")
    fun getCountByScanType(userId: String, type: String): LiveData<Int>

    @Query("SELECT * FROM scan_logs WHERE userId = :userId AND targetName LIKE '%' || :searchQuery || '%' ORDER BY scannedAt DESC")
    fun searchScanLogs(userId: String, searchQuery: String): LiveData<List<ScanLog>>

    @Query("DELETE FROM scan_logs WHERE userId = :userId AND scannedAt < :timestamp")
    suspend fun deleteOldLogs(userId: String, timestamp: Long)

    @Query("DELETE FROM scan_logs WHERE userId = :userId")
    suspend fun deleteAllLogs(userId: String)

    @Query("SELECT * FROM scan_logs WHERE userId = :userId ORDER BY scannedAt DESC LIMIT :limit")
    fun getLatestScans(userId: String, limit: Int): LiveData<List<ScanLog>>

    @Query("UPDATE scan_logs SET action = :action WHERE scanId = :scanId")
    suspend fun updateAction(scanId: Long, action: String)

    @Query("SELECT COUNT(*) FROM scan_logs WHERE userId = :userId")
    fun getTotalScanCount(userId: String): LiveData<Int>

    @Query("SELECT * FROM scan_logs WHERE userId = :userId AND action IS NULL ORDER BY scannedAt DESC")
    fun getUnresolvedScans(userId: String): LiveData<List<ScanLog>>

    @Query("SELECT COUNT(*) FROM scan_logs WHERE userId = :userId AND action IS NULL AND riskLevel IN ('high', 'medium')")
    fun getUnresolvedIssuesCount(userId: String): LiveData<Int>
}
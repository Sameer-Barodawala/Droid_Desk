
package com.example.drioddesk.ui.storage

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.drioddesk.DriodDeskApplication
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.example.drioddesk.data.repository.scan.ScanRepository
import com.example.drioddesk.models.StorageReport
import com.example.drioddesk.utils.helpers.Constants
import com.example.drioddesk.utils.analyzers.StorageAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StorageViewModel(application: Application) : AndroidViewModel(application) {

    private val database = (application as DriodDeskApplication).database
    private val preferencesManager = PreferencesManager(application)
    private val scanRepository = ScanRepository(
        database.scanLogDao(),
        database.notificationDao()
    )
    private val storageAnalyzer = StorageAnalyzer(application)

    // LiveData
    private val _isAnalyzing = MutableLiveData(false)
    val isAnalyzing: LiveData<Boolean> = _isAnalyzing

    private val _analysisStatus = MutableLiveData("Ready to analyze")
    val analysisStatus: LiveData<String> = _analysisStatus

    private val _storageReport = MutableLiveData<StorageReport?>()
    val storageReport: LiveData<StorageReport?> = _storageReport

    init {
        loadStorageData()
    }

    fun loadStorageData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _analysisStatus.postValue("Loading storage info...")

                // Get basic storage info (quick)
                val report = storageAnalyzer.getStorageInfo()

                withContext(Dispatchers.Main) {
                    _storageReport.value = report
                    _analysisStatus.value = "Storage info loaded"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _analysisStatus.postValue("Error loading storage info")
            }
        }
    }

    fun analyzeStorage() {
        if (_isAnalyzing.value == true) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isAnalyzing.postValue(true)
                _analysisStatus.postValue("Analyzing storage...")

                // Get basic storage info
                _analysisStatus.postValue("Checking disk usage...")
                val basicReport = storageAnalyzer.getStorageInfo()

                // Scan for large files
                _analysisStatus.postValue("Scanning for large files...")
                val largeFiles = storageAnalyzer.findLargeFiles()

                // Scan for duplicates (simplified version)
                _analysisStatus.postValue("Finding duplicate files...")
                val duplicates = storageAnalyzer.findDuplicateFiles()

                // Get unused apps
                _analysisStatus.postValue("Checking for unused apps...")
                val unusedApps = storageAnalyzer.getUnusedApps()

                // Generate recommendations
                val recommendations = generateRecommendations(
                    basicReport,
                    largeFiles.size,
                    duplicates.size,
                    unusedApps.size
                )

                // Create comprehensive report
                val fullReport = StorageReport(
                    totalSpace = basicReport.totalSpace,
                    usedSpace = basicReport.usedSpace,
                    freeSpace = basicReport.freeSpace,
                    usagePercentage = basicReport.usagePercentage,
                    storageStatus = basicReport.storageStatus,
                    largeFiles = largeFiles,
                    duplicateFiles = duplicates,
                    unusedApps = unusedApps,
                    recommendations = recommendations
                )

                // Save to database
                val scanLog = com.example.drioddesk.data.local.entities.ScanLog(
                    userId = getUserId(),
                    scanType = Constants.SCAN_TYPE_STORAGE,
                    targetName = "Storage Analysis",
                    riskLevel = when (fullReport.storageStatus) {
                        "Critical" -> Constants.RISK_HIGH
                        "Warning" -> Constants.RISK_MEDIUM
                        else -> Constants.RISK_LOW
                    },
                    details = "Found ${largeFiles.size} large files, ${duplicates.size} duplicates, ${unusedApps.size} unused apps",
                    action = null,
                    scannedAt = System.currentTimeMillis()
                )
                scanRepository.insertScanLogWithNotification(
                    scanLog,
                    showNotification = fullReport.storageStatus == "Critical"
                )

                // Update UI
                withContext(Dispatchers.Main) {
                    _storageReport.value = fullReport
                    _analysisStatus.value = "Analysis complete"
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _analysisStatus.postValue("Analysis failed: ${e.message}")
            } finally {
                _isAnalyzing.postValue(false)
            }
        }
    }

    private fun generateRecommendations(
        report: StorageReport,
        largeFilesCount: Int,
        duplicatesCount: Int,
        unusedAppsCount: Int
    ): List<String> {
        val recommendations = mutableListOf<String>()

        when (report.storageStatus) {
            "Critical" -> {
                recommendations.add("Your storage is critically low. Immediate action required.")
                if (largeFilesCount > 0) {
                    recommendations.add("Delete or move $largeFilesCount large files to free up space.")
                }
            }
            "Warning" -> {
                recommendations.add("Your storage is getting full. Consider cleaning up soon.")
            }
            else -> {
                recommendations.add("Your storage is healthy.")
            }
        }

        if (duplicatesCount > 0) {
            recommendations.add("Remove $duplicatesCount duplicate files to save space.")
        }

        if (unusedAppsCount > 0) {
            recommendations.add("Uninstall $unusedAppsCount unused apps to free up space.")
        }

        if (largeFilesCount > 5) {
            recommendations.add("Review large files and consider backing them up to cloud storage.")
        }

        if (recommendations.size == 1 && report.storageStatus == "Healthy") {
            recommendations.add("Keep monitoring your storage regularly.")
        }

        return recommendations
    }

    private fun getUserId(): String {
        return preferencesManager.getUserId()
    }

    // Get storage summary
    fun getStorageSummary(): String {
        val report = _storageReport.value ?: return "No data available"
        return buildString {
            append("Storage: ${report.getUsagePercentageString()} used\n")
            append("Status: ${report.storageStatus}\n")
            append("Free: ${report.getFormattedFreeSpace()}")
        }
    }
}
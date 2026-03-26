package com.example.drioddesk.ui.security

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.drioddesk.DriodDeskApplication
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.example.drioddesk.data.repository.scan.ScanRepository
import com.example.drioddesk.models.SecurityReport
import com.example.drioddesk.utils.helpers.Constants
import com.example.drioddesk.utils.analyzers.SecurityAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SecurityViewModel(application: Application) : AndroidViewModel(application) {

    private val database = (application as DriodDeskApplication).database
    private val preferencesManager = PreferencesManager(application)

    private val scanRepository = ScanRepository(
        database.scanLogDao(),
        database.notificationDao()
    )
    private val securityAnalyzer = SecurityAnalyzer(application)

    // LiveData
    private val _isScanning = MutableLiveData(false)
    val isScanning: LiveData<Boolean> = _isScanning

    private val _scanStatus = MutableLiveData("Ready to scan")
    val scanStatus: LiveData<String> = _scanStatus

    private val _securityReports = MutableLiveData<List<SecurityReport>>()
    val securityReports: LiveData<List<SecurityReport>> = _securityReports

    private val _highRiskCount = MutableLiveData(0)
    val highRiskCount: LiveData<Int> = _highRiskCount

    private val _mediumRiskCount = MutableLiveData(0)
    val mediumRiskCount: LiveData<Int> = _mediumRiskCount

    private val _lowRiskCount = MutableLiveData(0)
    val lowRiskCount: LiveData<Int> = _lowRiskCount

    private val _lastScanTime = MutableLiveData(0L)
    val lastScanTime: LiveData<Long> = _lastScanTime

    private var allReports = listOf<SecurityReport>()
    private var currentFilter: String? = null

    init {
        loadSecurityData()
    }

    fun loadSecurityData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val stats = scanRepository.getScanStatistics(getUserId())

                withContext(Dispatchers.Main) {
                    _highRiskCount.value = stats.highRiskCount
                    _mediumRiskCount.value = stats.mediumRiskCount
                    _lowRiskCount.value = stats.lowRiskCount
                }

                val recentScans = scanRepository.getRecentScans(getUserId()).value ?: emptyList()
                if (recentScans.isNotEmpty()) {
                    _lastScanTime.postValue(recentScans.maxOf { it.scannedAt })
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _scanStatus.postValue("Error loading data")
            }
        }
    }

    fun startSecurityScan() {
        if (_isScanning.value == true) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isScanning.postValue(true)
                _scanStatus.postValue("Scanning installed apps...")

                val reports = securityAnalyzer.scanInstalledApps()
                allReports = reports

                reports.forEach { report ->
                    val scanLog = report.toScanLog(getUserId())
                    scanRepository.insertScanLogWithNotification(
                        scanLog,
                        showNotification = report.riskLevel == Constants.RISK_HIGH
                    )
                }

                withContext(Dispatchers.Main) {
                    _securityReports.value = reports
                    _highRiskCount.value = reports.count { it.riskLevel == Constants.RISK_HIGH }
                    _mediumRiskCount.value = reports.count { it.riskLevel == Constants.RISK_MEDIUM }
                    _lowRiskCount.value = reports.count { it.riskLevel == Constants.RISK_LOW }
                    _lastScanTime.value = System.currentTimeMillis()
                    _scanStatus.value = "Scan complete - ${reports.size} apps scanned"
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _scanStatus.postValue("Scan failed: ${e.message}")
            } finally {
                _isScanning.postValue(false)
            }
        }
    }

    fun filterByRiskLevel(riskLevel: String) {
        currentFilter = if (currentFilter == riskLevel) {
            _securityReports.value = allReports
            _scanStatus.value = "Showing all apps"
            null
        } else {
            val filtered = allReports.filter { it.riskLevel == riskLevel }
            _securityReports.value = filtered
            _scanStatus.value = "Showing ${riskLevel} risk apps"
            riskLevel
        }
    }

    private fun getUserId(): String {
        return preferencesManager.getUserId()
    }

    fun getDetailedStats(): Map<String, Any> {
        val reports = _securityReports.value ?: emptyList()
        return mapOf(
            "totalApps" to reports.size,
            "highRisk" to reports.count { it.riskLevel == Constants.RISK_HIGH },
            "mediumRisk" to reports.count { it.riskLevel == Constants.RISK_MEDIUM },
            "lowRisk" to reports.count { it.riskLevel == Constants.RISK_LOW },
            "totalRiskyPermissions" to reports.sumOf { it.riskyPermissions.size },
            "appsNeedingReview" to reports.count { it.shouldReview() }
        )
    }
}
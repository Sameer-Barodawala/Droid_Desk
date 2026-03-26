package com.example.drioddesk.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.drioddesk.DriodDeskApplication
import com.example.drioddesk.data.local.entities.User
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.example.drioddesk.data.repository.UserRepository
import com.example.drioddesk.data.repository.scan.ScanRepository
import com.example.drioddesk.utils.helpers.Constants
import com.example.drioddesk.utils.analyzers.StorageAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = (application as DriodDeskApplication).database
    private val preferencesManager = PreferencesManager(application)

    private val userRepository = UserRepository(database.userDao())
    private val scanRepository = ScanRepository(
        database.scanLogDao(),
        database.notificationDao()
    )
    private val storageAnalyzer = StorageAnalyzer(application)

    // LiveData
    val user: LiveData<User?> = userRepository.getFirstUser()

    val highRiskCount: LiveData<Int> = scanRepository.getCountByRiskLevel(
        getUserId(),
        Constants.RISK_HIGH
    )

    private val _storageUsage = MutableLiveData<Float>()
    val storageUsage: LiveData<Float> = _storageUsage

    private val _unreadEmailCount = MutableLiveData<Int>()
    val unreadEmailCount: LiveData<Int> = _unreadEmailCount

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val storageReport = storageAnalyzer.getStorageInfo()
                _storageUsage.postValue(storageReport.usagePercentage)
            } catch (e: Exception) {
                _storageUsage.postValue(0f)
            }

            _unreadEmailCount.postValue(generateMockEmailCount())

            userRepository.updateLastActive(getUserId())
        }
    }

    private fun getUserId(): String {
        return preferencesManager.getUserId()
    }

    private fun generateMockEmailCount(): Int {
        return (0..10).random()
    }

    fun startSecurityScan() {
        viewModelScope.launch(Dispatchers.IO) {
            com.example.drioddesk.service.SecurityScanService.start(
                getApplication<Application>().applicationContext
            )
        }
    }

    fun analyzeStorage() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val storageReport = storageAnalyzer.getStorageInfo()
                _storageUsage.postValue(storageReport.usagePercentage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
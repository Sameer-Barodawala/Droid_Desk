package com.example.drioddesk.ui.customization

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.drioddesk.DriodDeskApplication
import com.example.drioddesk.data.local.entities.User
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.example.drioddesk.data.repository.UserRepository
import com.example.drioddesk.utils.helpers.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CustomizationViewModel(application: Application) : AndroidViewModel(application) {

    private val database = (application as DriodDeskApplication).database
    private val preferencesManager = PreferencesManager(application)
    private val userRepository = UserRepository(database.userDao())

    // LiveData
    val user: LiveData<User?> = userRepository.getFirstUser()

    private val _floatingAssistantEnabled = MutableLiveData<Boolean>()
    val floatingAssistantEnabled: LiveData<Boolean> = _floatingAssistantEnabled

    private val _autoScanEnabled = MutableLiveData<Boolean>()
    val autoScanEnabled: LiveData<Boolean> = _autoScanEnabled

    private val _notificationsEnabled = MutableLiveData<Boolean>()
    val notificationsEnabled: LiveData<Boolean> = _notificationsEnabled

    private val _scanInterval = MutableLiveData<Long>()
    val scanInterval: LiveData<Long> = _scanInterval

    private val _saveResult = MutableLiveData<Boolean?>()
    val saveResult: LiveData<Boolean?> = _saveResult

    init {
        loadSettings()
    }

    fun loadSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Load preferences
                _floatingAssistantEnabled.postValue(
                    preferencesManager.getBoolean(Constants.PREF_FLOATING_ENABLED, true)
                )
                _autoScanEnabled.postValue(
                    preferencesManager.getBoolean(Constants.PREF_AUTO_SCAN, false)
                )
                _notificationsEnabled.postValue(
                    preferencesManager.getBoolean("notifications_enabled", true)
                )
                _scanInterval.postValue(
                    preferencesManager.getLong("scan_interval", Constants.SCAN_INTERVAL_HOURS)
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updatePetName(newName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Pet data lives in Firestore subcollection; store display name locally
                preferencesManager.putString("pet_display_name", newName)
                // Also update lastActiveAt on the local Room user
                val currentUser = user.value
                if (currentUser != null) {
                    userRepository.updateUser(
                        currentUser.copy(lastActiveAt = System.currentTimeMillis())
                    )
                }
                _saveResult.postValue(true)
            } catch (e: Exception) {
                e.printStackTrace()
                _saveResult.postValue(false)
            }
        }
    }

    fun updatePetColor(color: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Save pet color to preferences
                preferencesManager.putString("pet_color", color)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleFloatingAssistant(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                preferencesManager.putBoolean(Constants.PREF_FLOATING_ENABLED, enabled)
                _floatingAssistantEnabled.postValue(enabled)

                // Start or stop floating assistant service
                if (enabled) {
                    startFloatingAssistantService()
                } else {
                    stopFloatingAssistantService()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleAutoScan(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                preferencesManager.putBoolean(Constants.PREF_AUTO_SCAN, enabled)
                _autoScanEnabled.postValue(enabled)

                // Schedule or cancel auto scan
                if (enabled) {
                    scheduleAutoScan()
                } else {
                    cancelAutoScan()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                preferencesManager.putBoolean("notifications_enabled", enabled)
                _notificationsEnabled.postValue(enabled)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateScanInterval(hours: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                preferencesManager.putLong("scan_interval", hours)
                _scanInterval.postValue(hours)

                // Reschedule auto scan if enabled
                if (_autoScanEnabled.value == true) {
                    scheduleAutoScan()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Reset preferences to defaults
                preferencesManager.putBoolean(Constants.PREF_FLOATING_ENABLED, true)
                preferencesManager.putBoolean(Constants.PREF_AUTO_SCAN, false)
                preferencesManager.putBoolean("notifications_enabled", true)
                preferencesManager.putLong("scan_interval", Constants.SCAN_INTERVAL_HOURS)

                // Reset pet name in shared preferences
                preferencesManager.putString("pet_display_name", "DriodPet")
                // Update lastActiveAt on the Room user
                val currentUser = user.value
                if (currentUser != null) {
                    userRepository.updateUser(
                        currentUser.copy(lastActiveAt = System.currentTimeMillis())
                    )
                }

                // Reload settings
                loadSettings()
                _saveResult.postValue(true)
            } catch (e: Exception) {
                e.printStackTrace()
                _saveResult.postValue(false)
            }
        }
    }

    private fun startFloatingAssistantService() {
        // This will be implemented when FloatingAssistantService is created
        try {
            com.example.drioddesk.service.FloatingAssistantService.start(
                getApplication<Application>().applicationContext
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopFloatingAssistantService() {
        // This will be implemented when FloatingAssistantService is created
        try {
            com.example.drioddesk.service.FloatingAssistantService.stop(
                getApplication<Application>().applicationContext
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun scheduleAutoScan() {
        // This will be implemented with WorkManager
        // For now, just a placeholder
    }

    private fun cancelAutoScan() {
        // This will be implemented with WorkManager
        // For now, just a placeholder
    }
}
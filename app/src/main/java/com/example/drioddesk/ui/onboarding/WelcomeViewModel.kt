package com.example.drioddesk.ui.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class WelcomeViewModel(application: Application) : AndroidViewModel(application) {

    private val _userDetails = MutableLiveData<Map<String, String>>()
    val userDetails: LiveData<Map<String, String>> = _userDetails

    private val _permissions = MutableLiveData<MutableMap<String, Boolean>>(mutableMapOf())
    val permissions: LiveData<MutableMap<String, Boolean>> = _permissions

    fun saveUserDetails(username: String, email: String, phone: String, pass: String = "") {
        _userDetails.value = mapOf(
            "username" to username,
            "email" to email,
            "phone" to phone,
            "password" to pass
        )
    }

    fun updatePermission(permissionName: String, isGranted: Boolean) {
        val currentPermissions = _permissions.value ?: mutableMapOf()
        currentPermissions[permissionName] = isGranted
        _permissions.value = currentPermissions
    }

    fun getUserDetails(): Map<String, String>? = _userDetails.value
    fun getPermissions(): Map<String, Boolean>? = _permissions.value
}
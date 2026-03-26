package com.example.drioddesk.auth.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drioddesk.auth.AuthManager
import com.example.drioddesk.auth.models.AuthState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * ViewModel for Login screen
 */
class LoginViewModel : ViewModel() {

    private val authManager = AuthManager.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    /**
     * Sign in with email and password
     */
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val result = authManager.signIn(email, password)

            if (result.isSuccess) {
                val user = result.getOrNull()!!
                try {
                    val document = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(user.uid)
                        .get()
                        .await()
                    
                    val role = document.getString("role") ?: "user"
                    _authState.value = AuthState.Success(user.uid, role, "Welcome back, ${user.displayName ?: "User"}!")
                } catch (e: Exception) {
                    _authState.value = AuthState.Success(user.uid, "user", "Welcome back, ${user.displayName ?: "User"}!")
                }
            } else {
                val error = result.exceptionOrNull()?.message ?: "Login failed"
                _authState.value = AuthState.Error(getErrorMessage(error))
            }
        }
    }

    /**
     * Send password reset email
     */
    fun resetPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val result = authManager.resetPassword(email)

            _authState.value = if (result.isSuccess) {
                AuthState.Success("", "Password reset email sent. Check your inbox.")
            } else {
                val error = result.exceptionOrNull()?.message ?: "Failed to send reset email"
                AuthState.Error(getErrorMessage(error))
            }
        }
    }

    /**
     * Convert Firebase errors to user-friendly messages
     */
    private fun getErrorMessage(error: String): String {
        return when {
            error.contains("network", ignoreCase = true) ->
                "No internet connection. Please check your network."
            error.contains("password", ignoreCase = true) ->
                "Incorrect password. Please try again."
            error.contains("user not found", ignoreCase = true) ||
                    error.contains("no user", ignoreCase = true) ->
                "No account found with this email."
            error.contains("email", ignoreCase = true) ->
                "Invalid email format."
            error.contains("too many requests", ignoreCase = true) ->
                "Too many attempts. Please try again later."
            else -> error
        }
    }

    /**
     * Reset state to idle
     */
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
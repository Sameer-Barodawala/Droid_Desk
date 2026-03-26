package com.example.drioddesk.auth.models

/**
 * Represents the current authentication state
 */
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val userId: String, val role: String = "user", val message: String = "Login successful") : AuthState()
    data class Error(val message: String) : AuthState()
    object LoggedOut : AuthState()
}
package com.example.drioddesk.data.repository.user

import com.example.drioddesk.data.remote.firebase.auth.FirebaseAuthManager
import com.google.firebase.auth.FirebaseUser

/**
 * Repository for authentication operations
 */
class AuthRepository(
    private val authManager: FirebaseAuthManager = FirebaseAuthManager()
) {

    val currentUser: FirebaseUser?
        get() = authManager.currentUser

    val isUserLoggedIn: Boolean
        get() = authManager.isUserLoggedIn

    /**
     * Sign up new user
     */
    suspend fun signUp(email: String, password: String, displayName: String): Result<FirebaseUser> {
        // Validate inputs
        if (email.isBlank() || password.isBlank() || displayName.isBlank()) {
            return Result.failure(Exception("All fields are required"))
        }

        if (!isValidEmail(email)) {
            return Result.failure(Exception("Invalid email format"))
        }

        if (password.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters"))
        }

        return authManager.signUp(email, password, displayName)
    }

    /**
     * Sign in existing user
     */
    suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(Exception("Email and password are required"))
        }

        return authManager.signIn(email, password)
    }

    /**
     * Sign out current user
     */
    fun signOut() {
        authManager.signOut()
    }

    /**
     * Send password reset email
     */
    suspend fun resetPassword(email: String): Result<Unit> {
        if (email.isBlank()) {
            return Result.failure(Exception("Email is required"))
        }

        if (!isValidEmail(email)) {
            return Result.failure(Exception("Invalid email format"))
        }

        return authManager.sendPasswordResetEmail(email)
    }

    /**
     * Validate email format
     */
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
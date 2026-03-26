package com.example.drioddesk.auth

import com.example.drioddesk.data.repository.user.AuthRepository
import com.google.firebase.auth.FirebaseUser

/**
 * High-level authentication manager
 * Used by ViewModels and UI components
 */
class AuthManager(
    private val authRepository: AuthRepository = AuthRepository()
) {

    val currentUser: FirebaseUser?
        get() = authRepository.currentUser

    val isLoggedIn: Boolean
        get() = authRepository.isUserLoggedIn

    suspend fun signUp(email: String, password: String, name: String) =
        authRepository.signUp(email, password, name)

    suspend fun signIn(email: String, password: String) =
        authRepository.signIn(email, password)

    fun signOut() = authRepository.signOut()

    suspend fun resetPassword(email: String) =
        authRepository.resetPassword(email)

    companion object {
        @Volatile
        private var instance: AuthManager? = null

        fun getInstance(): AuthManager {
            return instance ?: synchronized(this) {
                instance ?: AuthManager().also { instance = it }
            }
        }
    }
}
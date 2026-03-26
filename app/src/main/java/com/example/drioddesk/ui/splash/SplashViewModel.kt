package com.example.drioddesk.ui.splash

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/**
 * ViewModel for Splash screen
 */
class SplashViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    /**
     * Check if user is logged in
     */
    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    /**
     * Ensure user is logged in (create anonymous account if needed)
     */
    suspend fun ensureUserLoggedIn(): Boolean {
        return try {
            if (auth.currentUser != null) {
                true // Already logged in
            } else {
                // Create anonymous account
                auth.signInAnonymously().await()
                true
            }
        } catch (e: Exception) {
            false
        }
    }
}
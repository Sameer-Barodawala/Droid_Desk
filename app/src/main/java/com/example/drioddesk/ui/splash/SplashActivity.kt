package com.example.drioddesk.ui.splash

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.drioddesk.MainActivity
import com.example.drioddesk.databinding.ActivitySplashBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Splash screen - checks auth state and routes user
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val viewModel: SplashViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Debug: Log current auth state
        logAuthState()

        checkAuthAndNavigate()
    }

    private fun logAuthState() {
        val user = auth.currentUser
        Log.d("SplashActivity", "=================================")
        Log.d("SplashActivity", "Current Auth State:")
        Log.d("SplashActivity", "User: ${user?.uid ?: "NOT LOGGED IN"}")
        Log.d("SplashActivity", "Email: ${user?.email ?: "N/A"}")
        Log.d("SplashActivity", "Display Name: ${user?.displayName ?: "N/A"}")
        Log.d("SplashActivity", "Is Anonymous: ${user?.isAnonymous ?: false}")
        Log.d("SplashActivity", "=================================")
    }

    private fun checkAuthAndNavigate() {
        lifecycleScope.launch {
            // Show splash for minimum 2 seconds
            delay(2000)

            val currentUser = auth.currentUser

            if (currentUser != null) {
                // User is logged in, go to main app
                Log.d("SplashActivity", "✅ User already logged in: ${currentUser.uid}")
                navigateToMain()
            } else {
                // User not logged in - auto-create anonymous account
                Log.d("SplashActivity", "⚠️ No user found, creating anonymous account...")
                ensureUserLoggedIn()
            }
        }
    }

    private fun ensureUserLoggedIn() {
        lifecycleScope.launch {
            try {
                // Create anonymous user account
                val result = auth.signInAnonymously().await()
                Log.d("SplashActivity", "✅ Auto-login successful: ${result.user?.uid}")

                // Navigate to main
                navigateToMain()

            } catch (e: Exception) {
                Log.e("SplashActivity", "❌ Auto-login failed: ${e.message}")
                // Still try to navigate (will show login if needed)
                navigateToAuth()
            }
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToAuth() {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("show_auth", true)
        }
        startActivity(intent)
        finish()
    }
}
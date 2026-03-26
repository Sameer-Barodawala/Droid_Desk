package com.example.drioddesk.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.example.drioddesk.MainActivity
import com.example.drioddesk.R
import com.example.drioddesk.data.local.preferences.PreferencesManager

class OnboardingActivity : AppCompatActivity() {

    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        preferencesManager = PreferencesManager(this)

        // Bypass ReCaptcha for testing Email/Password Signups (Fixes CONFIGURATION_NOT_FOUND error)
        com.google.firebase.auth.FirebaseAuth.getInstance().firebaseAuthSettings.setAppVerificationDisabledForTesting(true)

        // Disable old bypass logic
        // if (preferencesManager.isOnboardingCompleted()) {
        //     navigateToMain()
        //     return
        // }

        setContentView(R.layout.activity_onboarding)

        // Setup navigation
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.onboarding_nav_host) as NavHostFragment
            
        val navController = navHostFragment.navController
        val navGraph = navController.navInflater.inflate(R.navigation.onboarding_nav_graph)
        
        if (intent.getBooleanExtra("start_signup", false)) {
            navGraph.setStartDestination(R.id.welcomeFragment)
        } else {
            navGraph.setStartDestination(R.id.loginFragment)
        }
        
        navController.graph = navGraph

        // ✅ Handle back press (replaces deprecated onBackPressed)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Prevent back navigation during onboarding
                // User must complete the flow
                // Do nothing - blocks back button
            }
        })
    }

    fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
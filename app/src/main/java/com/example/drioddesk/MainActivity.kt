package com.example.drioddesk

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.example.drioddesk.service.FloatingAssistantService
import com.example.drioddesk.utils.helpers.PermissionHelper
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var permissionHelper: PermissionHelper
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)  // ✅ MUST BE FIRST
        setContentView(R.layout.activity_main)

        // Initialize helpers
        permissionHelper = PermissionHelper(this)
        preferencesManager = PreferencesManager(this)

        // Setup navigation and toolbar
        setupNavigation()

        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Check permissions
        checkAndRequestPermissions()

        // Initialize user if first launch
        if (preferencesManager.isFirstLaunch()) {
            initializeFirstLaunch()
        }

        // Start floating assistant if enabled and has permission
        if (preferencesManager.isFloatingEnabled() && permissionHelper.hasOverlayPermission()) {
            FloatingAssistantService.start(this)
        }

        // Test Firebase connection (AFTER everything else is initialized)
        testFirebaseConnection()
    }

    private fun testFirebaseConnection() {
        val firestore = FirebaseFirestore.getInstance()

        // Test 1: Create a test collection
        firestore.collection("test").add(
            mapOf(
                "timestamp" to System.currentTimeMillis(),
                "message" to "Firebase is working!",
                "user" to "test_user"
            )
        ).addOnSuccessListener { documentRef ->
            Log.d("Firebase", "✅ Test document created with ID: ${documentRef.id}")
            Toast.makeText(this, "Firebase connected! Check console.", Toast.LENGTH_LONG).show()

            // Test 2: Create a sample review
            createSampleReview()

        }.addOnFailureListener { e ->
            Log.e("Firebase", "❌ Firebase failed", e)
            Toast.makeText(this, "Firebase error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun createSampleReview() {
        val firestore = FirebaseFirestore.getInstance()

        val sampleReview = mapOf(
            "userId" to "1",
            "updateVersion" to "Android 14",
            "rating" to 4.5,
            "comment" to "Great update! Everything works smoothly.",
            "deviceModel" to android.os.Build.MODEL,
            "androidVersion" to android.os.Build.VERSION.RELEASE,
            "submittedAt" to System.currentTimeMillis(),
            "isSynced" to true
        )

        firestore.collection("reviews").add(sampleReview)
            .addOnSuccessListener { docRef ->
                Log.d("Firebase", "✅ Sample review created with ID: ${docRef.id}")
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "❌ Review creation failed", e)
            }
    }
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Set the graph dynamically based on auth state
        val inflater = navController.navInflater
        val graph = inflater.inflate(R.navigation.auth_nav_graph)
        
        val authManager = com.example.drioddesk.auth.AuthManager.getInstance()
        if (authManager.isLoggedIn) {
            // Check if user is developer (synchronously if possible, or just default to home for now, 
            // the logic is ideally in a Splash or ViewModel, but we'll let auth flow handle it if needed.
            // Actually, if we just set start destination to homeFragment, they bypass login.
            graph.setStartDestination(R.id.nav_graph)
        } else {
            graph.setStartDestination(R.id.loginFragment)
        }
        navController.graph = graph

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setupWithNavController(navController)

        // Hide bottom nav on specific screens
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.loginFragment, 
                R.id.developerDashboardFragment -> {
                    bottomNav.visibility = android.view.View.GONE
                }
                else -> {
                    bottomNav.visibility = android.view.View.VISIBLE
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.top_app_bar, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_home -> {
                val navController = (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
                navController.navigate(R.id.homeFragment)
                true
            }
            R.id.action_profile -> {
                val navController = (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
                navController.navigate(R.id.profileFragment)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun checkAndRequestPermissions() {
        // Check overlay permission
        if (!permissionHelper.hasOverlayPermission()) {
            permissionHelper.requestOverlayPermission(this)
        }

        // Check storage permission
        if (!permissionHelper.hasStoragePermission()) {
            permissionHelper.requestStoragePermission(this)
        }

        // Check notification permission (Android 13+)
        if (!permissionHelper.hasNotificationPermission()) {
            permissionHelper.requestNotificationPermission(this)
        }

        // Check audio permission
        if (!permissionHelper.hasRecordAudioPermission()) {
            permissionHelper.requestRecordAudioPermission(this)
        }
    }

    private fun initializeFirstLaunch() {
        CoroutineScope(Dispatchers.IO).launch {
            val app = application as DriodDeskApplication
            val userRepository = com.example.drioddesk.data.repository.UserRepository(
                app.database.userDao()
            )

            // Create default user
            val userId = userRepository.createDefaultUser("User")
            preferencesManager.setUserId("1")
            preferencesManager.setFirstLaunchComplete()
        }
    }

    override fun onResume() {
        super.onResume()
        // Start floating assistant if enabled and has permission
        if (preferencesManager.isFloatingEnabled() && permissionHelper.hasOverlayPermission()) {
            FloatingAssistantService.start(this)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Don't stop floating service when activity closes
        // It should continue running in background
    }
}
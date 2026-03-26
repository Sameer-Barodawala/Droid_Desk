package com.example.drioddesk.ui.onboarding

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.drioddesk.DriodDeskApplication
import com.example.drioddesk.data.local.entities.User
import com.example.drioddesk.data.local.entities.UserPreferences
import com.example.drioddesk.data.local.entities.UserStats
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.example.drioddesk.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OnboardingSummaryViewModel(application: Application) : AndroidViewModel(application) {

    private val database = (application as DriodDeskApplication).database
    private val userRepository = UserRepository(database.userDao())

    fun saveOnboardingData(
        context: Context,
        welcomeViewModel: WelcomeViewModel,
        petViewModel: PetSelectionViewModel,
        uid: String = "1"
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val preferencesManager = PreferencesManager(context)

                // Get user details
                val userDetails = welcomeViewModel.getUserDetails()
                val permissions = welcomeViewModel.getPermissions()
                val petData = petViewModel.getPetSelectionData()

                // Determine pet display name from selection (stored in prefs only)
                val petDisplayName = when (petData["type"]) {
                    "model"   -> petData["modelName"] as? String ?: "Pet"
                    "drawing" -> "Custom Pet"
                    else      -> "DriodPet"
                }
                val notificationsGranted = permissions?.get("notification") ?: true

                // Create user entity using the new schema
                val user = User(
                    userId      = uid,
                    displayName = userDetails?.get("username") ?: "User",
                    email       = userDetails?.get("email") ?: "",
                    role        = "user",
                    stats       = UserStats(),
                    preferences = UserPreferences(
                        voiceEnabled          = true,
                        theme                 = "system",
                        notificationsEnabled  = notificationsGranted
                    ),
                    createdAt   = System.currentTimeMillis(),
                    lastActiveAt = System.currentTimeMillis()
                )

                // Store pet display name in SharedPreferences (pets live in Firestore)
                preferencesManager.putString("pet_display_name", petDisplayName)

                // Insert user into database
                userRepository.insertUser(user)

                // Save user ID to preferences
                preferencesManager.setUserId(user.userId)

                // Save pet selection data
                if (petData["type"] == "model") {
                    preferencesManager.putInt("pet_model_id", petData["modelId"] as? Int ?: -1)
                    preferencesManager.putString("pet_model_emoji", petData["modelEmoji"] as? String ?: "🐶")
                } else if (petData["type"] == "drawing") {
                    preferencesManager.putString("pet_drawing_path", petData["drawingPath"] as? String ?: "")
                }

                // Save permissions granted
                preferencesManager.putBoolean("permission_sms", permissions?.get("sms") ?: false)
                preferencesManager.putBoolean("permission_contacts", permissions?.get("contacts") ?: false)
                preferencesManager.putBoolean("permission_storage", permissions?.get("storage") ?: false)
                preferencesManager.putBoolean("permission_notification", permissions?.get("notification") ?: false)

                // Mark onboarding as completed
                preferencesManager.setOnboardingCompleted()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
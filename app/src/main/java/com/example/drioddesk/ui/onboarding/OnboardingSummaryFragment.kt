package com.example.drioddesk.ui.onboarding

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.drioddesk.R
import com.google.android.material.card.MaterialCardView

class OnboardingSummaryFragment : Fragment() {

    private lateinit var viewModel: OnboardingSummaryViewModel

    // Views
    private lateinit var petPreviewImage: ImageView
    private lateinit var petPreviewEmoji: TextView
    private lateinit var usernameText: TextView
    private lateinit var emailText: TextView
    private lateinit var phoneText: TextView
    private lateinit var petTypeText: TextView
    private lateinit var smsPermissionCard: MaterialCardView
    private lateinit var contactsPermissionCard: MaterialCardView
    private lateinit var storagePermissionCard: MaterialCardView
    private lateinit var notificationPermissionCard: MaterialCardView
    private lateinit var smsStatusText: TextView
    private lateinit var contactsStatusText: TextView
    private lateinit var storageStatusText: TextView
    private lateinit var notificationStatusText: TextView
    private lateinit var finishButton: Button
    private lateinit var backButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_onboarding_summary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[OnboardingSummaryViewModel::class.java]

        initializeViews(view)
        loadSummaryData()
        setupButtons()
    }

    private fun initializeViews(view: View) {
        petPreviewImage = view.findViewById(R.id.pet_preview_image)
        petPreviewEmoji = view.findViewById(R.id.pet_preview_emoji)
        usernameText = view.findViewById(R.id.username_text)
        emailText = view.findViewById(R.id.email_text)
        phoneText = view.findViewById(R.id.phone_text)
        petTypeText = view.findViewById(R.id.pet_type_text)
        smsPermissionCard = view.findViewById(R.id.sms_permission_card)
        contactsPermissionCard = view.findViewById(R.id.contacts_permission_card)
        storagePermissionCard = view.findViewById(R.id.storage_permission_card)
        notificationPermissionCard = view.findViewById(R.id.notification_permission_card)
        smsStatusText = view.findViewById(R.id.sms_status_text)
        contactsStatusText = view.findViewById(R.id.contacts_status_text)
        storageStatusText = view.findViewById(R.id.storage_status_text)
        notificationStatusText = view.findViewById(R.id.notification_status_text)
        finishButton = view.findViewById(R.id.btn_finish)
        backButton = view.findViewById(R.id.btn_back)
    }

    private fun loadSummaryData() {
        // Load data from shared ViewModels through the activity
        val welcomeVM = ViewModelProvider(requireActivity())[WelcomeViewModel::class.java]
        val petVM = ViewModelProvider(requireActivity())[PetSelectionViewModel::class.java]

        // Display user details
        welcomeVM.userDetails.value?.let { details ->
            usernameText.text = "Username: ${details["username"]}"
            emailText.text = "Email: ${details["email"]}"
            phoneText.text = "Phone: ${details["phone"]}"
        }

        // Display pet selection
        petVM.selectedPetType.value?.let { type ->
            when (type) {
                "model" -> {
                    petTypeText.text = "Selected: ${petVM.selectedModelName.value}"
                    petPreviewImage.visibility = View.GONE
                    petPreviewEmoji.visibility = View.VISIBLE
                    petPreviewEmoji.text = petVM.selectedModelEmoji.value ?: "🐶"
                }
                "drawing" -> {
                    petTypeText.text = "Selected: Custom Drawing"
                    // Load custom drawing
                    petVM.customDrawingPath.value?.let { path ->
                        val bitmap = BitmapFactory.decodeFile(path)
                        petPreviewImage.setImageBitmap(bitmap)
                    }
                }

                else -> {}
            }
        }

        // Display permissions
        welcomeVM.permissions.value?.let { permissions ->
            updatePermissionStatus(
                smsStatusText,
                smsPermissionCard,
                permissions["sms"] ?: false
            )
            updatePermissionStatus(
                contactsStatusText,
                contactsPermissionCard,
                permissions["contacts"] ?: false
            )
            updatePermissionStatus(
                storageStatusText,
                storagePermissionCard,
                permissions["storage"] ?: false
            )
            updatePermissionStatus(
                notificationStatusText,
                notificationPermissionCard,
                permissions["notification"] ?: false
            )
        }
    }

    private fun updatePermissionStatus(
        statusText: TextView,
        card: MaterialCardView,
        isGranted: Boolean
    ) {
        if (isGranted) {
            statusText.text = "✓ Granted"
            statusText.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
            card.setCardBackgroundColor(resources.getColor(android.R.color.holo_green_light, null))
        } else {
            statusText.text = "✗ Not Granted"
            statusText.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
            card.setCardBackgroundColor(resources.getColor(android.R.color.holo_orange_light, null))
        }
    }

    private fun setupButtons() {
        backButton.setOnClickListener {
            requireActivity().onBackPressed()
        }

        finishButton.setOnClickListener {
            completeOnboarding()
        }
    }

    private fun completeOnboarding() {
        val welcomeVM = ViewModelProvider(requireActivity())[WelcomeViewModel::class.java]
        val email = welcomeVM.userDetails.value?.get("email")
        val pass = welcomeVM.userDetails.value?.get("password")
        val username = welcomeVM.userDetails.value?.get("username") ?: "Droid User"

        if (email.isNullOrEmpty() || pass.isNullOrEmpty()) {
            android.widget.Toast.makeText(context, "Missing credentials. Cannot sign up.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        finishButton.isEnabled = false
        
        com.google.firebase.auth.FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = task.result?.user?.uid ?: "1"
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val currentTime = System.currentTimeMillis()
                    val userMap = hashMapOf(
                        "uid" to uid,
                        "email" to email,
                        "displayName" to username,
                        "photoUrl" to "",
                        "phoneNumber" to "",
                        "role" to "user",
                        "createdAt" to currentTime,
                        "lastActive" to currentTime,
                        "stats" to hashMapOf(
                            "votesGiven" to 0,
                            "featuresSubmitted" to 0,
                            "achievementPoints" to 0
                        ),
                        "preferences" to hashMapOf(
                            "voiceEnabled" to true,
                            "theme" to "system",
                            "notificationsEnabled" to true
                        )
                    )
                    
                    val petMap = hashMapOf(
                        "name" to "DroidDesk Pet",
                        "createdAt" to currentTime,
                        "level" to 1,
                        "experience" to 0,
                        "customization" to hashMapOf(
                            "color" to "default",
                            "emoji" to (ViewModelProvider(requireActivity())[PetSelectionViewModel::class.java].selectedModelEmoji.value ?: "🐶"),
                            "accessories" to emptyList<String>(),
                            "mood" to "happy",
                            "outfit" to "none"
                        ),
                        "voiceSettings" to hashMapOf(
                            "enabled" to true,
                            "pitch" to 1.0f,
                            "speed" to 1.0f,
                            "accent" to "default"
                        ),
                        "stats" to hashMapOf(
                            "optimizationScore" to 100,
                            "securityScore" to 100,
                            "activityLevel" to "normal"
                        )
                    )
                    
                    val batch = db.batch()
                    val userRef = db.collection("users").document(uid)
                    batch.set(userRef, userMap)
                    val petRef = userRef.collection("pets").document("default_pet")
                    batch.set(petRef, petMap)

                    batch.commit()
                        .addOnSuccessListener {
                            android.util.Log.d("OnboardingSummary", "User stored successfully in Firestore")
                        }
                        .addOnFailureListener { e ->
                            android.util.Log.e("OnboardingSummary", "Failed to store user in Firestore", e)
                            android.widget.Toast.makeText(context, "Cloud sync failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                        }

                    // Save all local data
                    viewModel.saveOnboardingData(
                        requireContext(),
                        welcomeVM,
                        ViewModelProvider(requireActivity())[PetSelectionViewModel::class.java],
                        uid
                    )

                    // Navigate to main app
                    if (isAdded) {
                        (requireActivity() as OnboardingActivity).navigateToMain()
                    }
                } else {
                    finishButton.isEnabled = true
                    android.widget.Toast.makeText(context, "Signup failed: ${task.exception?.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
    }
}
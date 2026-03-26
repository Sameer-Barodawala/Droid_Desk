package com.example.drioddesk.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.example.drioddesk.data.remote.firestore.SocialRepository
import com.example.drioddesk.ui.onboarding.OnboardingActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private lateinit var preferencesManager: PreferencesManager
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val socialRepository = SocialRepository()
    private lateinit var achievementAdapter: AchievementAdapter
    private lateinit var customPetAdapter: CustomPetAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferencesManager = PreferencesManager(requireContext())

        val tvUserName: TextView = view.findViewById(R.id.tv_user_name)
        tvUserName.text = auth.currentUser?.displayName ?: "Droid User"

        val petEmoji = preferencesManager.getString("pet_model_emoji", "🐶")
        val customPetPath = preferencesManager.getString("pet_drawing_path", null)
        val legacyCustomPetPath = preferencesManager.getString("selected_custom_pet", null)
        
        val validCustomPath = if (!customPetPath.isNullOrEmpty() && java.io.File(customPetPath).exists()) customPetPath
                              else if (!legacyCustomPetPath.isNullOrEmpty() && java.io.File(legacyCustomPetPath).exists()) legacyCustomPetPath
                              else null

        val profileImage = view.findViewById<android.widget.ImageView>(R.id.profile_image)
        val profileEmoji = view.findViewById<android.widget.TextView>(R.id.profile_emoji)

        if (validCustomPath != null) {
            val bitmap = android.graphics.BitmapFactory.decodeFile(validCustomPath)
            profileImage.setImageBitmap(bitmap)
            profileImage.visibility = View.VISIBLE
            profileEmoji.visibility = View.GONE
        } else {
            profileEmoji.text = petEmoji
            profileEmoji.visibility = View.VISIBLE
            profileImage.visibility = View.GONE
        }

        val rvAchievements: RecyclerView = view.findViewById(R.id.rv_achievements)
        achievementAdapter = AchievementAdapter(emptyList())
        rvAchievements.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        rvAchievements.adapter = achievementAdapter

        val rvCustomPets: RecyclerView = view.findViewById(R.id.rv_custom_pets)
        customPetAdapter = CustomPetAdapter(emptyList()) { path ->
            preferencesManager.putString("selected_custom_pet", path)
            Toast.makeText(context, "Selected as active pet!", Toast.LENGTH_SHORT).show()
            // Optionally restart floating service to reflect
        }
        rvCustomPets.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        rvCustomPets.adapter = customPetAdapter

        view.findViewById<MaterialButton>(R.id.btn_my_pets).setOnClickListener {
            androidx.navigation.Navigation.findNavController(view).navigate(R.id.petShowcaseFragment)
        }

        view.findViewById<MaterialButton>(R.id.btn_leaderboards).setOnClickListener {
            androidx.navigation.Navigation.findNavController(view).navigate(R.id.leaderboardFragment)
        }



        view.findViewById<MaterialButton>(R.id.btn_logout).setOnClickListener {
            performLogout()
        }

        loadAchievements()
        loadCustomPets()
    }

    private fun loadCustomPets() {
        val uploadDir = java.io.File(requireContext().filesDir, "uploads")
        if (uploadDir.exists()) {
            val files = uploadDir.listFiles()?.filter { it.name.startsWith("custom_pet_") }
            if (files != null) {
                val paths = files.map { it.absolutePath }
                customPetAdapter.updateData(paths)
            }
        }
    }

    private fun loadAchievements() {
        val userId = auth.currentUser?.uid ?: preferencesManager.getUserId() ?: "anonymous"
        viewLifecycleOwner.lifecycleScope.launch {
            val achievements = socialRepository.getUserAchievements(userId)
            achievementAdapter.updateData(achievements)
        }
    }

    private fun performLogout() {
        auth.signOut()
        preferencesManager.setUserId("")
        val intent = Intent(requireContext(), com.example.drioddesk.MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}

package com.example.drioddesk.ui.community

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.remote.firebase.models.PetShowcaseModel
import com.example.drioddesk.data.remote.firestore.SocialRepository
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class PetShowcaseFragment : Fragment() {

    private val socialRepository = SocialRepository()
    private lateinit var showcaseAdapter: PetShowcaseAdapter
    private val auth by lazy { FirebaseAuth.getInstance() }
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_pet_showcase, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferencesManager = PreferencesManager(requireContext())

        val rvShowcase = view.findViewById<RecyclerView>(R.id.rv_pet_showcase)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar)
        val btnPublish = view.findViewById<MaterialButton>(R.id.btn_publish_my_pet)

        showcaseAdapter = PetShowcaseAdapter(emptyList()) { showcase, isLiking ->
            submitLike(showcase.id, isLiking)
        }

        rvShowcase.layoutManager = LinearLayoutManager(context)
        rvShowcase.adapter = showcaseAdapter

        btnPublish.setOnClickListener {
            publishMyPet()
        }

        loadShowcases(progressBar)
    }

    private fun loadShowcases(progressBar: ProgressBar?) {
        progressBar?.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            val showcases = socialRepository.getShowcaseFeed()
            showcaseAdapter.updateData(showcases)
            progressBar?.visibility = View.GONE
        }
    }

    private fun publishMyPet() {
        val userId = auth.currentUser?.uid ?: preferencesManager.getUserId() ?: "anonymous"
        val userName = auth.currentUser?.displayName ?: "Droid User"
        
        // Simulating pet extraction from local preferences/DB for now
        val showcaseModel = PetShowcaseModel(
            userId = userId,
            userName = userName,
            petName = "My Droid Desk Pet",
            optimizationScore = 95,
            securityScore = 90
        )
        
        viewLifecycleOwner.lifecycleScope.launch {
            val success = socialRepository.publishPetToShowcase(showcaseModel)
            if (success) {
                Toast.makeText(context, "Pet published to Showcase!", Toast.LENGTH_SHORT).show()
                loadShowcases(null)
            } else {
                Toast.makeText(context, "Failed to publish pet", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun submitLike(showcaseId: String, isLiking: Boolean) {
        val userId = auth.currentUser?.uid ?: preferencesManager.getUserId() ?: "anonymous"

        viewLifecycleOwner.lifecycleScope.launch {
            val success = socialRepository.likeShowcasePet(showcaseId, userId, isLiking)
            if (success) {
                loadShowcases(null)
            } else {
                Toast.makeText(context, "Failed to like pet", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

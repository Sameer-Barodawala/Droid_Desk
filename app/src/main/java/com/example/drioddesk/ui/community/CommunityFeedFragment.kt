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
import com.example.drioddesk.data.remote.firebase.models.VoteModel
import com.example.drioddesk.data.remote.firestore.CommunityRepository
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class CommunityFeedFragment : Fragment() {

    private val communityRepository = CommunityRepository()
    private lateinit var featureAdapter: FeatureAdapter
    private val auth by lazy { FirebaseAuth.getInstance() }
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_community_feed, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferencesManager = PreferencesManager(requireContext())

        val rvFeatures = view.findViewById<RecyclerView>(R.id.rv_features)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar)

        featureAdapter = FeatureAdapter(emptyList(),
            onUpvote = { feature ->
                submitVote(feature.id, "up")
            },
            onDownvote = { feature ->
                submitVote(feature.id, "down")
            }
        )
        
        rvFeatures.layoutManager = LinearLayoutManager(context)
        rvFeatures.adapter = featureAdapter

        val fabSubmit = view.findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fab_submit_feature)
        fabSubmit.setOnClickListener {
            showSubmitFeatureDialog()
        }

        loadFeatures(progressBar)
    }

    private fun showSubmitFeatureDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_submit_feature, null)
        val titleInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.input_feature_title)
        val descriptionInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.input_feature_desc)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Submit Feature Idea")
            .setView(dialogView as View)
            .setPositiveButton("Submit") { _, _ ->
                val title = titleInput.text.toString()
                val desc = descriptionInput.text.toString()
                if (title.isNotBlank() && desc.isNotBlank()) {
                    submitNewFeature(title, desc)
                } else {
                    Toast.makeText(requireContext(), "Title and description are required.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun submitNewFeature(title: String, description: String) {
        val progressBar = view?.findViewById<ProgressBar>(R.id.progress_bar)
        progressBar?.visibility = View.VISIBLE
        val userId = auth.currentUser?.uid ?: preferencesManager.getUserId() ?: "anonymous"
        viewLifecycleOwner.lifecycleScope.launch {
            val feature = com.example.drioddesk.data.remote.firebase.models.FeatureModel(
                title = title,
                description = description,
                submittedBy = userId,
                submittedByName = auth.currentUser?.displayName ?: "Droid User"
            )
            val success = communityRepository.submitFeature(feature)
            progressBar?.visibility = View.GONE
            if (success) {
                Toast.makeText(requireContext(), "Feature submitted successfully!", Toast.LENGTH_SHORT).show()
                loadFeatures(progressBar)
            } else {
                Toast.makeText(requireContext(), "Failed to submit feature.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadFeatures(progressBar: ProgressBar?) {
        progressBar?.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            val features = communityRepository.getTrendingFeatures()
            featureAdapter.updateData(features)
            progressBar?.visibility = View.GONE
        }
    }

    private fun submitVote(featureId: String, voteType: String) {
        val userId = auth.currentUser?.uid ?: preferencesManager.getUserId() ?: "anonymous"
        val vote = VoteModel(
            userId = userId,
            featureId = featureId,
            voteType = voteType
        )

        viewLifecycleOwner.lifecycleScope.launch {
            val success = communityRepository.submitVote(vote)
            if (success) {
                Toast.makeText(context, "Vote recorded!", Toast.LENGTH_SHORT).show()
                loadFeatures(null) // Refresh feed to show new score
            } else {
                Toast.makeText(context, "Failed to vote", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

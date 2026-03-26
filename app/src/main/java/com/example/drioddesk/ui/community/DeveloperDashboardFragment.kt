package com.example.drioddesk.ui.community

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.remote.firebase.models.FeatureModel
import com.example.drioddesk.data.remote.firestore.CommunityRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class DeveloperDashboardFragment : Fragment() {

    private val communityRepository = CommunityRepository()
    private val auth by lazy { FirebaseAuth.getInstance() }
    private lateinit var adminUsersAdapter: AdminUsersAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_developer_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ── Metrics ─────────────────────────────────────────────────────
        val tvUsers    = view.findViewById<android.widget.TextView>(R.id.tv_metric_users)
        val tvFeatures = view.findViewById<android.widget.TextView>(R.id.tv_metric_features)
        val tvVotes    = view.findViewById<android.widget.TextView>(R.id.tv_metric_votes)

        // ── Admin Users RecyclerView ─────────────────────────────────────
        val rvAdminUsers = view.findViewById<RecyclerView>(R.id.rv_admin_users)
        rvAdminUsers.layoutManager = LinearLayoutManager(context)
        rvAdminUsers.isNestedScrollingEnabled = false

        // Pass viewLifecycleOwner so the adapter can launch coroutines safely
        adminUsersAdapter = AdminUsersAdapter(viewLifecycleOwner) { user ->
            Toast.makeText(context, "User: ${user.displayName}", Toast.LENGTH_SHORT).show()
        }
        rvAdminUsers.adapter = adminUsersAdapter

        // ── Fetch all users from Firestore ──────────────────────────────
        val firestore = FirebaseFirestore.getInstance()

        firestore.collection("users").get()
            .addOnSuccessListener { querySnapshot ->
                // Update metric count
                tvUsers.text = querySnapshot.size().toString()

                val usersList = querySnapshot.documents.mapNotNull { doc ->
                    val name      = doc.getString("displayName") ?: "Unknown User"
                    val email     = doc.getString("email")       ?: "no-email@example.com"
                    val role      = doc.getString("role")        ?: "user"
                    val createdAt = doc.getLong("createdAt")     ?: 0L
                    AdminUser(doc.id, name, email, role, createdAt)
                }

                // Sort newest first
                val sorted = usersList.sortedByDescending { it.createdAt }
                adminUsersAdapter.setUsers(sorted)
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to load users", Toast.LENGTH_SHORT).show()
            }

        firestore.collection("features").get()
            .addOnSuccessListener { tvFeatures.text = it.size().toString() }

        firestore.collection("votes").get()
            .addOnSuccessListener { tvVotes.text = it.size().toString() }

        // ── Feature Submission Form ──────────────────────────────────────
        val etTitle    = view.findViewById<TextInputEditText>(R.id.et_feature_title)
        val etDesc     = view.findViewById<TextInputEditText>(R.id.et_feature_desc)
        val etCategory = view.findViewById<TextInputEditText>(R.id.et_feature_category)
        val btnSubmit  = view.findViewById<MaterialButton>(R.id.btn_submit_feature)

        btnSubmit.setOnClickListener {
            val title    = etTitle.text.toString().trim()
            val desc     = etDesc.text.toString().trim()
            val category = etCategory.text.toString().trim()

            if (title.isEmpty() || desc.isEmpty() || category.isEmpty()) {
                Toast.makeText(context, "Please fill out all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val feature = FeatureModel(
                title          = title,
                description    = desc,
                category       = category,
                status         = "testing",
                submittedBy    = auth.currentUser?.uid     ?: "anonymous",
                submittedByName = auth.currentUser?.displayName ?: "Developer"
            )

            btnSubmit.isEnabled = false
            btnSubmit.text      = "Publishing…"

            viewLifecycleOwner.lifecycleScope.launch {
                val success = communityRepository.submitFeature(feature)
                if (success) {
                    Toast.makeText(context, "Feature published successfully!", Toast.LENGTH_SHORT).show()
                    etTitle.text?.clear()
                    etDesc.text?.clear()
                    etCategory.text?.clear()
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                } else {
                    Toast.makeText(context, "Failed to publish feature.", Toast.LENGTH_SHORT).show()
                }
                btnSubmit.isEnabled = true
                btnSubmit.text      = "Publish Feature to Feed"
            }
        }
    }
}

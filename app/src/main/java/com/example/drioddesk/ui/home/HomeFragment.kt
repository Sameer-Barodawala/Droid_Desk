package com.example.drioddesk.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.drioddesk.R
import com.google.android.material.card.MaterialCardView

class HomeFragment : Fragment() {

    private lateinit var viewModel: HomeViewModel

    // Views
    private lateinit var welcomeText: TextView
    private lateinit var petStatus: TextView
    private lateinit var securityCount: TextView
    private lateinit var storagePercentage: TextView
    private lateinit var emailCount: TextView
    private lateinit var btnSecurityScan: MaterialCardView
    private lateinit var btnStorageClean: MaterialCardView
    private lateinit var btnReview: MaterialCardView // NEW: Review button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        // Find views
        initializeViews(view)

        // Setup observers
        setupObservers()

        // Setup click listeners
        setupClickListeners()

        // Load data
        viewModel.loadHomeData()
    }

    private fun initializeViews(view: View) {
        welcomeText = view.findViewById(R.id.welcome_text)
        petStatus = view.findViewById(R.id.pet_status)
        securityCount = view.findViewById(R.id.security_count)
        storagePercentage = view.findViewById(R.id.storage_percentage)
        emailCount = view.findViewById(R.id.email_count)
        btnSecurityScan = view.findViewById(R.id.btn_security_scan)
        btnStorageClean = view.findViewById(R.id.btn_storage_clean)
        btnReview = view.findViewById(R.id.btn_review) // NEW: Initialize review button
    }

    private fun setupObservers() {
        // Observe user data
        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                welcomeText.text = "Welcome back, ${it.displayName}!"
                petStatus.text = "Your assistant ${it.displayName} is active"
            }
        }

        // Observe security count
        viewModel.highRiskCount.observe(viewLifecycleOwner) { count ->
            securityCount.text = count.toString()
        }

        // Observe storage percentage
        viewModel.storageUsage.observe(viewLifecycleOwner) { percentage ->
            storagePercentage.text = String.format("%.0f%%", percentage * 100)
        }

        // Observe email count
        viewModel.unreadEmailCount.observe(viewLifecycleOwner) { count ->
            emailCount.text = count.toString()
        }
    }

    private fun setupClickListeners() {
        btnSecurityScan.setOnClickListener {
            findNavController().navigate(R.id.securityFragment)
        }

        btnStorageClean.setOnClickListener {
            findNavController().navigate(R.id.storageFragment)
        }

        btnReview.setOnClickListener {
            findNavController().navigate(R.id.reviewFragment)
        }
        
        view?.findViewById<MaterialCardView>(R.id.btn_playground)?.setOnClickListener {
            findNavController().navigate(R.id.playgroundFragment)
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when fragment becomes visible
        viewModel.loadHomeData()
    }
}
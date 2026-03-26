

package com.example.drioddesk.ui.storage

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.drioddesk.R
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.CircularProgressIndicator

class StorageFragment : Fragment() {

    private lateinit var viewModel: StorageViewModel

    // Views
    private lateinit var analyzeButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var storageProgress: CircularProgressIndicator
    private lateinit var usagePercentage: TextView
    private lateinit var usedSpaceText: TextView
    private lateinit var freeSpaceText: TextView
    private lateinit var totalSpaceText: TextView
    private lateinit var storageStatusCard: MaterialCardView
    private lateinit var storageStatusText: TextView
    private lateinit var storageStatusIcon: TextView
    private lateinit var largeFilesCount: TextView
    private lateinit var duplicatesCount: TextView
    private lateinit var unusedAppsCount: TextView
    private lateinit var potentialSpaceText: TextView
    private lateinit var recommendationsText: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_storage, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[StorageViewModel::class.java]

        // Find views
        initializeViews(view)

        // Setup observers
        setupObservers()

        // Setup click listeners
        setupClickListeners()

        // Load initial data
        viewModel.loadStorageData()
    }

    private fun initializeViews(view: View) {
        analyzeButton = view.findViewById(R.id.btn_analyze)
        progressBar = view.findViewById(R.id.progress_bar)
        statusText = view.findViewById(R.id.status_text)
        storageProgress = view.findViewById(R.id.storage_progress)
        usagePercentage = view.findViewById(R.id.usage_percentage)
        usedSpaceText = view.findViewById(R.id.used_space_text)
        freeSpaceText = view.findViewById(R.id.free_space_text)
        totalSpaceText = view.findViewById(R.id.total_space_text)
        storageStatusCard = view.findViewById(R.id.storage_status_card)
        storageStatusText = view.findViewById(R.id.storage_status_text)
        storageStatusIcon = view.findViewById(R.id.storage_status_icon)
        largeFilesCount = view.findViewById(R.id.large_files_count)
        duplicatesCount = view.findViewById(R.id.duplicates_count)
        unusedAppsCount = view.findViewById(R.id.unused_apps_count)
        potentialSpaceText = view.findViewById(R.id.potential_space_text)
        recommendationsText = view.findViewById(R.id.recommendations_text)
    }

    private fun setupObservers() {
        // Observe analyzing state
        viewModel.isAnalyzing.observe(viewLifecycleOwner) { isAnalyzing ->
            progressBar.visibility = if (isAnalyzing) View.VISIBLE else View.GONE
            analyzeButton.isEnabled = !isAnalyzing
            analyzeButton.text = if (isAnalyzing) "Analyzing..." else "Analyze Storage"
        }

        // Observe status
        viewModel.analysisStatus.observe(viewLifecycleOwner) { status ->
            statusText.text = status
        }

        // Observe storage report
        viewModel.storageReport.observe(viewLifecycleOwner) { report ->
            report?.let {
                // Update progress
                val percentage = (it.usagePercentage * 100).toInt()
                storageProgress.progress = percentage
                usagePercentage.text = it.getUsagePercentageString()

                // Update space info
                usedSpaceText.text = "Used: ${it.getFormattedUsedSpace()}"
                freeSpaceText.text = "Free: ${it.getFormattedFreeSpace()}"
                totalSpaceText.text = "Total: ${it.getFormattedTotalSpace()}"

                // Update status
                storageStatusText.text = it.storageStatus
                storageStatusIcon.text = it.getStatusIcon()

                // Set card color based on status
                when (it.storageStatus) {
                    "Critical" -> storageStatusCard.setCardBackgroundColor(
                        resources.getColor(android.R.color.holo_red_light, null)
                    )
                    "Warning" -> storageStatusCard.setCardBackgroundColor(
                        resources.getColor(android.R.color.holo_orange_light, null)
                    )
                    else -> storageStatusCard.setCardBackgroundColor(
                        resources.getColor(android.R.color.holo_green_light, null)
                    )
                }

                // Update findings
                largeFilesCount.text = it.largeFiles.size.toString()
                duplicatesCount.text = it.duplicateFiles.size.toString()
                unusedAppsCount.text = it.unusedApps.size.toString()
                potentialSpaceText.text = "Potential: ${it.getFormattedPotentialSpace()}"

                // Update recommendations
                if (it.recommendations.isNotEmpty()) {
                    recommendationsText.text = it.recommendations.joinToString("\n• ", "• ")
                    recommendationsText.visibility = View.VISIBLE
                } else {
                    recommendationsText.visibility = View.GONE
                }
            }
        }
    }

    private fun setupClickListeners() {
        analyzeButton.setOnClickListener {
            viewModel.analyzeStorage()
        }
    }
}
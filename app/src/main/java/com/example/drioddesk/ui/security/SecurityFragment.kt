package com.example.drioddesk.ui.security

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R

import com.google.android.material.card.MaterialCardView

class SecurityFragment : Fragment() {

    private lateinit var viewModel: SecurityViewModel

    // Views
    private lateinit var scanButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var highRiskCard: MaterialCardView
    private lateinit var mediumRiskCard: MaterialCardView
    private lateinit var lowRiskCard: MaterialCardView
    private lateinit var highRiskCount: TextView
    private lateinit var mediumRiskCount: TextView
    private lateinit var lowRiskCount: TextView
    private lateinit var lastScanText: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView

    private lateinit var adapter: SecurityReportAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_security, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[SecurityViewModel::class.java]

        // Find views
        initializeViews(view)

        // Setup RecyclerView
        setupRecyclerView()

        // Setup observers
        setupObservers()

        // Setup click listeners
        setupClickListeners()

        // Load initial data
        viewModel.loadSecurityData()
    }

    private fun initializeViews(view: View) {
        scanButton = view.findViewById(R.id.btn_scan)
        progressBar = view.findViewById(R.id.progress_bar)
        statusText = view.findViewById(R.id.status_text)
        highRiskCard = view.findViewById(R.id.high_risk_card)
        mediumRiskCard = view.findViewById(R.id.medium_risk_card)
        lowRiskCard = view.findViewById(R.id.low_risk_card)
        highRiskCount = view.findViewById(R.id.high_risk_count)
        mediumRiskCount = view.findViewById(R.id.medium_risk_count)
        lowRiskCount = view.findViewById(R.id.low_risk_count)
        lastScanText = view.findViewById(R.id.last_scan_text)
        recyclerView = view.findViewById(R.id.recycler_view)
        emptyView = view.findViewById(R.id.empty_view)
    }

    private fun setupRecyclerView() {
        adapter = SecurityReportAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        // Observe scanning state
        viewModel.isScanning.observe(viewLifecycleOwner) { isScanning ->
            progressBar.visibility = if (isScanning) View.VISIBLE else View.GONE
            scanButton.isEnabled = !isScanning
            scanButton.text = if (isScanning) "Scanning..." else "Start Scan"
        }

        // Observe scan status
        viewModel.scanStatus.observe(viewLifecycleOwner) { status ->
            statusText.text = status
        }

        // Observe security reports
        viewModel.securityReports.observe(viewLifecycleOwner) { reports ->
            if (reports.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyView.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyView.visibility = View.GONE
                adapter.submitList(reports)
            }
        }

        // Observe risk counts
        viewModel.highRiskCount.observe(viewLifecycleOwner) { count ->
            highRiskCount.text = count.toString()
        }

        viewModel.mediumRiskCount.observe(viewLifecycleOwner) { count ->
            mediumRiskCount.text = count.toString()
        }

        viewModel.lowRiskCount.observe(viewLifecycleOwner) { count ->
            lowRiskCount.text = count.toString()
        }

        // Observe last scan time
        viewModel.lastScanTime.observe(viewLifecycleOwner) { time ->
            lastScanText.text = if (time > 0) {
                "Last scan: ${formatTime(time)}"
            } else {
                "No scans yet"
            }
        }
    }

    private fun setupClickListeners() {
        scanButton.setOnClickListener {
            viewModel.startSecurityScan()
        }

        highRiskCard.setOnClickListener {
            viewModel.filterByRiskLevel("high")
        }

        mediumRiskCard.setOnClickListener {
            viewModel.filterByRiskLevel("medium")
        }

        lowRiskCard.setOnClickListener {
            viewModel.filterByRiskLevel("low")
        }
    }

    private fun formatTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        val minutes = diff / (60 * 1000)
        val hours = diff / (60 * 60 * 1000)
        val days = diff / (24 * 60 * 60 * 1000)

        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "$hours hour${if (hours > 1) "s" else ""} ago"
            else -> "$days day${if (days > 1) "s" else ""} ago"
        }
    }

    // Simple adapter for security reports
    inner class SecurityReportAdapter :
        RecyclerView.Adapter<SecurityReportAdapter.ViewHolder>() {

        private var reports = listOf<com.example.drioddesk.models.SecurityReport>()

        fun submitList(newReports: List<com.example.drioddesk.models.SecurityReport>) {
            reports = newReports
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_scan_log, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(reports[position])
        }

        override fun getItemCount() = reports.size

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            private val appName: TextView = view.findViewById(R.id.app_name)
            private val riskLevel: TextView = view.findViewById(R.id.risk_level)
            private val permissionCount: TextView = view.findViewById(R.id.permission_count)

            fun bind(report: com.example.drioddesk.models.SecurityReport) {
                appName.text = report.appName
                riskLevel.text = "${report.getRiskIcon()} ${report.riskLevel.uppercase()}"
                permissionCount.text = "${report.riskyPermissions.size} risky permissions"
            }
        }
    }
}


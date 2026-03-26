package com.example.drioddesk.ui.community

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.remote.firestore.SocialRepository
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.example.drioddesk.data.remote.firebase.models.LeaderboardModel
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class LeaderboardFragment : Fragment() {

    private val socialRepository = SocialRepository()
    private lateinit var leaderboardAdapter: LeaderboardAdapter
    private lateinit var preferencesManager: PreferencesManager
    
    private var currentCategory = "overall"
    private val currentPeriod = "all-time"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_leaderboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferencesManager = PreferencesManager(requireContext())

        val rvLeaderboard = view.findViewById<RecyclerView>(R.id.rv_leaderboard)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar)
        val tabLayout = view.findViewById<TabLayout>(R.id.tab_layout_category)

        leaderboardAdapter = LeaderboardAdapter(emptyList())
        rvLeaderboard.layoutManager = LinearLayoutManager(context)
        rvLeaderboard.adapter = leaderboardAdapter

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentCategory = if (tab?.position == 0) "overall" else "optimization"
                loadLeaderboard(progressBar)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        loadLeaderboard(progressBar)
    }

    private fun loadLeaderboard(progressBar: ProgressBar?) {
        progressBar?.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            var leaders = socialRepository.getLeaderboard(currentPeriod, currentCategory)
            if (leaders.isEmpty()) {
                leaders = listOf(
                    LeaderboardModel(displayName = "Droid Master", score = 25000),
                    LeaderboardModel(displayName = "PetLover99", score = 18400),
                    LeaderboardModel(displayName = "CodeNinja", score = 15200),
                    LeaderboardModel(displayName = "TechGuru", score = 12100),
                    LeaderboardModel(displayName = "NewbieUser", score = 800)
                )
            }
            leaderboardAdapter.updateData(leaders)
            progressBar?.visibility = View.GONE
        }
    }
}

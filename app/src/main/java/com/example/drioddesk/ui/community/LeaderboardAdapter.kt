package com.example.drioddesk.ui.community

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.remote.firebase.models.LeaderboardModel

class LeaderboardAdapter(
    private var leaders: List<LeaderboardModel>
) : RecyclerView.Adapter<LeaderboardAdapter.LeaderViewHolder>() {

    class LeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRank: TextView = view.findViewById(R.id.tv_rank)
        val ivUserAvatar: ImageView = view.findViewById(R.id.iv_user_avatar)
        val tvUserName: TextView = view.findViewById(R.id.tv_user_name)
        val tvScore: TextView = view.findViewById(R.id.tv_score)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeaderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_leaderboard, parent, false)
        return LeaderViewHolder(view)
    }

    override fun onBindViewHolder(holder: LeaderViewHolder, position: Int) {
        val leader = leaders[position]
        holder.tvRank.text = "#${position + 1}"
        holder.tvUserName.text = leader.displayName
        holder.tvScore.text = "${leader.score} 👍"
    }

    override fun getItemCount() = leaders.size

    fun updateData(newLeaders: List<LeaderboardModel>) {
        leaders = newLeaders
        notifyDataSetChanged()
    }
}

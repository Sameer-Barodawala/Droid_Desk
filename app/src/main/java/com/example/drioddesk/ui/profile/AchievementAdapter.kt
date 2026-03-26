package com.example.drioddesk.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.remote.firebase.models.AchievementModel

class AchievementAdapter(
    private var achievements: List<AchievementModel>
) : RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder>() {

    class AchievementViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.iv_achievement_icon)
        val tvTitle: TextView = view.findViewById(R.id.tv_achievement_title)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AchievementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_achievement, parent, false)
        return AchievementViewHolder(view)
    }

    override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
        val achievement = achievements[position]
        holder.tvTitle.text = achievement.title
        
        val iconRes = when (achievement.rarity) {
            "legendary" -> android.R.drawable.btn_star_big_on
            "epic" -> android.R.drawable.star_on
            "rare" -> android.R.drawable.btn_star_big_off
            else -> android.R.drawable.star_off
        }
        holder.ivIcon.setImageResource(iconRes)
    }

    override fun getItemCount() = achievements.size

    fun updateData(newAchievements: List<AchievementModel>) {
        achievements = newAchievements
        notifyDataSetChanged()
    }
}

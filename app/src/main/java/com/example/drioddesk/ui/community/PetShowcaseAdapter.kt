package com.example.drioddesk.ui.community

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.remote.firebase.models.PetShowcaseModel

class PetShowcaseAdapter(
    private var showcases: List<PetShowcaseModel>,
    private val onLikeToggle: (PetShowcaseModel, Boolean) -> Unit
) : RecyclerView.Adapter<PetShowcaseAdapter.ShowcaseViewHolder>() {

    class ShowcaseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPetImage: ImageView = view.findViewById(R.id.iv_pet_image)
        val tvPetName: TextView = view.findViewById(R.id.tv_pet_name)
        val tvOwnerName: TextView = view.findViewById(R.id.tv_owner_name)
        val tvPetStats: TextView = view.findViewById(R.id.tv_pet_stats)
        val tvLikesCount: TextView = view.findViewById(R.id.tv_likes_count)
        val btnLike: ImageButton = view.findViewById(R.id.btn_like)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShowcaseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pet_showcase, parent, false)
        return ShowcaseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ShowcaseViewHolder, position: Int) {
        val showcase = showcases[position]
        holder.tvPetName.text = showcase.petName
        holder.tvOwnerName.text = "by ${showcase.userName}"
        holder.tvPetStats.text = "Opt: ${showcase.optimizationScore} | Sec: ${showcase.securityScore}"
        holder.tvLikesCount.text = showcase.likes.toString()

        val colorInt = when (showcase.color) {
            "green" -> android.graphics.Color.parseColor("#4CAF50")
            "blue" -> android.graphics.Color.parseColor("#2196F3")
            "purple" -> android.graphics.Color.parseColor("#9C27B0")
            "orange" -> android.graphics.Color.parseColor("#FF9800")
            "red" -> android.graphics.Color.parseColor("#F44336")
            else -> android.graphics.Color.parseColor("#4CAF50")
        }
        holder.ivPetImage.setColorFilter(colorInt)

        // Assume checking if currentUser liked is handled securely. We will pass true to toggle.
        holder.btnLike.setOnClickListener {
            onLikeToggle(showcase, true) // simplistic for now
        }
    }

    override fun getItemCount() = showcases.size

    fun updateData(newShowcases: List<PetShowcaseModel>) {
        showcases = newShowcases
        notifyDataSetChanged()
    }
}

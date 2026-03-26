package com.example.drioddesk.ui.community

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.remote.firebase.models.FeatureModel

class FeatureAdapter(
    private var features: List<FeatureModel>,
    private val onUpvote: (FeatureModel) -> Unit,
    private val onDownvote: (FeatureModel) -> Unit
) : RecyclerView.Adapter<FeatureAdapter.FeatureViewHolder>() {

    class FeatureViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategory: TextView = view.findViewById(R.id.tv_category)
        val tvStatus: TextView = view.findViewById(R.id.tv_status)
        val tvTitle: TextView = view.findViewById(R.id.tv_feature_title)
        val tvDesc: TextView = view.findViewById(R.id.tv_feature_desc)
        val tvScore: TextView = view.findViewById(R.id.tv_score)
        val tvSubmittedBy: TextView = view.findViewById(R.id.tv_submitted_by)
        val btnUpvote: ImageButton = view.findViewById(R.id.btn_upvote)
        val btnDownvote: ImageButton = view.findViewById(R.id.btn_downvote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeatureViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_feature, parent, false)
        return FeatureViewHolder(view)
    }

    override fun onBindViewHolder(holder: FeatureViewHolder, position: Int) {
        val feature = features[position]
        holder.tvCategory.text = feature.category.uppercase()
        holder.tvStatus.text = feature.status.uppercase()
        holder.tvTitle.text = feature.title
        holder.tvDesc.text = feature.description
        holder.tvScore.text = feature.totalScore.toString()
        holder.tvSubmittedBy.text = "by ${feature.submittedByName}"

        holder.btnUpvote.setOnClickListener { onUpvote(feature) }
        holder.btnDownvote.setOnClickListener { onDownvote(feature) }
    }

    override fun getItemCount() = features.size

    fun updateData(newFeatures: List<FeatureModel>) {
        features = newFeatures
        notifyDataSetChanged()
    }
}

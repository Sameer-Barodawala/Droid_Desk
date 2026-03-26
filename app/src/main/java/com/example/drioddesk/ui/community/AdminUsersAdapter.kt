package com.example.drioddesk.ui.community

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R
import com.example.drioddesk.data.repository.review.ReviewRepository
import com.example.drioddesk.models.Review
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ──────────────────────────────────────────────
// Data model for admin-visible user row
// ──────────────────────────────────────────────
data class AdminUser(
    val userId: String,
    val displayName: String,
    val email: String,
    val role: String,
    val createdAt: Long = 0L
)

// ──────────────────────────────────────────────
// Adapter
// ──────────────────────────────────────────────
class AdminUsersAdapter(
    private val lifecycleOwner: LifecycleOwner,
    private val onUserClick: (AdminUser) -> Unit
) : RecyclerView.Adapter<AdminUsersAdapter.AdminUserViewHolder>() {

    private val users = mutableListOf<AdminUser>()
    private val reviewRepo = ReviewRepository()
    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    fun setUsers(newUsers: List<AdminUser>) {
        users.clear()
        users.addAll(newUsers)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminUserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_user, parent, false)
        return AdminUserViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminUserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size

    inner class AdminUserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvAvatar: TextView       = itemView.findViewById(R.id.tv_user_avatar)
        private val tvName: TextView         = itemView.findViewById(R.id.tv_user_name)
        private val tvEmail: TextView        = itemView.findViewById(R.id.tv_user_email)
        private val tvRole: TextView         = itemView.findViewById(R.id.tv_user_role)
        private val tvJoined: TextView       = itemView.findViewById(R.id.tv_user_joined)
        private val tvReviewCount: TextView  = itemView.findViewById(R.id.tv_review_count)
        private val btnViewReviews: MaterialButton = itemView.findViewById(R.id.btn_view_reviews)

        fun bind(user: AdminUser) {
            // Avatar initial
            val initial = user.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            tvAvatar.text = initial

            // Avatar tint based on role
            val avatarColor = when (user.role.lowercase()) {
                "admin"     -> Color.parseColor("#C62828") // deep red
                "developer" -> Color.parseColor("#1565C0") // deep blue
                else        -> Color.parseColor("#6200EE") // default purple
            }
            tvAvatar.background.setTint(avatarColor)

            tvName.text  = user.displayName
            tvEmail.text = user.email

            // Role badge
            tvRole.text = user.role.replaceFirstChar { it.uppercase() }
            val badgeColor = when (user.role.lowercase()) {
                "admin"     -> Color.parseColor("#C62828")
                "developer" -> Color.parseColor("#1565C0")
                else        -> Color.parseColor("#03DAC5")
            }
            tvRole.background.setTint(badgeColor)

            // Join date
            if (user.createdAt > 0L) {
                tvJoined.text = "Joined: ${dateFormatter.format(Date(user.createdAt))}"
            } else {
                tvJoined.text = "Joined: —"
            }

            // Load review count asynchronously
            tvReviewCount.text = "Reviews: …"
            lifecycleOwner.lifecycleScope.launch {
                val result = reviewRepo.getUserReviews(user.userId)
                val count  = result.getOrNull()?.size ?: 0
                tvReviewCount.text = "Reviews: $count"
            }

            // Click whole card → callback
            itemView.setOnClickListener { onUserClick(user) }

            // View Reviews button → bottom sheet
            btnViewReviews.setOnClickListener {
                showReviewsBottomSheet(user)
            }
        }

        // ── Bottom sheet with all reviews ──────────────────────────────
        private fun showReviewsBottomSheet(user: AdminUser) {
            val context = itemView.context
            val dialog  = BottomSheetDialog(context)
            val sheetView = LayoutInflater.from(context)
                .inflate(R.layout.bottom_sheet_user_reviews, null)

            dialog.setContentView(sheetView)

            val tvTitle      = sheetView.findViewById<TextView>(R.id.tv_sheet_title)
            val tvLoading    = sheetView.findViewById<TextView>(R.id.tv_sheet_loading)
            val container    = sheetView.findViewById<LinearLayout>(R.id.ll_reviews_container)
            val tvEmpty      = sheetView.findViewById<TextView>(R.id.tv_no_reviews)

            tvTitle.text = "Reviews by ${user.displayName}"
            tvLoading.visibility = View.VISIBLE
            tvEmpty.visibility   = View.GONE
            container.removeAllViews()

            lifecycleOwner.lifecycleScope.launch {
                val result  = reviewRepo.getUserReviews(user.userId)
                tvLoading.visibility = View.GONE

                val reviews = result.getOrNull()
                if (reviews.isNullOrEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                } else {
                    tvEmpty.visibility = View.GONE
                    reviews.forEach { review ->
                        val reviewView = buildReviewRow(context, review)
                        container.addView(reviewView)
                    }
                }
            }

            dialog.show()
        }

        // ── Programmatic review row ─────────────────────────────────────
        private fun buildReviewRow(
            context: android.content.Context,
            review: Review
        ): View {
            val dp = context.resources.displayMetrics.density

            val card = com.google.android.material.card.MaterialCardView(context).apply {
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).also { it.bottomMargin = (10 * dp).toInt() }
                radius = 8 * dp
                cardElevation = 2 * dp
            }

            val layout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(
                    (16 * dp).toInt(), (12 * dp).toInt(),
                    (16 * dp).toInt(), (12 * dp).toInt()
                )
            }

            // Header: version + rating
            val headerRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val tvVersion = TextView(context).apply {
                text = "v${review.updateVersion}"
                textSize = 14f
                setTypeface(null, android.graphics.Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            val tvRating = TextView(context).apply {
                text = "⭐ ${"%.1f".format(review.rating)}"
                textSize = 14f
                setTextColor(Color.parseColor("#F9A825"))
            }
            headerRow.addView(tvVersion)
            headerRow.addView(tvRating)

            // Comment
            val tvComment = TextView(context).apply {
                text = review.comment.ifBlank { "(no comment)" }
                textSize = 13f
                setTextColor(Color.parseColor("#555555"))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).also { it.topMargin = (6 * dp).toInt() }
            }

            // Metadata: device + date
            val dateStr = if (review.submittedAt > 0L)
                dateFormatter.format(Date(review.submittedAt)) else "—"
            val tvMeta = TextView(context).apply {
                text = "${review.deviceModel}  •  $dateStr"
                textSize = 11f
                setTextColor(Color.parseColor("#999999"))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).also { it.topMargin = (4 * dp).toInt() }
            }

            layout.addView(headerRow)
            layout.addView(tvComment)
            layout.addView(tvMeta)
            card.addView(layout)
            return card
        }
    }
}

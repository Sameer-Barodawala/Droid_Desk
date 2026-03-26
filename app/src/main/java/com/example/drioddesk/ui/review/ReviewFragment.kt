package com.example.drioddesk.ui.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.drioddesk.R

class ReviewFragment : Fragment() {

    private lateinit var viewModel: ReviewViewModel

    // Views
    private lateinit var updateVersionText: TextView
    private lateinit var deviceInfoText: TextView
    private lateinit var ratingBar: RatingBar
    private lateinit var ratingText: TextView
    private lateinit var commentInput: EditText
    private lateinit var submitButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var previousReviewsText: TextView
    private lateinit var averageRatingText: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_review, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[ReviewViewModel::class.java]

        // Find views
        initializeViews(view)

        // Setup observers
        setupObservers()

        // Setup click listeners
        setupClickListeners()

        // Load initial data
        viewModel.loadReviewData()
    }

    private fun initializeViews(view: View) {
        updateVersionText = view.findViewById(R.id.update_version_text)
        deviceInfoText = view.findViewById(R.id.device_info_text)
        ratingBar = view.findViewById(R.id.rating_bar)
        ratingText = view.findViewById(R.id.rating_text)
        commentInput = view.findViewById(R.id.comment_input)
        submitButton = view.findViewById(R.id.btn_submit)
        progressBar = view.findViewById(R.id.progress_bar)
        statusText = view.findViewById(R.id.status_text)
        previousReviewsText = view.findViewById(R.id.previous_reviews_text)
        averageRatingText = view.findViewById(R.id.average_rating_text)
    }

    private fun setupObservers() {
        // Observe device info
        viewModel.deviceInfo.observe(viewLifecycleOwner) { info ->
            deviceInfoText.text = info
        }

        // Observe update version
        viewModel.updateVersion.observe(viewLifecycleOwner) { version ->
            updateVersionText.text = "Review for: Android $version"
        }

        // Observe submitting state
        viewModel.isSubmitting.observe(viewLifecycleOwner) { isSubmitting ->
            progressBar.visibility = if (isSubmitting) View.VISIBLE else View.GONE
            submitButton.isEnabled = !isSubmitting
            ratingBar.isEnabled = !isSubmitting
            commentInput.isEnabled = !isSubmitting
        }

        // Observe submit result
        viewModel.submitResult.observe(viewLifecycleOwner) { result ->
            result?.let {
                if (it) {
                    Toast.makeText(
                        requireContext(),
                        "Review submitted successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                    clearForm()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Failed to submit review. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Observe status
        viewModel.statusMessage.observe(viewLifecycleOwner) { message ->
            statusText.text = message
            statusText.visibility = if (message.isNotEmpty()) View.VISIBLE else View.GONE
        }

        // Observe user reviews
        viewModel.userReviews.observe(viewLifecycleOwner) { reviews ->
            if (reviews.isNotEmpty()) {
                val reviewText = buildString {
                    append("Your previous reviews:\n\n")
                    reviews.take(3).forEach { review ->
                        append("${review.getRatingEmoji()} ${review.rating}/5.0 - ${review.updateVersion}\n")
                        append("${review.comment}\n")
                        append("${review.getFormattedDate()}\n\n")
                    }
                }
                previousReviewsText.text = reviewText
                previousReviewsText.visibility = View.VISIBLE
            } else {
                previousReviewsText.visibility = View.GONE
            }
        }

        // Observe average rating
        viewModel.averageRating.observe(viewLifecycleOwner) { rating ->
            if (rating > 0) {
                averageRatingText.text = "Average rating: ${String.format("%.1f", rating)}/5.0"
                averageRatingText.visibility = View.VISIBLE
            } else {
                averageRatingText.visibility = View.GONE
            }
        }

        // Observe already reviewed
        viewModel.alreadyReviewed.observe(viewLifecycleOwner) { reviewed ->
            if (reviewed) {
                statusText.text = "You have already reviewed this version"
                submitButton.isEnabled = false
            }
        }
    }

    private fun setupClickListeners() {
        // Rating bar change listener
        ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            updateRatingText(rating)
        }

        // Submit button
        submitButton.setOnClickListener {
            val rating = ratingBar.rating
            val comment = commentInput.text.toString().trim()

            when {
                rating == 0f -> {
                    Toast.makeText(
                        requireContext(),
                        "Please provide a rating",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                comment.isEmpty() -> {
                    Toast.makeText(
                        requireContext(),
                        "Please provide a comment",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                comment.length < 10 -> {
                    Toast.makeText(
                        requireContext(),
                        "Please provide a more detailed comment (at least 10 characters)",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else -> {
                    viewModel.submitReview(rating, comment)
                }
            }
        }
    }

    private fun updateRatingText(rating: Float) {
        ratingText.text = when {
            rating >= 4.5 -> "😍 Excellent"
            rating >= 4.0 -> "😊 Good"
            rating >= 3.0 -> "🙂 Average"
            rating >= 2.0 -> "😐 Below Average"
            rating >= 1.0 -> "😞 Poor"
            else -> "Rate the update"
        }
    }

    private fun clearForm() {
        ratingBar.rating = 0f
        commentInput.text?.clear()
        updateRatingText(0f)
    }
}
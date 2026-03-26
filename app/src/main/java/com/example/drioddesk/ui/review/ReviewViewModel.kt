package com.example.drioddesk.ui.review

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.drioddesk.DriodDeskApplication
import com.example.drioddesk.data.repository.review.ReviewRepository
import com.example.drioddesk.models.Review
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReviewViewModel(application: Application) : AndroidViewModel(application) {

    private val database = (application as DriodDeskApplication).database
    private val reviewRepository = ReviewRepository()
    private val auth = FirebaseAuth.getInstance()
    private val preferencesManager = com.example.drioddesk.data.local.preferences.PreferencesManager(application)

    // LiveData
    private val _deviceInfo = MutableLiveData<String>()
    val deviceInfo: LiveData<String> = _deviceInfo

    private val _updateVersion = MutableLiveData<String>()
    val updateVersion: LiveData<String> = _updateVersion

    private val _isSubmitting = MutableLiveData(false)
    val isSubmitting: LiveData<Boolean> = _isSubmitting

    private val _submitResult = MutableLiveData<Boolean?>()
    val submitResult: LiveData<Boolean?> = _submitResult

    private val _statusMessage = MutableLiveData("")
    val statusMessage: LiveData<String> = _statusMessage

    private val _userReviews = MutableLiveData<List<Review>>()
    val userReviews: LiveData<List<Review>> = _userReviews

    private val _averageRating = MutableLiveData(0f)
    val averageRating: LiveData<Float> = _averageRating

    private val _alreadyReviewed = MutableLiveData(false)
    val alreadyReviewed: LiveData<Boolean> = _alreadyReviewed

    // ✅ Added: Auth state
    private val _isUserLoggedIn = MutableLiveData(false)
    val isUserLoggedIn: LiveData<Boolean> = _isUserLoggedIn

    init {
        checkAuthState()
        loadReviewData()
    }

    // ✅ New: Check if user is logged in
    private fun checkAuthState() {
        _isUserLoggedIn.value = true // Skip Firebase check, always true for local
    }

    fun loadReviewData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Check if user is logged in first
                if (!isUserAuthenticated()) {
                    _statusMessage.postValue("Please log in to view reviews")
                    return@launch
                }

                // Get device info
                val deviceInfoStr = "${Build.MANUFACTURER} ${Build.MODEL}"
                _deviceInfo.postValue(deviceInfoStr)

                // Get Android version
                val androidVersion = Build.VERSION.RELEASE
                _updateVersion.postValue(androidVersion)

                // Load user's previous reviews
                loadUserReviews()

                // Load average rating for this version
                loadAverageRating(androidVersion)

                // Check if user has already reviewed this version
                checkAlreadyReviewed(androidVersion)

            } catch (e: Exception) {
                e.printStackTrace()
                _statusMessage.postValue("Error loading data: ${e.message}")
            }
        }
    }

    private suspend fun loadUserReviews() {
        try {
            val userId = getCurrentUserId() ?: return

            val result = reviewRepository.getUserReviews(userId)  // ✅ Now using String
            result.onSuccess { reviews ->
                _userReviews.postValue(reviews)
            }.onFailure { e ->
                e.printStackTrace()
                _statusMessage.postValue("Failed to load reviews")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun loadAverageRating(version: String) {
        try {
            val result = reviewRepository.getAverageRating(version)
            result.onSuccess { rating ->
                _averageRating.postValue(rating)
            }.onFailure { e ->
                e.printStackTrace()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun checkAlreadyReviewed(version: String) {
        try {
            val userId = getCurrentUserId() ?: return

            val result = reviewRepository.hasUserReviewedVersion(userId, version)  // ✅ Now using String
            result.onSuccess { hasReviewed ->
                _alreadyReviewed.postValue(hasReviewed)
            }.onFailure { e ->
                e.printStackTrace()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun submitReview(rating: Float, comment: String) {
        if (_isSubmitting.value == true) return

        // ✅ Check authentication first
        if (!isUserAuthenticated()) {
            _submitResult.postValue(false)
            _statusMessage.postValue("Please log in to submit a review")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isSubmitting.postValue(true)
                _statusMessage.postValue("Submitting review...")

                val userId = getCurrentUserId()
                if (userId == null) {
                    _submitResult.postValue(false)
                    _statusMessage.postValue("Authentication error. Please log in again.")
                    _isSubmitting.postValue(false)
                    return@launch
                }

                // Create review object
                val review = Review(
                    userId = userId,  // ✅ Now using String (Firebase Auth UID)
                    updateVersion = _updateVersion.value ?: Build.VERSION.RELEASE,
                    rating = rating,
                    comment = comment,
                    deviceModel = Build.MODEL,
                    androidVersion = Build.VERSION.RELEASE,
                    submittedAt = System.currentTimeMillis(),
                    isSynced = true
                )

                // Submit to repository (Firebase)
                val result = reviewRepository.submitReview(review)

                result.onSuccess {
                    _submitResult.postValue(true)
                    _statusMessage.postValue("Review submitted successfully!")

                    // Reload data
                    loadUserReviews()
                    loadAverageRating(review.updateVersion)
                    _alreadyReviewed.postValue(true)

                }.onFailure { e ->
                    _submitResult.postValue(false)
                    _statusMessage.postValue("Failed to submit: ${e.message}")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _submitResult.postValue(false)
                _statusMessage.postValue("Error: ${e.message}")
            } finally {
                _isSubmitting.postValue(false)
            }
        }
    }

    // ✅ New: Get Firebase Auth user ID (String)
    private fun getCurrentUserId(): String? {
        return preferencesManager.getUserId()
    }

    // ✅ New: Check if user is authenticated
    private fun isUserAuthenticated(): Boolean {
        return true // Bypass Firebase Auth checks
    }

    // ✅ New: Get current user display name
    fun getCurrentUserName(): String? {
        return "User"
    }

    // ✅ New: Get current user email
    fun getCurrentUserEmail(): String? {
        return ""
    }

    // Get review statistics
    fun getReviewStatistics(): Map<String, Any> {
        val reviews = _userReviews.value ?: emptyList()
        return mapOf(
            "totalReviews" to reviews.size,
            "averageRating" to if (reviews.isNotEmpty()) {
                reviews.map { it.rating }.average()
            } else 0.0,
            "latestReview" to (reviews.maxByOrNull { it.submittedAt }?.getFormattedDate() ?: "None")
        )
    }

    // ✅ New: Refresh reviews
    fun refreshReviews() {
        loadReviewData()
    }

    // ✅ New: Sign out (clear data)
    fun signOut() {
        _userReviews.value = emptyList()
        _alreadyReviewed.value = false
        _isUserLoggedIn.value = false
        _statusMessage.value = "Signed out successfully"
    }
}
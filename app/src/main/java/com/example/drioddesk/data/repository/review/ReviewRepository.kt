package com.example.drioddesk.data.repository.review

import com.example.drioddesk.models.Review
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * ReviewRepository - Real Firebase Implementation (FIXED)
 */
class ReviewRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val reviewsCollection = firestore.collection("reviews")

    // Submit a new review
    suspend fun submitReview(review: Review): Result<String> {
        return try {
            // Ensure the review has a userId configured locally
            if (review.userId.isEmpty()) {
                return Result.failure(Exception("User ID is required"))
            }

            val docRef = reviewsCollection.add(review.toMap()).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get reviews for a specific update version
    suspend fun getReviewsForVersion(version: String): Result<List<Review>> {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("updateVersion", version)
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val reviews = snapshot.documents.mapNotNull { doc ->
                try {
                    Review(
                        id = doc.id.hashCode().toLong(),
                        userId = doc.getString("userId") ?: "",  // ✅ Changed to getString
                        updateVersion = doc.getString("updateVersion") ?: "",
                        rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                        comment = doc.getString("comment") ?: "",
                        deviceModel = doc.getString("deviceModel") ?: "",
                        androidVersion = doc.getString("androidVersion") ?: "",
                        submittedAt = doc.getLong("submittedAt") ?: 0L,
                        isSynced = doc.getBoolean("isSynced") ?: false
                    )
                } catch (e: Exception) {
                    null
                }
            }
            Result.success(reviews)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get user's reviews
    suspend fun getUserReviews(userId: String): Result<List<Review>> {  // ✅ Changed to String
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("userId", userId)
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val reviews = snapshot.documents.mapNotNull { doc ->
                try {
                    Review(
                        id = doc.id.hashCode().toLong(),
                        userId = doc.getString("userId") ?: "",  // ✅ Changed to getString
                        updateVersion = doc.getString("updateVersion") ?: "",
                        rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                        comment = doc.getString("comment") ?: "",
                        deviceModel = doc.getString("deviceModel") ?: "",
                        androidVersion = doc.getString("androidVersion") ?: "",
                        submittedAt = doc.getLong("submittedAt") ?: 0L,
                        isSynced = doc.getBoolean("isSynced") ?: false
                    )
                } catch (e: Exception) {
                    null
                }
            }
            Result.success(reviews)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get current user's reviews
    suspend fun getCurrentUserReviews(currentUserId: String): Result<List<Review>> {
        return getUserReviews(currentUserId)
    }

    // Get average rating for a version
    suspend fun getAverageRating(version: String): Result<Float> {
        return try {
            val reviews = getReviewsForVersion(version).getOrNull() ?: emptyList()
            val average = if (reviews.isNotEmpty()) {
                reviews.map { it.rating }.average().toFloat()
            } else {
                0f
            }
            Result.success(average)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Check if user has already reviewed this version
    suspend fun hasUserReviewedVersion(userId: String, version: String): Result<Boolean> {  // ✅ Changed to String
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("updateVersion", version)
                .limit(1)
                .get()
                .await()

            Result.success(!snapshot.isEmpty)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Check if current user has reviewed this version
    suspend fun hasCurrentUserReviewedVersion(currentUserId: String, version: String): Result<Boolean> {
        return hasUserReviewedVersion(currentUserId, version)
    }

    // Get review statistics
    suspend fun getReviewStatistics(version: String): Result<ReviewStatistics> {
        return try {
            val reviewsResult = getReviewsForVersion(version)
            val averageResult = getAverageRating(version)

            if (reviewsResult.isSuccess && averageResult.isSuccess) {
                val reviews = reviewsResult.getOrNull() ?: emptyList()
                val average = averageResult.getOrNull() ?: 0f

                val stats = ReviewStatistics(
                    totalReviews = reviews.size,
                    averageRating = average,
                    fiveStarCount = reviews.count { it.rating >= 4.5f },
                    fourStarCount = reviews.count { it.rating >= 3.5f && it.rating < 4.5f },
                    threeStarCount = reviews.count { it.rating >= 2.5f && it.rating < 3.5f },
                    twoStarCount = reviews.count { it.rating >= 1.5f && it.rating < 2.5f },
                    oneStarCount = reviews.count { it.rating < 1.5f }
                )
                Result.success(stats)
            } else {
                Result.failure(Exception("Failed to fetch review statistics"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class ReviewStatistics(
        val totalReviews: Int,
        val averageRating: Float,
        val fiveStarCount: Int,
        val fourStarCount: Int,
        val threeStarCount: Int,
        val twoStarCount: Int,
        val oneStarCount: Int
    ) {
        fun getRatingDistribution(): Map<Int, Int> = mapOf(
            5 to fiveStarCount,
            4 to fourStarCount,
            3 to threeStarCount,
            2 to twoStarCount,
            1 to oneStarCount
        )

        fun getFormattedAverage(): String = String.format("%.1f", averageRating)
    }
}
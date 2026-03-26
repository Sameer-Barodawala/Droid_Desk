package com.example.drioddesk.data.remote

import android.util.Log
import com.example.drioddesk.models.Review
import kotlinx.coroutines.delay

/**
 * ReviewApi - Mock Implementation
 *
 * This is a mock API for local testing without Firebase.
 * Stores reviews in memory only (lost on app restart).
 *
 * ✅ Updated to use String userId (Firebase Auth compatible)
 *
 * Replace with real Firebase/API implementation when ready.
 */
class ReviewApi {

    private val TAG = "ReviewApi"

    // Mock in-memory storage
    private val mockReviews = mutableListOf<Review>()

    // Mock: Submit a review
    suspend fun submitReview(review: Review): Result<String> {
        return try {
            Log.d(TAG, "Mock API: Submitting review for version ${review.updateVersion}")
            Log.d(TAG, "Mock API: User ID: ${review.userId}")

            // Simulate network delay
            delay(1000)

            // Add to mock storage
            mockReviews.add(review)

            val reviewId = "review_${mockReviews.size}"
            Log.d(TAG, "Mock API: Review submitted successfully, ID: $reviewId")
            Log.d(TAG, "Mock API: Total reviews in storage: ${mockReviews.size}")

            Result.success(reviewId)
        } catch (e: Exception) {
            Log.e(TAG, "Mock API: Failed to submit review", e)
            Result.failure(e)
        }
    }

    // Mock: Get reviews for a specific version
    suspend fun getReviewsForVersion(version: String): Result<List<Review>> {
        return try {
            Log.d(TAG, "Mock API: Fetching reviews for version $version")

            // Simulate network delay
            delay(500)

            val filtered = mockReviews.filter { it.updateVersion == version }
            Log.d(TAG, "Mock API: Found ${filtered.size} reviews for version $version")

            Result.success(filtered)
        } catch (e: Exception) {
            Log.e(TAG, "Mock API: Failed to fetch reviews", e)
            Result.failure(e)
        }
    }

    // Mock: Get user's reviews
    // ✅ Changed from Long to String
    suspend fun getUserReviews(userId: String): Result<List<Review>> {
        return try {
            Log.d(TAG, "Mock API: Fetching reviews for user $userId")

            // Simulate network delay
            delay(500)

            val filtered = mockReviews.filter { it.userId == userId }  // ✅ Now compares String
            Log.d(TAG, "Mock API: Found ${filtered.size} reviews for user $userId")

            Result.success(filtered)
        } catch (e: Exception) {
            Log.e(TAG, "Mock API: Failed to fetch user reviews", e)
            Result.failure(e)
        }
    }

    // Mock: Get average rating for a version
    suspend fun getAverageRating(version: String): Result<Float> {
        return try {
            Log.d(TAG, "Mock API: Calculating average rating for version $version")

            // Simulate network delay
            delay(500)

            val reviews = mockReviews.filter { it.updateVersion == version }
            val average = if (reviews.isNotEmpty()) {
                reviews.map { it.rating }.average().toFloat()
            } else {
                0f
            }

            Log.d(TAG, "Mock API: Average rating for $version: $average (from ${reviews.size} reviews)")

            Result.success(average)
        } catch (e: Exception) {
            Log.e(TAG, "Mock API: Failed to calculate average", e)
            Result.failure(e)
        }
    }

    // Mock: Check if user has already reviewed this version
    // ✅ Changed from Long to String
    suspend fun hasUserReviewedVersion(userId: String, version: String): Result<Boolean> {
        return try {
            Log.d(TAG, "Mock API: Checking if user $userId reviewed version $version")

            // Simulate network delay
            delay(300)

            val hasReviewed = mockReviews.any {
                it.userId == userId && it.updateVersion == version  // ✅ Now compares String
            }

            Log.d(TAG, "Mock API: User $userId ${if (hasReviewed) "has" else "has not"} reviewed $version")

            Result.success(hasReviewed)
        } catch (e: Exception) {
            Log.e(TAG, "Mock API: Failed to check review status", e)
            Result.failure(e)
        }
    }

    // Mock: Get all reviews (for testing)
    suspend fun getAllReviews(): Result<List<Review>> {
        return try {
            Log.d(TAG, "Mock API: Fetching all reviews")

            // Simulate network delay
            delay(500)

            Log.d(TAG, "Mock API: Total reviews: ${mockReviews.size}")

            Result.success(mockReviews.toList())
        } catch (e: Exception) {
            Log.e(TAG, "Mock API: Failed to fetch all reviews", e)
            Result.failure(e)
        }
    }

    // Mock: Delete a review by userId (for testing)
    // ✅ Changed from reviewId to userId
    suspend fun deleteReview(userId: String, reviewId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Mock API: Deleting review $reviewId for user $userId")

            // Simulate network delay
            delay(500)

            // Remove review if it exists and belongs to user
            mockReviews.removeIf { review ->
                review.userId == userId && review.id.toString() == reviewId
            }

            Log.d(TAG, "Mock API: Review deleted (mock)")

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Mock API: Failed to delete review", e)
            Result.failure(e)
        }
    }

    // ✅ New: Delete all reviews for a specific user
    suspend fun deleteUserReviews(userId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Mock API: Deleting all reviews for user $userId")

            // Simulate network delay
            delay(500)

            val removedCount = mockReviews.removeAll { it.userId == userId }
            Log.d(TAG, "Mock API: Removed $removedCount reviews for user $userId")

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Mock API: Failed to delete user reviews", e)
            Result.failure(e)
        }
    }

    // Mock: Clear all reviews (for testing)
    fun clearAllReviews() {
        Log.d(TAG, "Mock API: Clearing all reviews")
        mockReviews.clear()
        Log.d(TAG, "Mock API: All reviews cleared")
    }

    // ✅ New: Get review count
    fun getReviewCount(): Int {
        return mockReviews.size
    }

    // ✅ New: Get review by ID
    suspend fun getReviewById(reviewId: String): Result<Review?> {
        return try {
            delay(300)
            val review = mockReviews.find { it.id.toString() == reviewId }
            Result.success(review)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        // Singleton instance
        @Volatile
        private var instance: ReviewApi? = null

        fun getInstance(): ReviewApi {
            return instance ?: synchronized(this) {
                instance ?: ReviewApi().also { instance = it }
            }
        }
    }
}

/*
 * ========================================
 * REAL RETROFIT API IMPLEMENTATION
 * ========================================
 *
 * Uncomment when ready to use real backend API:
 *
 * interface ReviewApi {
 *     // Submit a new review
 *     @POST("reviews")
 *     suspend fun submitReview(@Body review: Review): Response<ReviewResponse>
 *
 *     // Get reviews for a specific app version
 *     @GET("reviews/version/{version}")
 *     suspend fun getReviewsForVersion(@Path("version") version: String): Response<List<Review>>
 *
 *     // Get reviews by user ID (String for Firebase Auth)
 *     @GET("reviews/user/{userId}")
 *     suspend fun getUserReviews(@Path("userId") userId: String): Response<List<Review>>
 *
 *     // Get average rating for a version
 *     @GET("reviews/version/{version}/average")
 *     suspend fun getAverageRating(@Path("version") version: String): Response<Float>
 *
 *     // Check if user has reviewed a version
 *     @GET("reviews/check/{userId}/{version}")
 *     suspend fun hasUserReviewedVersion(
 *         @Path("userId") userId: String,
 *         @Path("version") version: String
 *     ): Response<Boolean>
 *
 *     // Delete a review
 *     @DELETE("reviews/{reviewId}")
 *     suspend fun deleteReview(@Path("reviewId") reviewId: String): Response<Unit>
 * }
 *
 * // Retrofit Client Setup
 * object RetrofitClient {
 *     private const val BASE_URL = "https://your-api.com/"
 *
 *     private val okHttpClient = OkHttpClient.Builder()
 *         .addInterceptor { chain ->
 *             val request = chain.request().newBuilder()
 *                 .addHeader("Content-Type", "application/json")
 *                 .build()
 *             chain.proceed(request)
 *         }
 *         .connectTimeout(30, TimeUnit.SECONDS)
 *         .readTimeout(30, TimeUnit.SECONDS)
 *         .writeTimeout(30, TimeUnit.SECONDS)
 *         .build()
 *
 *     val reviewApi: ReviewApi by lazy {
 *         Retrofit.Builder()
 *             .baseUrl(BASE_URL)
 *             .client(okHttpClient)
 *             .addConverterFactory(GsonConverterFactory.create())
 *             .build()
 *             .create(ReviewApi::class.java)
 *     }
 * }
 *
 * // Response Models
 * data class ReviewResponse(
 *     val id: String,
 *     val message: String,
 *     val success: Boolean
 * )
 */
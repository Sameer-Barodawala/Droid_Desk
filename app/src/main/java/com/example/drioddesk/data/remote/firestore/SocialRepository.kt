package com.example.drioddesk.data.remote.firestore

import com.example.drioddesk.data.remote.firebase.models.AchievementModel
import com.example.drioddesk.data.remote.firebase.models.LeaderboardModel
import com.example.drioddesk.data.remote.firebase.models.PetShowcaseModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class SocialRepository {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    // --- Pet Showcase ---
    suspend fun publishPetToShowcase(petShowcase: PetShowcaseModel): Boolean {
        return try {
            val docRef = db.collection("petShowcase").document()
            petShowcase.id = docRef.id
            docRef.set(petShowcase).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getShowcaseFeed(): List<PetShowcaseModel> {
        return try {
            val snapshot = db.collection("petShowcase")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .get().await()
            snapshot.toObjects(PetShowcaseModel::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun likeShowcasePet(showcaseId: String, userId: String, isLiking: Boolean): Boolean {
        return try {
            val docRef = db.collection("petShowcase").document(showcaseId)
            db.runTransaction { transaction ->
                val snapshot = transaction.get(docRef)
                val model = snapshot.toObject(PetShowcaseModel::class.java)
                if (model != null) {
                    val currentLikes = model.likes
                    val likedByList = model.likedBy.toMutableList()
                    
                    if (isLiking && !likedByList.contains(userId)) {
                        likedByList.add(userId)
                        transaction.update(docRef, "likes", currentLikes + 1)
                        transaction.update(docRef, "likedBy", likedByList)
                    } else if (!isLiking && likedByList.contains(userId)) {
                        likedByList.remove(userId)
                        transaction.update(docRef, "likes", currentLikes - 1)
                        transaction.update(docRef, "likedBy", likedByList)
                    }
                }
            }.await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- Leaderboards ---
    suspend fun getLeaderboard(period: String, category: String): List<LeaderboardModel> {
        return try {
            val snapshot = db.collection("leaderboard")
                .whereEqualTo("period", period)
                .whereEqualTo("category", category)
                .orderBy("score", Query.Direction.DESCENDING)
                .limit(100)
                .get().await()
            snapshot.toObjects(LeaderboardModel::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // --- Achievements ---
    suspend fun getUserAchievements(userId: String): List<AchievementModel> {
        return try {
            val snapshot = db.collection("achievements")
                .whereEqualTo("userId", userId)
                .orderBy("unlockedAt", Query.Direction.DESCENDING)
                .get().await()
            snapshot.toObjects(AchievementModel::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}

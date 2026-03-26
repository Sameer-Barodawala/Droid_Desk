package com.example.drioddesk.data.remote.firestore

import com.example.drioddesk.data.remote.firebase.models.CommentModel
import com.example.drioddesk.data.remote.firebase.models.FeatureModel
import com.example.drioddesk.data.remote.firebase.models.VoteModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CommunityRepository {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    // --- Features ---

    suspend fun submitFeature(feature: FeatureModel): Boolean {
        return try {
            val docRef = if (feature.id.isEmpty()) {
                db.collection("features").document()
            } else {
                db.collection("features").document(feature.id)
            }
            // Ensure ID is saved in document
            feature.id = docRef.id
            docRef.set(feature).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getTrendingFeatures(): List<FeatureModel> {
        return try {
            val snapshot = db.collection("features")
                .orderBy("totalScore", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()
            snapshot.toObjects(FeatureModel::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // --- Votes ---

    suspend fun submitVote(vote: VoteModel): Boolean {
        return try {
            val docRef = db.collection("votes").document()
            vote.id = docRef.id
            docRef.set(vote).await()
            
            // Increment feature score transactionally
            val featureRef = db.collection("features").document(vote.featureId)
            db.runTransaction { transaction ->
                val snapshot = transaction.get(featureRef)
                val feature = snapshot.toObject(FeatureModel::class.java)
                if (feature != null) {
                    val scoreDelta = if (vote.voteType == "up") 1 else -1
                    val newScore = feature.totalScore + scoreDelta
                    val newUpvotes = feature.upvotes + (if (vote.voteType == "up") 1 else 0)
                    val newDownvotes = feature.downvotes + (if (vote.voteType == "down") 1 else 0)
                    
                    transaction.update(featureRef, "totalScore", newScore)
                    transaction.update(featureRef, "upvotes", newUpvotes)
                    transaction.update(featureRef, "downvotes", newDownvotes)
                }
            }.await()

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- Comments ---

    suspend fun addComment(comment: CommentModel): Boolean {
        return try {
            val docRef = db.collection("comments").document()
            comment.id = docRef.id
            docRef.set(comment).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

package com.example.drioddesk.data.remote

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * FirebaseManager - Real Firebase Implementation
 */
class FirebaseManager {

    private val TAG = "FirebaseManager"
    private val firestore = FirebaseFirestore.getInstance()

    // Initialize Firebase
    fun initialize() {
        Log.d(TAG, "Firebase: Initialized")
    }

    // Upload data to Firestore
    suspend fun uploadData(collection: String, data: Map<String, Any>): Result<String> {
        return try {
            Log.d(TAG, "Firebase: Uploading to $collection")
            val docRef = firestore.collection(collection).add(data).await()
            Log.d(TAG, "Firebase: Upload successful, docId: ${docRef.id}")
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "Firebase: Upload failed", e)
            Result.failure(e)
        }
    }

    // Fetch data from Firestore
    suspend fun fetchData(collection: String, docId: String): Result<Map<String, Any>> {
        return try {
            Log.d(TAG, "Firebase: Fetching from $collection, docId: $docId")
            val doc = firestore.collection(collection).document(docId).get().await()

            if (doc.exists()) {
                Log.d(TAG, "Firebase: Fetch successful")
                Result.success(doc.data ?: emptyMap())
            } else {
                Log.d(TAG, "Firebase: Document not found")
                Result.failure(Exception("Document not found"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firebase: Fetch failed", e)
            Result.failure(e)
        }
    }

    // Query collection
    suspend fun queryCollection(
        collection: String,
        field: String,
        value: Any
    ): Result<List<Map<String, Any>>> {
        return try {
            Log.d(TAG, "Firebase: Querying $collection where $field = $value")
            val snapshot = firestore.collection(collection)
                .whereEqualTo(field, value)
                .get()
                .await()

            val results = snapshot.documents.mapNotNull { it.data }
            Log.d(TAG, "Firebase: Query successful, ${results.size} results")
            Result.success(results)
        } catch (e: Exception) {
            Log.e(TAG, "Firebase: Query failed", e)
            Result.failure(e)
        }
    }

    // Update document
    suspend fun updateData(
        collection: String,
        docId: String,
        updates: Map<String, Any>
    ): Result<Unit> {
        return try {
            Log.d(TAG, "Firebase: Updating $collection/$docId")
            firestore.collection(collection).document(docId).update(updates).await()
            Log.d(TAG, "Firebase: Update successful")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Firebase: Update failed", e)
            Result.failure(e)
        }
    }

    // Delete document
    suspend fun deleteData(collection: String, docId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Firebase: Deleting $collection/$docId")
            firestore.collection(collection).document(docId).delete().await()
            Log.d(TAG, "Firebase: Delete successful")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Firebase: Delete failed", e)
            Result.failure(e)
        }
    }

    // Check connection status
    fun isConnected(): Boolean {
        // Firebase automatically handles connectivity
        return true
    }

    companion object {
        // Singleton instance
        @Volatile
        private var instance: FirebaseManager? = null

        fun getInstance(): FirebaseManager {
            return instance ?: synchronized(this) {
                instance ?: FirebaseManager().also { instance = it }
            }
        }
    }
}
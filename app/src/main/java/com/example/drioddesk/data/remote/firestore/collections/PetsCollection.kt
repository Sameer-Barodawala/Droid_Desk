package com.example.drioddesk.data.remote.firestore.collections

import com.example.drioddesk.data.local.entities.PetEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object PetsCollection {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    /**
     * Saves the pet state to Firestore under users/{userId}/pets/{petId}
     */
    suspend fun savePetToFirestore(userId: String, petEntity: PetEntity): Boolean {
        return try {
            val docRef = db.collection("users")
                .document(userId)
                .collection("pets")
                .document(petEntity.petId)
            
            docRef.set(petEntity).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Retrieves the pet state from Firestore under users/{userId}/pets/{petId}
     */
    suspend fun getPetFromFirestore(userId: String, petId: String): PetEntity? {
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("pets")
                .document(petId)
                .get().await()
            
            snapshot.toObject(PetEntity::class.java)
        } catch (e: Exception) {
            null
        }
    }
}

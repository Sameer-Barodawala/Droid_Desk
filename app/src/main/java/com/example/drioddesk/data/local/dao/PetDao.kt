package com.example.drioddesk.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.drioddesk.data.local.entities.PetEntity

@Dao
interface PetDao {
    @Query("SELECT * FROM pets WHERE petId = :id LIMIT 1")
    suspend fun getPetById(id: String): PetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: PetEntity)

    @Update
    suspend fun updatePet(pet: PetEntity)

    @Query("DELETE FROM pets WHERE petId = :id")
    suspend fun deletePetId(id: String)
}

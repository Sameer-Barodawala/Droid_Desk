package com.example.drioddesk.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey
    val petId: String = "default_pet",
    val name: String = "DroidDesk Pet",
    val mood: String = "happy",
    val energyLevel: Int = 100,
    val hungerLevel: Int = 0,
    val lastInteractionTime: Long = System.currentTimeMillis()
)

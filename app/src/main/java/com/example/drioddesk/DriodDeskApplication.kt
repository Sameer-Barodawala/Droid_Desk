package com.example.drioddesk

import android.app.Application
import androidx.room.Room
import com.example.drioddesk.data.local.database.AppDatabase
import com.google.firebase.FirebaseApp

class DriodDeskApplication : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Initialize Room Database
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "drioddesk_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }
}
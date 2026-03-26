package com.example.drioddesk.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.drioddesk.data.local.dao.*
import com.example.drioddesk.data.local.entities.*

@Database(
    entities = [
        User::class,
        ScanLog::class,
        Summary::class,
        NotificationEntity::class,
        PetEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun scanLogDao(): ScanLogDao
    abstract fun summaryDao(): SummaryDao
    abstract fun notificationDao(): NotificationDao
    abstract fun petDao(): PetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "droid_desk_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
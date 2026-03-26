package com.example.drioddesk.data.local.entities

import androidx.room.TypeConverter

/**
 * Type converters for Room Database
 * Converts complex data types to/from database-storable types
 */
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return if (value.isEmpty()) emptyList() else value.split(",")
    }
}
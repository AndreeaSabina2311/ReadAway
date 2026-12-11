package com.example.readaway.data.db

import androidx.room.TypeConverter
import com.example.readaway.data.model.BookStatus

class Converters {
    @TypeConverter
    fun fromBookStatus(status: BookStatus): String {
        return status.name
    }

    @TypeConverter
    fun toBookStatus(statusString: String): BookStatus {
        return try {
            BookStatus.valueOf(statusString)
        } catch (e: IllegalArgumentException) {
            BookStatus.WANT_TO_READ
        }
    }
}

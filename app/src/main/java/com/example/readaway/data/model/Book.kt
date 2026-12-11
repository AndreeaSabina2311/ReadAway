package com.example.readaway.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val description: String = "",
    val coverUri: String? = null,
    val totalPages: Int,
    val currentPage: Int = 0,
    val status: BookStatus = BookStatus.WANT_TO_READ,
    val rating: Float = 0f,
    val review: String = "",
    val addedTimestamp: Long = System.currentTimeMillis()
)

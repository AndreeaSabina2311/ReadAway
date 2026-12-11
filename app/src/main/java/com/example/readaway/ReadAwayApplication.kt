package com.example.readaway

import android.app.Application
import com.example.readaway.data.db.AppDatabase
import com.example.readaway.data.repository.BookRepository
import com.example.readaway.data.repository.AuthRepository

class ReadAwayApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy {
        BookRepository(
            database.bookDao(),
            database.quoteDao(),
            database.userStatsDao()
        )
    }
    val authRepository by lazy { AuthRepository() }
}

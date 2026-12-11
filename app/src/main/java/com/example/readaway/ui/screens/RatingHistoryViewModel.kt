package com.example.readaway.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readaway.data.model.Book
import com.example.readaway.data.repository.BookRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class RatingHistoryViewModel(private val repository: BookRepository) : ViewModel() {

    val ratedBooks: StateFlow<List<Book>> = repository.allBooks
        .map { books ->
            books.filter { it.rating > 0f }.sortedByDescending { it.id } // Sau o altă logică de sortare, dacă există dată
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}

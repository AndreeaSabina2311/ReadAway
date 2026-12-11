package com.example.readaway.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readaway.data.model.Book
import com.example.readaway.data.model.BookStatus
import com.example.readaway.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BookshelfFilter(val label: String) {
    ALL("Toate"),
    READING("În curs de citire"),
    COMPLETED("Finalizate"),
    WANT_TO_READ("De citit")
}

data class BookshelfUiState(
    val books: List<Book> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: BookshelfFilter = BookshelfFilter.ALL,
    val isGridView: Boolean = true,
    val totalBooksCount: Int = 0,
    val readingCount: Int = 0,
    val completedCount: Int = 0,
    val wantToReadCount: Int = 0
)

class BookshelfViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(BookshelfFilter.ALL)
    private val _isGridView = MutableStateFlow(true)

    init {
        viewModelScope.launch {
            repository.seedInitialBooksIfEmpty()
        }
    }

    val uiState: StateFlow<BookshelfUiState> = combine(
        repository.allBooks,
        _searchQuery,
        _selectedFilter,
        _isGridView
    ) { allBooksList, query, filter, isGrid ->
        val reading = allBooksList.count { it.status == BookStatus.READING }
        val completed = allBooksList.count { it.status == BookStatus.COMPLETED }
        val wantToRead = allBooksList.count { it.status == BookStatus.WANT_TO_READ }

        val filteredBooks = allBooksList.filter { book ->
            val matchesFilter = when (filter) {
                BookshelfFilter.ALL -> true
                BookshelfFilter.READING -> book.status == BookStatus.READING
                BookshelfFilter.COMPLETED -> book.status == BookStatus.COMPLETED
                BookshelfFilter.WANT_TO_READ -> book.status == BookStatus.WANT_TO_READ
            }
            val matchesSearch = query.isBlank() ||
                    book.title.contains(query, ignoreCase = true) ||
                    book.author.contains(query, ignoreCase = true)

            matchesFilter && matchesSearch
        }

        BookshelfUiState(
            books = filteredBooks,
            searchQuery = query,
            selectedFilter = filter,
            isGridView = isGrid,
            totalBooksCount = allBooksList.size,
            readingCount = reading,
            completedCount = completed,
            wantToReadCount = wantToRead
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BookshelfUiState()
    )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onFilterSelected(filter: BookshelfFilter) {
        _selectedFilter.value = filter
    }

    fun toggleViewMode() {
        _isGridView.value = !_isGridView.value
    }

    fun updateBookProgress(bookId: Long, newPage: Int) {
        viewModelScope.launch {
            repository.updateBookProgress(bookId, newPage)
        }
    }

    fun deleteBook(book: Book) {
        viewModelScope.launch {
            repository.deleteBook(book)
        }
    }
}

package com.example.readaway.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readaway.data.ai.AiRecommendationEngine
import com.example.readaway.data.ai.RecommendedBook
import com.example.readaway.data.model.Book
import com.example.readaway.data.model.BookStatus
import com.example.readaway.data.network.RetrofitInstance
import com.example.readaway.data.repository.BookRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecommendationsUiState(
    val recommendations: List<RecommendedBook> = emptyList(),
    val isAnalyzing: Boolean = false,
    val addedBookTitles: Set<String> = emptySet(),
    val userTopGenres: List<String> = emptyList(),
    val userFavoriteAuthors: List<String> = emptyList(),
    val analyzedBooksCount: Int = 0,
    val snackbarMessage: String? = null
)

class RecommendationsViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecommendationsUiState())
    val uiState: StateFlow<RecommendationsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repository.allBooks, repository.allQuotes) { books, quotes ->
                val recommendations = AiRecommendationEngine.generateRecommendations(books, quotes)
                val (genres, authors) = AiRecommendationEngine.extractUserInsights(books)
                val existingInLibrary = books.map { it.title.trim() }.toSet()

                _uiState.value.copy(
                    recommendations = recommendations,
                    userTopGenres = genres,
                    userFavoriteAuthors = authors,
                    analyzedBooksCount = books.size,
                    addedBookTitles = _uiState.value.addedBookTitles + existingInLibrary
                )
            }.collect { newState ->
                _uiState.update { newState }
            }
        }
    }

    fun analyzeAndGenerateRecommendations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true) }
            delay(900)

            val books = repository.allBooks.firstOrNull() ?: emptyList()
            val quotes = repository.allQuotes.firstOrNull() ?: emptyList()

            val freshRecs = AiRecommendationEngine.generateRecommendations(books, quotes)
            val (genres, authors) = AiRecommendationEngine.extractUserInsights(books)

            _uiState.update {
                it.copy(
                    recommendations = freshRecs,
                    userTopGenres = genres,
                    userFavoriteAuthors = authors,
                    analyzedBooksCount = books.size,
                    isAnalyzing = false,
                    snackbarMessage = "Analiză AI finalizată! Recomandările au fost actualizate pe baza recenziilor și recenziei tale."
                )
            }
        }
    }

    fun addBookToWantToRead(recommendedBook: RecommendedBook) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, snackbarMessage = "Se descarcă datele oficiale...") }
            
            val officialDesc = RetrofitInstance.fetchOfficialDescription(recommendedBook.title, recommendedBook.author)
            val finalDescription = if (officialDesc.isNotBlank()) officialDesc else recommendedBook.summary

            val newBook = Book(
                title = recommendedBook.title,
                author = recommendedBook.author,
                description = finalDescription,
                totalPages = recommendedBook.totalPages,
                status = BookStatus.WANT_TO_READ,
                rating = 0f,
                review = ""
            )

            repository.insertBook(newBook)

            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    addedBookTitles = it.addedBookTitles + recommendedBook.title.trim(),
                    snackbarMessage = "'${recommendedBook.title}' a fost adăugată în lista 'De citit' cu descrierea oficială!"
                )
            }
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}

package com.example.readaway.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readaway.data.model.Book
import com.example.readaway.data.model.BookStatus
import com.example.readaway.data.model.Quote
import com.example.readaway.data.repository.BookRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BookDetailUiState(
    val book: Book? = null,
    val quotes: List<Quote> = emptyList(),
    val isLoading: Boolean = true,
    val ratingValue: Float = 0f,
    val reviewText: String = "",
    val showDeleteDialog: Boolean = false,
    val showAddQuoteDialog: Boolean = false,
    val showUpdatePageDialog: Boolean = false,
    val isBookDeleted: Boolean = false,
    val showReviewSavedMessage: Boolean = false
)

private data class InternalDialogState(
    val showDelete: Boolean,
    val showAddQuote: Boolean,
    val showUpdatePage: Boolean,
    val isDeleted: Boolean,
    val savedMsg: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _bookId = MutableStateFlow<Long?>(null)
    private val _showDeleteDialog = MutableStateFlow(false)
    private val _showAddQuoteDialog = MutableStateFlow(false)
    private val _showUpdatePageDialog = MutableStateFlow(false)
    private val _isBookDeleted = MutableStateFlow(false)
    private val _showReviewSavedMessage = MutableStateFlow(false)

    private val _ratingValue = MutableStateFlow(0f)
    private val _reviewText = MutableStateFlow("")

    fun loadBook(bookId: Long) {
        if (_bookId.value == bookId) return
        _bookId.value = bookId

        viewModelScope.launch {
            repository.getBookById(bookId).collect { loadedBook ->
                if (loadedBook != null) {
                    _ratingValue.value = loadedBook.rating
                    _reviewText.value = loadedBook.review
                }
            }
        }
    }

    val uiState: StateFlow<BookDetailUiState> = _bookId.flatMapLatest { id ->
        if (id == null || id <= 0L) {
            flowOf(BookDetailUiState(isLoading = false))
        } else {
            val dialogsFlow = combine(
                _showDeleteDialog,
                _showAddQuoteDialog,
                _showUpdatePageDialog,
                _isBookDeleted,
                _showReviewSavedMessage
            ) { delete, addQuote, updatePage, isDeleted, savedMsg ->
                InternalDialogState(delete, addQuote, updatePage, isDeleted, savedMsg)
            }

            val ratingReviewFlow = combine(_ratingValue, _reviewText) { r, rev ->
                Pair(r, rev)
            }

            combine(
                repository.getBookById(id),
                repository.getQuotesForBook(id),
                dialogsFlow,
                ratingReviewFlow
            ) { book, quotes, dialogs, ratingReview ->
                BookDetailUiState(
                    book = book,
                    quotes = quotes,
                    isLoading = book == null && !dialogs.isDeleted,
                    ratingValue = ratingReview.first,
                    reviewText = ratingReview.second,
                    showDeleteDialog = dialogs.showDelete,
                    showAddQuoteDialog = dialogs.showAddQuote,
                    showUpdatePageDialog = dialogs.showUpdatePage,
                    isBookDeleted = dialogs.isDeleted,
                    showReviewSavedMessage = dialogs.savedMsg
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BookDetailUiState()
    )

    fun onRatingChange(rating: Float) {
        _ratingValue.value = rating
    }

    fun onReviewChange(review: String) {
        _reviewText.value = review
    }

    fun saveReviewAndRating() {
        val bookId = _bookId.value ?: return
        viewModelScope.launch {
            repository.updateBookReviewAndRating(
                bookId = bookId,
                rating = _ratingValue.value,
                review = _reviewText.value
            )
            _showReviewSavedMessage.value = true
        }
    }

    fun hideReviewSavedMessage() {
        _showReviewSavedMessage.value = false
    }

    fun updatePageProgress(newPage: Int) {
        val bookId = _bookId.value ?: return
        viewModelScope.launch {
            repository.updateBookProgress(bookId, newPage)
        }
    }

    fun updateStatus(status: BookStatus) {
        val bookId = _bookId.value ?: return
        viewModelScope.launch {
            repository.updateBookStatus(bookId, status)
        }
    }

    fun deleteBook() {
        val bookId = _bookId.value ?: return
        viewModelScope.launch {
            repository.deleteBookById(bookId)
            _showDeleteDialog.value = false
            _isBookDeleted.value = true
        }
    }

    fun addQuote(quoteText: String, pageNumber: Int?, noteText: String?) {
        val bookId = _bookId.value ?: return
        if (quoteText.isBlank()) return
        viewModelScope.launch {
            repository.insertQuote(
                Quote(
                    bookId = bookId,
                    quoteText = quoteText.trim(),
                    pageNumber = pageNumber,
                    noteText = noteText?.takeIf { it.isNotBlank() }?.trim()
                )
            )
            _showAddQuoteDialog.value = false
        }
    }

    fun deleteQuote(quote: Quote) {
        viewModelScope.launch {
            repository.deleteQuote(quote)
        }
    }

    fun setShowDeleteDialog(show: Boolean) {
        _showDeleteDialog.value = show
    }

    fun setShowAddQuoteDialog(show: Boolean) {
        _showAddQuoteDialog.value = show
    }

    fun setShowUpdatePageDialog(show: Boolean) {
        _showUpdatePageDialog.value = show
    }
}

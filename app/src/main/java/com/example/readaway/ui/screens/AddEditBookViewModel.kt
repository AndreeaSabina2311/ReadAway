package com.example.readaway.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readaway.data.model.Book
import com.example.readaway.data.model.BookStatus
import com.example.readaway.data.network.RetrofitInstance
import com.example.readaway.data.ai.TranslationHelper
import com.example.readaway.data.repository.BookRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddBookSuggestion(
    val title: String,
    val author: String,
    val description: String,
    val totalPages: Int, // 0 = necunoscut
    val coverUrl: String?,
    val sourceKey: String? = null // used for OpenLibrary detailed fetch
)

data class AddEditBookUiState(
    val bookId: Long? = null,
    val title: String = "",
    val author: String = "",
    val description: String = "",
    val coverUri: String = "",
    val totalPages: String = "",
    val currentPage: String = "0",
    val status: BookStatus = BookStatus.WANT_TO_READ,
    val rating: Float = 0f,
    val review: String = "",
    val titleError: String? = null,
    val authorError: String? = null,
    val pagesError: String? = null,
    val suggestions: List<AddBookSuggestion> = emptyList(),
    val isSaved: Boolean = false,
    val isLoading: Boolean = false
)

class AddEditBookViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditBookUiState())
    val uiState: StateFlow<AddEditBookUiState> = _uiState.asStateFlow()

    private var initialLoaded = false

    fun loadBook(
        bookId: Long?,
        initialTitle: String? = null,
        initialAuthor: String? = null,
        initialDescription: String? = null
    ) {
        if (initialLoaded) return
        initialLoaded = true

        if (bookId != null && bookId > 0) {
            _uiState.update { it.copy(isLoading = true, bookId = bookId) }
            viewModelScope.launch {
                repository.getBookById(bookId).collect { book ->
                    if (book != null) {
                        _uiState.update {
                            it.copy(
                                bookId = book.id,
                                title = book.title,
                                author = book.author,
                                description = book.description,
                                coverUri = book.coverUri ?: "",
                                totalPages = book.totalPages.toString(),
                                currentPage = book.currentPage.toString(),
                                status = book.status,
                                rating = book.rating,
                                review = book.review,
                                isLoading = false
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }
            }
        } else {
            // Este o carte NOUĂ.
            if (initialDescription == "[FETCH_OFFICIAL]") {
                _uiState.update {
                    it.copy(
                        title = initialTitle ?: "",
                        author = initialAuthor ?: "",
                        description = "Se descarcă descrierea oficială...",
                        isLoading = true
                    )
                }
                
                viewModelScope.launch {
                    val officialDesc = RetrofitInstance.fetchOfficialDescription(initialTitle ?: "", initialAuthor ?: "")
                    _uiState.update {
                        it.copy(
                            description = if (officialDesc.isNotBlank()) officialDesc else "Fără descriere disponibilă.",
                            isLoading = false
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        title = initialTitle ?: "",
                        author = initialAuthor ?: "",
                        description = initialDescription ?: ""
                    )
                }
                
                // Daca am venit din Camera Scanner cu Titlu si Autor (fara descriere completata),
                // folosim titlul si autorul extrase PENTRU A FACE O CAUTARE GENERICA in Google, 
                // lasand Google-ul sa ne corecteze automat aberatiile OCR de pe coperta!
                if (!initialTitle.isNullOrBlank() && !initialAuthor.isNullOrBlank() && initialDescription.isNullOrBlank()) {
                    val searchQuery = "$initialTitle $initialAuthor"
                    searchSuggestions(searchQuery, delayMs = 0L) // FARA DELAY, VREM SA INCEAPA IMEDIAT SI SA NU SE ANULEZE
                } else if (!initialTitle.isNullOrBlank() && !initialAuthor.isNullOrBlank() && !initialDescription.isNullOrBlank()) {
                     // Daca am venit din SCANNER ISBN, avem direct TOT (Inclusiv descrierea perfecta), doar o scriem pe ecran si oprim motorul!
                    _uiState.update {
                        it.copy(
                            title = initialTitle,
                            author = initialAuthor,
                            description = initialDescription,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    private var searchJob: Job? = null

    fun updateCoverUri(uri: String) {
        _uiState.update { it.copy(coverUri = uri) }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, titleError = null) }
        
        // Dacă titlul pe care utilizatorul îl vede pe ecran e același cu ultimul descărcat de la Scanner, nu mai declanșăm căutări aberante!
        if (title == _uiState.value.title && _uiState.value.description.isNotBlank()) return
        
        searchSuggestions(title, delayMs = 500L) // Delay pentru tastare manuala
    }

    private fun searchSuggestions(query: String, delayMs: Long = 0L) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }

        searchJob = viewModelScope.launch {
            if (delayMs > 0) {
                delay(delayMs)
            }
            try {
                // ... 
                val apiSuggestions = mutableListOf<AddBookSuggestion>()
                
                try {
                    val response = RetrofitInstance.googleApi.searchBooks(query = query)
                    val bookItems = response.items ?: emptyList()
                    
                    apiSuggestions.addAll(bookItems.mapNotNull { item ->
                        val info = item.volumeInfo ?: return@mapNotNull null
                        val title = info.title ?: return@mapNotNull null
                        val author = info.authors?.joinToString(", ") ?: "Autor necunoscut"
                        val desc = info.description ?: ""
                        val pages = info.pageCount ?: 0 // Modificat de la 200 la 0
                        val cover = info.imageLinks?.thumbnail?.replace("http:", "https:")?.replace("&edge=curl", "")?.replace("zoom=1", "zoom=3") // Imagine mult mai clara
                        
                        AddBookSuggestion(
                            title = title,
                            author = author,
                            description = desc,
                            totalPages = pages,
                            coverUrl = cover,
                            sourceKey = null
                        )
                    })
                } catch (e: Exception) {
                    // Google 403 or Cancellation
                }

                val openLibrarySuggestions = mutableListOf<AddBookSuggestion>()
                try {
                    val olResponse = RetrofitInstance.openLibraryApi.searchBooks(query = query)
                    olResponse.docs?.take(3)?.forEach { doc ->
                        if (doc.title != null) {
                            openLibrarySuggestions.add(
                                AddBookSuggestion(
                                    title = doc.title,
                                    author = doc.author_name?.firstOrNull() ?: "Autor necunoscut",
                                    description = "",
                                    totalPages = doc.number_of_pages_median ?: 0,
                                    coverUrl = doc.cover_i?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" },
                                    sourceKey = doc.key?.removePrefix("/")
                                )
                            )
                        }
                    }
                } catch (e: Exception) {
                    // OpenLibrary failure or Cancellation
                }

                val combined = (apiSuggestions + openLibrarySuggestions).distinctBy { it.title.lowercase() }

                _uiState.update {
                    it.copy(suggestions = combined)
                }
            } catch (e: Exception) {
                // Catch all pentru restul exceptiilor (Cancel, SocketException etc)
            }
        }
    }

    fun selectSuggestion(suggestion: AddBookSuggestion) {
        _uiState.update { it.copy(suggestions = emptyList(), isLoading = true) }
        
        viewModelScope.launch {
            try {
                var bestDescription = suggestion.description.takeIf { it != "Fără descriere disponibilă." && it.length > 50 } ?: ""
                val mainAuthor = suggestion.author.split(",").firstOrNull()?.trim() ?: suggestion.author

                // 1. Google Books Exact Search
                if (bestDescription.length < 300) {
                    try {
                        val exactQuery = "intitle:\"${suggestion.title}\" inauthor:\"$mainAuthor\""
                        val response = RetrofitInstance.googleApi.searchBooks(query = exactQuery)
                        val exactDesc = response.items?.firstOrNull { !it.volumeInfo?.description.isNullOrBlank() }?.volumeInfo?.description
                        if (exactDesc != null && exactDesc.length > bestDescription.length) {
                            bestDescription = exactDesc
                        }
                    } catch (e: Exception) { }
                }

                // Cautam din nou pe Google Books, doar dupa Titlu, in caz ca Autorul primit din OCR e de fapt o mizerie/subtitlu
                if (bestDescription.length < 300) {
                    try {
                        val relaxedQuery = "intitle:\"${suggestion.title}\""
                        val response = RetrofitInstance.googleApi.searchBooks(query = relaxedQuery)
                        val relaxedDesc = response.items?.firstOrNull { !it.volumeInfo?.description.isNullOrBlank() }?.volumeInfo?.description
                        if (relaxedDesc != null && relaxedDesc.length > bestDescription.length) {
                            bestDescription = relaxedDesc
                        }
                    } catch (e: Exception) { }
                }

                // 2. Open Library Full Description
                if (suggestion.sourceKey != null && bestDescription.length < 300) {
                    try {
                        val details = RetrofitInstance.openLibraryApi.getWorkDetails(suggestion.sourceKey)
                        val descObj = details["description"]
                        val olDesc = if (descObj is String) descObj else (descObj as? Map<*, *>)?.get("value") as? String
                        if (olDesc != null && olDesc.length > bestDescription.length) {
                            bestDescription = olDesc
                        }
                    } catch (e: Exception) { }
                }

                // 3. AI SMART FALLBACK
                if (bestDescription.length < 300) {
                    try {
                        val englishTitle = TranslationHelper.translate(suggestion.title, "ro", "en")
                        val fallbackQuery = "intitle:\"$englishTitle\" inauthor:\"$mainAuthor\""
                        val fallbackResponse = RetrofitInstance.googleApi.searchBooks(query = fallbackQuery)
                        val enDesc = fallbackResponse.items?.firstOrNull { !it.volumeInfo?.description.isNullOrBlank() }?.volumeInfo?.description
                        if (enDesc != null && enDesc.length > bestDescription.length) {
                            bestDescription = enDesc
                        }
                    } catch (e: Exception) { }
                }

                // 4. Traducerea finală
                if (bestDescription.isNotBlank()) {
                    val inputLang = TranslationHelper.identifyLanguage(_uiState.value.title)
                    val targetLang = if (inputLang == "en") "en" else "ro" 
                    
                    var descLang = TranslationHelper.identifyLanguage(bestDescription)
                    if (descLang == "und") descLang = "en"
                    
                    bestDescription = TranslationHelper.translate(bestDescription, descLang, targetLang)
                } else {
                    bestDescription = "Fără descriere disponibilă."
                }

                _uiState.update {
                    it.copy(
                        title = suggestion.title,
                        author = suggestion.author,
                        description = bestDescription,
                        totalPages = if (suggestion.totalPages > 0) suggestion.totalPages.toString() else "",
                        coverUri = suggestion.coverUrl ?: "",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onAuthorChange(author: String) {
        _uiState.update { it.copy(author = author, authorError = null) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onCoverUriChange(coverUri: String) {
        _uiState.update { it.copy(coverUri = coverUri) }
    }

    fun onTotalPagesChange(totalPages: String) {
        if (totalPages.all { it.isDigit() }) {
            _uiState.update { it.copy(totalPages = totalPages, pagesError = null) }
        }
    }

    fun onCurrentPageChange(currentPage: String) {
        if (currentPage.all { it.isDigit() }) {
            _uiState.update { it.copy(currentPage = currentPage) }
        }
    }

    fun onStatusChange(status: BookStatus) {
        _uiState.update { it.copy(status = status) }
    }

    fun saveBook() {
        val currentState = _uiState.value

        val titleBlank = currentState.title.isBlank()
        val authorBlank = currentState.author.isBlank()
        
        // Daca nu se specifica paginile, se salveaza cu 0 (adica necunoscut)
        val pagesInt = currentState.totalPages.toIntOrNull() ?: 0

        if (titleBlank || authorBlank) {
            _uiState.update {
                it.copy(
                    titleError = if (titleBlank) "Titlul este obligatoriu" else null,
                    authorError = if (authorBlank) "Autorul este obligatoriu" else null
                )
            }
            return
        }

        val currentPagesInt = currentState.currentPage.toIntOrNull() ?: 0
        val clampedCurrent = if (pagesInt > 0) currentPagesInt.coerceIn(0, pagesInt) else currentPagesInt.coerceAtLeast(0)

        val finalStatus = when {
            pagesInt > 0 && clampedCurrent >= pagesInt -> BookStatus.COMPLETED
            clampedCurrent > 0 && currentState.status == BookStatus.WANT_TO_READ -> BookStatus.READING
            else -> currentState.status
        }

        val bookToSave = Book(
            id = currentState.bookId ?: 0L,
            title = currentState.title.trim(),
            author = currentState.author.trim(),
            description = currentState.description.trim(),
            coverUri = currentState.coverUri.trim().takeIf { it.isNotEmpty() },
            totalPages = pagesInt,
            currentPage = clampedCurrent,
            status = finalStatus,
            rating = currentState.rating,
            review = currentState.review
        )

        viewModelScope.launch {
            if (currentState.bookId == null || currentState.bookId == 0L) {
                repository.insertBook(bookToSave)
            } else {
                repository.updateBook(bookToSave)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}

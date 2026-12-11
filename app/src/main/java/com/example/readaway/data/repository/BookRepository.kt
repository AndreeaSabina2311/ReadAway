package com.example.readaway.data.repository

import com.example.readaway.data.dao.BookDao
import com.example.readaway.data.dao.QuoteDao
import com.example.readaway.data.dao.UserStatsDao
import com.example.readaway.data.model.Book
import com.example.readaway.data.model.BookStatus
import com.example.readaway.data.model.Quote
import com.example.readaway.data.model.UserGoalStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookRepository(
    private val bookDao: BookDao,
    private val quoteDao: QuoteDao,
    private val userStatsDao: UserStatsDao
) {
    // Book Operations
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()

    fun getBookById(id: Long): Flow<Book?> = bookDao.getBookById(id)

    fun getBooksByStatus(status: BookStatus): Flow<List<Book>> = bookDao.getBooksByStatus(status)

    fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)

    suspend fun insertBook(book: Book): Long = bookDao.insertBook(book)

    suspend fun updateBook(book: Book) = bookDao.updateBook(book)

    suspend fun deleteBook(book: Book) = bookDao.deleteBook(book)

    suspend fun deleteBookById(id: Long) = bookDao.deleteBookById(id)

    suspend fun updateBookProgress(bookId: Long, newPage: Int) {
        val book = bookDao.getBookById(bookId).firstOrNull() ?: return
        val clampedPage = newPage.coerceIn(0, book.totalPages)
        val deltaPages = clampedPage - book.currentPage

        val newStatus = when {
            clampedPage >= book.totalPages -> BookStatus.COMPLETED
            clampedPage > 0 && book.status == BookStatus.WANT_TO_READ -> BookStatus.READING
            else -> book.status
        }

        val updatedBook = book.copy(
            currentPage = clampedPage,
            status = newStatus
        )
        bookDao.updateBook(updatedBook)

        if (deltaPages > 0) {
            recordPagesRead(deltaPages)
        }
    }

    suspend fun updateBookStatus(bookId: Long, status: BookStatus) {
        val book = bookDao.getBookById(bookId).firstOrNull() ?: return
        val updatedBook = if (status == BookStatus.COMPLETED && book.currentPage < book.totalPages) {
            book.copy(status = status, currentPage = book.totalPages)
        } else {
            book.copy(status = status)
        }
        bookDao.updateBook(updatedBook)
    }

    suspend fun updateBookReviewAndRating(bookId: Long, rating: Float, review: String) {
        val book = bookDao.getBookById(bookId).firstOrNull() ?: return
        bookDao.updateBook(book.copy(rating = rating, review = review))
    }

    // Quote Operations
    val allQuotes: Flow<List<Quote>> = quoteDao.getAllQuotes()

    fun getQuotesForBook(bookId: Long): Flow<List<Quote>> = quoteDao.getQuotesForBook(bookId)

    suspend fun insertQuote(quote: Quote): Long = quoteDao.insertQuote(quote)

    suspend fun deleteQuote(quote: Quote) = quoteDao.deleteQuote(quote)

    suspend fun deleteQuoteById(id: Long) = quoteDao.deleteQuoteById(id)

    // User Stats & Goals Operations
    val userStats: Flow<UserGoalStats?> = userStatsDao.getUserStats()

    suspend fun updateGoal(dailyPageGoal: Int) {
        val currentStats = userStatsDao.getUserStatsSync() ?: UserGoalStats()
        userStatsDao.insertOrUpdateStats(currentStats.copy(dailyPageGoal = dailyPageGoal))
    }

    suspend fun recordPagesRead(pages: Int) {
        if (pages <= 0) return
        val currentStats = userStatsDao.getUserStatsSync() ?: UserGoalStats()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        var streak = currentStats.currentStreak
        if (currentStats.lastReadDate.isEmpty()) {
            streak = 1
        } else if (currentStats.lastReadDate != today) {
            streak += 1
        }

        val newStats = currentStats.copy(
            totalPagesRead = currentStats.totalPagesRead + pages,
            currentStreak = streak,
            lastReadDate = today
        )
        userStatsDao.insertOrUpdateStats(newStats)
    }

    suspend fun seedInitialBooksIfEmpty() {
        val currentBooks = bookDao.getAllBooks().firstOrNull()
        if (currentBooks.isNullOrEmpty()) {
            val sampleBooks = listOf(
                Book(
                    title = "Micul Prinț",
                    author = "Antoine de Saint-Exupéry",
                    description = "O poveste poetică și filosofică despre prietenie, iubire și sensul vieții, ilustrată chiar de autor.",
                    totalPages = 96,
                    currentPage = 96,
                    status = BookStatus.COMPLETED,
                    rating = 5.0f,
                    review = "O carte absolut magnifică, cu înțelepciuni ce rămân în suflet pentru totdeauna."
                ),
                Book(
                    title = "1984",
                    author = "George Orwell",
                    description = "Romanul distopic clasic ce explorează pericolele totalitarismului, supravegherii de masă și spălării creierului.",
                    totalPages = 328,
                    currentPage = 145,
                    status = BookStatus.READING,
                    rating = 4.5f,
                    review = "Foarte captivant și intens. Atmosfera distopică este transmisă excelent."
                ),
                Book(
                    title = "Ion",
                    author = "Liviu Rebreanu",
                    description = "Capodoperă a realismului românesc ce zugrăvește drama pământului și a iubirii în satul transilvănean.",
                    totalPages = 480,
                    currentPage = 0,
                    status = BookStatus.WANT_TO_READ,
                    rating = 0f,
                    review = ""
                ),
                Book(
                    title = "Atomic Habits",
                    author = "James Clear",
                    description = "Ghid practic pentru construirea obiceiurilor bune și eliminarea celor rele prin schimbări mici și consistente.",
                    totalPages = 320,
                    currentPage = 210,
                    status = BookStatus.READING,
                    rating = 5.0f,
                    review = "Recomandări incredibil de utile și aplicabile în viața de zi cu zi."
                )
            )
            sampleBooks.forEach { book ->
                val bookId = bookDao.insertBook(book)
                if (book.title == "Micul Prinț") {
                    quoteDao.insertQuote(
                        Quote(
                            bookId = bookId,
                            quoteText = "Limpede nu vezi decât cu inima. Esențialul este invizibil pentru ochi.",
                            pageNumber = 42,
                            noteText = "Citatul meu preferat din întreaga literatură."
                        )
                    )
                } else if (book.title == "1984") {
                    quoteDao.insertQuote(
                        Quote(
                            bookId = bookId,
                            quoteText = "Cine controlează trecutul controlează viitorul. Cine controlează prezentul controlează trecutul.",
                            pageNumber = 35,
                            noteText = "O avertizare extrem de puternică."
                        )
                    )
                }
            }
        }
    }
}

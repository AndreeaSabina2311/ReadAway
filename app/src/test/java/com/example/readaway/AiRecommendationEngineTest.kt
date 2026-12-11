package com.example.readaway

import com.example.readaway.data.ai.AiRecommendationEngine
import com.example.readaway.data.model.Book
import com.example.readaway.data.model.BookStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiRecommendationEngineTest {

    @Test
    fun testGenerateRecommendationsFiltersExistingBooks() {
        val userBooks = listOf(
            Book(
                title = "Dune",
                author = "Frank Herbert",
                totalPages = 680,
                status = BookStatus.COMPLETED,
                rating = 5.0f,
                review = "Excepțional!"
            )
        )

        val recs = AiRecommendationEngine.generateRecommendations(userBooks)

        // Ensure "Dune" is filtered out from recommendations
        assertFalse(recs.any { it.title.equals("Dune", ignoreCase = true) })
    }

    @Test
    fun testGenerateRecommendationsPersonalizesForDystopianReviews() {
        val userBooks = listOf(
            Book(
                title = "1984",
                author = "George Orwell",
                totalPages = 328,
                status = BookStatus.COMPLETED,
                rating = 5.0f,
                review = "Un roman distopic absolut genial despre totalitarism."
            )
        )

        val recs = AiRecommendationEngine.generateRecommendations(userBooks)
        val fahrenheitRec = recs.find { it.title == "Fahrenheit 451" }

        assertTrue(fahrenheitRec != null)
        assertEquals(98, fahrenheitRec?.matchPercentage)
        assertTrue(fahrenheitRec?.matchReason?.contains("1984") == true)
    }

    @Test
    fun testGenerateRecommendationsPersonalizesForHabits() {
        val userBooks = listOf(
            Book(
                title = "Atomic Habits",
                author = "James Clear",
                totalPages = 320,
                status = BookStatus.READING,
                rating = 5.0f,
                review = "Super obiceiuri bune."
            )
        )

        val recs = AiRecommendationEngine.generateRecommendations(userBooks)
        val deepWorkRec = recs.find { it.title == "Deep Work: Munca profundă" }

        assertTrue(deepWorkRec != null)
        assertEquals(99, deepWorkRec?.matchPercentage)
        assertTrue(deepWorkRec?.matchReason?.contains("Atomic Habits") == true)
    }

    @Test
    fun testExtractUserInsights() {
        val userBooks = listOf(
            Book(
                title = "1984",
                author = "George Orwell",
                totalPages = 328,
                status = BookStatus.COMPLETED,
                rating = 5.0f,
                review = "Distopic"
            ),
            Book(
                title = "Micul Prinț",
                author = "Antoine de Saint-Exupéry",
                totalPages = 96,
                status = BookStatus.COMPLETED,
                rating = 5.0f,
                review = "Filosofic și poetic"
            )
        )

        val (genres, authors) = AiRecommendationEngine.extractUserInsights(userBooks)

        assertTrue(authors.contains("George Orwell"))
        assertTrue(authors.contains("Antoine de Saint-Exupéry"))
        assertTrue(genres.any { it.contains("Distopic") || it.contains("Filosofie") })
    }
}

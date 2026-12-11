package com.example.readaway.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Profile : Screen("profile")
    
    object Home : Screen("home")
    object Library : Screen("library?filter={filter}") {
        fun createRoute(filter: String? = null): String {
            return if (filter != null) "library?filter=$filter" else "library"
        }
    }
    object BookDetail : Screen("book_detail/{bookId}") {
        fun createRoute(bookId: Long) = "book_detail/$bookId"
    }
    object AddEditBook : Screen("add_edit_book?bookId={bookId}&initialTitle={initialTitle}&initialAuthor={initialAuthor}&initialDescription={initialDescription}") {
        fun createRoute(
            bookId: Long? = null,
            initialTitle: String? = null,
            initialAuthor: String? = null,
            initialDescription: String? = null
        ): String {
            val params = mutableListOf<String>()
            if (bookId != null && bookId > 0) {
                params.add("bookId=$bookId")
            }
            if (!initialTitle.isNullOrBlank()) {
                params.add("initialTitle=${Uri.encode(initialTitle)}")
            }
            if (!initialAuthor.isNullOrBlank()) {
                params.add("initialAuthor=${Uri.encode(initialAuthor)}")
            }
            if (!initialDescription.isNullOrBlank()) {
                params.add("initialDescription=${Uri.encode(initialDescription)}")
            }
            return if (params.isEmpty()) "add_edit_book" else "add_edit_book?" + params.joinToString("&")
        }
    }
    object QuoteScanner : Screen("quote_scanner")
    object CameraScanner : Screen("camera_scanner")
    object Music : Screen("music")
    object StatsAndGoals : Screen("stats_and_goals")
    object Recommendations : Screen("recommendations")
    object RatingHistory : Screen("rating_history")
    object RecommendationDetail : Screen("recommendation_detail/{encodedTitle}/{encodedAuthor}/{encodedDescription}") {
        fun createRoute(title: String, author: String, description: String): String {
            val encodedTitle = Uri.encode(title)
            val encodedAuthor = Uri.encode(author)
            val encodedDescription = Uri.encode(description)
            return "recommendation_detail/$encodedTitle/$encodedAuthor/$encodedDescription"
        }
    }
}

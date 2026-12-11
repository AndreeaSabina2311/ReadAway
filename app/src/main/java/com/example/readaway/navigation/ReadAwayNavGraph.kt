package com.example.readaway.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.readaway.ui.screens.AddEditBookScreen
import com.example.readaway.ui.screens.BookDetailScreen
import com.example.readaway.ui.screens.CameraScannerScreen
import com.example.readaway.ui.screens.HomeScreen
import com.example.readaway.ui.screens.LibraryScreen
import com.example.readaway.ui.screens.MusicScreen
import com.example.readaway.ui.screens.QuoteScannerScreen
import com.example.readaway.ui.screens.RecommendationsScreen
import com.example.readaway.ui.screens.StatsAndGoalsScreen
import com.example.readaway.ui.screens.RatingHistoryScreen
import com.example.readaway.ui.screens.RecommendationDetailScreen
import com.example.readaway.ui.screens.auth.LoginScreen
import com.example.readaway.ui.screens.auth.RegisterScreen
import com.example.readaway.ui.screens.auth.ForgotPasswordScreen
import com.example.readaway.ui.screens.profile.ProfileScreen

@Composable
fun ReadAwayNavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true } // Clear entire backstack
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToLibrary = { navController.navigate(Screen.Library.route) },
                onNavigateToStats = { navController.navigate(Screen.StatsAndGoals.route) },
                onNavigateToRecommendations = { navController.navigate(Screen.Recommendations.route) },
                onNavigateToScanner = { navController.navigate(Screen.CameraScanner.route) },
                onNavigateToMusic = { navController.navigate(Screen.Music.route) }
            )
        }

        composable(
            route = Screen.Library.route,
            arguments = listOf(
                navArgument("filter") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val filter = backStackEntry.arguments?.getString("filter")
            LibraryScreen(
                onNavigateBack = { navController.popBackStack() },
                initialFilter = filter,
                onBookClick = { bookId ->
                    navController.navigate(Screen.BookDetail.createRoute(bookId))
                },
                onAddBookClick = {
                    navController.navigate(Screen.AddEditBook.createRoute(null))
                }
            )
        }

        composable(
            route = Screen.BookDetail.route,
            arguments = listOf(navArgument("bookId") { type = NavType.LongType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getLong("bookId") ?: 0L
            BookDetailScreen(
                bookId = bookId,
                onBackClick = {
                    navController.popBackStack()
                },
                onEditBookClick = { id ->
                    navController.navigate(Screen.AddEditBook.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.AddEditBook.route,
            arguments = listOf(
                navArgument("bookId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument("initialTitle") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("initialAuthor") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("initialDescription") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val bookIdArg = backStackEntry.arguments?.getLong("bookId")
            val bookId = if (bookIdArg != null && bookIdArg != -1L) bookIdArg else null
            val initialTitle = backStackEntry.arguments?.getString("initialTitle")
            val initialAuthor = backStackEntry.arguments?.getString("initialAuthor")
            val initialDescription = backStackEntry.arguments?.getString("initialDescription")

            AddEditBookScreen(
                bookId = bookId,
                initialTitle = initialTitle,
                initialAuthor = initialAuthor,
                initialDescription = initialDescription,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.QuoteScanner.route) {
            QuoteScannerScreen()
        }

        composable(Screen.CameraScanner.route) {
            CameraScannerScreen(
                onNavigateBack = { navController.popBackStack() },
                onUseScannedBook = { title, author, description ->
                    val route = Screen.AddEditBook.createRoute(
                        bookId = null,
                        initialTitle = title,
                        initialAuthor = author,
                        initialDescription = description
                    )
                    navController.navigate(route)
                }
            )
        }

        composable(Screen.Music.route) {
            MusicScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.StatsAndGoals.route) {
            StatsAndGoalsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLibrary = { filter ->
                    navController.navigate(Screen.Library.createRoute(filter))
                },
                onNavigateToRatingHistory = {
                    navController.navigate(Screen.RatingHistory.route)
                }
            )
        }

        composable(Screen.RatingHistory.route) {
            RatingHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onBookClick = { bookId ->
                    navController.navigate(Screen.BookDetail.createRoute(bookId))
                }
            )
        }

        composable(Screen.Recommendations.route) {
            RecommendationsScreen(
                onNavigateBack = { navController.popBackStack() },
                onBookClick = { title, author, description ->
                    navController.navigate(Screen.RecommendationDetail.createRoute(title, author, description))
                }
            )
        }

        composable(
            route = Screen.RecommendationDetail.route,
            arguments = listOf(
                navArgument("encodedTitle") { type = NavType.StringType },
                navArgument("encodedAuthor") { type = NavType.StringType },
                navArgument("encodedDescription") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("encodedTitle") ?: ""
            val author = backStackEntry.arguments?.getString("encodedAuthor") ?: ""
            val description = backStackEntry.arguments?.getString("encodedDescription") ?: ""

            RecommendationDetailScreen(
                encodedTitle = title,
                encodedAuthor = author,
                encodedDescription = description,
                onNavigateBack = { navController.popBackStack() },
                onAddToLibrary = { t, a, _ ->
                    val route = Screen.AddEditBook.createRoute(
                        bookId = null,
                        initialTitle = t,
                        initialAuthor = a,
                        initialDescription = "[FETCH_OFFICIAL]"
                    )
                    navController.navigate(route)
                }
            )
        }
    }
}

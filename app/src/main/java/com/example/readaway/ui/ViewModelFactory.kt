package com.example.readaway.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.readaway.data.repository.BookRepository
import com.example.readaway.data.repository.AuthRepository
import com.example.readaway.ui.screens.AddEditBookViewModel
import com.example.readaway.ui.screens.BookDetailViewModel
import com.example.readaway.ui.screens.BookshelfViewModel
import com.example.readaway.ui.screens.CameraScannerViewModel
import com.example.readaway.ui.screens.MusicViewModel
import com.example.readaway.ui.screens.RecommendationsViewModel
import com.example.readaway.ui.screens.StatsAndGoalsViewModel
import com.example.readaway.ui.screens.RatingHistoryViewModel

import com.example.readaway.ui.screens.auth.AuthViewModel
import com.example.readaway.ui.screens.profile.ProfileViewModel

class ViewModelFactory(
    private val repository: BookRepository,
    private val authRepository: AuthRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BookshelfViewModel::class.java) -> {
                BookshelfViewModel(repository) as T
            }
            modelClass.isAssignableFrom(BookDetailViewModel::class.java) -> {
                BookDetailViewModel(repository) as T
            }
            modelClass.isAssignableFrom(AddEditBookViewModel::class.java) -> {
                AddEditBookViewModel(repository) as T
            }
            modelClass.isAssignableFrom(StatsAndGoalsViewModel::class.java) -> {
                StatsAndGoalsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(RecommendationsViewModel::class.java) -> {
                RecommendationsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(RatingHistoryViewModel::class.java) -> {
                RatingHistoryViewModel(repository) as T
            }
            modelClass.isAssignableFrom(CameraScannerViewModel::class.java) -> {
                CameraScannerViewModel() as T
            }
            modelClass.isAssignableFrom(MusicViewModel::class.java) -> {
                MusicViewModel() as T
            }
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                requireNotNull(authRepository) { "AuthRepository must be provided for AuthViewModel" }
                AuthViewModel(authRepository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                requireNotNull(authRepository) { "AuthRepository must be provided for ProfileViewModel" }
                ProfileViewModel(authRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

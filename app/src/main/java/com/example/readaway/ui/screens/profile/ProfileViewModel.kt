package com.example.readaway.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readaway.data.model.UserProfile
import com.example.readaway.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.content.Context
import com.example.readaway.data.cloud.CloudinaryManager

data class ProfileUiState(
    val userProfile: UserProfile? = null,
    val firstName: String = "",
    val lastName: String = "",
    val username: String = "",
    val profilePictureUrl: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val isLoggedOut: Boolean = false,
    val errorMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = authRepository.getUserProfile()
            if (result.isSuccess) {
                val profile = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userProfile = profile,
                        firstName = profile?.firstName ?: "",
                        lastName = profile?.lastName ?: "",
                        username = profile?.username ?: "",
                        profilePictureUrl = profile?.profilePictureUrl ?: ""
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Eroare la încărcarea profilului"
                    )
                }
            }
        }
    }

    fun onFirstNameChange(firstName: String) {
        _uiState.update { it.copy(firstName = firstName, isSuccess = false) }
    }

    fun onLastNameChange(lastName: String) {
        _uiState.update { it.copy(lastName = lastName, isSuccess = false) }
    }

    fun onUsernameChange(username: String) {
        _uiState.update { it.copy(username = username, isSuccess = false) }
    }

    fun onProfilePictureUrlChange(url: String) {
        _uiState.update { it.copy(profilePictureUrl = url, isSuccess = false) }
    }

    fun uploadProfilePicture(context: Context, uri: android.net.Uri) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, isSuccess = false) }
        viewModelScope.launch {
            val downloadUrl = CloudinaryManager.uploadImage(context, uri)
            if (downloadUrl != null) {
                _uiState.update { 
                    it.copy(
                        profilePictureUrl = downloadUrl,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        errorMessage = "Eroare la încărcarea imaginii. Te rog să încerci din nou."
                    )
                }
            }
        }
    }

    fun updateProfile() {
        val currentState = _uiState.value
        val originalProfile = currentState.userProfile ?: return

        val updatedProfile = originalProfile.copy(
            firstName = currentState.firstName.trim(),
            lastName = currentState.lastName.trim(),
            username = currentState.username.trim(),
            profilePictureUrl = currentState.profilePictureUrl.trim().takeIf { it.isNotEmpty() }
        )

        _uiState.update { it.copy(isSaving = true, errorMessage = null, isSuccess = false) }

        viewModelScope.launch {
            val result = authRepository.updateUserProfile(updatedProfile)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isSuccess = true,
                        userProfile = updatedProfile
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Eroare la actualizarea profilului"
                    )
                }
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.update { it.copy(isLoggedOut = true) }
    }
}

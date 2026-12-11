package com.example.readaway.ui.screens

import androidx.lifecycle.ViewModel
import com.example.readaway.media.AmbientPlayerManager
import com.example.readaway.media.AmbientTrack
import kotlinx.coroutines.flow.StateFlow

class MusicViewModel(
    private val playerManager: AmbientPlayerManager = AmbientPlayerManager()
) : ViewModel() {

    val tracks: List<AmbientTrack> = playerManager.tracks
    val currentTrack: StateFlow<AmbientTrack> = playerManager.currentTrack
    val isPlaying: StateFlow<Boolean> = playerManager.isPlaying
    val volume: StateFlow<Float> = playerManager.volume
    val amplitudes: StateFlow<FloatArray> = playerManager.amplitudes

    fun selectTrack(track: AmbientTrack) {
        playerManager.selectTrack(track)
    }

    fun togglePlayPause() {
        playerManager.togglePlayPause()
    }

    fun playTrack(track: AmbientTrack) {
        playerManager.playTrack(track)
    }

    fun setVolume(volume: Float) {
        playerManager.setVolume(volume)
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}

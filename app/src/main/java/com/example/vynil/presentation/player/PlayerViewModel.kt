package com.example.vynil.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vynil.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController
) : ViewModel() {

    val uiState: StateFlow<PlayerUiState> = playbackController.state
        .map { playbackState ->
            PlayerUiState(
                song = playbackState.currentSong,
                isPlaying = playbackState.isPlaying,
                currentPosition = playbackState.currentPosition,
                duration = playbackState.duration,
                error = playbackState.error
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = PlayerUiState()
        )

    fun onTogglePlayPause() = playbackController.togglePlayPause()

    fun onSkipNext() = playbackController.skipNext()

    fun onSkipPrevious() = playbackController.skipPrevious()

    fun onSeekTo(positionMs: Long) = playbackController.seekTo(positionMs)
}

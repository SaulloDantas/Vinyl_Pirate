package com.example.vynil.presentation.playlist

import com.example.vynil.domain.model.Song

data class PlaylistUiState (
    val isLoading: Boolean = false,
    val songs: List<Song> = emptyList(),
    val error: String? = null
)
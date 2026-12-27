package com.example.vynil.presentation.home

import com.example.vynil.domain.model.Playlist
import com.example.vynil.domain.model.Song

data class HomeUiState(
    val isLoading: Boolean = false,
    val recentSongs: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val showCreatePlaylistDialog: Boolean = false,
    val newPlaylistName: String = "",
    val newPlaylistDescription: String = "",
    val error: String? = null
)

package com.example.vynil.presentation.playlists

import com.example.vynil.domain.model.Playlist

data class PlaylistsUiState(
    val isLoading: Boolean = true,
    val playlists: List<Playlist> = emptyList(),
    val feedbackMessage: String? = null,
    val showCreateDialog: Boolean = false,
    val newPlaylistName: String = "",
    val newPlaylistDescription: String = "",
    val editingPlaylist: Playlist? = null,
    val editedName: String = "",
    val editedDescription: String = "",
    val deletingPlaylist: Playlist? = null,
    val error: String? = null
)

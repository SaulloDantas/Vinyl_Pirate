package com.example.vynil.presentation.playlist

import com.example.vynil.domain.model.Song

data class PlaylistUiState(
    val playlistId: Long? = null,
    val playlistName: String = "Minha Biblioteca",
    val playlistDescription: String? = "Suas músicas locais",
    val playlistArtworkUri: String? = null,
    val isLoading: Boolean = false,
    val songs: List<Song> = emptyList(),
    val allSongs: List<Song> = emptyList(),
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val error: String? = null,
    val feedbackMessage: String? = null,
    val showEditPlaylistDialog: Boolean = false,
    val editedPlaylistName: String = "",
    val editedPlaylistDescription: String = "",
    val showAddSongsDialog: Boolean = false,
    val showDeletePlaylistDialog: Boolean = false,
    val pendingDeleteSong: Song? = null,
    val showLegacyDeleteDialog: Boolean = false
)

package com.example.vynil.presentation.songs

import com.example.vynil.domain.model.Playlist
import com.example.vynil.domain.model.Song

data class AllSongsUiState(
    val isLoading: Boolean = false,
    val songs: List<Song> = emptyList(),
    val query: String = "",
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val error: String? = null,
    val feedbackMessage: String? = null,
    val playlists: List<Playlist> = emptyList(),
    val addToPlaylistSong: Song? = null,
    val playlistMembership: Map<Long, Boolean> = emptyMap(),
    val pendingDeleteSong: Song? = null,
    val showLegacyDeleteDialog: Boolean = false,
    val showCreatePlaylistDialog: Boolean = false,
    val newPlaylistName: String = ""
) {
    val filteredSongs: List<Song>
        get() {
            val q = query.trim()
            if (q.isEmpty()) return songs
            return songs.filter { song ->
                song.title.contains(q, ignoreCase = true) ||
                    song.artist.contains(q, ignoreCase = true) ||
                    song.album.contains(q, ignoreCase = true)
            }
        }
}

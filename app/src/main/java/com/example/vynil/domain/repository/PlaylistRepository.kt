package com.example.vynil.domain.repository

import com.example.vynil.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getPlaylists(): Flow<List<Playlist>>
    suspend fun createPlaylist(name: String, description: String?): Long
    suspend fun addSongToPlaylist(playlistId: Long, songId: Long)
}

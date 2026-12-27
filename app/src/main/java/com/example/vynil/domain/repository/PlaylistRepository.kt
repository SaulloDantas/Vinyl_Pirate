package com.example.vynil.domain.repository

import com.example.vynil.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getPlaylists(): Flow<List<Playlist>>
    suspend fun getPlaylist(playlistId: Long): Playlist?
    suspend fun createPlaylist(name: String, description: String?): Long
    suspend fun updatePlaylist(playlistId: Long, name: String, description: String?)
    suspend fun deletePlaylist(playlistId: Long)
    suspend fun getPlaylistSongIds(playlistId: Long): List<Long>
    suspend fun getPlaylistIdsForSong(songId: Long): List<Long>
    suspend fun addSongToPlaylist(playlistId: Long, songId: Long)
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)
    suspend fun removeSongFromAllPlaylists(songId: Long)
    suspend fun isSongInPlaylist(playlistId: Long, songId: Long): Boolean
}

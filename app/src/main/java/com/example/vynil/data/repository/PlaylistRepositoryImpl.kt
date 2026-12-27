package com.example.vynil.data.repository

import com.example.vynil.core.database.dao.PlaylistDao
import com.example.vynil.core.database.entity.PlaylistEntity
import com.example.vynil.core.database.entity.PlaylistSongEntity
import com.example.vynil.domain.model.Playlist
import com.example.vynil.domain.repository.PlaylistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {

    override fun getPlaylists(): Flow<List<Playlist>> {
        return playlistDao.getPlaylistsWithCount().map { entities ->
            entities.map { entity ->
                Playlist(
                    id = entity.id,
                    name = entity.name,
                    description = entity.description,
                    artworkUri = null,
                    songCount = entity.songCount
                )
            }
        }
    }

    override suspend fun getPlaylist(playlistId: Long): Playlist? =
        withContext(Dispatchers.IO) {
            val entity = playlistDao.getPlaylistById(playlistId) ?: return@withContext null
            Playlist(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                artworkUri = null,
                songCount = playlistDao.getSongCountOnce(playlistId)
            )
        }

    override suspend fun createPlaylist(name: String, description: String?): Long =
        withContext(Dispatchers.IO) {
            playlistDao.insertPlaylist(
                PlaylistEntity(
                    name = name,
                    description = description
                )
            )
        }

    override suspend fun updatePlaylist(playlistId: Long, name: String, description: String?) =
        withContext(Dispatchers.IO) {
            playlistDao.updatePlaylist(playlistId, name, description)
        }

    override suspend fun deletePlaylist(playlistId: Long) = withContext(Dispatchers.IO) {
        playlistDao.clearPlaylistSongs(playlistId)
        playlistDao.deletePlaylistById(playlistId)
    }

    override suspend fun getPlaylistSongIds(playlistId: Long): List<Long> =
        withContext(Dispatchers.IO) {
            playlistDao.getSongIdsForPlaylist(playlistId)
        }

    override suspend fun getPlaylistIdsForSong(songId: Long): List<Long> =
        withContext(Dispatchers.IO) {
            playlistDao.getPlaylistIdsForSong(songId)
        }

    override suspend fun addSongToPlaylist(playlistId: Long, songId: Long) =
        withContext(Dispatchers.IO) {
            playlistDao.addSongToPlaylist(
                PlaylistSongEntity(
                    playlistId = playlistId,
                    songId = songId
                )
            )
        }

    override suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) =
        withContext(Dispatchers.IO) {
            playlistDao.removeSongFromPlaylist(playlistId, songId)
        }

    override suspend fun removeSongFromAllPlaylists(songId: Long) =
        withContext(Dispatchers.IO) {
            playlistDao.removeSongFromAllPlaylists(songId)
        }

    override suspend fun isSongInPlaylist(playlistId: Long, songId: Long): Boolean =
        withContext(Dispatchers.IO) {
            playlistDao.isSongInPlaylist(playlistId, songId)
        }
}

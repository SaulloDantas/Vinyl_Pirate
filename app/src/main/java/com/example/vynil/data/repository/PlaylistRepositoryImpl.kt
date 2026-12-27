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
        return playlistDao.getPlaylists().map { entities ->
            entities.map { entity ->
                Playlist(
                    id = entity.id,
                    name = entity.name,
                    description = entity.description,
                    artworkUri = null,
                    songCount = 0
                )
            }
        }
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

    override suspend fun addSongToPlaylist(playlistId: Long, songId: Long) =
        withContext(Dispatchers.IO) {
            playlistDao.addSongToPlaylist(
                PlaylistSongEntity(
                    playlistId = playlistId,
                    songId = songId
                )
            )
        }
}

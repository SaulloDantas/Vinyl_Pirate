package com.example.vynil.testutil

import com.example.vynil.domain.model.Playlist
import com.example.vynil.domain.model.Song
import com.example.vynil.domain.repository.MusicRepository
import com.example.vynil.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

fun testSong(
    id: Long = idSequence++,
    title: String = "Música $id",
    artist: String = "Artista $id",
    album: String = "Álbum $id",
    duration: Long = 180_000L,
    uri: String = "content://media/external/audio/media/$id",
    artworkUri: String? = null
): Song = Song(
    id = id,
    title = title,
    artist = artist,
    album = album,
    duration = duration,
    uri = uri,
    artworkUri = artworkUri
)

fun testPlaylist(
    id: Long = idSequence++,
    name: String = "Playlist $id",
    description: String? = null,
    songCount: Int = 0
): Playlist = Playlist(
    id = id,
    name = name,
    description = description,
    artworkUri = null,
    songCount = songCount
)

var idSequence: Long = 1L

class FakeMusicRepository(
    var songs: List<Song> = emptyList(),
    var deleteLegacyResult: Boolean = true,
    var deleteRequestException: Exception? = null
) : MusicRepository {

    val deletedLegacySongs = mutableListOf<Song>()
    var deleteRequestCalls = 0

    override suspend fun getLocalSongs(): List<Song> = songs

    override fun createDeleteRequest(song: Song): android.app.PendingIntent? {
        deleteRequestCalls++
        deleteRequestException?.let { throw it }
        return null
    }

    override suspend fun deleteSongLegacy(song: Song): Boolean {
        deletedLegacySongs += song
        return deleteLegacyResult
    }
}

class FakePlaylistRepository(
    initialPlaylists: List<Playlist> = emptyList()
) : PlaylistRepository {

    private val playlists = MutableStateFlow(initialPlaylists)
    val playlistSongIds = mutableMapOf<Long, MutableList<Long>>()

    var nextId: Long = initialPlaylists.maxOfOrNull { it.id }?.plus(1) ?: 1L
    var createError: Exception? = null
    var updateError: Exception? = null
    var deleteError: Exception? = null
    var addError: Exception? = null
    var removeError: Exception? = null

    val createCalls = mutableListOf<Pair<String, String?>>()
    val updateCalls = mutableListOf<Triple<Long, String, String?>>()
    val deletedIds = mutableListOf<Long>()
    val addedPairs = mutableListOf<Pair<Long, Long>>()
    val removedPairs = mutableListOf<Pair<Long, Long>>()
    val removedFromAllSongIds = mutableListOf<Long>()

    override fun getPlaylists(): Flow<List<Playlist>> = playlists.asStateFlow()

    override suspend fun getPlaylist(playlistId: Long): Playlist? =
        playlists.value.firstOrNull { it.id == playlistId }

    override suspend fun createPlaylist(name: String, description: String?): Long {
        createError?.let { throw it }
        createCalls += name to description
        val id = nextId++
        playlists.value = playlists.value + testPlaylist(id = id, name = name, description = description)
        playlistSongIds[id] = mutableListOf()
        return id
    }

    override suspend fun updatePlaylist(playlistId: Long, name: String, description: String?) {
        updateError?.let { throw it }
        updateCalls += Triple(playlistId, name, description)
        playlists.value = playlists.value.map {
            if (it.id == playlistId) it.copy(name = name, description = description) else it
        }
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        deleteError?.let { throw it }
        deletedIds += playlistId
        playlists.value = playlists.value.filterNot { it.id == playlistId }
        playlistSongIds.remove(playlistId)
    }

    override suspend fun getPlaylistSongIds(playlistId: Long): List<Long> =
        playlistSongIds[playlistId].orEmpty().toList()

    override suspend fun getPlaylistIdsForSong(songId: Long): List<Long> =
        playlistSongIds.filterValues { songId in it }.keys.toList()

    override suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        addError?.let { throw it }
        addedPairs += playlistId to songId
        val ids = playlistSongIds.getOrPut(playlistId) { mutableListOf() }
        if (songId !in ids) ids += songId
    }

    override suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        removeError?.let { throw it }
        removedPairs += playlistId to songId
        playlistSongIds[playlistId]?.remove(songId)
    }

    override suspend fun removeSongFromAllPlaylists(songId: Long) {
        removeError?.let { throw it }
        removedFromAllSongIds += songId
        playlistSongIds.values.forEach { it.remove(songId) }
    }

    override suspend fun isSongInPlaylist(playlistId: Long, songId: Long): Boolean =
        songId in playlistSongIds[playlistId].orEmpty()
}

package com.example.vynil.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.database.dao.PlaylistDao
import com.example.vynil.core.database.entity.PlaylistEntity
import com.example.vynil.core.database.entity.PlaylistSongEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaylistDaoTest {

    private lateinit var database: VynilDatabase
    private lateinit var dao: PlaylistDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            VynilDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.playlistDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertGetUpdateDeletePlaylist() = runBlocking {
        val id = dao.insertPlaylist(PlaylistEntity(name = "Rock", description = "Clássicos"))
        val inserted = dao.getPlaylistById(id)

        assertNotNull(inserted)
        assertEquals("Rock", inserted!!.name)
        assertEquals("Clássicos", inserted.description)

        dao.updatePlaylist(id, "Rock Nacional", null)
        val updated = dao.getPlaylistById(id)
        assertEquals("Rock Nacional", updated!!.name)
        assertNull(updated.description)

        dao.deletePlaylistById(id)
        assertNull(dao.getPlaylistById(id))
    }

    @Test
    fun getPlaylistsWithCountRefleteQuantidadeDeMusicas() = runBlocking {
        val firstId = dao.insertPlaylist(PlaylistEntity(name = "Primeira"))
        dao.insertPlaylist(PlaylistEntity(name = "Segunda"))
        dao.addSongToPlaylist(PlaylistSongEntity(firstId, 10L))
        dao.addSongToPlaylist(PlaylistSongEntity(firstId, 20L))

        val playlists = dao.getPlaylistsWithCount().first()

        assertEquals(2, playlists.size)
        assertEquals("Segunda", playlists[0].name)
        assertEquals(0, playlists[0].songCount)
        assertEquals("Primeira", playlists[1].name)
        assertEquals(2, playlists[1].songCount)
        assertEquals(2, dao.getSongCountOnce(firstId))
    }

    @Test
    fun ordenaEAssociaMusicasAsPlaylists() = runBlocking {
        val playlistA = dao.insertPlaylist(PlaylistEntity(name = "A"))
        val playlistB = dao.insertPlaylist(PlaylistEntity(name = "B"))

        dao.addSongToPlaylist(PlaylistSongEntity(playlistA, 100L, addedAt = 1L))
        dao.addSongToPlaylist(PlaylistSongEntity(playlistA, 200L, addedAt = 2L))
        dao.addSongToPlaylist(PlaylistSongEntity(playlistB, 100L, addedAt = 3L))

        assertEquals(listOf(100L, 200L), dao.getSongIdsForPlaylist(playlistA))
        assertEquals(listOf(playlistA, playlistB).sorted(), dao.getPlaylistIdsForSong(100L).sorted())
        assertTrue(dao.isSongInPlaylist(playlistA, 100L))
        assertFalse(dao.isSongInPlaylist(playlistB, 200L))

        dao.removeSongFromPlaylist(playlistA, 100L)
        assertEquals(listOf(200L), dao.getSongIdsForPlaylist(playlistA))
        assertTrue(dao.isSongInPlaylist(playlistB, 100L))

        dao.removeSongFromAllPlaylists(100L)
        assertTrue(dao.getPlaylistIdsForSong(100L).isEmpty())
        assertFalse(dao.isSongInPlaylist(playlistB, 100L))
    }

    @Test
    fun deletePlaylistByIdNaoRemoveAsOutras() = runBlocking {
        val id = dao.insertPlaylist(PlaylistEntity(name = "Temporária"))
        dao.insertPlaylist(PlaylistEntity(name = "Permanente"))
        dao.addSongToPlaylist(PlaylistSongEntity(id, 1L))

        dao.clearPlaylistSongs(id)
        dao.deletePlaylistById(id)

        assertEquals(1, dao.getPlaylistsWithCount().first().size)
        assertFalse(dao.isSongInPlaylist(id, 1L))
    }

    @Test
    fun getSongsForPlaylistEmiteAtualizacoes() = runBlocking {
        val id = dao.insertPlaylist(PlaylistEntity(name = "Flow"))
        dao.addSongToPlaylist(PlaylistSongEntity(id, 7L, addedAt = 1L))

        assertEquals(listOf(7L), dao.getSongsForPlaylist(id).first().map { it.songId })
        assertEquals(1, dao.getSongCountForPlaylist(id).first())
    }
}

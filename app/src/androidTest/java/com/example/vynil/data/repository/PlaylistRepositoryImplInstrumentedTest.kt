package com.example.vynil.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.database.VynilDatabase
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
class PlaylistRepositoryImplInstrumentedTest {

    private lateinit var database: VynilDatabase
    private lateinit var repository: PlaylistRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            VynilDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = PlaylistRepositoryImpl(database.playlistDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun fluxoCompletoDeCrudEAssociacaoDeMusicas() = runBlocking {
        val id = repository.createPlaylist("Favoritas", "Melhores faixas")
        val loaded = repository.getPlaylist(id)

        assertNotNull(loaded)
        assertEquals("Favoritas", loaded!!.name)
        assertEquals("Melhores faixas", loaded.description)
        assertEquals(0, loaded.songCount)

        repository.addSongToPlaylist(id, 10L)
        repository.addSongToPlaylist(id, 20L)

        assertEquals(listOf(10L, 20L), repository.getPlaylistSongIds(id))
        assertTrue(repository.isSongInPlaylist(id, 10L))
        assertEquals(2, repository.getPlaylist(id)!!.songCount)
        assertEquals(2, repository.getPlaylists().first().single().songCount)

        repository.updatePlaylist(id, "Top", null)
        assertEquals("Top", repository.getPlaylist(id)!!.name)
        assertNull(repository.getPlaylist(id)!!.description)

        repository.removeSongFromPlaylist(id, 10L)
        assertFalse(repository.isSongInPlaylist(id, 10L))
        assertEquals(listOf(20L), repository.getPlaylistSongIds(id))

        repository.deletePlaylist(id)
        assertNull(repository.getPlaylist(id))
        assertTrue(repository.getPlaylists().first().isEmpty())
    }
}

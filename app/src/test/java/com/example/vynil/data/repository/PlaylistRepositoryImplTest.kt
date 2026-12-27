package com.example.vynil.data.repository

import app.cash.turbine.test
import com.example.vynil.core.database.dao.PlaylistDao
import com.example.vynil.core.database.dao.PlaylistWithCount
import com.example.vynil.core.database.entity.PlaylistEntity
import com.example.vynil.core.database.entity.PlaylistSongEntity
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class PlaylistRepositoryImplTest {

    @MockK
    private lateinit var dao: PlaylistDao

    private lateinit var repository: PlaylistRepositoryImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
        repository = PlaylistRepositoryImpl(dao)
    }

    @Test
    fun `getPlaylists mapeia entidades com contagem para o dominio`() = runTest {
        every { dao.getPlaylistsWithCount() } returns flowOf(
            listOf(
                PlaylistWithCount(1L, "Rock", "Clássicos", 100L, 3),
                PlaylistWithCount(2L, "Vazia", null, 200L, 0)
            )
        )

        repository.getPlaylists().test {
            val items = awaitItem()
            assertEquals(2, items.size)
            assertEquals(1L, items[0].id)
            assertEquals("Rock", items[0].name)
            assertEquals("Clássicos", items[0].description)
            assertEquals(3, items[0].songCount)
            assertNull(items[0].artworkUri)
            assertEquals(0, items[1].songCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getPlaylist retorna null quando nao existe`() = runTest {
        coEvery { dao.getPlaylistById(42L) } returns null

        assertNull(repository.getPlaylist(42L))
    }

    @Test
    fun `getPlaylist inclui a contagem de musicas`() = runTest {
        coEvery { dao.getPlaylistById(7L) } returns PlaylistEntity(7L, "MPB", "Brasileira")
        coEvery { dao.getSongCountOnce(7L) } returns 5

        val playlist = repository.getPlaylist(7L)

        assertEquals(7L, playlist?.id)
        assertEquals("MPB", playlist?.name)
        assertEquals("Brasileira", playlist?.description)
        assertEquals(5, playlist?.songCount)
    }

    @Test
    fun `createPlaylist persiste entidade com nome e descricao`() = runTest {
        val slot = slot<PlaylistEntity>()
        coEvery { dao.insertPlaylist(capture(slot)) } returns 99L

        val id = repository.createPlaylist("Novidades", "2026")

        assertEquals(99L, id)
        assertEquals("Novidades", slot.captured.name)
        assertEquals("2026", slot.captured.description)
    }

    @Test
    fun `updatePlaylist delega ao DAO`() = runTest {
        repository.updatePlaylist(3L, "Renomeada", null)

        coVerify { dao.updatePlaylist(3L, "Renomeada", null) }
    }

    @Test
    fun `deletePlaylist limpa as musicas antes de excluir a playlist`() = runTest {
        repository.deletePlaylist(4L)

        coVerify(ordering = io.mockk.Ordering.ORDERED) {
            dao.clearPlaylistSongs(4L)
            dao.deletePlaylistById(4L)
        }
    }

    @Test
    fun `operacoes de musicas delegam ao DAO`() = runTest {
        coEvery { dao.getSongIdsForPlaylist(1L) } returns listOf(10L, 11L)
        coEvery { dao.getPlaylistIdsForSong(10L) } returns listOf(1L, 2L)
        coEvery { dao.isSongInPlaylist(1L, 10L) } returns true
        val entitySlot = slot<PlaylistSongEntity>()

        assertEquals(listOf(10L, 11L), repository.getPlaylistSongIds(1L))
        assertEquals(listOf(1L, 2L), repository.getPlaylistIdsForSong(10L))
        assertEquals(true, repository.isSongInPlaylist(1L, 10L))

        repository.addSongToPlaylist(1L, 12L)
        coVerify { dao.addSongToPlaylist(capture(entitySlot)) }
        assertEquals(1L, entitySlot.captured.playlistId)
        assertEquals(12L, entitySlot.captured.songId)

        repository.removeSongFromPlaylist(1L, 10L)
        repository.removeSongFromAllPlaylists(10L)
        coVerify {
            dao.removeSongFromPlaylist(1L, 10L)
            dao.removeSongFromAllPlaylists(10L)
        }
    }
}

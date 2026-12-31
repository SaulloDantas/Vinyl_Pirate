package com.example.vynil.presentation.playlist

import android.util.Log
import com.example.vynil.domain.usecase.music.GetLocalSongsUseCase
import com.example.vynil.testutil.FakeMusicRepository
import com.example.vynil.testutil.FakePlaylistRepository
import com.example.vynil.testutil.PlaybackControllerHandle
import com.example.vynil.testutil.testPlaylist
import com.example.vynil.testutil.testSong
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PlaylistViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var musicRepository: FakeMusicRepository
    private lateinit var playlistRepository: FakePlaylistRepository
    private lateinit var playback: PlaybackControllerHandle
    private lateinit var viewModel: PlaylistViewModel

    private val songA = testSong(id = 1L, title = "A")
    private val songB = testSong(id = 2L, title = "B")
    private val songC = testSong(id = 3L, title = "C")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        mockkStatic(Log::class)
        every { Log.e(any(), any(), any<Throwable>()) } returns 0
        every { Log.e(any(), any()) } returns 0
        musicRepository = FakeMusicRepository(songs = listOf(songA, songB, songC))
        playlistRepository = FakePlaylistRepository(listOf(testPlaylist(id = 10L, name = "Rock", description = "Clássicos")))
        playlistRepository.playlistSongIds[10L] = mutableListOf(1L, 2L)
        playback = PlaybackControllerHandle()
        viewModel = PlaylistViewModel(
            getLocalSongs = GetLocalSongsUseCase(musicRepository),
            musicRepository = musicRepository,
            playlistRepository = playlistRepository,
            playbackController = playback.controller
        )
        viewModel.loadPlaylist(10L)
        dispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
        Dispatchers.resetMain()
    }

    @Test
    fun `loadPlaylist carrega somente musicas da playlist na ordem dos ids`() = runTest(dispatcher) {
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(10L, state.playlistId)
        assertEquals("Rock", state.playlistName)
        assertEquals("Clássicos", state.playlistDescription)
        assertEquals(listOf(1L, 2L), state.songs.map { it.id })
        assertEquals(3, state.allSongs.size)
    }

    @Test
    fun `loadPlaylist sem id carrega biblioteca inteira`() = runTest(dispatcher) {
        viewModel.loadPlaylist(null)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.playlistId)
        assertEquals("Minha Biblioteca", state.playlistName)
        assertEquals(listOf(1L, 2L, 3L), state.songs.map { it.id })
    }

    @Test
    fun `loadSongs trata erro de permissao`() = runTest(dispatcher) {
        class DeniedMusicRepository : com.example.vynil.domain.repository.MusicRepository {
            override suspend fun getLocalSongs(): List<com.example.vynil.domain.model.Song> =
                throw SecurityException("negado")
            override fun createDeleteRequest(song: com.example.vynil.domain.model.Song) = null
            override suspend fun deleteSongLegacy(song: com.example.vynil.domain.model.Song) = false
        }
        val failing = PlaylistViewModel(
            getLocalSongs = GetLocalSongsUseCase(DeniedMusicRepository()),
            musicRepository = musicRepository,
            playlistRepository = playlistRepository,
            playbackController = playback.controller
        )
        failing.loadPlaylist(10L)
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(failing.uiState.value.isLoading)
        assertEquals("Permissão para acessar músicas não concedida.", failing.uiState.value.error)
    }

    @Test
    fun `playAll e onSongSelected delegam ao controller`() = runTest(dispatcher) {
        viewModel.playAll()
        verify { playback.controller.play(listOf(songA, songB), 0) }

        viewModel.onSongSelected(songB)
        verify { playback.controller.play(listOf(songA, songB), 1) }

        viewModel.onTogglePlayPause()
        verify { playback.controller.togglePlayPause() }
    }

    @Test
    fun `salvar edicao atualiza nome e descricao da playlist`() = runTest(dispatcher) {
        viewModel.openEditPlaylistDialog()
        assertEquals("Rock", viewModel.uiState.value.editedPlaylistName)
        assertEquals("Clássicos", viewModel.uiState.value.editedPlaylistDescription)

        viewModel.onEditedPlaylistNameChanged("  Rock Nacional  ")
        viewModel.onEditedPlaylistDescriptionChanged("  ")
        viewModel.savePlaylistEdits()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(Triple(10L, "Rock Nacional", null)), playlistRepository.updateCalls)
        assertEquals("Rock Nacional", viewModel.uiState.value.playlistName)
        assertFalse(viewModel.uiState.value.showEditPlaylistDialog)
        assertEquals("Playlist atualizada.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `salvar edicao com nome vazio e ignorado`() = runTest(dispatcher) {
        viewModel.openEditPlaylistDialog()
        viewModel.onEditedPlaylistNameChanged("   ")
        viewModel.savePlaylistEdits()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(playlistRepository.updateCalls.isEmpty())
        assertTrue(viewModel.uiState.value.showEditPlaylistDialog)
    }

    @Test
    fun `adicionar e remover musica recarrega a lista`() = runTest(dispatcher) {
        viewModel.openAddSongsDialog()
        assertTrue(viewModel.uiState.value.showAddSongsDialog)
        viewModel.closeAddSongsDialog()
        assertFalse(viewModel.uiState.value.showAddSongsDialog)

        viewModel.addSongToPlaylist(3L)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(listOf(1L, 2L, 3L), viewModel.uiState.value.songs.map { it.id })
        assertEquals("Música adicionada à playlist.", viewModel.uiState.value.feedbackMessage)

        viewModel.removeSongFromPlaylist(1L)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(listOf(2L, 3L), viewModel.uiState.value.songs.map { it.id })
        assertEquals("Música removida da playlist.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `deletePlaylist remove a playlist ativa`() = runTest(dispatcher) {
        viewModel.openDeletePlaylistDialog()
        assertTrue(viewModel.uiState.value.showDeletePlaylistDialog)

        var deleted = false
        viewModel.deletePlaylist { deleted = true }
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(10L), playlistRepository.deletedIds)
        assertFalse(viewModel.uiState.value.showDeletePlaylistDialog)
        assertTrue(deleted)
        assertEquals("Playlist excluída.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `deletePlaylist so navega apos sucesso`() = runTest(dispatcher) {
        playlistRepository.deleteError = IllegalStateException("falha")
        viewModel.openDeletePlaylistDialog()
        var deleted = false

        viewModel.deletePlaylist { deleted = true }
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(deleted)
        assertTrue(viewModel.uiState.value.showDeletePlaylistDialog)
        assertEquals("Não foi possível excluir a playlist.", viewModel.uiState.value.error)
        assertEquals("Não foi possível excluir a playlist.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `requestDeleteSong sem PendingIntent abre dialogo legado e confirma exclusao`() = runTest(dispatcher) {
        assertNull(viewModel.requestDeleteSong(songB))
        assertEquals(2L, viewModel.uiState.value.pendingDeleteSong?.id)
        assertTrue(viewModel.uiState.value.showLegacyDeleteDialog)

        viewModel.confirmLegacyDelete()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(songB), musicRepository.deletedLegacySongs)
        assertEquals(listOf(2L), playlistRepository.removedFromAllSongIds)
        verify { playback.controller.refreshAfterSongsDeleted(setOf(2L)) }
        assertNull(viewModel.uiState.value.pendingDeleteSong)
        assertFalse(viewModel.uiState.value.showLegacyDeleteDialog)
        assertEquals(listOf(1L), viewModel.uiState.value.songs.map { it.id })
        assertEquals("Música excluída do dispositivo.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `confirmLegacyDelete com falha exibe erro e mantem estado consistente`() = runTest(dispatcher) {
        musicRepository.deleteLegacyResult = false
        viewModel.requestDeleteSong(songB)

        viewModel.confirmLegacyDelete()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(
            "Não foi possível excluir a música. Verifique a permissão de gravação.",
            viewModel.uiState.value.error
        )
        assertNull(viewModel.uiState.value.pendingDeleteSong)
        assertFalse(viewModel.uiState.value.showLegacyDeleteDialog)
    }

    @Test
    fun `cancelDelete limpa estado pendente`() = runTest(dispatcher) {
        viewModel.requestDeleteSong(songA)
        viewModel.cancelDelete()

        assertNull(viewModel.uiState.value.pendingDeleteSong)
        assertFalse(viewModel.uiState.value.showLegacyDeleteDialog)
    }
}

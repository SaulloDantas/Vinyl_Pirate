package com.example.vynil.presentation.songs

import android.util.Log
import com.example.vynil.core.playback.PlaybackState
import com.example.vynil.domain.usecase.music.GetLocalSongsUseCase
import com.example.vynil.domain.usecase.playlist.CreatePlaylistUseCase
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
class AllSongsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var musicRepository: FakeMusicRepository
    private lateinit var playlistRepository: FakePlaylistRepository
    private lateinit var playback: PlaybackControllerHandle
    private lateinit var viewModel: AllSongsViewModel

    private val songA = testSong(id = 1L, title = "A", artist = "Artista A", album = "Álbum A")
    private val songB = testSong(id = 2L, title = "B", artist = "Artista B", album = "Álbum B")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        mockkStatic(Log::class)
        every { Log.e(any(), any(), any<Throwable>()) } returns 0
        every { Log.e(any(), any()) } returns 0
        musicRepository = FakeMusicRepository(songs = listOf(songA, songB))
        playlistRepository = FakePlaylistRepository(
            listOf(testPlaylist(id = 10L, name = "Rock"), testPlaylist(id = 11L, name = "MPB"))
        )
        playlistRepository.playlistSongIds[10L] = mutableListOf(1L)
        playback = PlaybackControllerHandle()
        viewModel = AllSongsViewModel(
            getLocalSongs = GetLocalSongsUseCase(musicRepository),
            musicRepository = musicRepository,
            playlistRepository = playlistRepository,
            createPlaylistUseCase = CreatePlaylistUseCase(playlistRepository),
            playbackController = playback.controller
        )
        viewModel.loadSongs()
        dispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
        Dispatchers.resetMain()
    }

    @Test
    fun `init observa playlists e loadSongs carrega musicas`() {
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(listOf(1L, 2L), state.songs.map { it.id })
        assertEquals(listOf(10L, 11L), state.playlists.map { it.id })
    }

    @Test
    fun `loadSongs trata erro de permissao`() = runTest(dispatcher) {
        class DeniedMusicRepository : com.example.vynil.domain.repository.MusicRepository {
            override suspend fun getLocalSongs(): List<com.example.vynil.domain.model.Song> =
                throw SecurityException("negado")
            override fun createDeleteRequest(song: com.example.vynil.domain.model.Song) = null
            override suspend fun deleteSongLegacy(song: com.example.vynil.domain.model.Song) = false
        }
        val failing = AllSongsViewModel(
            getLocalSongs = GetLocalSongsUseCase(DeniedMusicRepository()),
            musicRepository = musicRepository,
            playlistRepository = playlistRepository,
            createPlaylistUseCase = CreatePlaylistUseCase(playlistRepository),
            playbackController = playback.controller
        )
        failing.loadSongs()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("Permissão para acessar músicas não concedida.", failing.uiState.value.error)
    }

    @Test
    fun `onQueryChanged filtra musicas e reproduz a selecionada`() = runTest(dispatcher) {
        viewModel.onQueryChanged("artista b")
        assertEquals(listOf(2L), viewModel.uiState.value.filteredSongs.map { it.id })

        viewModel.onSongSelected(songB)
        verify { playback.controller.play(listOf(songA, songB), 1) }

        playback.state.value = PlaybackState(songs = listOf(songB), currentIndex = 0, isPlaying = true)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(2L, viewModel.uiState.value.currentSong?.id)
        assertTrue(viewModel.uiState.value.isPlaying)
        viewModel.onTogglePlayPause()
        verify { playback.controller.togglePlayPause() }
    }

    @Test
    fun `openAddToPlaylistDialog calcula associacoes e alterna participacao`() = runTest(dispatcher) {
        viewModel.openAddToPlaylistDialog(songA)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1L, viewModel.uiState.value.addToPlaylistSong?.id)
        assertEquals(mapOf(10L to true, 11L to false), viewModel.uiState.value.playlistMembership)

        viewModel.toggleSongInPlaylist(11L)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(mapOf(10L to true, 11L to true), viewModel.uiState.value.playlistMembership)
        assertEquals(listOf(1L), playlistRepository.addedPairs.map { it.second })
        assertEquals("Música adicionada à playlist.", viewModel.uiState.value.feedbackMessage)

        viewModel.toggleSongInPlaylist(10L)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(mapOf(10L to false, 11L to true), viewModel.uiState.value.playlistMembership)
        assertEquals(listOf(Pair(10L, 1L)), playlistRepository.removedPairs)
        assertEquals("Música removida da playlist.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `criar playlist e adicionar musica atualiza estado`() = runTest(dispatcher) {
        viewModel.openAddToPlaylistDialog(songA)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.openCreatePlaylistDialog()
        viewModel.onNewPlaylistNameChanged("  Nova  ")
        viewModel.createPlaylistAndAddSong()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf("Nova" to null), playlistRepository.createCalls)
        assertEquals(listOf(Pair(12L, 1L)), playlistRepository.addedPairs)
        assertEquals(true, viewModel.uiState.value.playlistMembership[12L])
        assertFalse(viewModel.uiState.value.showCreatePlaylistDialog)
        assertEquals("Playlist criada e música adicionada.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `createPlaylistAndAddSong ignora nome vazio`() = runTest(dispatcher) {
        viewModel.openAddToPlaylistDialog(songA)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.openCreatePlaylistDialog()
        viewModel.onNewPlaylistNameChanged("  ")
        viewModel.createPlaylistAndAddSong()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(playlistRepository.createCalls.isEmpty())
    }

    @Test
    fun `requestDeleteSong e confirmLegacyDelete removem musica de todas playlists`() = runTest(dispatcher) {
        assertNull(viewModel.requestDeleteSong(songA))
        assertTrue(viewModel.uiState.value.showLegacyDeleteDialog)

        viewModel.confirmLegacyDelete()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(songA), musicRepository.deletedLegacySongs)
        assertEquals(listOf(1L), playlistRepository.removedFromAllSongIds)
        verify { playback.controller.refreshAfterSongsDeleted(setOf(1L)) }
        assertNull(viewModel.uiState.value.pendingDeleteSong)
        assertFalse(viewModel.uiState.value.showLegacyDeleteDialog)
        assertEquals("Música excluída do dispositivo.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `confirmLegacyDelete com falha informa erro`() = runTest(dispatcher) {
        musicRepository.deleteLegacyResult = false
        viewModel.requestDeleteSong(songB)
        viewModel.confirmLegacyDelete()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(
            "Não foi possível excluir a música. Verifique a permissão de gravação.",
            viewModel.uiState.value.error
        )
        assertNull(viewModel.uiState.value.pendingDeleteSong)
    }

    @Test
    fun `cancelDelete limpa estado pendente`() = runTest(dispatcher) {
        viewModel.requestDeleteSong(songB)
        viewModel.cancelDelete()

        assertNull(viewModel.uiState.value.pendingDeleteSong)
        assertFalse(viewModel.uiState.value.showLegacyDeleteDialog)
    }
}

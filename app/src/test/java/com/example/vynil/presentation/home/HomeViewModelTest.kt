package com.example.vynil.presentation.home

import app.cash.turbine.test
import com.example.vynil.core.playback.PlaybackState
import com.example.vynil.domain.usecase.music.GetLocalSongsUseCase
import com.example.vynil.domain.usecase.playlist.CreatePlaylistUseCase
import com.example.vynil.domain.usecase.playlist.GetPlaylistsUseCase
import com.example.vynil.testutil.FakeMusicRepository
import com.example.vynil.testutil.FakePlaylistRepository
import com.example.vynil.testutil.PlaybackControllerHandle
import com.example.vynil.testutil.testPlaylist
import com.example.vynil.testutil.testSong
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
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var musicRepository: FakeMusicRepository
    private lateinit var playlistRepository: FakePlaylistRepository
    private lateinit var playback: PlaybackControllerHandle
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        musicRepository = FakeMusicRepository(
            songs = listOf(testSong(id = 1L, title = "A"), testSong(id = 2L, title = "B"))
        )
        playlistRepository = FakePlaylistRepository(listOf(testPlaylist(id = 10L, name = "Rock")))
        playback = PlaybackControllerHandle()
        viewModel = HomeViewModel(
            getLocalSongsUseCase = GetLocalSongsUseCase(musicRepository),
            getPlaylistsUseCase = GetPlaylistsUseCase(playlistRepository),
            createPlaylistUseCase = CreatePlaylistUseCase(playlistRepository),
            playbackController = playback.controller
        )
        dispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init carrega musicas e playlists`() = runTest(dispatcher) {
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(listOf(1L, 2L), state.recentSongs.map { it.id })
        assertEquals(listOf("Rock"), state.playlists.map { it.name })
    }

    @Test
    fun `erro ao carregar musicas expoe mensagem`() = runTest(dispatcher) {
        musicRepository.songs = emptyList()
        class FailingMusicRepository : com.example.vynil.domain.repository.MusicRepository {
            override suspend fun getLocalSongs(): List<com.example.vynil.domain.model.Song> =
                throw SecurityException("sem permissão")

            override fun createDeleteRequest(song: com.example.vynil.domain.model.Song) = null
            override suspend fun deleteSongLegacy(song: com.example.vynil.domain.model.Song) = false
        }
        val failing = HomeViewModel(
            getLocalSongsUseCase = GetLocalSongsUseCase(FailingMusicRepository()),
            getPlaylistsUseCase = GetPlaylistsUseCase(playlistRepository),
            createPlaylistUseCase = CreatePlaylistUseCase(playlistRepository),
            playbackController = playback.controller
        )
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(failing.uiState.value.isLoading)
        assertEquals("Erro ao carregar dados da Home.", failing.uiState.value.error)
    }

    @Test
    fun `loadData recarrega musicas apos alteracao`() = runTest(dispatcher) {
        musicRepository.songs = listOf(testSong(id = 50L, title = "Nova"))

        viewModel.loadData()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(50L), viewModel.uiState.value.recentSongs.map { it.id })
    }

    @Test
    fun `observa estado de reprodução`() = runTest(dispatcher) {
        val song = testSong(id = 1L, title = "A")
        playback.state.value = PlaybackState(songs = listOf(song), currentIndex = 0, isPlaying = true)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1L, viewModel.uiState.value.currentSong?.id)
        assertTrue(viewModel.uiState.value.isPlaying)
    }

    @Test
    fun `onPlaySong inicia fila no indice da musica`() = runTest(dispatcher) {
        val second = viewModel.uiState.value.recentSongs[1]

        viewModel.onPlaySong(second)

        verify { playback.controller.play(viewModel.uiState.value.recentSongs, 1) }
    }

    @Test
    fun `onTogglePlayPause delega ao controller`() {
        viewModel.onTogglePlayPause()

        verify { playback.controller.togglePlayPause() }
    }

    @Test
    fun `dialogo de criacao abre, atualiza campos e fecha`() = runTest(dispatcher) {
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.openCreatePlaylistDialog()
            assertTrue(expectMostRecentItem().showCreatePlaylistDialog)

            viewModel.onNewPlaylistNameChanged("  Novas  ")
            assertEquals("  Novas  ", expectMostRecentItem().newPlaylistName)

            viewModel.onNewPlaylistDescriptionChanged("Desc")
            assertEquals("Desc", expectMostRecentItem().newPlaylistDescription)

            viewModel.closeCreatePlaylistDialog()
            assertFalse(expectMostRecentItem().showCreatePlaylistDialog)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onCreatePlaylist ignora nome em branco`() = runTest(dispatcher) {
        viewModel.openCreatePlaylistDialog()
        viewModel.onNewPlaylistNameChanged("   ")
        viewModel.onCreatePlaylist()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(playlistRepository.createCalls.isEmpty())
        assertTrue(viewModel.uiState.value.showCreatePlaylistDialog)
    }

    @Test
    fun `onCreatePlaylist cria playlist e fecha dialogo`() = runTest(dispatcher) {
        viewModel.openCreatePlaylistDialog()
        viewModel.onNewPlaylistNameChanged("  Favoritas  ")
        viewModel.onNewPlaylistDescriptionChanged("  Top  ")

        viewModel.onCreatePlaylist()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf("Favoritas" to "Top"), playlistRepository.createCalls)
        assertFalse(viewModel.uiState.value.showCreatePlaylistDialog)
        assertEquals("", viewModel.uiState.value.newPlaylistName)
    }

    @Test
    fun `onCreatePlaylist exibe erro quando repositorio falha`() = runTest(dispatcher) {
        playlistRepository.createError = IllegalStateException("erro")
        viewModel.openCreatePlaylistDialog()
        viewModel.onNewPlaylistNameChanged("Falha")

        viewModel.onCreatePlaylist()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("Não foi possível criar a playlist.", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.showCreatePlaylistDialog)
    }
}

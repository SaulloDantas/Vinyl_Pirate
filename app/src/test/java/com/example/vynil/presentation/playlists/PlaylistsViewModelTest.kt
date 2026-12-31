package com.example.vynil.presentation.playlists

import com.example.vynil.domain.usecase.playlist.CreatePlaylistUseCase
import com.example.vynil.testutil.FakePlaylistRepository
import com.example.vynil.testutil.testPlaylist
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
class PlaylistsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakePlaylistRepository
    private lateinit var viewModel: PlaylistsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakePlaylistRepository(listOf(testPlaylist(id = 1L, name = "Rock", description = "Clássicos")))
        viewModel = PlaylistsViewModel(
            playlistRepository = repository,
            createPlaylistUseCase = CreatePlaylistUseCase(repository)
        )
        dispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init observa playlists do repositorio`() {
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(listOf("Rock"), viewModel.uiState.value.playlists.map { it.name })
    }

    @Test
    fun `criar playlist valida nome e fecha dialogo`() = runTest(dispatcher) {
        viewModel.openCreateDialog()
        assertTrue(viewModel.uiState.value.showCreateDialog)

        viewModel.onNewNameChanged("   ")
        viewModel.createPlaylist()
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(repository.createCalls.isEmpty())

        viewModel.onNewNameChanged("  Novas  ")
        viewModel.onNewDescriptionChanged("  Desc  ")
        viewModel.createPlaylist()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf("Novas" to "Desc"), repository.createCalls)
        assertFalse(viewModel.uiState.value.showCreateDialog)
        assertEquals("", viewModel.uiState.value.newPlaylistName)
        assertEquals(2, viewModel.uiState.value.playlists.size)
        assertEquals("Playlist criada.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `erro ao criar playlist exibe mensagem`() = runTest(dispatcher) {
        repository.createError = IllegalStateException("falha")
        viewModel.openCreateDialog()
        viewModel.onNewNameChanged("Teste")
        viewModel.createPlaylist()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("Não foi possível criar a playlist.", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.showCreateDialog)
    }

    @Test
    fun `editar playlist atualiza repositorio e fecha dialogo`() = runTest(dispatcher) {
        val playlist = viewModel.uiState.value.playlists.single()
        viewModel.openEditDialog(playlist)
        assertEquals("Rock", viewModel.uiState.value.editedName)
        assertEquals("Clássicos", viewModel.uiState.value.editedDescription)

        viewModel.onEditedNameChanged("  MPB  ")
        viewModel.onEditedDescriptionChanged("  ")
        viewModel.savePlaylistEdits()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(Triple(1L, "MPB", null)), repository.updateCalls)
        assertNull(viewModel.uiState.value.editingPlaylist)
        assertEquals("Playlist atualizada.", viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `editar com nome vazio e ignorado`() = runTest(dispatcher) {
        val playlist = viewModel.uiState.value.playlists.single()
        viewModel.openEditDialog(playlist)
        viewModel.onEditedNameChanged("")
        viewModel.savePlaylistEdits()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(repository.updateCalls.isEmpty())
        assertEquals(playlist, viewModel.uiState.value.editingPlaylist)
    }

    @Test
    fun `excluir playlist remove da lista`() = runTest(dispatcher) {
        val playlist = viewModel.uiState.value.playlists.single()
        viewModel.openDeleteDialog(playlist)
        assertEquals(playlist, viewModel.uiState.value.deletingPlaylist)

        viewModel.deletePlaylist()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf(1L), repository.deletedIds)
        assertNull(viewModel.uiState.value.deletingPlaylist)
        assertTrue(viewModel.uiState.value.playlists.isEmpty())
        assertEquals("Playlist excluída.", viewModel.uiState.value.feedbackMessage)

        viewModel.dismissFeedback()
        assertNull(viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `erro ao excluir playlist exibe mensagem`() = runTest(dispatcher) {
        repository.deleteError = IllegalStateException("falha")
        val playlist = viewModel.uiState.value.playlists.single()
        viewModel.openDeleteDialog(playlist)
        viewModel.deletePlaylist()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("Não foi possível excluir a playlist.", viewModel.uiState.value.error)
        assertEquals(playlist, viewModel.uiState.value.deletingPlaylist)
    }

    @Test
    fun `closeEditDialog e closeDeleteDialog limpam estado`() = runTest(dispatcher) {
        val playlist = viewModel.uiState.value.playlists.single()
        viewModel.openEditDialog(playlist)
        viewModel.closeEditDialog()
        assertNull(viewModel.uiState.value.editingPlaylist)

        viewModel.openDeleteDialog(playlist)
        viewModel.closeDeleteDialog()
        assertNull(viewModel.uiState.value.deletingPlaylist)
    }
}

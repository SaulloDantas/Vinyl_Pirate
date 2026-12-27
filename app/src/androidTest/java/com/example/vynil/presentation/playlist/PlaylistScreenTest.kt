package com.example.vynil.presentation.playlist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.designsystem.theme.VynilTheme
import com.example.vynil.domain.model.Song
import com.example.vynil.testutil.uiSong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaylistScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val songs = listOf(
        uiSong(id = 1L, title = "Tempo Perdido", artist = "Legião Urbana", duration = 300_000L),
        uiSong(id = 2L, title = "Pais e Filhos", artist = "Legião Urbana", duration = 306_000L)
    )

    private val allSongs = songs + uiSong(id = 3L, title = "Eduardo e Mônica", artist = "Legião Urbana")

    private fun setContent(
        uiState: PlaylistUiState = PlaylistUiState(
            playlistId = 10L,
            playlistName = "Rock Nacional",
            songs = songs,
            allSongs = allSongs
        ),
        hasPermission: Boolean = true,
        onBackClick: () -> Unit = {},
        onRequestPermission: () -> Unit = {},
        onRequestPinWidget: () -> Unit = {},
        onPlayAllClick: () -> Unit = {},
        onTogglePlayPause: () -> Unit = {},
        onSongClick: (Song) -> Unit = {},
        onOpenPlayer: () -> Unit = {},
        onEditPlaylistClick: () -> Unit = {},
        onDeletePlaylistClick: () -> Unit = {},
        onAddSongsClick: () -> Unit = {},
        onAddSongToPlaylist: (Long) -> Unit = {},
        onRemoveSongFromPlaylist: (Long) -> Unit = {},
        onSaveEdits: () -> Unit = {},
        onConfirmDeletePlaylist: () -> Unit = {},
        onRequestDeleteSong: (Song) -> Unit = {},
        onConfirmLegacyDelete: () -> Unit = {}
    ) {
        composeRule.setContent {
            VynilTheme {
                PlaylistScreen(
                    uiState = uiState,
                    hasPermission = hasPermission,
                    onBackClick = onBackClick,
                    onRequestPermission = onRequestPermission,
                    onRequestPinWidget = onRequestPinWidget,
                    onPlayAllClick = onPlayAllClick,
                    onTogglePlayPause = onTogglePlayPause,
                    onSongClick = onSongClick,
                    onOpenPlayer = onOpenPlayer,
                    onEditPlaylistClick = onEditPlaylistClick,
                    onDeletePlaylistClick = onDeletePlaylistClick,
                    onAddSongsClick = onAddSongsClick,
                    onAddSongToPlaylist = onAddSongToPlaylist,
                    onRemoveSongFromPlaylist = onRemoveSongFromPlaylist,
                    onCloseEditDialog = {},
                    onEditedNameChange = {},
                    onEditedDescriptionChange = {},
                    onSaveEdits = onSaveEdits,
                    onCloseAddSongsDialog = {},
                    onCloseDeleteDialog = {},
                    onConfirmDeletePlaylist = onConfirmDeletePlaylist,
                    onRequestDeleteSong = onRequestDeleteSong,
                    onConfirmLegacyDelete = onConfirmLegacyDelete,
                    onCancelDelete = {}
                )
            }
        }
    }

    @Test
    fun semPermissaoExibeMensagemEBotao() {
        var requested = false
        setContent(hasPermission = false, onRequestPermission = { requested = true })

        composeRule.onNodeWithText("Permissão necessária para listar suas músicas locais.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Conceder Permissão").performClick()
        assertTrue(requested)
    }

    @Test
    fun erroExibeMensagem() {
        setContent(uiState = PlaylistUiState(playlistId = 10L, error = "Falha ao carregar playlist."))

        composeRule.onNodeWithText("Falha ao carregar playlist.").assertIsDisplayed()
    }

    @Test
    fun playlistPersonalizadaVaziaExibeAcaoAdicionar() {
        var addClicked = false
        setContent(
            uiState = PlaylistUiState(playlistId = 10L, playlistName = "Vazia", songs = emptyList()),
            onAddSongsClick = { addClicked = true }
        )

        composeRule.onNodeWithText("Esta playlist ainda não tem músicas.").assertIsDisplayed()
        composeRule.onNodeWithText("Adicionar músicas").performClick()
        assertTrue(addClicked)
    }

    @Test
    fun playlistPadraoVaziaNaoExibeAcoesDeEdicao() {
        setContent(
            uiState = PlaylistUiState(playlistId = null, playlistName = "Todas", songs = emptyList())
        )

        composeRule.onNodeWithText("Nenhuma música encontrada.").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Editar playlist").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Excluir playlist").assertDoesNotExist()
    }

    @Test
    fun exibeMusicasEDisparaCallbacksDeReproducaoEAcoes() {
        var back = false
        var playAll = false
        var pinWidget = false
        var edit = false
        var delete = false
        var clickedSong: Song? = null

        setContent(
            onBackClick = { back = true },
            onPlayAllClick = { playAll = true },
            onRequestPinWidget = { pinWidget = true },
            onEditPlaylistClick = { edit = true },
            onDeletePlaylistClick = { delete = true },
            onSongClick = { clickedSong = it }
        )

        composeRule.onNodeWithText("Rock Nacional").assertIsDisplayed()
        composeRule.onNodeWithText("Tempo Perdido").assertIsDisplayed()
        composeRule.onNodeWithText("Pais e Filhos").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Voltar").performClick()
        composeRule.onNodeWithContentDescription("Tocar Playlist").performClick()
        composeRule.onNodeWithContentDescription("Adicionar Widget").performClick()
        composeRule.onNodeWithContentDescription("Editar playlist").performClick()
        composeRule.onNodeWithContentDescription("Excluir playlist").performClick()
        composeRule.onNodeWithText("Pais e Filhos").performClick()

        assertTrue(back)
        assertTrue(playAll)
        assertTrue(pinWidget)
        assertTrue(edit)
        assertTrue(delete)
        assertEquals(2L, clickedSong?.id)
    }

    @Test
    fun menuDaMusicaPermiteRemoverDaPlaylistEExcluirDoCelular() {
        var removedId = -1L
        var deletedSong: Song? = null
        setContent(
            onRemoveSongFromPlaylist = { removedId = it },
            onRequestDeleteSong = { deletedSong = it }
        )

        composeRule.onAllNodesWithContentDescription("Opções")[0].performClick()
        composeRule.onNodeWithText("Remover da playlist").performClick()
        assertEquals(1L, removedId)

        composeRule.onAllNodesWithContentDescription("Opções")[1].performClick()
        composeRule.onNodeWithText("Excluir do celular").performClick()
        assertEquals(2L, deletedSong?.id)
    }

    @Test
    fun dialogoAdicionarMusicasListaApenasMusicasDisponiveis() {
        var addedId = -1L
        setContent(
            uiState = PlaylistUiState(
                playlistId = 10L,
                playlistName = "Rock Nacional",
                songs = songs,
                allSongs = allSongs,
                showAddSongsDialog = true
            ),
            onAddSongToPlaylist = { addedId = it }
        )

        composeRule.onNodeWithText("Eduardo e Mônica").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Adicionar Eduardo e Mônica").performClick()
        assertEquals(3L, addedId)
    }

    @Test
    fun dialogoEditarPlaylistSalvaAlteracoes() {
        var saved = false
        setContent(
            uiState = PlaylistUiState(
                playlistId = 10L,
                playlistName = "Rock Nacional",
                songs = songs,
                showEditPlaylistDialog = true,
                editedPlaylistName = "Rock BR"
            ),
            onSaveEdits = { saved = true }
        )

        composeRule.onNodeWithText("Editar playlist").assertIsDisplayed()
        composeRule.onNodeWithText("Salvar").performClick()
        assertTrue(saved)
    }

    @Test
    fun dialogoDeExclusaoDePlaylistConfirma() {
        var playlistDeleted = false

        setContent(
            uiState = PlaylistUiState(
                playlistId = 10L,
                playlistName = "Rock Nacional",
                songs = songs,
                showDeletePlaylistDialog = true
            ),
            onConfirmDeletePlaylist = { playlistDeleted = true }
        )

        composeRule.onNodeWithText("Excluir playlist?").assertIsDisplayed()
        composeRule.onNodeWithText("Excluir").performClick()
        assertTrue(playlistDeleted)
    }

    @Test
    fun dialogoDeExclusaoLegadaDeMusicaConfirma() {
        var songDeleted = false

        setContent(
            uiState = PlaylistUiState(
                playlistId = 10L,
                playlistName = "Rock Nacional",
                songs = songs,
                pendingDeleteSong = songs[0],
                showLegacyDeleteDialog = true
            ),
            onConfirmLegacyDelete = { songDeleted = true }
        )

        composeRule.onNodeWithText("Excluir música do dispositivo?").assertIsDisplayed()
        composeRule.onNodeWithText("Excluir").performClick()
        assertTrue(songDeleted)
    }

    @Test
    fun miniPlayerExibeMusicaAtualEDisparaCallbacks() {
        var toggled = false
        var opened = false

        setContent(
            uiState = PlaylistUiState(
                playlistId = 10L,
                playlistName = "Rock Nacional",
                songs = songs,
                currentSong = songs[0],
                isPlaying = true
            ),
            onTogglePlayPause = { toggled = true },
            onOpenPlayer = { opened = true }
        )

        composeRule.onNodeWithContentDescription("Pausar").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Legião Urbana").performClick()
        assertTrue(toggled)
        assertTrue(opened)
    }
}

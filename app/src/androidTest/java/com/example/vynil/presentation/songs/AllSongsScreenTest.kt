package com.example.vynil.presentation.songs

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.designsystem.theme.VynilTheme
import com.example.vynil.domain.model.Song
import com.example.vynil.testutil.uiPlaylist
import com.example.vynil.testutil.uiSong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AllSongsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val songs = listOf(
        uiSong(id = 1L, title = "Bohemian Rhapsody", artist = "Queen", album = "Opera"),
        uiSong(id = 2L, title = "Imagine", artist = "John Lennon", album = "Imagine")
    )

    private fun setContent(
        uiState: AllSongsUiState = AllSongsUiState(songs = songs),
        hasPermission: Boolean = true,
        onRequestPermission: () -> Unit = {},
        onQueryChanged: (String) -> Unit = {},
        onSongClick: (Song) -> Unit = {},
        onAddToPlaylistClick: (Song) -> Unit = {},
        onRequestDeleteSong: (Song) -> Unit = {},
        onConfirmLegacyDelete: () -> Unit = {},
        onCancelDelete: () -> Unit = {}
    ) {
        composeRule.setContent {
            VynilTheme {
                AllSongsScreen(
                    uiState = uiState,
                    hasPermission = hasPermission,
                    onRequestPermission = onRequestPermission,
                    onQueryChanged = onQueryChanged,
                    onSongClick = onSongClick,
                    onTogglePlayPause = {},
                    onOpenPlayer = {},
                    onAddToPlaylistClick = onAddToPlaylistClick,
                    onCloseAddToPlaylistDialog = {},
                    onToggleSongInPlaylist = {},
                    onOpenCreatePlaylistDialog = {},
                    onCloseCreatePlaylistDialog = {},
                    onNewPlaylistNameChanged = {},
                    onCreatePlaylistAndAddSong = {},
                    onRequestDeleteSong = onRequestDeleteSong,
                    onConfirmLegacyDelete = onConfirmLegacyDelete,
                    onCancelDelete = onCancelDelete
                )
            }
        }
    }

    @Test
    fun semPermissaoExibeMensagemEBotao() {
        var requested = false
        setContent(hasPermission = false, onRequestPermission = { requested = true })

        composeRule.onNodeWithText("Permissão necessária para listar suas músicas locais.").assertIsDisplayed()
        composeRule.onNodeWithText("Conceder Permissão").performClick()
        assertTrue(requested)
    }

    @Test
    fun exibeMusicasDoDispositivo() {
        setContent()

        composeRule.onNodeWithText("Todas as músicas").assertIsDisplayed()
        composeRule.onNodeWithText("2 músicas no dispositivo").assertIsDisplayed()
        composeRule.onNodeWithText("Bohemian Rhapsody").assertIsDisplayed()
        composeRule.onNodeWithText("Imagine").assertIsDisplayed()
    }

    @Test
    fun buscaFiltraPeloEstado() {
        setContent(uiState = AllSongsUiState(songs = songs, query = "queen"))

        composeRule.onNodeWithText("Imagine").assertDoesNotExist()
        composeRule.onNodeWithText("Bohemian Rhapsody").assertIsDisplayed()
    }

    @Test
    fun cliqueNaMusicaIniciaReproducao() {
        var clicked: Song? = null
        setContent(onSongClick = { clicked = it })

        composeRule.onNodeWithText("Imagine").performClick()
        assertEquals(2L, clicked?.id)
    }

    @Test
    fun menuDaMusicaAdicionaAPlaylist() {
        var added: Song? = null
        setContent(onAddToPlaylistClick = { added = it })

        composeRule.onAllNodesWithContentDescription("Opções da música")[1].performClick()
        composeRule.onNodeWithText("Adicionar à playlist").performClick()
        assertEquals(2L, added?.id)
    }

    @Test
    fun menuDaMusicaSolicitaExclusaoDoCelular() {
        var requested: Song? = null
        setContent(onRequestDeleteSong = { requested = it })

        composeRule.onAllNodesWithContentDescription("Opções da música")[0].performClick()
        composeRule.onNodeWithText("Excluir do celular").performClick()
        assertEquals(1L, requested?.id)
    }

    @Test
    fun dialogoDeExclusaoLegadaConfirma() {
        var confirmed = false
        setContent(
            uiState = AllSongsUiState(
                songs = songs,
                pendingDeleteSong = songs[0],
                showLegacyDeleteDialog = true
            ),
            onConfirmLegacyDelete = { confirmed = true }
        )

        composeRule.onNodeWithText("Excluir música do dispositivo?").assertIsDisplayed()
        composeRule.onNodeWithText("Excluir").performClick()
        assertTrue(confirmed)
    }

    @Test
    fun dialogoAdicionarAPlaylistMostraAssociacoes() {
        var toggledId = -1L
        composeRule.setContent {
            VynilTheme {
                AllSongsScreen(
                    uiState = AllSongsUiState(
                        songs = songs,
                        playlists = listOf(uiPlaylist(id = 10L, name = "Favoritas", songCount = 1)),
                        addToPlaylistSong = songs[0],
                        playlistMembership = mapOf(10L to true)
                    ),
                    hasPermission = true,
                    onRequestPermission = {},
                    onQueryChanged = {},
                    onSongClick = {},
                    onTogglePlayPause = {},
                    onOpenPlayer = {},
                    onAddToPlaylistClick = {},
                    onCloseAddToPlaylistDialog = {},
                    onToggleSongInPlaylist = { toggledId = it },
                    onOpenCreatePlaylistDialog = {},
                    onCloseCreatePlaylistDialog = {},
                    onNewPlaylistNameChanged = {},
                    onCreatePlaylistAndAddSong = {},
                    onRequestDeleteSong = {},
                    onConfirmLegacyDelete = {},
                    onCancelDelete = {}
                )
            }
        }

        composeRule.onNodeWithText("Favoritas").assertIsDisplayed().performClick()
        assertEquals(10L, toggledId)
    }
}

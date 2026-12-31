package com.example.vynil.presentation.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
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
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val songs = listOf(
        uiSong(id = 1L, title = "Tempo Perdido", artist = "Legião Urbana", album = "Dois"),
        uiSong(id = 2L, title = "Construção", artist = "Chico Buarque", album = "Construção")
    )

    private val playlists = listOf(
        uiPlaylist(id = 10L, name = "Favoritas", description = "Top da semana", songCount = 2)
    )

    private fun setContent(
        uiState: HomeUiState = HomeUiState(playlists = playlists, recentSongs = songs),
        hasPermission: Boolean = true,
        onRequestPermission: () -> Unit = {},
        onNavigateToLibrary: () -> Unit = {},
        onNavigateToPlayer: () -> Unit = {},
        onNavigateToAllSongs: () -> Unit = {},
        onOpenPlaylist: (Long) -> Unit = {},
        onNavigateToSettings: () -> Unit = {},
        onSongClick: (Song) -> Unit = {},
        onTogglePlayPause: () -> Unit = {},
        onOpenCreatePlaylist: () -> Unit = {},
        onCreatePlaylistSubmit: () -> Unit = {}
    ) {
        composeRule.setContent {
            VynilTheme {
                HomeScreen(
                    uiState = uiState,
                    hasPermission = hasPermission,
                    onRequestPermission = onRequestPermission,
                    onNavigateToLibrary = onNavigateToLibrary,
                    onNavigateToPlayer = onNavigateToPlayer,
                    onNavigateToAllSongs = onNavigateToAllSongs,
                    onOpenPlaylist = onOpenPlaylist,
                    onNavigateToSettings = onNavigateToSettings,
                    onSongClick = onSongClick,
                    onTogglePlayPause = onTogglePlayPause,
                    onOpenCreatePlaylist = onOpenCreatePlaylist,
                    onCloseCreatePlaylist = {},
                    onNewPlaylistNameChange = {},
                    onNewPlaylistDescChange = {},
                    onCreatePlaylistSubmit = onCreatePlaylistSubmit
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
    fun exibeCabecalhoPlaylistsEMusicas() {
        setContent()

        composeRule.onNodeWithText("Vinyl Pirate").assertIsDisplayed()
        composeRule.onNodeWithText("Minhas Playlists").assertIsDisplayed()
        composeRule.onNodeWithText("Favoritas").assertIsDisplayed()
        composeRule.onNodeWithText("Músicas recentes").assertIsDisplayed()
        composeRule.onNodeWithText("Tempo Perdido").assertIsDisplayed()
        composeRule.onNodeWithText("Construção").assertIsDisplayed()
    }

    @Test
    fun listaVaziaDeMusicasExibeMensagem() {
        setContent(uiState = HomeUiState(playlists = playlists, recentSongs = emptyList()))

        composeRule.onNodeWithText("Nenhuma música encontrada no dispositivo.").assertIsDisplayed()
    }

    @Test
    fun cliquesDeNavegacaoEReproducaoDisparamCallbacks() {
        var library = false
        var settings = false
        var allSongs = false
        var openedPlaylist = -1L
        var clickedSong: Song? = null

        setContent(
            onNavigateToLibrary = { library = true },
            onNavigateToSettings = { settings = true },
            onNavigateToAllSongs = { allSongs = true },
            onOpenPlaylist = { openedPlaylist = it },
            onSongClick = { clickedSong = it }
        )

        composeRule.onNodeWithContentDescription("Ir para Biblioteca").performClick()
        composeRule.onNodeWithContentDescription("Configurações").performClick()
        composeRule.onNodeWithText("Ver todas").performClick()
        composeRule.onNodeWithText("Favoritas").performClick()
        composeRule.onNodeWithText("Construção").performClick()

        assertTrue(library)
        assertTrue(settings)
        assertTrue(allSongs)
        assertEquals(10L, openedPlaylist)
        assertEquals(2L, clickedSong?.id)
    }

    @Test
    fun miniPlayerExibeMusicaAtualEDisparaAcoes() {
        var toggled = false
        var openedPlayer = false
        setContent(
            uiState = HomeUiState(
                playlists = playlists,
                recentSongs = songs,
                currentSong = songs[0],
                isPlaying = true
            ),
            onTogglePlayPause = { toggled = true },
            onNavigateToPlayer = { openedPlayer = true }
        )

        composeRule.onNodeWithContentDescription("Pausar").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Legião Urbana").performClick()

        assertTrue(toggled)
        assertTrue(openedPlayer)
    }

    @Test
    fun dialogoCriarPlaylistDesabilitaQuandoNomeEmBranco() {
        setContent(
            uiState = HomeUiState(
                showCreatePlaylistDialog = true,
                newPlaylistName = "   "
            )
        )

        composeRule.onNode(hasText("Criar Nova Playlist") and hasAnyAncestor(isDialog()))
            .assertIsDisplayed()
        composeRule.onNode(hasText("Criar Playlist") and hasAnyAncestor(isDialog()))
            .assertIsNotEnabled()
    }

    @Test
    fun dialogoCriarPlaylistHabilitaConfirmarComNomeValido() {
        var submitted = false
        setContent(
            uiState = HomeUiState(
                showCreatePlaylistDialog = true,
                newPlaylistName = "Treino"
            ),
            onCreatePlaylistSubmit = { submitted = true }
        )

        composeRule.onNode(hasText("Criar Playlist") and hasAnyAncestor(isDialog()))
            .assertIsEnabled()
            .performClick()

        assertTrue(submitted)
    }
}

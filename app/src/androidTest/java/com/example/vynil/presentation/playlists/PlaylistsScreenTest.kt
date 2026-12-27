package com.example.vynil.presentation.playlists

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.designsystem.theme.VynilTheme
import com.example.vynil.testutil.uiPlaylist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaylistsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val state = PlaylistsUiState(
        playlists = listOf(
            uiPlaylist(id = 1L, name = "Rock", description = "Clássicos", songCount = 3),
            uiPlaylist(id = 2L, name = "MPB", description = null, songCount = 0)
        )
    )

    private fun setContent(
        uiState: PlaylistsUiState = state,
        onOpenPlaylist: (Long) -> Unit = {},
        onOpenCreateDialog: () -> Unit = {},
        onCreatePlaylist: () -> Unit = {},
        onOpenEditDialog: (com.example.vynil.domain.model.Playlist) -> Unit = {},
        onOpenDeleteDialog: (com.example.vynil.domain.model.Playlist) -> Unit = {},
        onDeletePlaylist: () -> Unit = {}
    ) {
        composeRule.setContent {
            VynilTheme {
                PlaylistsScreen(
                    uiState = uiState,
                    onOpenPlaylist = onOpenPlaylist,
                    onOpenCreateDialog = onOpenCreateDialog,
                    onCloseCreateDialog = {},
                    onNewNameChanged = {},
                    onNewDescriptionChanged = {},
                    onCreatePlaylist = onCreatePlaylist,
                    onOpenEditDialog = onOpenEditDialog,
                    onCloseEditDialog = {},
                    onEditedNameChanged = {},
                    onEditedDescriptionChanged = {},
                    onSaveEdits = {},
                    onOpenDeleteDialog = onOpenDeleteDialog,
                    onCloseDeleteDialog = {},
                    onDeletePlaylist = onDeletePlaylist
                )
            }
        }
    }

    @Test
    fun exibeListaDePlaylistsEContagem() {
        setContent()

        composeRule.onNodeWithText("Minhas Playlists").assertIsDisplayed()
        composeRule.onNodeWithText("2 playlists criadas").assertIsDisplayed()
        composeRule.onNodeWithText("Rock").assertIsDisplayed()
        composeRule.onNodeWithText("3 músicas").assertIsDisplayed()
        composeRule.onNodeWithText("MPB").assertIsDisplayed()
        composeRule.onNodeWithText("0 músicas").assertIsDisplayed()
    }

    @Test
    fun cliqueNaPlaylistAbreDetalhe() {
        var openedId = -1L
        setContent(onOpenPlaylist = { openedId = it })

        composeRule.onNodeWithText("Rock").performClick()

        assertEquals(1L, openedId)
    }

    @Test
    fun estadoVazioExibeMensagemEActionCriar() {
        var createClicked = false
        setContent(
            uiState = PlaylistsUiState(),
            onOpenCreateDialog = { createClicked = true }
        )

        composeRule.onNodeWithText("Nenhuma playlist criada").assertIsDisplayed()
        composeRule.onNodeWithText("Criar playlist").performClick()
        assertTrue(createClicked)
    }

    @Test
    fun fabAbreDialogoDeCriacao() {
        var createClicked = false
        setContent(onOpenCreateDialog = { createClicked = true })

        composeRule.onNodeWithContentDescription("Criar playlist").performClick()
        assertTrue(createClicked)
    }

    @Test
    fun dialogoCriacaoHabilitaConfirmarSomenteComNome() {
        var confirmed = false
        setContent(
            uiState = state.copy(showCreateDialog = true, newPlaylistName = "Nova"),
            onCreatePlaylist = { confirmed = true }
        )

        composeRule.onNodeWithText("Criar playlist").assertIsDisplayed()
        composeRule.onNodeWithText("Criar").assertIsEnabled().performClick()
        assertTrue(confirmed)
    }

    @Test
    fun dialogoCriacaoDesabilitaConfirmarQuandoNomeEmBranco() {
        setContent(
            uiState = state.copy(showCreateDialog = true, newPlaylistName = "   ")
        )

        composeRule.onNodeWithText("Criar").assertIsNotEnabled()
    }

    @Test
    fun dialogoExclusaoExibeMensagemEConfirma() {
        var deleted = false
        setContent(
            uiState = state.copy(deletingPlaylist = state.playlists.first()),
            onDeletePlaylist = { deleted = true }
        )

        composeRule.onNodeWithText("Excluir playlist?").assertIsDisplayed()
        composeRule.onNodeWithText("Excluir").performClick()
        assertTrue(deleted)
    }

    @Test
    fun menuDaPlaylistPermiteEditarEExcluir() {
        var edited: com.example.vynil.domain.model.Playlist? = null
        setContent(onOpenEditDialog = { edited = it })

        composeRule.onAllNodesWithContentDescription("Opções da playlist")[0].performClick()
        composeRule.onNodeWithText("Editar").performClick()

        assertEquals("Rock", edited?.name)
    }
}

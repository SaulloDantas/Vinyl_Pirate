package com.example.vynil.presentation.player

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.designsystem.theme.VynilTheme
import com.example.vynil.testutil.uiSong
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val song = uiSong(
        id = 1L,
        title = "Wish You Were Here",
        artist = "Pink Floyd",
        album = "Classic Rock",
        duration = 334_000L
    )

    private fun setContent(
        uiState: PlayerUiState,
        onBackClick: () -> Unit = {},
        onTogglePlayPause: () -> Unit = {},
        onSkipNext: () -> Unit = {},
        onSkipPrevious: () -> Unit = {},
        onSeekTo: (Long) -> Unit = {}
    ) {
        composeRule.setContent {
            VynilTheme {
                PlayerScreen(
                    uiState = uiState,
                    onBackClick = onBackClick,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    onSeekTo = onSeekTo
                )
            }
        }
    }

    @Test
    fun semMusicaExibeEstadoVazio() {
        var back = false
        setContent(uiState = PlayerUiState(), onBackClick = { back = true })

        composeRule.onNodeWithText("Tocando agora").assertIsDisplayed()
        composeRule.onNodeWithText("Nenhuma música em reprodução.").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Voltar").performClick()
        assertTrue(back)
    }

    @Test
    fun exibeMetadadosTemposEControlesQuandoReproduzindo() {
        var paused = false
        var next = false
        var previous = false

        setContent(
            uiState = PlayerUiState(
                song = song,
                isPlaying = true,
                currentPosition = 65_000L,
                duration = 334_000L
            ),
            onTogglePlayPause = { paused = true },
            onSkipNext = { next = true },
            onSkipPrevious = { previous = true }
        )

        composeRule.onNodeWithText("Wish You Were Here").assertIsDisplayed()
        composeRule.onNodeWithText("Pink Floyd").assertIsDisplayed()
        composeRule.onNodeWithText("Classic Rock").assertIsDisplayed()
        composeRule.onNodeWithText("1:05").assertIsDisplayed()
        composeRule.onNodeWithText("5:34").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Pausar").performClick()
        composeRule.onNodeWithContentDescription("Próxima música").performClick()
        composeRule.onNodeWithContentDescription("Música anterior").performClick()

        assertTrue(paused)
        assertTrue(next)
        assertTrue(previous)
    }

    @Test
    fun pausadoExibeBotaoReproduzirEExibeErroQuandoPresente() {
        setContent(
            uiState = PlayerUiState(
                song = song,
                isPlaying = false,
                currentPosition = 0L,
                duration = 334_000L,
                error = "Não foi possível reproduzir esta música."
            )
        )

        composeRule.onNodeWithContentDescription("Reproduzir").assertIsDisplayed()
        composeRule.onNodeWithText("Não foi possível reproduzir esta música.").assertIsDisplayed()
    }
}

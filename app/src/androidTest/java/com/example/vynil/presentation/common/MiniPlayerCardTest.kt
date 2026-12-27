package com.example.vynil.presentation.common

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
class MiniPlayerCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val song = uiSong(id = 1L, title = "Aquarela", artist = "Toquinho")

    @Test
    fun exibeTituloArtistaEBotaoPausarQuandoTocando() {
        var toggled = false
        var opened = false

        composeRule.setContent {
            VynilTheme {
                MiniPlayerCard(
                    song = song,
                    isPlaying = true,
                    onTogglePlayPause = { toggled = true },
                    onOpenPlayer = { opened = true }
                )
            }
        }

        composeRule.onNodeWithText("Aquarela").assertIsDisplayed()
        composeRule.onNodeWithText("Toquinho").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Pausar").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Aquarela").performClick()

        assertTrue(toggled)
        assertTrue(opened)
    }

    @Test
    fun exibeBotaoReproduzirQuandoPausado() {
        composeRule.setContent {
            VynilTheme {
                MiniPlayerCard(
                    song = song,
                    isPlaying = false,
                    onTogglePlayPause = {},
                    onOpenPlayer = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription("Reproduzir").assertIsDisplayed()
    }
}

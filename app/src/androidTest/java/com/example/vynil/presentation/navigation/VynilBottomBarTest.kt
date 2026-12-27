package com.example.vynil.presentation.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.designsystem.theme.VynilTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VynilBottomBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun exibeTodosDestinosERefleteRotaSelecionada() {
        var selectedRoute: String? = null

        composeRule.setContent {
            VynilTheme {
                VynilBottomBar(
                    currentRoute = VynilDestination.PLAYLISTS,
                    onNavigate = { selectedRoute = it }
                )
            }
        }

        composeRule.onNodeWithText("Início").assertIsDisplayed().assertIsNotSelected()
        composeRule.onNodeWithText("Músicas").assertIsDisplayed().assertIsNotSelected()
        composeRule.onNodeWithText("Playlists").assertIsDisplayed().assertIsSelected()
        composeRule.onNodeWithText("Config.").assertIsDisplayed().assertIsNotSelected()

        composeRule.onNodeWithText("Músicas").performClick()
        assertEquals(VynilDestination.ALL_SONGS, selectedRoute)

        composeRule.onNodeWithText("Config.").performClick()
        assertEquals(VynilDestination.SETTINGS, selectedRoute)
    }
}

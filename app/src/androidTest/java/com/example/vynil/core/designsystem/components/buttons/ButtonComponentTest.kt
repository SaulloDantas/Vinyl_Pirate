package com.example.vynil.core.designsystem.components.buttons

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.designsystem.theme.VynilTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ButtonComponentTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buttonComponentHabilitadoDisparaClick() {
        var clicked = false
        composeRule.setContent {
            VynilTheme {
                ButtonComponent(text = "Confirmar", onClick = { clicked = true })
            }
        }

        composeRule.onNodeWithText("Confirmar").assertIsEnabled().performClick()
        assertTrue(clicked)
    }

    @Test
    fun buttonComponentLoadingOcultaTexto() {
        composeRule.setContent {
            VynilTheme {
                ButtonComponent(text = "Salvando", onClick = {}, loading = true)
            }
        }

        composeRule.onNodeWithText("Salvando").assertDoesNotExist()
    }

    @Test
    fun buttonComponentDesabilitadoNaoAceitaClique() {
        composeRule.setContent {
            VynilTheme {
                ButtonComponent(text = "Enviar", onClick = {}, enabled = false)
            }
        }

        composeRule.onNodeWithText("Enviar").assertIsNotEnabled()
    }

    @Test
    fun secondaryETextLinkButtonDisparamClicks() {
        var secondary = false
        var link = false
        composeRule.setContent {
            VynilTheme {
                androidx.compose.foundation.layout.Column {
                    SecondaryButtonComponent(text = "Cancelar", onClick = { secondary = true })
                    TextLinkButton(text = "Ver mais", onClick = { link = true })
                }
            }
        }

        composeRule.onNodeWithText("Cancelar").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Ver mais").assertIsDisplayed().performClick()

        assertTrue(secondary)
        assertTrue(link)
    }
}

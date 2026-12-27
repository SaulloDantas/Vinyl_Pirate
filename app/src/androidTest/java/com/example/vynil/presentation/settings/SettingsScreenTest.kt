package com.example.vynil.presentation.settings

import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.core.designsystem.theme.VynilTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        uiState: SettingsUiState = SettingsUiState(widgetEnabled = true),
        hasNotificationPermission: Boolean = true,
        onBackClick: () -> Unit = {},
        onWidgetEnabledChanged: (Boolean) -> Unit = {},
        onPinWidgetClick: () -> Unit = {},
        onRequestNotificationPermission: () -> Unit = {},
        onOpenNotificationSettings: () -> Unit = {}
    ) {
        composeRule.setContent {
            VynilTheme {
                SettingsScreen(
                    uiState = uiState,
                    hasNotificationPermission = hasNotificationPermission,
                    onBackClick = onBackClick,
                    onWidgetEnabledChanged = onWidgetEnabledChanged,
                    onPinWidgetClick = onPinWidgetClick,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onOpenNotificationSettings = onOpenNotificationSettings
                )
            }
        }
    }

    @Test
    fun exibeSecoesEStatusDeNotificacaoConcedida() {
        setContent()

        composeRule.onNodeWithText("Configurações").assertIsDisplayed()
        composeRule.onNodeWithText("Widget de música").assertIsDisplayed()
        composeRule.onNodeWithText("Notificação de reprodução").assertIsDisplayed()
        composeRule.onNodeWithText("Tela de bloqueio").assertIsDisplayed()
        composeRule.onNodeWithText("Permissão concedida").assertIsDisplayed()
        composeRule.onNodeWithText("Vinyl Pirate • Músicas locais").assertIsDisplayed()
        composeRule.onNodeWithText("Adicionar widget à tela inicial").assertIsEnabled()
    }

    @Test
    fun desativarWidgetDesabilitaBotaoDeFixar() {
        var enabled: Boolean? = null
        setContent(
            uiState = SettingsUiState(widgetEnabled = false),
            onWidgetEnabledChanged = { enabled = it }
        )

        composeRule.onNodeWithText("Desativado: o widget não atualiza as músicas.").assertIsDisplayed()
        composeRule.onNodeWithText("Adicionar widget à tela inicial").assertIsNotEnabled()
        composeRule.onNodeWithText("Ativar widget").performClick()
        assertEquals(true, enabled)
    }

    @Test
    fun botaoVoltarDisparaCallback() {
        var back = false
        setContent(onBackClick = { back = true })

        composeRule.onNodeWithContentDescription("Voltar").performClick()
        assertTrue(back)
    }

    @Test
    fun erroDePreferenciaEExibido() {
        setContent(uiState = SettingsUiState(error = "Não foi possível salvar a preferência do widget."))

        composeRule.onNodeWithText("Não foi possível salvar a preferência do widget.").assertIsDisplayed()
    }

    @Test
    fun semPermissaoDeNotificacaoExibeStatusEAcoes() {
        var requested = false
        var openedSettings = false
        setContent(
            hasNotificationPermission = false,
            onRequestNotificationPermission = { requested = true },
            onOpenNotificationSettings = { openedSettings = true }
        )

        composeRule.onNodeWithText("Permissão necessária para exibir a notificação no Android 13+")
            .assertIsDisplayed()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            composeRule.onNodeWithText("Permitir notificações").performClick()
            composeRule.onNodeWithText("Abrir configurações do sistema").performClick()
            assertTrue(requested)
            assertTrue(openedSettings)
        }
    }

    @Test
    fun botaoAdicionarWidgetDisparaCallback() {
        var pinned = false
        setContent(onPinWidgetClick = { pinned = true })

        composeRule.onNodeWithText("Adicionar widget à tela inicial").performClick()
        assertTrue(pinned)
    }
}

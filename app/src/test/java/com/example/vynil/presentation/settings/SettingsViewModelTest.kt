package com.example.vynil.presentation.settings

import android.content.Context
import android.content.Intent
import com.example.vynil.core.settings.SettingsPreferences
import com.example.vynil.core.widget.VynilWidgetActions
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.slot
import io.mockk.unmockkConstructor
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val context: Context = mockk(relaxed = true)
    private val widgetEnabled = MutableStateFlow(true)
    private val preferences: SettingsPreferences = mockk(relaxed = true)
    private lateinit var viewModel: SettingsViewModel
    private lateinit var capturedAction: io.mockk.CapturingSlot<String>

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { preferences.widgetEnabled } returns widgetEnabled
        coEvery { preferences.setWidgetEnabled(any()) } just Runs

        mockkConstructor(Intent::class)
        capturedAction = slot()
        every { anyConstructed<Intent>().setAction(capture(capturedAction)) } answers { self as Intent }

        viewModel = SettingsViewModel(context, preferences)
        dispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        unmockkConstructor(Intent::class)
        Dispatchers.resetMain()
    }

    @Test
    fun `init observa preferencia do widget`() = runTest(dispatcher) {
        assertEquals(true, viewModel.uiState.value.widgetEnabled)

        widgetEnabled.value = false
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(false, viewModel.uiState.value.widgetEnabled)
    }

    @Test
    fun `setWidgetEnabled persiste preferencia e envia broadcast de atualizacao`() = runTest(dispatcher) {
        viewModel.setWidgetEnabled(false)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(false, viewModel.uiState.value.widgetEnabled)
        coVerify { preferences.setWidgetEnabled(false) }
        assertEquals(VynilWidgetActions.ACTION_UPDATE, capturedAction.captured)
        verify { context.sendBroadcast(any<Intent>()) }
    }

    @Test
    fun `falha ao salvar preferencia reverte estado e informa erro`() = runTest(dispatcher) {
        coEvery { preferences.setWidgetEnabled(false) } throws IllegalStateException("falha")

        viewModel.setWidgetEnabled(false)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.widgetEnabled)
        assertEquals("Não foi possível salvar a preferência do widget.", viewModel.uiState.value.error)
    }

    @Test
    fun `refreshWidgets envia broadcast com acao de atualizacao`() = runTest(dispatcher) {
        viewModel.refreshWidgets()

        assertEquals(VynilWidgetActions.ACTION_UPDATE, capturedAction.captured)
        verify { context.sendBroadcast(any<Intent>()) }
    }
}

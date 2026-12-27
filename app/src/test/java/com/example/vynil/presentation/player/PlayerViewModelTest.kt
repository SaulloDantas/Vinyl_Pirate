package com.example.vynil.presentation.player

import app.cash.turbine.test
import com.example.vynil.core.playback.PlaybackState
import com.example.vynil.testutil.PlaybackControllerHandle
import com.example.vynil.testutil.testSong
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var playback: PlaybackControllerHandle
    private lateinit var viewModel: PlayerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        playback = PlaybackControllerHandle()
        viewModel = PlayerViewModel(playback.controller)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `estado inicial nao tem musica nem erro`() = runTest(dispatcher) {
        val state = viewModel.uiState.value

        assertNull(state.song)
        assertFalse(state.isPlaying)
        assertEquals(0L, state.currentPosition)
        assertEquals(0L, state.duration)
        assertNull(state.error)
    }

    @Test
    fun `mapeia estado de reproducao para uiState`() = runTest(dispatcher) {
        val song = testSong(id = 42L, title = "Time", artist = "Pink Floyd", duration = 413_000L)

        viewModel.uiState.test {
            assertNull(awaitItem().song)

            playback.state.value = PlaybackState(
                songs = listOf(song),
                currentIndex = 0,
                isPlaying = true,
                currentPosition = 12_500L,
                duration = 413_000L,
                error = "Aviso"
            )

            val updated = awaitItem()
            assertEquals(song, updated.song)
            assertTrue(updated.isPlaying)
            assertEquals(12_500L, updated.currentPosition)
            assertEquals(413_000L, updated.duration)
            assertEquals("Aviso", updated.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `controles delegam para playbackController`() {
        viewModel.onTogglePlayPause()
        viewModel.onSkipNext()
        viewModel.onSkipPrevious()
        viewModel.onSeekTo(45_000L)

        verify { playback.controller.togglePlayPause() }
        verify { playback.controller.skipNext() }
        verify { playback.controller.skipPrevious() }
        verify { playback.controller.seekTo(45_000L) }
    }

    @Test
    fun `formatDuration formata minutos segundos e valores negativos`() {
        assertEquals("0:00", formatDuration(-1_000L))
        assertEquals("0:00", formatDuration(0L))
        assertEquals("0:09", formatDuration(9_500L))
        assertEquals("3:05", formatDuration(185_000L))
        assertEquals("62:01", formatDuration(3_721_000L))
    }
}

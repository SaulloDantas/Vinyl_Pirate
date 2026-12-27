package com.example.vynil.testutil

import com.example.vynil.core.playback.PlaybackController
import com.example.vynil.core.playback.PlaybackState
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow

/** Mock do PlaybackController sem ExoPlayer, com um StateFlow observável pelos ViewModels. */
class PlaybackControllerHandle {
    val state = MutableStateFlow(PlaybackState())
    val controller: PlaybackController = mockk<PlaybackController>(relaxed = true).also {
        every { it.state } returns state
    }
}

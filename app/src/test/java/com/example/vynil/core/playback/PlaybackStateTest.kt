package com.example.vynil.core.playback

import com.example.vynil.testutil.testSong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackStateTest {

    @Test
    fun `currentSong retorna null quando lista esta vazia ou indice invalido`() {
        val song = testSong(id = 1L)

        assertNull(PlaybackState().currentSong)
        assertNull(PlaybackState(songs = listOf(song), currentIndex = -1).currentSong)
        assertNull(PlaybackState(songs = listOf(song), currentIndex = 1).currentSong)
    }

    @Test
    fun `currentSong retorna musica correspondente ao indice`() {
        val first = testSong(id = 1L, title = "Primeira")
        val second = testSong(id = 2L, title = "Segunda")
        val state = PlaybackState(songs = listOf(first, second), currentIndex = 1)

        assertEquals(second, state.currentSong)
    }
}

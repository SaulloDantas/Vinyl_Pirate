package com.example.vynil.presentation.songs

import com.example.vynil.testutil.testSong
import org.junit.Assert.assertEquals
import org.junit.Test

class AllSongsUiStateTest {

    private val songs = listOf(
        testSong(id = 1L, title = "Bohemian Rhapsody", artist = "Queen", album = "A Night at the Opera"),
        testSong(id = 2L, title = "Imagine", artist = "John Lennon", album = "Imagine"),
        testSong(id = 3L, title = "Yesterday", artist = "The Beatles", album = "Help!")
    )

    @Test
    fun `sem busca retorna todas as musicas`() = run {
        val state = AllSongsUiState(songs = songs, query = "   ")

        assertEquals(songs, state.filteredSongs)
    }

    @Test
    fun `filtra por titulo ignorando caixa`() {
        val state = AllSongsUiState(songs = songs, query = "  RHAPSODY ")

        assertEquals(listOf(1L), state.filteredSongs.map { it.id })
    }

    @Test
    fun `filtra por artista`() {
        val state = AllSongsUiState(songs = songs, query = "beatles")

        assertEquals(listOf(3L), state.filteredSongs.map { it.id })
    }

    @Test
    fun `filtra por album`() {
        val state = AllSongsUiState(songs = songs, query = "imagine")

        assertEquals(listOf(2L), state.filteredSongs.map { it.id })
    }

    @Test
    fun `busca sem correspondencia retorna lista vazia`() {
        val state = AllSongsUiState(songs = songs, query = "inexistente")

        assertEquals(emptyList<Long>(), state.filteredSongs.map { it.id })
    }
}

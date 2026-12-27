package com.example.vynil.domain.usecase

import app.cash.turbine.test
import com.example.vynil.domain.usecase.music.GetLocalSongsUseCase
import com.example.vynil.domain.usecase.playlist.GetPlaylistsUseCase
import com.example.vynil.testutil.FakeMusicRepository
import com.example.vynil.testutil.FakePlaylistRepository
import com.example.vynil.testutil.testPlaylist
import com.example.vynil.testutil.testSong
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetUseCasesTest {

    @Test
    fun `GetLocalSongsUseCase retorna musicas do repositorio`() = runTest {
        val songs = listOf(testSong(title = "A"), testSong(title = "B"))
        val useCase = GetLocalSongsUseCase(FakeMusicRepository(songs = songs))

        assertEquals(songs, useCase())
    }

    @Test
    fun `GetPlaylistsUseCase emite atualizacoes do fluxo`() = runTest {
        val repository = FakePlaylistRepository(listOf(testPlaylist(name = "Inicial")))
        val useCase = GetPlaylistsUseCase(repository)

        useCase().test {
            assertEquals("Inicial", awaitItem().single().name)
            repository.createPlaylist("Nova", null)
            assertEquals(listOf("Inicial", "Nova"), awaitItem().map { it.name })
            cancelAndIgnoreRemainingEvents()
        }
    }
}

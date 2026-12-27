package com.example.vynil.domain.usecase

import com.example.vynil.domain.usecase.playlist.CreatePlaylistUseCase
import com.example.vynil.testutil.FakePlaylistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatePlaylistUseCaseTest {

    @Test
    fun `trim nome e descricao antes de persistir`() = runTest {
        val repository = FakePlaylistRepository()
        val useCase = CreatePlaylistUseCase(repository)

        val id = useCase("  Minha Playlist  ", "  Descrição legal  ")

        assertEquals(1L, id)
        assertEquals(listOf("Minha Playlist" to "Descrição legal"), repository.createCalls)
    }

    @Test
    fun `descricao nula e aceita`() = runTest {
        val repository = FakePlaylistRepository()
        val useCase = CreatePlaylistUseCase(repository)

        useCase("Favoritas")

        assertEquals(listOf("Favoritas" to null), repository.createCalls)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `nome em branco lanca excecao`() = runTest {
        val useCase = CreatePlaylistUseCase(FakePlaylistRepository())
        useCase("   ")
    }

    @Test
    fun `erro do repositorio e propagado`() = runTest {
        val repository = FakePlaylistRepository().apply {
            createError = IllegalStateException("falha no banco")
        }
        val useCase = CreatePlaylistUseCase(repository)

        val result = runCatching { useCase("Rock") }

        assertTrue(result.isFailure)
        assertEquals("falha no banco", result.exceptionOrNull()?.message)
    }
}

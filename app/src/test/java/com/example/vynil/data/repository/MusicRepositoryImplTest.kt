package com.example.vynil.data.repository

import android.content.Context
import com.example.vynil.data.local.media.LocalAudio
import com.example.vynil.data.local.media.MediaStoreDataSource
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MusicRepositoryImplTest {

    @MockK
    private lateinit var context: Context

    @MockK
    private lateinit var dataSource: MediaStoreDataSource

    private lateinit var repository: MusicRepositoryImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
        repository = MusicRepositoryImpl(context, dataSource)
    }

    @Test
    fun `getLocalSongs converte LocalAudio para Song preservando campos`() = runTest {
        every { dataSource.getLocalSongs() } returns listOf(
            LocalAudio(
                id = 10L,
                title = "Música A",
                artist = "Artista A",
                album = "Álbum A",
                duration = 210_000L,
                uri = "content://media/external/audio/media/10",
                artworkUri = "content://media/external/audio/albumart/5"
            ),
            LocalAudio(
                id = 11L,
                title = "Música B",
                artist = "Artista B",
                album = "Álbum B",
                duration = 90_000L,
                uri = "content://media/external/audio/media/11",
                artworkUri = null
            )
        )

        val songs = repository.getLocalSongs()

        assertEquals(2, songs.size)
        assertEquals(10L, songs[0].id)
        assertEquals("Música A", songs[0].title)
        assertEquals("Artista A", songs[0].artist)
        assertEquals("Álbum A", songs[0].album)
        assertEquals(210_000L, songs[0].duration)
        assertEquals("content://media/external/audio/media/10", songs[0].uri)
        assertEquals("content://media/external/audio/albumart/5", songs[0].artworkUri)
        assertEquals(null, songs[1].artworkUri)
    }

    @Test
    fun `getLocalSongs retorna lista vazia quando nao ha audio`() = runTest {
        every { dataSource.getLocalSongs() } returns emptyList()

        assertEquals(emptyList<com.example.vynil.domain.model.Song>(), repository.getLocalSongs())
    }
}

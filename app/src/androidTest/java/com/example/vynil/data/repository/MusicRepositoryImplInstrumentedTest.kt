package com.example.vynil.data.repository

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vynil.data.local.media.MediaStoreDataSource
import com.example.vynil.domain.model.Song
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MusicRepositoryImplInstrumentedTest {

    private lateinit var repository: MusicRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        repository = MusicRepositoryImpl(context, MediaStoreDataSource(context))
    }

    @Test
    fun getLocalSongsRetornaMusicasMapeadasDoMediaStore() = runBlocking {
        val songs = repository.getLocalSongs()

        songs.forEach { song ->
            assertNotNull(song.title)
            assertNotNull(song.artist)
            assertNotNull(song.album)
            assertEquals(true, song.uri.startsWith("content://"))
            assertEquals(true, song.duration >= 0L)
        }
    }

    @Test
    fun createDeleteRequestRetornaNullParaUriForaDoMediaStore() {
        val song = Song(
            id = 1L,
            title = "Externa",
            artist = "Artista",
            album = "Álbum",
            duration = 1000L,
            uri = "https://example.com/audio.mp3",
            artworkUri = null
        )

        assertNull(repository.createDeleteRequest(song))
    }

    @Test
    fun deleteSongLegacyRetornaFalseParaUriInvalida() = runBlocking {
        val song = Song(
            id = 2L,
            title = "Inválida",
            artist = "Artista",
            album = "Álbum",
            duration = 1000L,
            uri = "https://example.com/audio.mp3",
            artworkUri = null
        )

        assertEquals(false, repository.deleteSongLegacy(song))
    }
}

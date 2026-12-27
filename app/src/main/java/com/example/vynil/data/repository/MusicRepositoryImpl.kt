package com.example.vynil.data.repository

import android.app.PendingIntent
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import androidx.core.net.toUri
import com.example.vynil.data.local.media.MediaStoreDataSource
import com.example.vynil.domain.model.Song
import com.example.vynil.domain.repository.MusicRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MusicRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val mediaStoreDataSource: MediaStoreDataSource
) : MusicRepository {

    override suspend fun getLocalSongs(): List<Song> =
        withContext(Dispatchers.IO) {
            mediaStoreDataSource.getLocalSongs().map { audio ->
                Song(
                    id = audio.id,
                    title = audio.title,
                    artist = audio.artist,
                    album = audio.album,
                    duration = audio.duration,
                    uri = audio.uri,
                    artworkUri = audio.artworkUri
                )
            }
        }

    override fun createDeleteRequest(song: Song): PendingIntent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return runCatching {
            val uri = song.uri.toUri()
            if (uri.authority != MediaStore.AUTHORITY) return null
            MediaStore.createDeleteRequest(context.contentResolver, listOf(uri))
        }.getOrNull()
    }

    override suspend fun deleteSongLegacy(song: Song): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.delete(song.uri.toUri(), null, null) > 0
            }.getOrDefault(false)
        }
}

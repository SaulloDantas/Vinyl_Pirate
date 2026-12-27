package com.example.vynil.data.local.media

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import androidx.core.net.toUri

class MediaStoreDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun getLocalSongs(): List<LocalAudio> {
        val songs = mutableListOf<LocalAudio>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.SIZE
        )

        // IS_MUSIC pode ser 0/NULL em arquivos fora de Music/ (Downloads, pastas
        // personalizadas, cartão SD) em alguns fabricantes. Por isso listamos todo
        // áudio visível e excluímos apenas sons do sistema e arquivos vazios/inválidos.
        val selection = listOf(
            "${MediaStore.Audio.Media.DURATION} >= 1000",
            "${MediaStore.Audio.Media.SIZE} > 0",
            "COALESCE(${MediaStore.Audio.Media.IS_RINGTONE}, 0) = 0",
            "COALESCE(${MediaStore.Audio.Media.IS_NOTIFICATION}, 0) = 0",
            "COALESCE(${MediaStore.Audio.Media.IS_ALARM}, 0) = 0"
        ).joinToString(" AND ")

        val sortOrder =
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        // VOLUME_EXTERNAL (API 29+) inclui o armazenamento interno e cartões SD.
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media._ID
            )
            val titleColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.TITLE
            )
            val artistColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.ARTIST
            )
            val albumColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.ALBUM
            )
            val durationColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.DURATION
            )
            val albumIdColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.ALBUM_ID
            )

            while (cursor.moveToNext()){
                val id = cursor.getLong(idColumn)
                val albumId = cursor.getLong(albumIdColumn)

                val songUri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                val artworkUri = if (albumId > 0) {
                    ContentUris.withAppendedId(
                        "content://media/external/audio/albumart".toUri(),
                        albumId
                    ).toString()
                } else {
                    null
                }

                songs.add(
                    LocalAudio(
                        id = id,
                        title = cursor.getString(titleColumn)
                            ?: "Titulo desconhecido",
                        artist = cursor.getString(artistColumn)
                            ?.takeIf { it.isNotBlank() && it != "<unknown>" }
                            ?: "Artista desconhecido",
                        album = cursor.getString(albumColumn)
                            ?.takeIf { it.isNotBlank() && it != "<unknown>" }
                            ?: "Álbum desconhecido",
                        duration = cursor.getLong(durationColumn),
                        uri = songUri.toString(),
                        artworkUri = artworkUri
                    )
                )
            }
        }
        return songs
    }
}
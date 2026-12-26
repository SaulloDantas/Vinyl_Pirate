package com.example.vynil.data.repository

import com.example.vynil.data.local.media.MediaStoreDataSource
import com.example.vynil.domain.model.Song
import com.example.vynil.domain.repository.MusicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MusicRepositoryImpl @Inject constructor(
    private val mediaStoreDataSource: MediaStoreDataSource
): MusicRepository {
    override suspend fun getLocalSongs(): List<Song> =
        withContext(Dispatchers.IO){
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
}
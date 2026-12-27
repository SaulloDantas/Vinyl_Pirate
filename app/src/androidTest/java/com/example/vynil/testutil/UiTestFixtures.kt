package com.example.vynil.testutil

import com.example.vynil.domain.model.Playlist
import com.example.vynil.domain.model.Song

fun uiSong(
    id: Long = 1L,
    title: String = "Música $id",
    artist: String = "Artista $id",
    album: String = "Álbum $id",
    duration: Long = 180_000L
): Song = Song(
    id = id,
    title = title,
    artist = artist,
    album = album,
    duration = duration,
    uri = "content://media/external/audio/media/$id",
    artworkUri = null
)

fun uiPlaylist(
    id: Long = 1L,
    name: String = "Playlist $id",
    description: String? = null,
    songCount: Int = 0
): Playlist = Playlist(
    id = id,
    name = name,
    description = description,
    artworkUri = null,
    songCount = songCount
)

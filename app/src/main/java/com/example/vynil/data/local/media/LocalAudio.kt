package com.example.vynil.data.local.media

data class LocalAudio(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val uri: String,
    val artworkUri: String?
)
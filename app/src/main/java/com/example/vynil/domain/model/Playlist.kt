package com.example.vynil.domain.model

data class Playlist(
    val id: Long,
    val name: String,
    val description: String?,
    val artworkUri: String?,
    val songCount: Int
)
package com.example.vynil.domain.repository

import com.example.vynil.domain.model.Song

interface MusicRepository {
    suspend fun getLocalSongs (): List<Song>
}
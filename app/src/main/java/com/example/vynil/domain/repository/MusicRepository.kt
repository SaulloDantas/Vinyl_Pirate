package com.example.vynil.domain.repository

import android.app.PendingIntent
import com.example.vynil.domain.model.Song

interface MusicRepository {
    suspend fun getLocalSongs(): List<Song>
    fun createDeleteRequest(song: Song): PendingIntent?
    suspend fun deleteSongLegacy(song: Song): Boolean
}

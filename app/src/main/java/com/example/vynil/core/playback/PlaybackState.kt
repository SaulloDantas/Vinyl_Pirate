package com.example.vynil.core.playback

import com.example.vynil.domain.model.Song

data class PlaybackState(
    val songs: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val error: String? = null
) {
    val currentSong: Song?
        get() = songs.getOrNull(currentIndex)
}

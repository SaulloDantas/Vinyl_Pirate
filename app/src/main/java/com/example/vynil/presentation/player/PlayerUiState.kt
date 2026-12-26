package com.example.vynil.presentation.player

import com.example.vynil.domain.model.Song

data class PlayerUiState(
    val song: Song? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val error: String? = null
)

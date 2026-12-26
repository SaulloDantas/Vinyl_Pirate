package com.example.vynil.domain.usecase.music

import com.example.vynil.domain.model.Song
import com.example.vynil.domain.repository.MusicRepository
import javax.inject.Inject

class GetLocalSongsUseCase @Inject constructor(
    private val repository: MusicRepository
) {
    suspend operator fun invoke(): List<Song> {
        return repository.getLocalSongs()
    }
}
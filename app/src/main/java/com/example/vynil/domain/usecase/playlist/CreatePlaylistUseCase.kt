package com.example.vynil.domain.usecase.playlist

import com.example.vynil.domain.repository.PlaylistRepository
import javax.inject.Inject

class CreatePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    suspend operator fun invoke(name: String, description: String? = null): Long {
        require(name.isNotBlank()) { "O nome da playlist não pode ser vazio." }
        return repository.createPlaylist(name.trim(), description?.trim())
    }
}

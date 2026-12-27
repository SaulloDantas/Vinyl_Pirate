package com.example.vynil.domain.usecase.playlist

import com.example.vynil.domain.model.Playlist
import com.example.vynil.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPlaylistsUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    operator fun invoke(): Flow<List<Playlist>> {
        return repository.getPlaylists()
    }
}

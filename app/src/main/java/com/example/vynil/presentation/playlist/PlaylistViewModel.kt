package com.example.vynil.presentation.playlist

import android.app.PendingIntent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vynil.core.playback.PlaybackController
import com.example.vynil.domain.model.Song
import com.example.vynil.domain.repository.MusicRepository
import com.example.vynil.domain.repository.PlaylistRepository
import com.example.vynil.domain.usecase.music.GetLocalSongsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val getLocalSongs: GetLocalSongsUseCase,
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaylistUiState())
    val uiState = _uiState.asStateFlow()

    private var activePlaylistId: Long? = null

    init {
        observePlaybackState()
    }

    private fun observePlaybackState() {
        viewModelScope.launch {
            playbackController.state.collect { playback ->
                _uiState.update {
                    it.copy(
                        currentSong = playback.currentSong,
                        isPlaying = playback.isPlaying
                    )
                }
            }
        }
    }

    fun loadPlaylist(playlistId: Long?) {
        activePlaylistId = playlistId
        loadSongs()
    }

    fun playAll() {
        val songs = _uiState.value.songs
        if (songs.isNotEmpty()) {
            playbackController.play(songs, 0)
        }
    }

    fun onSongSelected(song: Song) {
        val songs = _uiState.value.songs
        val index = songs.indexOfFirst { it.id == song.id }
        if (index >= 0) {
            playbackController.play(songs, index)
        }
    }

    fun onTogglePlayPause() {
        playbackController.togglePlayPause()
    }

    fun loadSongs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val allSongs = getLocalSongs()
                val playlistId = activePlaylistId
                val playlist = playlistId?.let { playlistRepository.getPlaylist(it) }
                val songs = if (playlistId == null) {
                    allSongs
                } else {
                    val ids = playlistRepository.getPlaylistSongIds(playlistId)
                    val byId = allSongs.associateBy { it.id }
                    ids.mapNotNull { byId[it] }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        playlistId = playlistId,
                        playlistName = playlist?.name ?: "Minha Biblioteca",
                        playlistDescription = playlist?.description ?: "Suas músicas locais",
                        allSongs = allSongs,
                        songs = songs,
                        error = null
                    )
                }
            } catch (exception: SecurityException) {
                Log.e(TAG, "Permissão negada ao consultar o MediaStore", exception)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Permissão para acessar músicas não concedida."
                    )
                }
            } catch (exception: Exception) {
                Log.e(TAG, "Erro ao consultar o MediaStore", exception)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Não foi possível carregar as músicas."
                    )
                }
            }
        }
    }

    fun openEditPlaylistDialog() {
        val name = _uiState.value.playlistName
        val description = _uiState.value.playlistDescription ?: ""
        _uiState.update {
            it.copy(
                showEditPlaylistDialog = true,
                editedPlaylistName = name,
                editedPlaylistDescription = description
            )
        }
    }

    fun closeEditPlaylistDialog() {
        _uiState.update { it.copy(showEditPlaylistDialog = false) }
    }

    fun onEditedPlaylistNameChanged(name: String) {
        _uiState.update { it.copy(editedPlaylistName = name) }
    }

    fun onEditedPlaylistDescriptionChanged(description: String) {
        _uiState.update { it.copy(editedPlaylistDescription = description) }
    }

    fun savePlaylistEdits() {
        val playlistId = activePlaylistId ?: return
        val name = _uiState.value.editedPlaylistName.trim()
        if (name.isBlank()) return
        val description = _uiState.value.editedPlaylistDescription.trim().ifBlank { null }

        viewModelScope.launch {
            runCatching {
                playlistRepository.updatePlaylist(playlistId, name, description)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        showEditPlaylistDialog = false,
                        playlistName = name,
                        playlistDescription = description,
                        error = null,
                        feedbackMessage = "Playlist atualizada."
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        error = "Não foi possível editar a playlist.",
                        feedbackMessage = "Não foi possível editar a playlist."
                    )
                }
            }
        }
    }

    fun openAddSongsDialog() {
        _uiState.update { it.copy(showAddSongsDialog = true) }
    }

    fun closeAddSongsDialog() {
        _uiState.update { it.copy(showAddSongsDialog = false) }
    }

    fun addSongToPlaylist(songId: Long) {
        val playlistId = activePlaylistId ?: return
        viewModelScope.launch {
            runCatching {
                playlistRepository.addSongToPlaylist(playlistId, songId)
            }.onSuccess {
                _uiState.update { it.copy(feedbackMessage = "Música adicionada à playlist.") }
                loadSongs()
            }.onFailure {
                _uiState.update {
                    it.copy(
                        error = "Não foi possível adicionar a música.",
                        feedbackMessage = "Não foi possível adicionar a música."
                    )
                }
            }
        }
    }

    fun removeSongFromPlaylist(songId: Long) {
        val playlistId = activePlaylistId ?: return
        viewModelScope.launch {
            runCatching {
                playlistRepository.removeSongFromPlaylist(playlistId, songId)
            }.onSuccess {
                _uiState.update { it.copy(feedbackMessage = "Música removida da playlist.") }
                loadSongs()
            }.onFailure {
                _uiState.update {
                    it.copy(
                        error = "Não foi possível remover a música da playlist.",
                        feedbackMessage = "Não foi possível remover a música da playlist."
                    )
                }
            }
        }
    }

    fun openDeletePlaylistDialog() {
        _uiState.update { it.copy(showDeletePlaylistDialog = true) }
    }

    fun closeDeletePlaylistDialog() {
        _uiState.update { it.copy(showDeletePlaylistDialog = false) }
    }

    fun deletePlaylist(onSuccess: () -> Unit = {}) {
        val playlistId = activePlaylistId ?: return
        viewModelScope.launch {
            runCatching {
                playlistRepository.deletePlaylist(playlistId)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        showDeletePlaylistDialog = false,
                        error = null,
                        feedbackMessage = "Playlist excluída."
                    )
                }
                onSuccess()
            }.onFailure {
                _uiState.update {
                    it.copy(
                        error = "Não foi possível excluir a playlist.",
                        feedbackMessage = "Não foi possível excluir a playlist."
                    )
                }
            }
        }
    }

    /** Retorna um PendingIntent (API 30+) para o diálogo do sistema, ou null para exclusão legada. */
    fun requestDeleteSong(song: Song): PendingIntent? {
        val request = musicRepository.createDeleteRequest(song)
        _uiState.update {
            it.copy(
                pendingDeleteSong = song,
                showLegacyDeleteDialog = request == null
            )
        }
        return request
    }

    fun confirmLegacyDelete() {
        val song = _uiState.value.pendingDeleteSong ?: return
        viewModelScope.launch {
            val deleted = musicRepository.deleteSongLegacy(song)
            if (deleted) {
                onSongsDeleted()
            } else {
                _uiState.update {
                    it.copy(
                        error = "Não foi possível excluir a música. Verifique a permissão de gravação.",
                        feedbackMessage = "Não foi possível excluir a música.",
                        pendingDeleteSong = null,
                        showLegacyDeleteDialog = false
                    )
                }
            }
        }
    }

    fun onSongsDeleted() {
        val song = _uiState.value.pendingDeleteSong ?: return
        viewModelScope.launch {
            runCatching {
                playlistRepository.removeSongFromAllPlaylists(song.id)
            }
            playbackController.refreshAfterSongsDeleted(setOf(song.id))
            _uiState.update {
                it.copy(
                    pendingDeleteSong = null,
                    showLegacyDeleteDialog = false,
                    feedbackMessage = "Música excluída do dispositivo."
                )
            }
            loadSongs()
        }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(pendingDeleteSong = null, showLegacyDeleteDialog = false) }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    companion object {
        private const val TAG = "PlaylistViewModel"
    }
}

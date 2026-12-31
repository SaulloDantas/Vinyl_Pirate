package com.example.vynil.presentation.songs

import android.app.PendingIntent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vynil.core.playback.PlaybackController
import com.example.vynil.domain.model.Song
import com.example.vynil.domain.repository.MusicRepository
import com.example.vynil.domain.repository.PlaylistRepository
import com.example.vynil.domain.usecase.music.GetLocalSongsUseCase
import com.example.vynil.domain.usecase.playlist.CreatePlaylistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AllSongsViewModel @Inject constructor(
    private val getLocalSongs: GetLocalSongsUseCase,
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistRepository,
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val _uiState = MutableStateFlow(AllSongsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observePlaybackState()
        observePlaylists()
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

    private fun observePlaylists() {
        viewModelScope.launch {
            playlistRepository.getPlaylists().collect { playlists ->
                _uiState.update { it.copy(playlists = playlists) }
            }
        }
    }

    fun loadSongs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val songs = getLocalSongs()
                _uiState.update { it.copy(isLoading = false, songs = songs, error = null) }
            } catch (exception: SecurityException) {
                Log.e(TAG, "Permissão negada ao consultar o MediaStore", exception)
                _uiState.update {
                    it.copy(isLoading = false, error = "Permissão para acessar músicas não concedida.")
                }
            } catch (exception: Exception) {
                Log.e(TAG, "Erro ao consultar o MediaStore", exception)
                _uiState.update {
                    it.copy(isLoading = false, error = "Não foi possível carregar as músicas.")
                }
            }
        }
    }

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query) }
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

    fun openAddToPlaylistDialog(song: Song) {
        viewModelScope.launch {
            val membership: Map<Long, Boolean> = _uiState.value.playlists.associate { playlist ->
                playlist.id to runCatching {
                    playlistRepository.isSongInPlaylist(playlist.id, song.id)
                }.getOrDefault(false)
            }
            _uiState.update {
                it.copy(
                    addToPlaylistSong = song,
                    playlistMembership = membership
                )
            }
        }
    }

    fun closeAddToPlaylistDialog() {
        _uiState.update {
            it.copy(addToPlaylistSong = null, showCreatePlaylistDialog = false, newPlaylistName = "")
        }
    }

    fun toggleSongInPlaylist(playlistId: Long) {
        val song = _uiState.value.addToPlaylistSong ?: return
        val isIn = _uiState.value.playlistMembership[playlistId] == true
        viewModelScope.launch {
            runCatching {
                if (isIn) {
                    playlistRepository.removeSongFromPlaylist(playlistId, song.id)
                } else {
                    playlistRepository.addSongToPlaylist(playlistId, song.id)
                }
            }.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        error = null,
                        playlistMembership = state.playlistMembership + (playlistId to !isIn),
                        feedbackMessage = if (isIn) {
                            "Música removida da playlist."
                        } else {
                            "Música adicionada à playlist."
                        }
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        error = "Não foi possível atualizar a playlist.",
                        feedbackMessage = "Não foi possível atualizar a playlist."
                    )
                }
            }
        }
    }

    fun openCreatePlaylistDialog() {
        _uiState.update { it.copy(showCreatePlaylistDialog = true, newPlaylistName = "") }
    }

    fun closeCreatePlaylistDialog() {
        _uiState.update { it.copy(showCreatePlaylistDialog = false, newPlaylistName = "") }
    }

    fun onNewPlaylistNameChanged(name: String) {
        _uiState.update { it.copy(newPlaylistName = name) }
    }

    fun createPlaylistAndAddSong() {
        val name = _uiState.value.newPlaylistName.trim()
        val song = _uiState.value.addToPlaylistSong
        if (name.isBlank() || song == null) return

        viewModelScope.launch {
            var createdPlaylistId: Long? = null
            runCatching {
                createdPlaylistId = createPlaylistUseCase(name, null)
                playlistRepository.addSongToPlaylist(createdPlaylistId!!, song.id)
            }.onSuccess {
                val newId = createdPlaylistId
                _uiState.update { state ->
                    state.copy(
                        showCreatePlaylistDialog = false,
                        newPlaylistName = "",
                        error = null,
                        feedbackMessage = "Playlist criada e música adicionada.",
                        playlistMembership = if (newId != null) {
                            state.playlistMembership + (newId to true)
                        } else {
                            state.playlistMembership
                        }
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        error = "Não foi possível criar a playlist.",
                        feedbackMessage = "Não foi possível criar a playlist."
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
                    error = null,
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
        private const val TAG = "AllSongsViewModel"
    }
}

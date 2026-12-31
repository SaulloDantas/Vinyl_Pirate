package com.example.vynil.presentation.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vynil.domain.model.Playlist
import com.example.vynil.domain.repository.PlaylistRepository
import com.example.vynil.domain.usecase.playlist.CreatePlaylistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistsViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val createPlaylistUseCase: CreatePlaylistUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaylistsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observePlaylists()
    }

    private fun observePlaylists() {
        viewModelScope.launch {
            playlistRepository.getPlaylists().collect { playlists ->
                _uiState.update { it.copy(isLoading = false, playlists = playlists) }
            }
        }
    }

    fun openCreateDialog() {
        _uiState.update {
            it.copy(
                showCreateDialog = true,
                newPlaylistName = "",
                newPlaylistDescription = ""
            )
        }
    }

    fun closeCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = false) }
    }

    fun onNewNameChanged(name: String) {
        _uiState.update { it.copy(newPlaylistName = name) }
    }

    fun onNewDescriptionChanged(description: String) {
        _uiState.update { it.copy(newPlaylistDescription = description) }
    }

    fun createPlaylist() {
        val name = _uiState.value.newPlaylistName.trim()
        if (name.isBlank()) return
        val description = _uiState.value.newPlaylistDescription.trim().ifBlank { null }

        viewModelScope.launch {
            runCatching {
                createPlaylistUseCase(name, description)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        showCreateDialog = false,
                        newPlaylistName = "",
                        newPlaylistDescription = "",
                        error = null,
                        feedbackMessage = "Playlist criada."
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

    fun openEditDialog(playlist: Playlist) {
        _uiState.update {
            it.copy(
                editingPlaylist = playlist,
                editedName = playlist.name,
                editedDescription = playlist.description.orEmpty()
            )
        }
    }

    fun closeEditDialog() {
        _uiState.update { it.copy(editingPlaylist = null) }
    }

    fun onEditedNameChanged(name: String) {
        _uiState.update { it.copy(editedName = name) }
    }

    fun onEditedDescriptionChanged(description: String) {
        _uiState.update { it.copy(editedDescription = description) }
    }

    fun savePlaylistEdits() {
        val playlist = _uiState.value.editingPlaylist ?: return
        val name = _uiState.value.editedName.trim()
        if (name.isBlank()) return
        val description = _uiState.value.editedDescription.trim().ifBlank { null }

        viewModelScope.launch {
            runCatching {
                playlistRepository.updatePlaylist(playlist.id, name, description)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        editingPlaylist = null,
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

    fun openDeleteDialog(playlist: Playlist) {
        _uiState.update { it.copy(deletingPlaylist = playlist) }
    }

    fun closeDeleteDialog() {
        _uiState.update { it.copy(deletingPlaylist = null) }
    }

    fun deletePlaylist() {
        val playlist = _uiState.value.deletingPlaylist ?: return
        viewModelScope.launch {
            runCatching {
                playlistRepository.deletePlaylist(playlist.id)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        deletingPlaylist = null,
                        error = null,
                        feedbackMessage = "Playlist excluída."
                    )
                }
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

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}

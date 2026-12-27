package com.example.vynil.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vynil.core.playback.PlaybackController
import com.example.vynil.domain.model.Song
import com.example.vynil.domain.usecase.music.GetLocalSongsUseCase
import com.example.vynil.domain.usecase.playlist.CreatePlaylistUseCase
import com.example.vynil.domain.usecase.playlist.GetPlaylistsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getLocalSongsUseCase: GetLocalSongsUseCase,
    private val getPlaylistsUseCase: GetPlaylistsUseCase,
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
        observePlaybackState()
        observePlaylists()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val songs = getLocalSongsUseCase()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        recentSongs = songs
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Erro ao carregar dados da Home."
                    )
                }
            }
        }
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
            getPlaylistsUseCase().collect { playlistsList ->
                _uiState.update {
                    it.copy(playlists = playlistsList)
                }
            }
        }
    }

    fun onPlaySong(song: Song) {
        val songs = _uiState.value.recentSongs
        val index = songs.indexOf(song).coerceAtLeast(0)
        playbackController.play(songs, index)
    }

    fun onTogglePlayPause() {
        playbackController.togglePlayPause()
    }

    fun openCreatePlaylistDialog() {
        _uiState.update {
            it.copy(
                showCreatePlaylistDialog = true,
                newPlaylistName = "",
                newPlaylistDescription = ""
            )
        }
    }

    fun closeCreatePlaylistDialog() {
        _uiState.update { it.copy(showCreatePlaylistDialog = false) }
    }

    fun onNewPlaylistNameChanged(name: String) {
        _uiState.update { it.copy(newPlaylistName = name) }
    }

    fun onNewPlaylistDescriptionChanged(description: String) {
        _uiState.update { it.copy(newPlaylistDescription = description) }
    }

    fun onCreatePlaylist() {
        val name = _uiState.value.newPlaylistName
        val description = _uiState.value.newPlaylistDescription

        if (name.isBlank()) return

        viewModelScope.launch {
            runCatching {
                createPlaylistUseCase(name, description)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        showCreatePlaylistDialog = false,
                        newPlaylistName = "",
                        newPlaylistDescription = ""
                    )
                }
            }.onFailure {
                _uiState.update { state ->
                    state.copy(error = "Não foi possível criar a playlist.")
                }
            }
        }
    }
}

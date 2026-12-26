package com.example.vynil.presentation.playlist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vynil.core.playback.PlaybackController
import com.example.vynil.domain.model.Song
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
    private val playbackController: PlaybackController
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaylistUiState())
    val uiState = _uiState.asStateFlow()

    fun onSongSelected(song: Song) {
        val songs = _uiState.value.songs
        val index = songs.indexOfFirst { it.id == song.id }
        if (index >= 0) {
            playbackController.play(songs, index)
        }
    }

    companion object {
        private const val TAG = "PlaylistViewModel"
    }

    fun loadSongs(){
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }
            try {
                val songs = getLocalSongs()

                _uiState.update {
                    it.copy(
                        isLoading = false,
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
            } catch (exception: Exception){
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
}
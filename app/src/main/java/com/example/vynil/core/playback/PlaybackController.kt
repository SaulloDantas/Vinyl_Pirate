package com.example.vynil.core.playback

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.vynil.domain.model.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val player: ExoPlayer = ExoPlayer.Builder(context).build()

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null

    init {
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                updateState()
                if (playbackState == Player.STATE_READY && player.isPlaying) {
                    startProgressUpdates()
                } else if (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) {
                    stopProgressUpdates()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updateState()
                if (isPlaying) {
                    startProgressUpdates()
                } else {
                    stopProgressUpdates()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                stopProgressUpdates()
                _state.update {
                    it.copy(
                        isPlaying = false,
                        error = "Não foi possível reproduzir esta música."
                    )
                }
            }
        })
    }

    fun play(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty()) return

        val index = startIndex.coerceIn(songs.indices)
        val mediaItems = songs.map { song ->
            MediaItem.Builder()
                .setUri(song.uri)
                .setMediaId(song.id.toString())
                .build()
        }

        player.setMediaItems(mediaItems, index, 0L)
        player.prepare()
        player.playWhenReady = true

        _state.update {
            it.copy(
                songs = songs,
                currentIndex = index,
                isPlaying = true,
                currentPosition = 0L,
                duration = songs[index].duration,
                error = null
            )
        }
    }

    fun togglePlayPause() {
        if (player.mediaItemCount == 0) return
        player.playWhenReady = !player.playWhenReady
    }

    fun skipNext() {
        if (player.hasNextMediaItem()) {
            player.seekToNext()
        } else {
            player.seekTo(0L)
            player.playWhenReady = false
        }
    }

    fun skipPrevious() {
        if (player.currentPosition > REPLAY_THRESHOLD_MS || !player.hasPreviousMediaItem()) {
            player.seekTo(0L)
        } else {
            player.seekToPrevious()
        }
    }

    fun seekTo(positionMs: Long) {
        if (player.mediaItemCount == 0) return
        val position = positionMs.coerceAtLeast(0L)
        player.seekTo(position)
        _state.update { it.copy(currentPosition = position) }
    }

    private fun updateState() {
        val duration = if (player.duration != C.TIME_UNSET) {
            player.duration
        } else {
            _state.value.currentSong?.duration ?: 0L
        }

        _state.update { current ->
            current.copy(
                currentIndex = player.currentMediaItemIndex
                    .takeIf { it != C.INDEX_UNSET }
                    ?: current.currentIndex,
                isPlaying = player.isPlaying,
                currentPosition = player.currentPosition.coerceAtLeast(0L),
                duration = duration.coerceAtLeast(0L)
            )
        }
    }

    private fun startProgressUpdates() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                updateState()
                delay(PROGRESS_INTERVAL_MS)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    private companion object {
        const val REPLAY_THRESHOLD_MS = 3_000L
        const val PROGRESS_INTERVAL_MS = 500L
    }
}

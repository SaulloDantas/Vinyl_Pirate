package com.example.vynil.core.playback

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.example.vynil.MainActivity
import com.example.vynil.core.widget.VynilWidgetActions
import com.example.vynil.core.widget.VynilWidgetActionsReceiver
import com.example.vynil.data.local.media.MediaStoreDataSource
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
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackController @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val mediaStoreDataSource: MediaStoreDataSource
) {
    private val player: ExoPlayer = ExoPlayer.Builder(context).build()

    val session: MediaSession = MediaSession.Builder(context, player)
        .setId(SESSION_ID)
        .setSessionActivity(
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null
    private var lastWidgetSignature: Any? = null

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

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                updateState()
            }

            override fun onPlayerError(error: PlaybackException) {
                stopProgressUpdates()
                if (player.hasNextMediaItem()) {
                    _state.update { it.copy(error = "Música inacessível ou corrompida. Avançando...") }
                    player.seekToNext()
                    player.prepare()
                    player.playWhenReady = true
                } else {
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            error = "Não foi possível reproduzir esta música."
                        )
                    }
                    refreshWidgetIfNeeded()
                }
            }
        })
    }

    fun play(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty()) return

        val index = startIndex.coerceIn(songs.indices)
        val mediaItems = songs.map { song -> song.toMediaItem() }

        player.setMediaItems(mediaItems, index, 0L)
        player.prepare()
        player.playWhenReady = true
        startPlaybackService()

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
        refreshWidgetIfNeeded()
    }

    fun togglePlayPause() {
        if (player.mediaItemCount == 0) {
            playFromWidget()
            return
        }
        player.playWhenReady = !player.playWhenReady
        if (player.playWhenReady) {
            startPlaybackService()
        }
        updateState()
    }

    fun skipNext() {
        if (player.mediaItemCount == 0) {
            playFromWidget()
            return
        }
        if (player.hasNextMediaItem()) {
            player.seekToNext()
        } else {
            player.seekTo(0L)
            player.playWhenReady = false
        }
        updateState()
    }

    fun skipPrevious() {
        if (player.mediaItemCount == 0) {
            playFromWidget()
            return
        }
        if (player.currentPosition > REPLAY_THRESHOLD_MS || !player.hasPreviousMediaItem()) {
            player.seekTo(0L)
        } else {
            player.seekToPrevious()
        }
        updateState()
    }

    fun seekTo(positionMs: Long) {
        if (player.mediaItemCount == 0) return
        val position = positionMs.coerceAtLeast(0L)
        player.seekTo(position)
        _state.update { it.copy(currentPosition = position) }
    }

    /** Atualiza a fila de reprodução após a exclusão de músicas do dispositivo. */
    fun refreshAfterSongsDeleted(deletedIds: Set<Long>) {
        if (deletedIds.isEmpty()) return
        val current = _state.value
        val remaining = current.songs.filterNot { it.id in deletedIds }
        val currentSongDeleted = current.currentSong?.id in deletedIds

        if (currentSongDeleted) {
            if (remaining.isEmpty()) {
                stopProgressUpdates()
                player.stop()
                player.clearMediaItems()
                _state.update {
                    it.copy(
                        songs = emptyList(),
                        currentIndex = 0,
                        isPlaying = false,
                        currentPosition = 0L,
                        duration = 0L
                    )
                }
            } else {
                val nextIndex = current.currentIndex.coerceIn(remaining.indices)
                play(remaining, nextIndex)
                return
            }
        } else if (current.songs.size != remaining.size) {
            val index = current.currentIndex.coerceIn(remaining.indices)
            val position = player.currentPosition.coerceAtLeast(0L)
            player.setMediaItems(remaining.map { it.toMediaItem() }, index, position)
            player.prepare()
            player.playWhenReady = current.isPlaying
            _state.update {
                it.copy(
                    songs = remaining,
                    currentIndex = index,
                    currentPosition = position
                )
            }
        }

        updateState()
        refreshWidgetIfNeeded()
    }

    private fun playFromWidget() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        scope.launch {
            val songs = withContext(Dispatchers.IO) { mediaStoreDataSource.getLocalSongs() }
                .map { audio ->
                    Song(
                        id = audio.id,
                        title = audio.title,
                        artist = audio.artist,
                        album = audio.album,
                        duration = audio.duration,
                        uri = audio.uri,
                        artworkUri = audio.artworkUri
                    )
                }
            if (songs.isNotEmpty()) {
                play(songs, 0)
            }
        }
    }

    private fun startPlaybackService() {
        ContextCompat.startForegroundService(
            context,
            Intent(context, VynilPlaybackService::class.java)
        )
    }

    private fun Song.toMediaItem(): MediaItem {
        return MediaItem.Builder()
            .setUri(uri)
            .setMediaId(id.toString())
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(artworkUri?.toUri())
                    .build()
            )
            .build()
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
        refreshWidgetIfNeeded()
    }

    private fun refreshWidgetIfNeeded() {
        val current = _state.value
        val signature = Triple(current.currentSong?.id, current.isPlaying, current.error)
        if (signature == lastWidgetSignature) return

        lastWidgetSignature = signature
        context.sendBroadcast(
            Intent(context, VynilWidgetActionsReceiver::class.java)
                .setAction(VynilWidgetActions.ACTION_UPDATE)
        )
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
        const val SESSION_ID = "vynil_playback_session"
        const val REPLAY_THRESHOLD_MS = 3_000L
        const val PROGRESS_INTERVAL_MS = 500L
    }
}

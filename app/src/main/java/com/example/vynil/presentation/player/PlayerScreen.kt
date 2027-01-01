package com.example.vynil.presentation.player

import android.content.res.Configuration
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vynil.core.designsystem.theme.VynilTheme
import com.example.vynil.core.designsystem.theme.VinylDisc
import com.example.vynil.core.designsystem.theme.VinylGroove
import com.example.vynil.presentation.common.ScreenStateContent
import com.example.vynil.presentation.common.ScreenStateKind
import com.example.vynil.domain.model.Song
import com.example.vynil.presentation.components.HeaderComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@Composable
fun PlayerRoute(
    onBackClick: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PlayerScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onTogglePlayPause = viewModel::onTogglePlayPause,
        onSkipNext = viewModel::onSkipNext,
        onSkipPrevious = viewModel::onSkipPrevious,
        onSeekTo = viewModel::onSeekTo
    )
}

@Composable
fun PlayerScreen(
    uiState: PlayerUiState,
    onBackClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit
) {
    val song = uiState.song

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HeaderComponent(
            title = "Tocando agora",
            onBack = onBackClick
        )

        if (song == null) {
            ScreenStateContent(
                kind = ScreenStateKind.Empty,
                icon = Icons.Default.MusicNote,
                title = "Nenhuma música em reprodução.",
                description = "Escolha uma música na sua biblioteca para começar.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
            return
        }

        Spacer(modifier = Modifier.height(24.dp))

        AlbumArtwork(
            artworkUri = song.artworkUri,
            modifier = Modifier
                .sizeIn(maxWidth = 320.dp, maxHeight = 320.dp)
                .fillMaxWidth(0.78f)
                .aspectRatio(1f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = song.artist,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = song.album,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        var isSeeking by remember { mutableStateOf(false) }
        var seekPosition by remember { mutableStateOf(0L) }
        val maxDuration = uiState.duration.coerceAtLeast(1L)
        val displayedPosition = if (isSeeking) seekPosition else uiState.currentPosition

        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = displayedPosition.toFloat().coerceIn(0f, maxDuration.toFloat()),
                onValueChange = { value ->
                    isSeeking = true
                    seekPosition = value.toLong()
                },
                onValueChangeFinished = {
                    onSeekTo(seekPosition)
                    isSeeking = false
                },
                valueRange = 0f..maxDuration.toFloat(),
                modifier = Modifier.semantics { contentDescription = "Progresso da música" }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(displayedPosition),
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = formatDuration(uiState.duration),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = onSkipPrevious) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Música anterior",
                    modifier = Modifier.size(36.dp)
                )
            }

            FloatingActionButton(
                onClick = onTogglePlayPause,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                AnimatedContent(
                    targetState = uiState.isPlaying,
                    transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.9f)) },
                    label = "playerPlayPause"
                ) { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (playing) "Pausar" else "Reproduzir",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            IconButton(onClick = onSkipNext) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Próxima música",
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
private fun AlbumArtwork(
    artworkUri: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var artwork by remember(artworkUri) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(artworkUri) {
        artwork = artworkUri?.let { uri ->
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri.toUri())?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    Box(
        modifier = modifier.semantics {
            contentDescription = if (artworkUri.isNullOrBlank()) {
                "Arte ilustrativa de vinil"
            } else {
                "Capa do álbum"
            }
        },
        contentAlignment = Alignment.Center
    ) {
        val bitmap = artwork
        if (bitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            VinylPlaceholder(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun VinylPlaceholder(modifier: Modifier = Modifier) {
    val labelColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.clip(CircleShape)) {
        val radius = size.minDimension / 2f

        drawCircle(color = VinylDisc, radius = radius)
        for (groove in 1..6) {
            drawCircle(
                color = VinylGroove,
                radius = radius * (0.36f + groove * 0.09f),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        drawCircle(color = labelColor, radius = radius * 0.3f)
        drawCircle(color = VinylDisc, radius = radius * 0.06f)
    }
}

internal fun formatDuration(durationMs: Long): String {
    val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(durationMs.coerceAtLeast(0L))
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

@Preview(showBackground = true)
@Composable
fun PlayerScreenPreview() {
    VynilTheme {
        PlayerScreen(
            uiState = PlayerUiState(
                song = Song(
                    id = 1L,
                    title = "Starless",
                    artist = "King Crimson",
                    album = "Red",
                    duration = 742_000L,
                    uri = "content://media/external/audio/media/1",
                    artworkUri = null
                ),
                isPlaying = true,
                currentPosition = 215_000L,
                duration = 742_000L
            ),
            onBackClick = {},
            onTogglePlayPause = {},
            onSkipNext = {},
            onSkipPrevious = {},
            onSeekTo = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PlayerScreenPreviewDark() {
    VynilTheme(darkTheme = true) {
        PlayerScreen(
            uiState = PlayerUiState(
                song = Song(
                    id = 1L,
                    title = "Starless",
                    artist = "King Crimson",
                    album = "Red",
                    duration = 742_000L,
                    uri = "content://media/external/audio/media/1",
                    artworkUri = null
                ),
                isPlaying = true,
                currentPosition = 215_000L,
                duration = 742_000L
            ),
            onBackClick = {},
            onTogglePlayPause = {},
            onSkipNext = {},
            onSkipPrevious = {},
            onSeekTo = {}
        )
    }
}

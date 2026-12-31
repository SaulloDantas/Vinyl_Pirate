package com.example.vynil.presentation.home

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vynil.core.designsystem.components.buttons.ButtonComponent
import com.example.vynil.core.designsystem.components.buttons.SecondaryButtonComponent
import com.example.vynil.core.designsystem.components.fields.VynilInputField
import com.example.vynil.core.designsystem.theme.VynilTheme
import com.example.vynil.presentation.common.MiniPlayerCard
import com.example.vynil.presentation.common.SongListItem
import com.example.vynil.presentation.common.ScreenStateContent
import com.example.vynil.presentation.common.ScreenStateKind
import com.example.vynil.domain.model.Playlist
import com.example.vynil.domain.model.Song
import java.util.concurrent.TimeUnit

@Composable
fun HomeRoute(
    onNavigateToLibrary: () -> Unit,
    onNavigateToPlayer: () -> Unit,
    onNavigateToAllSongs: () -> Unit = {},
    onOpenPlaylist: (Long) -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) viewModel.loadData()
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.loadData()
        }
    }

    HomeScreen(
        uiState = uiState,
        hasPermission = hasPermission,
        onRequestPermission = { permissionLauncher.launch(permission) },
        onNavigateToLibrary = onNavigateToLibrary,
        onNavigateToPlayer = onNavigateToPlayer,
        onNavigateToAllSongs = onNavigateToAllSongs,
        onOpenPlaylist = onOpenPlaylist,
        onNavigateToSettings = onNavigateToSettings,
        onSongClick = { song -> viewModel.onPlaySong(song) },
        onTogglePlayPause = { viewModel.onTogglePlayPause() },
        onOpenCreatePlaylist = { viewModel.openCreatePlaylistDialog() },
        onCloseCreatePlaylist = { viewModel.closeCreatePlaylistDialog() },
        onNewPlaylistNameChange = { viewModel.onNewPlaylistNameChanged(it) },
        onNewPlaylistDescChange = { viewModel.onNewPlaylistDescriptionChanged(it) },
        onCreatePlaylistSubmit = { viewModel.onCreatePlaylist() }
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToPlayer: () -> Unit,
    onNavigateToAllSongs: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onNavigateToSettings: () -> Unit,
    onSongClick: (Song) -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenCreatePlaylist: () -> Unit,
    onCloseCreatePlaylist: () -> Unit,
    onNewPlaylistNameChange: (String) -> Unit,
    onNewPlaylistDescChange: (String) -> Unit,
    onCreatePlaylistSubmit: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                ) {
            // Header
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Vinyl Pirate",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Sua música local no seu estilo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!hasPermission) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Permissão necessária para listar suas músicas locais.")
                    Spacer(modifier = Modifier.height(12.dp))
                    ButtonComponent(
                        text = "Conceder Permissão",
                        onClick = onRequestPermission,
                        fillWidth = false
                    )
                }
            } else if (uiState.isLoading) {
                ScreenStateContent(
                    kind = ScreenStateKind.Loading,
                    title = "Carregando músicas",
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                uiState.error?.let { error ->
                    ScreenStateContent(
                        kind = ScreenStateKind.Error,
                        title = error,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    // Seção: Minhas Playlists
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Minhas Playlists",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable { onNavigateToLibrary() }
                                )

                                TextButton(onClick = onOpenCreatePlaylist) {
                                    Text(
                                        text = "+ Nova",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Card de adicionar nova playlist
                                item {
                                    AddPlaylistCard(onClick = onOpenCreatePlaylist)
                                }

                                items(uiState.playlists, key = { it.id }) { playlist ->
                                    PlaylistCard(
                                        playlist = playlist,
                                        onClick = { onOpenPlaylist(playlist.id) }
                                    )
                                }
                            }
                        }
                    }

                    // Seção: Músicas recentes
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Músicas recentes",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(onClick = onNavigateToAllSongs) {
                                Text(
                                    text = "Ver todas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (uiState.recentSongs.isEmpty()) {
                        item {
                            ScreenStateContent(
                                kind = ScreenStateKind.Empty,
                                icon = Icons.Default.MusicNote,
                                title = "Nenhuma música encontrada no dispositivo.",
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    } else {
                        items(uiState.recentSongs, key = { it.id }) { song ->
                            SongRowItem(
                                song = song,
                                isPlayingThisSong = uiState.currentSong?.id == song.id && uiState.isPlaying,
                                onClick = { onSongClick(song) }
                            )
                        }
                    }
                }
            }
            }

            if (uiState.currentSong != null) {
                MiniPlayerCard(
                    song = uiState.currentSong,
                    isPlaying = uiState.isPlaying,
                    onTogglePlayPause = onTogglePlayPause,
                    onOpenPlayer = onNavigateToPlayer,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        // Diálogo para criar playlist
        if (uiState.showCreatePlaylistDialog) {
            CreatePlaylistDialog(
                nameValue = uiState.newPlaylistName,
                descValue = uiState.newPlaylistDescription,
                onNameChange = onNewPlaylistNameChange,
                onDescChange = onNewPlaylistDescChange,
                onDismiss = onCloseCreatePlaylist,
                onSubmit = onCreatePlaylistSubmit
            )
        }
        }
    }
}

@Composable
private fun AddPlaylistCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(width = 140.dp, height = 120.dp)
            .clickable(role = Role.Button) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Criar Playlist",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PlaylistCard(playlist: Playlist, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(width = 140.dp, height = 120.dp)
            .clickable(role = Role.Button) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )

            Column {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = playlist.description ?: "Playlist criada",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SongRowItem(
    song: Song,
    isPlayingThisSong: Boolean,
    onClick: () -> Unit
) {
    SongListItem(
        title = song.title,
        subtitle = "${song.artist} • ${song.album}",
        isPlaying = isPlayingThisSong,
        onClick = onClick,
        leading = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = if (isPlayingThisSong) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        trailing = {
            Text(
                text = formatDuration(song.duration),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )
}

@Composable
private fun CreatePlaylistDialog(
    nameValue: String,
    descValue: String,
    onNameChange: (String) -> Unit,
    onDescChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Criar Nova Playlist",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VynilInputField(
                    label = "Nome da Playlist",
                    value = nameValue,
                    onValueChange = onNameChange,
                    placeholder = "Ex: Rock Clássico, Treino...",
                    icon = Icons.AutoMirrored.Filled.QueueMusic
                )

                VynilInputField(
                    label = "Descrição (opcional)",
                    value = descValue,
                    onValueChange = onDescChange,
                    placeholder = "Ex: Minhas faixas favoritas para correr",
                    icon = Icons.Default.MusicNote,
                    optional = true
                )
            }
        },
        confirmButton = {
            ButtonComponent(
                text = "Criar Playlist",
                onClick = onSubmit,
                enabled = nameValue.isNotBlank(),
                fillWidth = false
            )
        },
        dismissButton = {
            SecondaryButtonComponent(
                text = "Cancelar",
                onClick = onDismiss,
                fillWidth = false
            )
        }
    )
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(durationMs.coerceAtLeast(0L))
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    VynilTheme {
        HomeScreen(
            uiState = HomeUiState(
                playlists = listOf(
                    Playlist(
                        id = 1L,
                        name = "Favoritas",
                        description = "Minhas músicas preferidas",
                        artworkUri = null,
                        songCount = 15
                    ),
                    Playlist(
                        id = 2L,
                        name = "Rock Clássico",
                        description = "Grandes sucessos",
                        artworkUri = null,
                        songCount = 30
                    )
                ),
                recentSongs = listOf(
                    Song(
                        id = 1L,
                        title = "Bohemian Rhapsody",
                        artist = "Queen",
                        album = "A Night at the Opera",
                        duration = 354000L,
                        uri = "",
                        artworkUri = null
                    ),
                    Song(
                        id = 2L,
                        title = "Hotel California",
                        artist = "Eagles",
                        album = "Hotel California",
                        duration = 391000L,
                        uri = "",
                        artworkUri = null
                    )
                ),
                currentSong = Song(
                    id = 1L,
                    title = "Bohemian Rhapsody",
                    artist = "Queen",
                    album = "A Night at the Opera",
                    duration = 354000L,
                    uri = "",
                    artworkUri = null
                ),
                isPlaying = true
            ),
            hasPermission = true,
            onRequestPermission = {},
            onNavigateToLibrary = {},
            onNavigateToPlayer = {},
            onNavigateToAllSongs = {},
            onOpenPlaylist = {},
            onNavigateToSettings = {},
            onSongClick = {},
            onTogglePlayPause = {},
            onOpenCreatePlaylist = {},
            onCloseCreatePlaylist = {},
            onNewPlaylistNameChange = {},
            onNewPlaylistDescChange = {},
            onCreatePlaylistSubmit = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CreatePlaylistDialogPreview() {
    VynilTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            CreatePlaylistDialog(
                nameValue = "Minha Playlist",
                descValue = "Minhas faixas favoritas",
                onNameChange = {},
                onDescChange = {},
                onDismiss = {},
                onSubmit = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenPreviewDark() {
    VynilTheme(darkTheme = true) {
        HomeScreen(
            uiState = HomeUiState(
                playlists = listOf(
                    Playlist(
                        id = 1L,
                        name = "Favoritas",
                        description = "Minhas músicas preferidas",
                        artworkUri = null,
                        songCount = 15
                    ),
                    Playlist(
                        id = 2L,
                        name = "Rock Clássico",
                        description = "Grandes sucessos",
                        artworkUri = null,
                        songCount = 30
                    )
                ),
                recentSongs = listOf(
                    Song(
                        id = 1L,
                        title = "Bohemian Rhapsody",
                        artist = "Queen",
                        album = "A Night at the Opera",
                        duration = 354000L,
                        uri = "",
                        artworkUri = null
                    ),
                    Song(
                        id = 2L,
                        title = "Hotel California",
                        artist = "Eagles",
                        album = "Hotel California",
                        duration = 391000L,
                        uri = "",
                        artworkUri = null
                    )
                ),
                currentSong = Song(
                    id = 1L,
                    title = "Bohemian Rhapsody",
                    artist = "Queen",
                    album = "A Night at the Opera",
                    duration = 354000L,
                    uri = "",
                    artworkUri = null
                ),
                isPlaying = true
            ),
            hasPermission = true,
            onRequestPermission = {},
            onNavigateToLibrary = {},
            onNavigateToPlayer = {},
            onNavigateToAllSongs = {},
            onOpenPlaylist = {},
            onNavigateToSettings = {},
            onSongClick = {},
            onTogglePlayPause = {},
            onOpenCreatePlaylist = {},
            onCloseCreatePlaylist = {},
            onNewPlaylistNameChange = {},
            onNewPlaylistDescChange = {},
            onCreatePlaylistSubmit = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CreatePlaylistDialogPreviewDark() {
    VynilTheme(darkTheme = true) {
        Box(modifier = Modifier.fillMaxSize()) {
            CreatePlaylistDialog(
                nameValue = "Minha Playlist",
                descValue = "Minhas faixas favoritas",
                onNameChange = {},
                onDescChange = {},
                onDismiss = {},
                onSubmit = {}
            )
        }
    }
}

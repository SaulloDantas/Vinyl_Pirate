package com.example.vynil.presentation.songs

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.vynil.core.designsystem.theme.VynilTheme
import com.example.vynil.core.designsystem.components.buttons.ButtonComponent
import com.example.vynil.core.designsystem.components.buttons.SecondaryButtonComponent
import com.example.vynil.core.designsystem.components.fields.VynilInputField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vynil.domain.model.Song
import com.example.vynil.presentation.common.MiniPlayerCard
import com.example.vynil.presentation.common.FeedbackSnackbar
import com.example.vynil.presentation.common.ScreenStateContent
import com.example.vynil.presentation.common.ScreenStateKind
import com.example.vynil.presentation.common.SongListItem
import java.util.concurrent.TimeUnit

@Composable
fun AllSongsRoute(
    onOpenPlayer: () -> Unit,
    viewModel: AllSongsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val permission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) viewModel.loadSongs()
    }

    val deleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.onSongsDeleted()
        } else {
            viewModel.cancelDelete()
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) viewModel.loadSongs()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) viewModel.loadSongs()
    }

    AllSongsScreen(
        uiState = uiState,
        hasPermission = hasPermission,
        onRequestPermission = { permissionLauncher.launch(permission) },
        onQueryChanged = viewModel::onQueryChanged,
        onSongClick = viewModel::onSongSelected,
        onTogglePlayPause = viewModel::onTogglePlayPause,
        onOpenPlayer = onOpenPlayer,
        onAddToPlaylistClick = viewModel::openAddToPlaylistDialog,
        onCloseAddToPlaylistDialog = viewModel::closeAddToPlaylistDialog,
        onToggleSongInPlaylist = viewModel::toggleSongInPlaylist,
        onOpenCreatePlaylistDialog = viewModel::openCreatePlaylistDialog,
        onCloseCreatePlaylistDialog = viewModel::closeCreatePlaylistDialog,
        onNewPlaylistNameChanged = viewModel::onNewPlaylistNameChanged,
        onCreatePlaylistAndAddSong = viewModel::createPlaylistAndAddSong,
        onRequestDeleteSong = { song ->
            val pendingIntent = viewModel.requestDeleteSong(song)
            if (pendingIntent != null) {
                deleteLauncher.launch(IntentSenderRequest.Builder(pendingIntent).build())
            }
        },
        onConfirmLegacyDelete = viewModel::confirmLegacyDelete,
        onCancelDelete = viewModel::cancelDelete,
        onFeedbackShown = viewModel::dismissFeedback
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllSongsScreen(
    uiState: AllSongsUiState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onQueryChanged: (String) -> Unit,
    onSongClick: (Song) -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenPlayer: () -> Unit,
    onAddToPlaylistClick: (Song) -> Unit,
    onCloseAddToPlaylistDialog: () -> Unit,
    onToggleSongInPlaylist: (Long) -> Unit,
    onOpenCreatePlaylistDialog: () -> Unit,
    onCloseCreatePlaylistDialog: () -> Unit,
    onNewPlaylistNameChanged: (String) -> Unit,
    onCreatePlaylistAndAddSong: () -> Unit,
    onRequestDeleteSong: (Song) -> Unit,
    onConfirmLegacyDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onFeedbackShown: () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Todas as músicas", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${uiState.songs.size} músicas no dispositivo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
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
                    return@Column
                }

                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = onQueryChanged,
                    label = { Text("Buscar música, artista ou álbum") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                when {
                    uiState.isLoading -> {
                        ScreenStateContent(
                            kind = ScreenStateKind.Loading,
                            title = "Carregando músicas",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    uiState.error != null -> {
                        ScreenStateContent(
                            kind = ScreenStateKind.Error,
                            title = uiState.error,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    uiState.filteredSongs.isEmpty() -> {
                        ScreenStateContent(
                            kind = ScreenStateKind.Empty,
                            icon = Icons.Default.MusicNote,
                            title = if (uiState.query.isBlank()) {
                                "Nenhuma música encontrada"
                            } else {
                                "Nenhum resultado para a busca"
                            },
                            description = if (uiState.query.isBlank()) {
                                "As músicas do seu dispositivo aparecerão aqui."
                            } else {
                                "Tente outro termo para encontrar sua música."
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp, top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(uiState.filteredSongs, key = { it.id }) { song ->
                                val isCurrentPlaying =
                                    uiState.currentSong?.id == song.id && uiState.isPlaying
                                AllSongRow(
                                    song = song,
                                    isPlaying = isCurrentPlaying,
                                    onClick = { onSongClick(song) },
                                    onAddToPlaylist = { onAddToPlaylistClick(song) },
                                    onDeleteFromDevice = { onRequestDeleteSong(song) }
                                )
                            }
                        }
                    }
                }

                if (uiState.currentSong != null) {
                    MiniPlayerCard(
                        song = uiState.currentSong,
                        isPlaying = uiState.isPlaying,
                        onTogglePlayPause = onTogglePlayPause,
                        onOpenPlayer = onOpenPlayer,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
        FeedbackSnackbar(
            message = uiState.feedbackMessage,
            onMessageShown = onFeedbackShown,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    horizontal = 16.dp,
                    vertical = if (uiState.currentSong != null) 88.dp else 8.dp
                )
        )
    }

    uiState.addToPlaylistSong?.let { song ->
        AddToPlaylistDialog(
            song = song,
            playlists = uiState.playlists,
            membership = uiState.playlistMembership,
            onTogglePlaylist = onToggleSongInPlaylist,
            onCreatePlaylist = onOpenCreatePlaylistDialog,
            onDismiss = onCloseAddToPlaylistDialog
        )
    }

    if (uiState.showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            name = uiState.newPlaylistName,
            onNameChange = onNewPlaylistNameChanged,
            onDismiss = onCloseCreatePlaylistDialog,
            onConfirm = onCreatePlaylistAndAddSong
        )
    }

    if (uiState.showLegacyDeleteDialog) {
        AlertDialog(
            onDismissRequest = onCancelDelete,
            title = { Text("Excluir música do dispositivo?") },
            text = {
                Text(
                    "\"${uiState.pendingDeleteSong?.title}\" será apagada permanentemente do celular e removida das playlists."
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmLegacyDelete) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelDelete) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun AllSongRow(
    song: Song,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDeleteFromDevice: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    SongListItem(
        title = song.title,
        subtitle = "${song.artist} • ${song.album}",
        isPlaying = isPlaying,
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
                    tint = if (isPlaying) MaterialTheme.colorScheme.primary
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
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opções da música"
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Adicionar à playlist") },
                        leadingIcon = {
                            Icon(
                                Icons.AutoMirrored.Filled.PlaylistAdd,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onAddToPlaylist()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Excluir do celular") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDeleteFromDevice()
                        }
                    )
                }
            }
        }
    )
}

@Composable
private fun AddToPlaylistDialog(
    song: Song,
    playlists: List<com.example.vynil.domain.model.Playlist>,
    membership: Map<Long, Boolean>,
    onTogglePlaylist: (Long) -> Unit,
    onCreatePlaylist: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar \"${song.title}\" à playlist") },
        text = {
            Column {
                if (playlists.isEmpty()) {
                    Text(
                        text = "Você ainda não criou playlists.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                        items(playlists, key = { it.id }) { playlist ->
                            val checked = membership[playlist.id] == true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button) { onTogglePlaylist(playlist.id) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onTogglePlaylist(playlist.id) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = playlist.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${playlist.songCount} músicas",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onCreatePlaylist) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Criar nova playlist")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Concluir") } }
    )
}

@Composable
private fun CreatePlaylistDialog(
    name: String,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Nova playlist",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            VynilInputField(
                label = "Nome da Playlist",
                value = name,
                onValueChange = onNameChange,
                placeholder = "Ex: Rock Clássico, Treino...",
                icon = Icons.Default.MusicNote
            )
        },
        confirmButton = {
            ButtonComponent(
                text = "Criar",
                onClick = onConfirm,
                enabled = name.isNotBlank(),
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
    val safe = durationMs.coerceAtLeast(0L)
    return "%d:%02d".format(
        TimeUnit.MILLISECONDS.toMinutes(safe),
        TimeUnit.MILLISECONDS.toSeconds(safe) % 60
    )
}

@Preview(showBackground = true)
@Composable
fun AllSongsScreenPreview() {
    VynilTheme {
        AllSongsScreen(
            uiState = AllSongsUiState(
                songs = listOf(
                    Song(
                        id = 1L,
                        title = "Bohemian Rhapsody",
                        artist = "Queen",
                        album = "A Night at the Opera",
                        duration = 354_000L,
                        uri = "content://media/external/audio/media/1",
                        artworkUri = null
                    ),
                    Song(
                        id = 2L,
                        title = "Imagine",
                        artist = "John Lennon",
                        album = "Imagine",
                        duration = 183_000L,
                        uri = "content://media/external/audio/media/2",
                        artworkUri = null
                    )
                ),
                currentSong = Song(
                    id = 1L,
                    title = "Bohemian Rhapsody",
                    artist = "Queen",
                    album = "A Night at the Opera",
                    duration = 354_000L,
                    uri = "content://media/external/audio/media/1",
                    artworkUri = null
                ),
                isPlaying = true
            ),
            hasPermission = true,
            onRequestPermission = {},
            onQueryChanged = {},
            onSongClick = {},
            onTogglePlayPause = {},
            onOpenPlayer = {},
            onAddToPlaylistClick = {},
            onCloseAddToPlaylistDialog = {},
            onToggleSongInPlaylist = {},
            onOpenCreatePlaylistDialog = {},
            onCloseCreatePlaylistDialog = {},
            onNewPlaylistNameChanged = {},
            onCreatePlaylistAndAddSong = {},
            onRequestDeleteSong = {},
            onConfirmLegacyDelete = {},
            onCancelDelete = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AllSongsScreenPreviewDark() {
    VynilTheme(darkTheme = true) {
        AllSongsScreen(
            uiState = AllSongsUiState(
                songs = listOf(
                    Song(
                        id = 1L,
                        title = "Bohemian Rhapsody",
                        artist = "Queen",
                        album = "A Night at the Opera",
                        duration = 354_000L,
                        uri = "content://media/external/audio/media/1",
                        artworkUri = null
                    ),
                    Song(
                        id = 2L,
                        title = "Imagine",
                        artist = "John Lennon",
                        album = "Imagine",
                        duration = 183_000L,
                        uri = "content://media/external/audio/media/2",
                        artworkUri = null
                    )
                ),
                currentSong = Song(
                    id = 1L,
                    title = "Bohemian Rhapsody",
                    artist = "Queen",
                    album = "A Night at the Opera",
                    duration = 354_000L,
                    uri = "content://media/external/audio/media/1",
                    artworkUri = null
                ),
                isPlaying = true
            ),
            hasPermission = true,
            onRequestPermission = {},
            onQueryChanged = {},
            onSongClick = {},
            onTogglePlayPause = {},
            onOpenPlayer = {},
            onAddToPlaylistClick = {},
            onCloseAddToPlaylistDialog = {},
            onToggleSongInPlaylist = {},
            onOpenCreatePlaylistDialog = {},
            onCloseCreatePlaylistDialog = {},
            onNewPlaylistNameChanged = {},
            onCreatePlaylistAndAddSong = {},
            onRequestDeleteSong = {},
            onConfirmLegacyDelete = {},
            onCancelDelete = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddToPlaylistDialogPreview() {
    VynilTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            AddToPlaylistDialog(
                song = Song(
                    id = 1L,
                    title = "Bohemian Rhapsody",
                    artist = "Queen",
                    album = "A Night at the Opera",
                    duration = 354_000L,
                    uri = "content://media/external/audio/media/1",
                    artworkUri = null
                ),
                playlists = listOf(
                    com.example.vynil.domain.model.Playlist(
                        id = 1L,
                        name = "Favoritas",
                        description = "Minhas músicas preferidas",
                        artworkUri = null,
                        songCount = 15
                    ),
                    com.example.vynil.domain.model.Playlist(
                        id = 2L,
                        name = "Rock Clássico",
                        description = "Os melhores do rock",
                        artworkUri = null,
                        songCount = 8
                    )
                ),
                membership = mapOf(1L to true, 2L to false),
                onTogglePlaylist = {},
                onCreatePlaylist = {},
                onDismiss = {}
            )
        }
    }
}
@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AddToPlaylistDialogPreviewDark() {
    VynilTheme(darkTheme = true) {
        Box(modifier = Modifier.fillMaxSize()) {
            AddToPlaylistDialog(
                song = Song(
                    id = 1L,
                    title = "Bohemian Rhapsody",
                    artist = "Queen",
                    album = "A Night at the Opera",
                    duration = 354_000L,
                    uri = "content://media/external/audio/media/1",
                    artworkUri = null
                ),
                playlists = listOf(
                    com.example.vynil.domain.model.Playlist(
                        id = 1L,
                        name = "Favoritas",
                        description = "Minhas músicas preferidas",
                        artworkUri = null,
                        songCount = 15
                    ),
                    com.example.vynil.domain.model.Playlist(
                        id = 2L,
                        name = "Rock Clássico",
                        description = "Os melhores do rock",
                        artworkUri = null,
                        songCount = 8
                    )
                ),
                membership = mapOf(1L to true, 2L to false),
                onTogglePlaylist = {},
                onCreatePlaylist = {},
                onDismiss = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreatePlaylistDialogPreview() {
    VynilTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            CreatePlaylistDialog(
                name = "Minha Playlist",
                onNameChange = {},
                onDismiss = {},
                onConfirm = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CreatePlaylistDialogPreviewDark() {
    VynilTheme(darkTheme = true) {
        Box(modifier = Modifier.fillMaxSize()) {
            CreatePlaylistDialog(
                name = "Minha Playlist",
                onNameChange = {},
                onDismiss = {},
                onConfirm = {}
            )
        }
    }
}

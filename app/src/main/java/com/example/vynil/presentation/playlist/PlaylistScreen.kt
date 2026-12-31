package com.example.vynil.presentation.playlist

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.res.Configuration
import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.vynil.core.designsystem.theme.VynilTheme
import com.example.vynil.core.designsystem.theme.VinylDisc
import com.example.vynil.core.designsystem.theme.VinylGroove
import com.example.vynil.core.designsystem.components.buttons.ButtonComponent
import com.example.vynil.core.designsystem.components.buttons.SecondaryButtonComponent
import com.example.vynil.core.designsystem.components.fields.VynilInputField
import com.example.vynil.presentation.common.FeedbackSnackbar
import com.example.vynil.presentation.common.ScreenStateContent
import com.example.vynil.presentation.common.ScreenStateKind
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.vynil.core.widget.VynilHomeWidgetProvider
import com.example.vynil.domain.model.Song
import com.example.vynil.presentation.common.SongListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@Composable
fun PlaylistRoute(
    playlistId: Long? = null,
    onBackClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    onOpenPlayer: () -> Unit = onSongClick@{},
    onPlaylistDeleted: () -> Unit = {},
    viewModel: PlaylistViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    val permission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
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
        if (granted) {
            viewModel.loadPlaylist(playlistId)
        }
    }

    val deleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            viewModel.onSongsDeleted()
        } else {
            viewModel.cancelDelete()
        }
    }

    LaunchedEffect(playlistId) {
        viewModel.loadPlaylist(playlistId)
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.loadPlaylist(playlistId)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            viewModel.loadPlaylist(playlistId)
        }
    }

    val onRequestPinWidget = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pinned = AppWidgetManager.getInstance(context).requestPinAppWidget(
                ComponentName(context, VynilHomeWidgetProvider::class.java),
                null,
                null
            )
            if (!pinned) {
                Toast.makeText(
                    context,
                    "Não foi possível adicionar o widget à tela inicial.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(
                context,
                "Widget disponível a partir do Android 8.0.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    PlaylistScreen(
        uiState = uiState,
        hasPermission = hasPermission,
        onBackClick = onBackClick,
        onRequestPermission = { permissionLauncher.launch(permission) },
        onRequestPinWidget = onRequestPinWidget,
        onPlayAllClick = { viewModel.playAll() },
        onTogglePlayPause = { viewModel.onTogglePlayPause() },
        onSongClick = { song ->
            viewModel.onSongSelected(song)
            onSongClick(song)
        },
        onOpenPlayer = onOpenPlayer,
        onEditPlaylistClick = viewModel::openEditPlaylistDialog,
        onDeletePlaylistClick = viewModel::openDeletePlaylistDialog,
        onAddSongsClick = viewModel::openAddSongsDialog,
        onAddSongToPlaylist = viewModel::addSongToPlaylist,
        onRemoveSongFromPlaylist = viewModel::removeSongFromPlaylist,
        onCloseEditDialog = viewModel::closeEditPlaylistDialog,
        onEditedNameChange = viewModel::onEditedPlaylistNameChanged,
        onEditedDescriptionChange = viewModel::onEditedPlaylistDescriptionChanged,
        onSaveEdits = viewModel::savePlaylistEdits,
        onCloseAddSongsDialog = viewModel::closeAddSongsDialog,
        onCloseDeleteDialog = viewModel::closeDeletePlaylistDialog,
        onConfirmDeletePlaylist = { viewModel.deletePlaylist(onPlaylistDeleted) },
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

@Composable
fun PlaylistScreen(
    uiState: PlaylistUiState,
    hasPermission: Boolean,
    onBackClick: () -> Unit,
    onRequestPermission: () -> Unit,
    onRequestPinWidget: () -> Unit,
    onPlayAllClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSongClick: (Song) -> Unit,
    onOpenPlayer: () -> Unit,
    onEditPlaylistClick: () -> Unit,
    onDeletePlaylistClick: () -> Unit,
    onAddSongsClick: () -> Unit,
    onAddSongToPlaylist: (Long) -> Unit,
    onRemoveSongFromPlaylist: (Long) -> Unit,
    onCloseEditDialog: () -> Unit,
    onEditedNameChange: (String) -> Unit,
    onEditedDescriptionChange: (String) -> Unit,
    onSaveEdits: () -> Unit,
    onCloseAddSongsDialog: () -> Unit,
    onCloseDeleteDialog: () -> Unit,
    onConfirmDeletePlaylist: () -> Unit,
    onRequestDeleteSong: (Song) -> Unit,
    onConfirmLegacyDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onFeedbackShown: () -> Unit = {}
) {
    val isCustomPlaylist = uiState.playlistId != null

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
            // Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar"
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCustomPlaylist) {
                        IconButton(onClick = onAddSongsClick) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Adicionar músicas",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    var menuExpanded by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Mais opções"
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            if (isCustomPlaylist) {
                                DropdownMenuItem(
                                    text = { Text("Editar playlist") },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onEditPlaylistClick()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Adicionar widget à tela inicial") },
                                leadingIcon = { Icon(Icons.Default.Widgets, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onRequestPinWidget()
                                }
                            )
                            if (isCustomPlaylist) {
                                DropdownMenuItem(
                                    text = { Text("Excluir playlist", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onDeletePlaylistClick()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (!hasPermission) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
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
            } else {
                when {
                    uiState.isLoading -> {
                        ScreenStateContent(
                            kind = ScreenStateKind.Loading,
                            title = "Carregando músicas",
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    uiState.error != null -> {
                        ScreenStateContent(
                            kind = ScreenStateKind.Error,
                            title = uiState.error,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    uiState.songs.isEmpty() -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                HeaderSection(
                                    uiState = uiState,
                                    onPlayAllClick = onPlayAllClick
                                )
                            }
                            item {
                                ScreenStateContent(
                                    kind = ScreenStateKind.Empty,
                                    icon = Icons.Default.MusicNote,
                                    title = if (isCustomPlaylist) {
                                        "Esta playlist ainda não tem músicas."
                                    } else {
                                        "Nenhuma música encontrada."
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (isCustomPlaylist) {
                                item {
                                    ButtonComponent(
                                        text = "Adicionar músicas",
                                        onClick = onAddSongsClick,
                                        fillWidth = false
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        val totalDuration = uiState.songs.sumOf { it.duration }
                        val firstSongWithArtwork = uiState.songs
                            .firstOrNull { !it.artworkUri.isNullOrBlank() }?.artworkUri

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                HeaderSection(
                                    uiState = uiState,
                                    onPlayAllClick = onPlayAllClick,
                                    artworkUri = firstSongWithArtwork,
                                    totalDuration = totalDuration
                                )
                            }

                            itemsIndexed(
                                items = uiState.songs,
                                key = { _, song -> song.id }
                            ) { index, song ->
                                val isCurrentPlaying =
                                    uiState.currentSong?.id == song.id && uiState.isPlaying
                                SpotifySongRowItem(
                                    index = index + 1,
                                    song = song,
                                    isPlaying = isCurrentPlaying,
                                    onClick = { onSongClick(song) },
                                    menuItems = buildList {
                                        if (isCustomPlaylist) {
                                            add(
                                                SongMenuItem(
                                                    label = "Remover da playlist",
                                                    onClick = { onRemoveSongFromPlaylist(song.id) }
                                                )
                                            )
                                        }
                                        add(
                                            SongMenuItem(
                                                label = "Excluir do celular",
                                                destructive = true,
                                                onClick = { onRequestDeleteSong(song) }
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

            if (uiState.currentSong != null) {
                com.example.vynil.presentation.common.MiniPlayerCard(
                    song = uiState.currentSong,
                    isPlaying = uiState.isPlaying,
                    onTogglePlayPause = onTogglePlayPause,
                    onOpenPlayer = onOpenPlayer,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        FeedbackSnackbar(
            message = uiState.feedbackMessage,
            onMessageShown = onFeedbackShown,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = if (uiState.currentSong != null) 88.dp else 8.dp)
        )
    }

    if (uiState.showEditPlaylistDialog) {
        EditPlaylistDialog(
            name = uiState.editedPlaylistName,
            description = uiState.editedPlaylistDescription,
            onNameChange = onEditedNameChange,
            onDescriptionChange = onEditedDescriptionChange,
            onDismiss = onCloseEditDialog,
            onConfirm = onSaveEdits
        )
    }

    if (uiState.showAddSongsDialog) {
        AddSongsToPlaylistDialog(
            allSongs = uiState.allSongs,
            playlistSongIds = uiState.songs.map { it.id }.toSet(),
            onAddSong = onAddSongToPlaylist,
            onDismiss = onCloseAddSongsDialog
        )
    }

    if (uiState.showDeletePlaylistDialog) {
        AlertDialog(
            onDismissRequest = onCloseDeleteDialog,
            title = { Text("Excluir playlist?") },
            text = { Text("A playlist \"${uiState.playlistName}\" será removida. As músicas não serão apagadas do dispositivo.") },
            confirmButton = {
                TextButton(onClick = onConfirmDeletePlaylist) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onCloseDeleteDialog) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (uiState.showLegacyDeleteDialog) {
        AlertDialog(
            onDismissRequest = onCancelDelete,
            title = { Text("Excluir música do dispositivo?") },
            text = {
                Text(
                    "\"${uiState.pendingDeleteSong?.title}\" será apagada permanentemente do celular e removida de todas as playlists."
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
private fun HeaderSection(
    uiState: PlaylistUiState,
    onPlayAllClick: () -> Unit,
    artworkUri: String? = null,
    totalDuration: Long = 0L
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            PlaylistArtwork(
                artworkUri = artworkUri,
                modifier = Modifier
                    .sizeIn(maxWidth = 220.dp, maxHeight = 220.dp)
                    .fillMaxWidth(0.58f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
            )
        }

        Text(
            text = uiState.playlistName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Vinyl Pirate",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Playlist • ${uiState.songs.size} músicas • ${formatTotalDuration(totalDuration)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingActionButton(
                onClick = onPlayAllClick,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Tocar playlist",
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

private data class SongMenuItem(
    val label: String,
    val destructive: Boolean = false,
    val onClick: () -> Unit
)

@Composable
private fun SpotifySongRowItem(
    index: Int,
    song: Song,
    isPlaying: Boolean,
    onClick: () -> Unit,
    menuItems: List<SongMenuItem> = emptyList()
) {
    var menuExpanded by remember { mutableStateOf(false) }

    SongListItem(
        title = song.title,
        subtitle = "${song.artist} • ${formatDuration(song.duration)}",
        isPlaying = isPlaying,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 4.dp),
        leading = {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(28.dp)
            )
        },
        trailing = {
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opções",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    menuItems.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = item.label,
                                    color = if (item.destructive) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                item.onClick()
                            }
                        )
                    }
                }
            }
        }
    )
}


@Composable
private fun PlaylistArtwork(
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
                "Arte ilustrativa de vinil da playlist"
            } else {
                "Capa da playlist"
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
                modifier = Modifier.fillMaxSize()
            )
        } else {
            DefaultVinylArtwork(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun DefaultVinylArtwork(modifier: Modifier = Modifier) {
    val labelColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.clip(RoundedCornerShape(16.dp))) {
        val radius = size.minDimension / 2f

        drawCircle(color = VinylDisc, radius = radius)
        for (groove in 1..5) {
            drawCircle(
                color = VinylGroove,
                radius = radius * (0.35f + groove * 0.1f),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
        drawCircle(color = labelColor, radius = radius * 0.32f)
        drawCircle(color = VinylDisc, radius = radius * 0.08f)
    }
}

@Composable
private fun EditPlaylistDialog(
    name: String,
    description: String,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Editar playlist",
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
                    value = name,
                    onValueChange = onNameChange,
                    placeholder = "Ex: Rock Clássico, Treino...",
                    icon = Icons.Default.MusicNote
                )
                VynilInputField(
                    label = "Descrição (Opcional)",
                    value = description,
                    onValueChange = onDescriptionChange,
                    placeholder = "Ex: Minhas faixas favoritas",
                    icon = Icons.Default.MusicNote,
                    optional = true
                )
            }
        },
        confirmButton = {
            ButtonComponent(
                text = "Salvar",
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

@Composable
private fun AddSongsToPlaylistDialog(
    allSongs: List<Song>,
    playlistSongIds: Set<Long>,
    onAddSong: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val availableSongs = remember(allSongs, playlistSongIds, query) {
        allSongs.filter { song ->
            song.id !in playlistSongIds &&
                (query.isBlank() || song.title.contains(query, true) ||
                    song.artist.contains(query, true))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar músicas") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Buscar música") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (availableSongs.isEmpty()) {
                    Text(
                        text = "Nenhuma música disponível para adicionar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(availableSongs, key = { it.id }) { song ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button) { onAddSong(song.id) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = song.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onAddSong(song.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Adicionar ${song.title}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Concluir") } }
    )
}

private fun formatDuration(durationMs: Long): String {
    val safe = durationMs.coerceAtLeast(0L)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(safe)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(safe) % 60
    return "%d:%02d".format(minutes, seconds)
}

private fun formatTotalDuration(durationMs: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs.coerceAtLeast(0L))
    return if (minutes > 60) {
        "${minutes / 60}h ${minutes % 60}min"
    } else {
        "${minutes} min"
    }
}

@Preview(showBackground = true)
@Composable
fun PlaylistScreenPreview() {
    VynilTheme {
        PlaylistScreen(
            uiState = PlaylistUiState(
                playlistId = 10L,
                playlistName = "Rock Nacional",
                songs = listOf(
                    Song(
                        id = 1L,
                        title = "Tempo Perdido",
                        artist = "Legião Urbana",
                        album = "Dois",
                        duration = 300_000L,
                        uri = "",
                        artworkUri = null
                    ),
                    Song(
                        id = 2L,
                        title = "Pais e Filhos",
                        artist = "Legião Urbana",
                        album = "As Quatro Estações",
                        duration = 306_000L,
                        uri = "",
                        artworkUri = null
                    )
                ),
                allSongs = listOf(
                    Song(
                        id = 1L,
                        title = "Tempo Perdido",
                        artist = "Legião Urbana",
                        album = "Dois",
                        duration = 300_000L,
                        uri = "",
                        artworkUri = null
                    ),
                    Song(
                        id = 2L,
                        title = "Pais e Filhos",
                        artist = "Legião Urbana",
                        album = "As Quatro Estações",
                        duration = 306_000L,
                        uri = "",
                        artworkUri = null
                    )
                ),
                currentSong = Song(
                    id = 1L,
                    title = "Tempo Perdido",
                    artist = "Legião Urbana",
                    album = "Dois",
                    duration = 300_000L,
                    uri = "",
                    artworkUri = null
                ),
                isPlaying = true
            ),
            hasPermission = true,
            onBackClick = {},
            onRequestPermission = {},
            onRequestPinWidget = {},
            onPlayAllClick = {},
            onTogglePlayPause = {},
            onSongClick = {},
            onOpenPlayer = {},
            onEditPlaylistClick = {},
            onDeletePlaylistClick = {},
            onAddSongsClick = {},
            onAddSongToPlaylist = {},
            onRemoveSongFromPlaylist = {},
            onCloseEditDialog = {},
            onEditedNameChange = {},
            onEditedDescriptionChange = {},
            onSaveEdits = {},
            onCloseAddSongsDialog = {},
            onCloseDeleteDialog = {},
            onConfirmDeletePlaylist = {},
            onRequestDeleteSong = {},
            onConfirmLegacyDelete = {},
            onCancelDelete = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PlaylistScreenPreviewDark() {
    VynilTheme(darkTheme = true) {
        PlaylistScreen(
            uiState = PlaylistUiState(
                playlistId = 10L,
                playlistName = "Rock Nacional",
                songs = listOf(
                    Song(
                        id = 1L,
                        title = "Tempo Perdido",
                        artist = "Legião Urbana",
                        album = "Dois",
                        duration = 300_000L,
                        uri = "",
                        artworkUri = null
                    ),
                    Song(
                        id = 2L,
                        title = "Pais e Filhos",
                        artist = "Legião Urbana",
                        album = "As Quatro Estações",
                        duration = 306_000L,
                        uri = "",
                        artworkUri = null
                    )
                ),
                allSongs = listOf(
                    Song(
                        id = 1L,
                        title = "Tempo Perdido",
                        artist = "Legião Urbana",
                        album = "Dois",
                        duration = 300_000L,
                        uri = "",
                        artworkUri = null
                    ),
                    Song(
                        id = 2L,
                        title = "Pais e Filhos",
                        artist = "Legião Urbana",
                        album = "As Quatro Estações",
                        duration = 306_000L,
                        uri = "",
                        artworkUri = null
                    )
                ),
                currentSong = Song(
                    id = 1L,
                    title = "Tempo Perdido",
                    artist = "Legião Urbana",
                    album = "Dois",
                    duration = 300_000L,
                    uri = "",
                    artworkUri = null
                ),
                isPlaying = true
            ),
            hasPermission = true,
            onBackClick = {},
            onRequestPermission = {},
            onRequestPinWidget = {},
            onPlayAllClick = {},
            onTogglePlayPause = {},
            onSongClick = {},
            onOpenPlayer = {},
            onEditPlaylistClick = {},
            onDeletePlaylistClick = {},
            onAddSongsClick = {},
            onAddSongToPlaylist = {},
            onRemoveSongFromPlaylist = {},
            onCloseEditDialog = {},
            onEditedNameChange = {},
            onEditedDescriptionChange = {},
            onSaveEdits = {},
            onCloseAddSongsDialog = {},
            onCloseDeleteDialog = {},
            onConfirmDeletePlaylist = {},
            onRequestDeleteSong = {},
            onConfirmLegacyDelete = {},
            onCancelDelete = {}
        )
    }
}
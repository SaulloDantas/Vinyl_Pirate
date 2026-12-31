package com.example.vynil.presentation.playlists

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.content.res.Configuration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.vynil.core.designsystem.theme.VynilTheme
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vynil.core.designsystem.components.buttons.ButtonComponent
import com.example.vynil.core.designsystem.components.buttons.SecondaryButtonComponent
import com.example.vynil.core.designsystem.components.fields.VynilInputField
import com.example.vynil.domain.model.Playlist
import com.example.vynil.presentation.common.FeedbackSnackbar
import com.example.vynil.presentation.common.ScreenStateContent
import com.example.vynil.presentation.common.ScreenStateKind

@Composable
fun PlaylistsRoute(
    onOpenPlaylist: (Long) -> Unit,
    viewModel: PlaylistsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PlaylistsScreen(
        uiState = uiState,
        onOpenPlaylist = onOpenPlaylist,
        onOpenCreateDialog = viewModel::openCreateDialog,
        onCloseCreateDialog = viewModel::closeCreateDialog,
        onNewNameChanged = viewModel::onNewNameChanged,
        onNewDescriptionChanged = viewModel::onNewDescriptionChanged,
        onCreatePlaylist = viewModel::createPlaylist,
        onOpenEditDialog = viewModel::openEditDialog,
        onCloseEditDialog = viewModel::closeEditDialog,
        onEditedNameChanged = viewModel::onEditedNameChanged,
        onEditedDescriptionChanged = viewModel::onEditedDescriptionChanged,
        onSaveEdits = viewModel::savePlaylistEdits,
        onOpenDeleteDialog = viewModel::openDeleteDialog,
        onCloseDeleteDialog = viewModel::closeDeleteDialog,
        onDeletePlaylist = viewModel::deletePlaylist,
        onFeedbackShown = viewModel::dismissFeedback
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    uiState: PlaylistsUiState,
    onOpenPlaylist: (Long) -> Unit,
    onOpenCreateDialog: () -> Unit,
    onCloseCreateDialog: () -> Unit,
    onNewNameChanged: (String) -> Unit,
    onNewDescriptionChanged: (String) -> Unit,
    onCreatePlaylist: () -> Unit,
    onOpenEditDialog: (Playlist) -> Unit,
    onCloseEditDialog: () -> Unit,
    onEditedNameChanged: (String) -> Unit,
    onEditedDescriptionChanged: (String) -> Unit,
    onSaveEdits: () -> Unit,
    onOpenDeleteDialog: (Playlist) -> Unit,
    onCloseDeleteDialog: () -> Unit,
    onDeletePlaylist: () -> Unit,
    onFeedbackShown: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Minhas Playlists", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${uiState.playlists.size} playlists criadas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onOpenCreateDialog) {
                Icon(Icons.Default.Add, contentDescription = "Criar playlist")
            }
        },
        snackbarHost = {
            FeedbackSnackbar(
                message = uiState.feedbackMessage,
                onMessageShown = onFeedbackShown
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (uiState.isLoading) {
                ScreenStateContent(
                    kind = ScreenStateKind.Loading,
                    title = "Carregando playlists",
                    modifier = Modifier.fillMaxSize()
                )
                return@Column
            }

            uiState.error?.let { error ->
                ScreenStateContent(
                    kind = ScreenStateKind.Error,
                    title = error,
                    modifier = Modifier.fillMaxSize()
                )
                return@Column
            }

            if (uiState.playlists.isEmpty()) {
                ScreenStateContent(
                    kind = ScreenStateKind.Empty,
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    title = "Nenhuma playlist criada",
                    description = "Crie uma playlist para organizar suas músicas favoritas.",
                    actionLabel = "Criar playlist",
                    onAction = onOpenCreateDialog,
                    modifier = Modifier.fillMaxSize(),
                )
                return@Column
            }

            LazyColumn(
                contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.playlists, key = { it.id }) { playlist ->
                    PlaylistListItem(
                        playlist = playlist,
                        onClick = { onOpenPlaylist(playlist.id) },
                        onEdit = { onOpenEditDialog(playlist) },
                        onDelete = { onOpenDeleteDialog(playlist) }
                    )
                }
            }
        }
    }

    if (uiState.showCreateDialog) {
        PlaylistFormDialog(
            title = "Criar playlist",
            name = uiState.newPlaylistName,
            description = uiState.newPlaylistDescription,
            onNameChange = onNewNameChanged,
            onDescriptionChange = onNewDescriptionChanged,
            onDismiss = onCloseCreateDialog,
            onConfirm = onCreatePlaylist,
            confirmLabel = "Criar"
        )
    }

    uiState.editingPlaylist?.let {
        PlaylistFormDialog(
            title = "Editar playlist",
            name = uiState.editedName,
            description = uiState.editedDescription,
            onNameChange = onEditedNameChanged,
            onDescriptionChange = onEditedDescriptionChanged,
            onDismiss = onCloseEditDialog,
            onConfirm = onSaveEdits,
            confirmLabel = "Salvar"
        )
    }

    uiState.deletingPlaylist?.let { playlist ->
        AlertDialog(
            onDismissRequest = onCloseDeleteDialog,
            title = { Text("Excluir playlist?") },
            text = {
                Text(
                    "A playlist \"${playlist.name}\" será removida. As músicas não serão apagadas do dispositivo."
                )
            },
            confirmButton = {
                TextButton(onClick = onDeletePlaylist) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onCloseDeleteDialog) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun PlaylistListItem(
    playlist: Playlist,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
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
                Text(
                    text = "${playlist.songCount} ${if (playlist.songCount == 1) "música" else "músicas"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Opções da playlist")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Excluir") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistFormDialog(
    title: String,
    name: String,
    description: String,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmLabel: String
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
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
                    icon = Icons.AutoMirrored.Filled.QueueMusic
                )

                VynilInputField(
                    label = "Descrição (Opcional)",
                    value = description,
                    onValueChange = onDescriptionChange,
                    placeholder = "Ex: Minhas faixas favoritas",
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    optional = true
                )
            }
        },
        confirmButton = {
            ButtonComponent(
                text = confirmLabel,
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

@Preview(showBackground = true)
@Composable
fun PlaylistsScreenPreview() {
    VynilTheme {
        PlaylistsScreen(
            uiState = PlaylistsUiState(
                isLoading = false,
                playlists = listOf(
                    Playlist(
                        id = 1L,
                        name = "Rock Clássico",
                        description = "As melhores músicas de rock dos anos 70 e 80",
                        artworkUri = null,
                        songCount = 12
                    ),
                    Playlist(
                        id = 2L,
                        name = "Jazz & Blues",
                        description = null,
                        artworkUri = null,
                        songCount = 5
                    )
                )
            ),
            onOpenPlaylist = {},
            onOpenCreateDialog = {},
            onCloseCreateDialog = {},
            onNewNameChanged = {},
            onNewDescriptionChanged = {},
            onCreatePlaylist = {},
            onOpenEditDialog = {},
            onCloseEditDialog = {},
            onEditedNameChanged = {},
            onEditedDescriptionChanged = {},
            onSaveEdits = {},
            onOpenDeleteDialog = {},
            onCloseDeleteDialog = {},
            onDeletePlaylist = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PlaylistsScreenPreviewDark() {
    VynilTheme(darkTheme = true) {
        PlaylistsScreen(
            uiState = PlaylistsUiState(
                isLoading = false,
                playlists = listOf(
                    Playlist(
                        id = 1L,
                        name = "Rock Clássico",
                        description = "As melhores músicas de rock dos anos 70 e 80",
                        artworkUri = null,
                        songCount = 12
                    ),
                    Playlist(
                        id = 2L,
                        name = "Jazz & Blues",
                        description = null,
                        artworkUri = null,
                        songCount = 5
                    )
                )
            ),
            onOpenPlaylist = {},
            onOpenCreateDialog = {},
            onCloseCreateDialog = {},
            onNewNameChanged = {},
            onNewDescriptionChanged = {},
            onCreatePlaylist = {},
            onOpenEditDialog = {},
            onCloseEditDialog = {},
            onEditedNameChanged = {},
            onEditedDescriptionChanged = {},
            onSaveEdits = {},
            onOpenDeleteDialog = {},
            onCloseDeleteDialog = {},
            onDeletePlaylist = {}
        )
    }
}

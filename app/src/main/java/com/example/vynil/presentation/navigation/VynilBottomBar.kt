package com.example.vynil.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class VynilBottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val vynilBottomDestinations = listOf(
    VynilBottomDestination(
        route = VynilDestination.HOME,
        label = "Início",
        icon = Icons.Default.Home
    ),
    VynilBottomDestination(
        route = VynilDestination.ALL_SONGS,
        label = "Músicas",
        icon = Icons.Default.MusicNote
    ),
    VynilBottomDestination(
        route = VynilDestination.PLAYLISTS,
        label = "Playlists",
        icon = Icons.AutoMirrored.Filled.QueueMusic
    ),
    VynilBottomDestination(
        route = VynilDestination.SETTINGS,
        label = "Config.",
        icon = Icons.Default.Settings
    )
)

@Composable
fun VynilBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar {
        vynilBottomDestinations.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination.route) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label
                    )
                },
                label = { Text(destination.label) }
            )
        }
    }
}

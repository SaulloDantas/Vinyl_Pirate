package com.example.vynil.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.vynil.presentation.home.HomeRoute
import com.example.vynil.presentation.player.PlayerRoute
import com.example.vynil.presentation.playlist.PlaylistRoute
import com.example.vynil.presentation.playlists.PlaylistsRoute
import com.example.vynil.presentation.settings.SettingsRoute
import com.example.vynil.presentation.songs.AllSongsRoute

object VynilDestination {
    const val HOME = "home"
    const val PLAYLISTS = "playlists"
    const val PLAYLIST = "playlist"
    const val ALL_SONGS = "all_songs"
    const val SETTINGS = "settings"
    const val PLAYER = "player"
}

@Composable
fun VynilNavHost(
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = vynilBottomDestinations.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = VynilDestination.HOME,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(animationSpec = tween(220)) +
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, animationSpec = tween(220), initialOffset = { it / 8 })
            },
            exitTransition = {
                fadeOut(animationSpec = tween(180))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, animationSpec = tween(220), targetOffset = { it / 8 })
            }
        ) {
            composable(VynilDestination.HOME) {
                HomeRoute(
                    onNavigateToLibrary = {
                        navController.navigate(VynilDestination.PLAYLISTS)
                    },
                    onNavigateToPlayer = {
                        navController.navigate(VynilDestination.PLAYER) { launchSingleTop = true }
                    },
                    onNavigateToAllSongs = {
                        navController.navigate(VynilDestination.ALL_SONGS)
                    },
                    onOpenPlaylist = { playlistId ->
                        navController.navigate("${VynilDestination.PLAYLIST}/$playlistId")
                    },
                    onNavigateToSettings = {
                        navController.navigate(VynilDestination.SETTINGS)
                    }
                )
            }

            composable(VynilDestination.SETTINGS) {
                SettingsRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(VynilDestination.PLAYLISTS) {
                PlaylistsRoute(
                    onOpenPlaylist = { playlistId ->
                        navController.navigate("${VynilDestination.PLAYLIST}/$playlistId")
                    }
                )
            }

            composable("${VynilDestination.PLAYLIST}/{playlistId}") { backStackEntry ->
                val playlistId = backStackEntry.arguments?.getString("playlistId")?.toLongOrNull()
                PlaylistRoute(
                    playlistId = playlistId,
                    onBackClick = { navController.popBackStack() },
                    onSongClick = {
                        navController.navigate(VynilDestination.PLAYER) { launchSingleTop = true }
                    },
                    onOpenPlayer = { navController.navigate(VynilDestination.PLAYER) { launchSingleTop = true } },
                    onPlaylistDeleted = { navController.popBackStack() }
                )
            }

            composable(VynilDestination.ALL_SONGS) {
                AllSongsRoute(
                    onOpenPlayer = {
                        navController.navigate(VynilDestination.PLAYER) { launchSingleTop = true }
                    }
                )
            }

            composable(VynilDestination.PLAYER) {
                PlayerRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

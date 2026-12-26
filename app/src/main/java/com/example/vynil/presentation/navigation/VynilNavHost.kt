package com.example.vynil.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.vynil.presentation.player.PlayerRoute
import com.example.vynil.presentation.playlist.PlaylistRoute

private object VynilDestination {
    const val PLAYLIST = "playlist"
    const val PLAYER = "player"
}

@Composable
fun VynilNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = VynilDestination.PLAYLIST
    ) {
        composable(VynilDestination.PLAYLIST) {
            PlaylistRoute(
                onSongClick = {
                    navController.navigate(VynilDestination.PLAYER)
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

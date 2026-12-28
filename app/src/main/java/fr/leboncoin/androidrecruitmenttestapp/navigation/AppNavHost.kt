package fr.leboncoin.androidrecruitmenttestapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import fr.leboncoin.feature.albums.ui.AlbumsRoute
import fr.leboncoin.feature.details.ui.DetailsDestination
import fr.leboncoin.feature.details.ui.DetailsRoute
import kotlinx.serialization.Serializable

@Serializable
private data object AlbumsDestination

@Composable
fun AppNavHost(onAlbumSelected: (albumId: Int) -> Unit) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AlbumsDestination) {
        composable<AlbumsDestination> {
            AlbumsRoute(
                onAlbumClick = { albumId ->
                    onAlbumSelected(albumId)
                    navController.navigate(DetailsDestination(albumId)) { launchSingleTop = true }
                }
            )
        }
        composable<DetailsDestination> {
            DetailsRoute(onBackClick = navController::navigateUp)
        }
    }
}

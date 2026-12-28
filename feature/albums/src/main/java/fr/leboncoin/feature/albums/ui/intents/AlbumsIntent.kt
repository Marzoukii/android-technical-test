package fr.leboncoin.feature.albums.ui.intents

sealed interface AlbumsIntent {
    data object Refresh : AlbumsIntent
    data class ToggleFavorite(val albumId: Int) : AlbumsIntent
}

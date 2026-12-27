package fr.leboncoin.feature.albums

sealed interface AlbumsIntent {
    data object Refresh : AlbumsIntent
}

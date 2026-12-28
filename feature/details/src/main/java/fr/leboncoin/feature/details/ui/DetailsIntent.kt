package fr.leboncoin.feature.details.ui

sealed interface DetailsIntent {
    data object ToggleFavorite : DetailsIntent
}

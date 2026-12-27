package fr.leboncoin.feature.details

sealed interface DetailsIntent {
    data object ToggleFavorite : DetailsIntent
}

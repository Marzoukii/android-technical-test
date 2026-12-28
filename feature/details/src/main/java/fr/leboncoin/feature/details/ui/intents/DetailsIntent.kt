package fr.leboncoin.feature.details.ui.intents

sealed interface DetailsIntent {
    data object ToggleFavorite : DetailsIntent
}

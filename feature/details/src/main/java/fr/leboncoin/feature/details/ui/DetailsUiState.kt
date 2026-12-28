package fr.leboncoin.feature.details.ui

import fr.leboncoin.core.domain.model.Album

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data object NotFound : DetailsUiState
    data class Content(val album: Album) : DetailsUiState
}

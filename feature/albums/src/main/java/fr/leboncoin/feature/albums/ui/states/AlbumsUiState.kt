package fr.leboncoin.feature.albums.ui.states

import fr.leboncoin.core.domain.enums.SyncError
import fr.leboncoin.core.domain.model.Album

data class AlbumsUiState(
    val albums: List<Album> = emptyList(),
    val isLoading: Boolean = true,
    val error: SyncError? = null,
)

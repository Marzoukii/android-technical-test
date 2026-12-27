package fr.leboncoin.feature.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.leboncoin.core.domain.repository.AlbumRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AlbumRepository,
) : ViewModel() {

    // Navigation stores the destination properties under their name.
    private val albumId: Int = checkNotNull(savedStateHandle[DetailsDestination::albumId.name])

    val uiState: StateFlow<DetailsUiState> = repository.observeAlbum(albumId)
        .map { album -> if (album == null) DetailsUiState.NotFound else DetailsUiState.Content(album) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DetailsUiState.Loading)

    fun onIntent(intent: DetailsIntent) {
        when (intent) {
            DetailsIntent.ToggleFavorite -> viewModelScope.launch { repository.toggleFavorite(albumId) }
        }
    }

    private companion object {
        // Survives a rotation without restarting the database query.
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

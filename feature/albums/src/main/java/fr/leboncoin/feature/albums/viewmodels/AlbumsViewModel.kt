package fr.leboncoin.feature.albums.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.leboncoin.core.domain.enums.SyncError
import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.domain.usecases.ToggleFavoriteUseCase
import fr.leboncoin.feature.albums.domain.usecases.ObserveAlbumsUseCase
import fr.leboncoin.feature.albums.domain.usecases.RefreshAlbumsUseCase
import fr.leboncoin.feature.albums.ui.intents.AlbumsIntent
import fr.leboncoin.feature.albums.ui.states.AlbumsUiState
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AlbumsViewModel @Inject constructor(
    observeAlbums: ObserveAlbumsUseCase,
    private val refreshAlbums: RefreshAlbumsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val syncState = MutableStateFlow(SyncState())

    val uiState: StateFlow<AlbumsUiState> =
        combine(observeAlbums(), syncState) { albums, sync ->
            AlbumsUiState(albums = albums, isLoading = sync.isRunning, error = sync.error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AlbumsUiState())

    init {
        refresh()
    }

    fun onIntent(intent: AlbumsIntent) {
        when (intent) {
            AlbumsIntent.Refresh -> refresh()
            is AlbumsIntent.ToggleFavorite -> viewModelScope.launch { toggleFavorite(intent.albumId) }
        }
    }

    private fun refresh() {
        if (syncState.value.isRunning) return
        syncState.value = SyncState(isRunning = true)
        viewModelScope.launch {
            val result = refreshAlbums()
            syncState.value = SyncState(error = (result as? SyncResult.Failure)?.error)
        }
    }

    private data class SyncState(val isRunning: Boolean = false, val error: SyncError? = null)

    private companion object {
        // Survives a rotation without restarting the database query.
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

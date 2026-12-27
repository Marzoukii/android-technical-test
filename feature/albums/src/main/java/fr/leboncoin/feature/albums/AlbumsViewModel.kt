package fr.leboncoin.feature.albums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.leboncoin.core.domain.enums.SyncError
import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.domain.repository.AlbumRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AlbumsViewModel @Inject constructor(
    private val repository: AlbumRepository,
) : ViewModel() {

    private val syncState = MutableStateFlow(SyncState())

    val uiState: StateFlow<AlbumsUiState> =
        combine(repository.observeAlbums(), syncState) { albums, sync ->
            AlbumsUiState(albums = albums, isLoading = sync.isRunning, error = sync.error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AlbumsUiState())

    init {
        refresh()
    }

    fun onIntent(intent: AlbumsIntent) {
        when (intent) {
            AlbumsIntent.Refresh -> refresh()
            is AlbumsIntent.ToggleFavorite -> toggleFavorite(intent.albumId)
        }
    }

    private fun refresh() {
        if (syncState.value.isRunning) return
        syncState.value = SyncState(isRunning = true)
        viewModelScope.launch {
            val result = repository.refreshAlbums()
            syncState.value = SyncState(error = (result as? SyncResult.Failure)?.error)
        }
    }

    private fun toggleFavorite(albumId: Int) {
        viewModelScope.launch { repository.toggleFavorite(albumId) }
    }

    private data class SyncState(val isRunning: Boolean = false, val error: SyncError? = null)

    private companion object {
        // Survives a rotation without restarting the database query.
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

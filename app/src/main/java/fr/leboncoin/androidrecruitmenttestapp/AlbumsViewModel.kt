package fr.leboncoin.androidrecruitmenttestapp

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.leboncoin.core.network.dto.AlbumDto
import fr.leboncoin.core.data.repository.AlbumRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AlbumsViewModel @Inject constructor(
    private val repository: AlbumRepository,
) : ViewModel() {

    private val _albums = MutableStateFlow<List<AlbumDto>>(emptyList())
    val albums: StateFlow<List<AlbumDto>> = _albums.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _albums.value = repository.getAllAlbums()
            } catch (e: IOException) {
                Log.w("AlbumsViewModel", "Unable to load albums", e)
            }
        }
    }
}

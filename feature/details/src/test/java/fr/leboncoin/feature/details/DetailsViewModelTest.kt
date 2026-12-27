package fr.leboncoin.feature.details

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.domain.repository.AlbumRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val album =
        Album(id = 3, albumId = 1, title = "title", url = "url", thumbnailUrl = "thumbnail", isFavorite = false)

    @Test
    fun `shows the selected album`() = runTest {
        viewModel(albumId = 3).uiState.test {
            assertEquals(DetailsUiState.Content(album), expectMostRecentItem())
        }
    }

    @Test
    fun `reports an unknown album`() = runTest {
        viewModel(albumId = 99).uiState.test {
            assertEquals(DetailsUiState.NotFound, expectMostRecentItem())
        }
    }

    @Test
    fun `updates the album when its favorite is toggled`() = runTest {
        val viewModel = viewModel(albumId = 3)

        viewModel.uiState.test {
            viewModel.onIntent(DetailsIntent.ToggleFavorite)

            assertEquals(DetailsUiState.Content(album.copy(isFavorite = true)), expectMostRecentItem())
        }
    }

    private fun viewModel(albumId: Int) =
        DetailsViewModel(SavedStateHandle(mapOf("albumId" to albumId)), FakeAlbumRepository(album))
}

private class FakeAlbumRepository(album: Album) : AlbumRepository {
    private val albums = MutableStateFlow(listOf(album))

    override fun observeAlbums() = albums

    override fun observeAlbum(id: Int) = albums.map { albums -> albums.find { it.id == id } }

    override suspend fun refreshAlbums() = SyncResult.Success

    override suspend fun toggleFavorite(albumId: Int) {
        albums.value = albums.value.map {
            if (it.id == albumId) it.copy(isFavorite = !it.isFavorite) else it
        }
    }
}

package fr.leboncoin.feature.details.viewmodels

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.domain.repository.AlbumRepository
import fr.leboncoin.core.domain.usecases.ToggleFavoriteUseCase
import fr.leboncoin.feature.details.domain.usecases.ObserveAlbumUseCase
import fr.leboncoin.feature.details.ui.intents.DetailsIntent
import fr.leboncoin.feature.details.ui.states.DetailsUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsViewModelTest {

    private val album =
        Album(id = 3, albumId = 1, title = "title", url = "url", thumbnailUrl = "thumbnail", isFavorite = false)

    // viewModelScope needs a main dispatcher, which does not exist in JVM tests.
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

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

    private fun viewModel(albumId: Int): DetailsViewModel {
        val repository = FakeAlbumRepository(album)
        return DetailsViewModel(
            SavedStateHandle(mapOf("albumId" to albumId)),
            ObserveAlbumUseCase(repository),
            ToggleFavoriteUseCase(repository),
        )
    }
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

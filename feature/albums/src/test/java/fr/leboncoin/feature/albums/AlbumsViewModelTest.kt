package fr.leboncoin.feature.albums

import app.cash.turbine.test
import fr.leboncoin.core.domain.enums.SyncError
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.domain.repository.AlbumRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumsViewModelTest {

    private val repository = FakeAlbumRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `shows the loading state then the refreshed albums`() = runTest {
        AlbumsViewModel(repository).uiState.test {
            assertEquals(AlbumsUiState(isLoading = true), awaitItem())

            repository.albums.value = listOf(album(id = 1))
            assertEquals(AlbumsUiState(albums = listOf(album(id = 1)), isLoading = true), awaitItem())

            repository.completeRefresh(SyncResult.Success)
            assertEquals(AlbumsUiState(albums = listOf(album(id = 1)), isLoading = false), awaitItem())
        }
    }

    @Test
    fun `keeps showing stored albums when the refresh fails`() = runTest {
        repository.albums.value = listOf(album(id = 1))
        repository.completeRefresh(SyncResult.Failure(SyncError.NETWORK))

        AlbumsViewModel(repository).uiState.test {
            assertEquals(
                AlbumsUiState(listOf(album(id = 1)), isLoading = false, error = SyncError.NETWORK),
                expectMostRecentItem(),
            )
        }
    }

    @Test
    fun `clears the error and loads again on retry`() = runTest {
        repository.completeRefresh(SyncResult.Failure(SyncError.SERVER))
        val viewModel = AlbumsViewModel(repository)

        viewModel.uiState.test {
            assertEquals(AlbumsUiState(isLoading = false, error = SyncError.SERVER), expectMostRecentItem())

            repository.nextRefresh = CompletableDeferred()
            viewModel.onIntent(AlbumsIntent.Refresh)
            assertEquals(AlbumsUiState(isLoading = true), awaitItem())

            repository.completeRefresh(SyncResult.Success)
            assertEquals(AlbumsUiState(isLoading = false), awaitItem())
        }
    }

    private fun album(id: Int) =
        Album(id = id, albumId = 1, title = "title", url = "url", thumbnailUrl = "thumbnail")
}

private class FakeAlbumRepository : AlbumRepository {
    val albums = MutableStateFlow(emptyList<Album>())
    var nextRefresh = CompletableDeferred<SyncResult>()

    fun completeRefresh(result: SyncResult) {
        nextRefresh.complete(result)
    }

    override fun observeAlbums() = albums

    override suspend fun refreshAlbums() = nextRefresh.await()
}

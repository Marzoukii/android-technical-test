package fr.leboncoin.androidrecruitmenttestapp

import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.domain.repository.AlbumRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `exposes the albums stored by the refresh`() = runTest {
        val refreshed = listOf(Album(id = 1, albumId = 1, title = "t", url = "u", thumbnailUrl = "tu"))
        val repository = object : AlbumRepository {
            private val albums = MutableStateFlow(emptyList<Album>())
            override fun observeAlbums() = albums
            override suspend fun refreshAlbums(): SyncResult {
                albums.value = refreshed
                return SyncResult.Success
            }
        }

        val viewModel = AlbumsViewModel(repository)

        assertEquals(refreshed, viewModel.albums.first { it.isNotEmpty() })
    }
}

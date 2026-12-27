package fr.leboncoin.androidrecruitmenttestapp

import fr.leboncoin.core.network.api.AlbumApiService
import fr.leboncoin.core.network.dto.AlbumDto
import fr.leboncoin.core.data.repository.AlbumRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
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
    fun `exposes the loaded albums`() {
        val albums = listOf(
            AlbumDto(id = 1, albumId = 1, title = "t", url = "u", thumbnailUrl = "tu")
        )
        val service = object : AlbumApiService {
            override suspend fun getAlbums(): List<AlbumDto> = albums
        }

        val viewModel = AlbumsViewModel(AlbumRepository(service))

        assertEquals(albums, viewModel.albums.value)
    }
}

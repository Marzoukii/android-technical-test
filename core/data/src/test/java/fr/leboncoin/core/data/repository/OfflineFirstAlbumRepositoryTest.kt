package fr.leboncoin.core.data.repository

import fr.leboncoin.core.database.dao.AlbumDao
import fr.leboncoin.core.database.entity.AlbumEntity
import fr.leboncoin.core.database.entity.AlbumWithFavorite
import fr.leboncoin.core.database.entity.FavoriteEntity
import fr.leboncoin.core.domain.enums.SyncError
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.network.api.AlbumApiService
import fr.leboncoin.core.network.dto.AlbumDto
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class OfflineFirstAlbumRepositoryTest {

    private var remoteAlbums: () -> List<AlbumDto> = { emptyList() }
    private val dao = FakeAlbumDao()

    @Test
    fun `refresh stores the remote albums`() = runTest {
        remoteAlbums = {
            listOf(AlbumDto(id = 1, albumId = 2, title = "title", url = "url", thumbnailUrl = "thumbnail"))
        }

        val result = repository().refreshAlbums()

        assertEquals(SyncResult.Success, result)
        assertEquals(
            listOf(
                Album(
                    id = 1,
                    albumId = 2,
                    title = "title",
                    url = "url",
                    thumbnailUrl = "thumbnail",
                    isFavorite = false,
                )
            ),
            repository().observeAlbums().first(),
        )
    }

    @Test
    fun `cached albums remain available when the network is unreachable`() = runTest {
        assertCacheKept(SyncError.NETWORK) { throw IOException() }
    }

    @Test
    fun `cached albums remain available when the server fails`() = runTest {
        assertCacheKept(SyncError.SERVER) {
            throw HttpException(Response.error<Unit>(500, "".toResponseBody()))
        }
    }

    @Test
    fun `cached albums remain available when the answer is malformed`() = runTest {
        assertCacheKept(SyncError.INVALID_DATA) { throw SerializationException() }
    }

    @Test
    fun `cached albums remain available when the answer is empty`() = runTest {
        dao.insertAlbums(listOf(entity(id = 7)))
        remoteAlbums = { emptyList() }

        val result = repository().refreshAlbums()

        assertEquals(SyncResult.Success, result)
        assertEquals(listOf(7), repository().observeAlbums().first().map(Album::id))
    }

    @Test
    fun `a favorite survives a refresh`() = runTest {
        val repository = repository()
        dao.insertAlbums(listOf(entity(id = 1)))
        remoteAlbums = {
            listOf(AlbumDto(id = 1, albumId = 1, title = "title", url = "url", thumbnailUrl = "thumbnail"))
        }

        repository.toggleFavorite(1)
        repository.refreshAlbums()

        assertEquals(listOf(true), repository.observeAlbums().first().map(Album::isFavorite))
    }

    @Test
    fun `toggling a favorite twice removes it`() = runTest {
        val repository = repository()
        dao.insertAlbums(listOf(entity(id = 1)))

        repository.toggleFavorite(1)
        repository.toggleFavorite(1)

        assertEquals(listOf(false), repository.observeAlbums().first().map(Album::isFavorite))
    }

    private suspend fun TestScope.assertCacheKept(error: SyncError, remote: () -> List<AlbumDto>) {
        dao.insertAlbums(listOf(entity(id = 7)))
        remoteAlbums = remote

        val result = repository().refreshAlbums()

        assertEquals(SyncResult.Failure(error), result)
        assertEquals(listOf(7), repository().observeAlbums().first().map(Album::id))
    }

    private fun TestScope.repository() = OfflineFirstAlbumRepository(
        albumApiService = object : AlbumApiService {
            override suspend fun getAlbums() = remoteAlbums()
        },
        albumDao = dao,
        ioDispatcher = StandardTestDispatcher(testScheduler),
    )

    private fun entity(id: Int) =
        AlbumEntity(id = id, albumId = 1, title = "title", url = "url", thumbnailUrl = "thumbnail")
}

private class FakeAlbumDao : AlbumDao {
    private val albums = MutableStateFlow(emptyList<AlbumEntity>())
    private val favorites = MutableStateFlow(emptySet<Int>())

    override fun observeAlbums() = combine(albums, favorites) { albums, favorites ->
        albums.map { AlbumWithFavorite(it, isFavorite = it.id in favorites) }
    }

    override fun observeAlbum(id: Int) =
        observeAlbums().map { albums -> albums.find { it.album.id == id } }

    override suspend fun deleteAlbums() {
        albums.value = emptyList()
    }

    override suspend fun insertAlbums(albums: List<AlbumEntity>) {
        this.albums.value += albums
    }

    override suspend fun deleteFavorite(id: Int): Int {
        val removed = if (id in favorites.value) 1 else 0
        favorites.value -= id
        return removed
    }

    override suspend fun insertFavorite(favorite: FavoriteEntity) {
        favorites.value += favorite.id
    }
}

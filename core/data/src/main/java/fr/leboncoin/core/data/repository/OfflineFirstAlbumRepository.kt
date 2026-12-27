package fr.leboncoin.core.data.repository

import android.util.Log
import fr.leboncoin.core.data.di.IoDispatcher
import fr.leboncoin.core.data.mapper.toDomain
import fr.leboncoin.core.data.mapper.toEntity
import fr.leboncoin.core.database.dao.AlbumDao
import fr.leboncoin.core.database.entity.AlbumWithFavorite
import fr.leboncoin.core.domain.enums.SyncError
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.domain.repository.AlbumRepository
import fr.leboncoin.core.network.api.AlbumApiService
import fr.leboncoin.core.network.dto.AlbumDto
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** The database is the only source read by the UI; the network only feeds it. */
internal class OfflineFirstAlbumRepository @Inject constructor(
    private val albumApiService: AlbumApiService,
    private val albumDao: AlbumDao,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AlbumRepository {

    override fun observeAlbums(): Flow<List<Album>> =
        albumDao.observeAlbums()
            .map { albums -> albums.map(AlbumWithFavorite::toDomain) }
            .flowOn(ioDispatcher)

    override fun observeAlbum(id: Int): Flow<Album?> =
        albumDao.observeAlbum(id).map { it?.toDomain() }

    override suspend fun refreshAlbums(): SyncResult = withContext(ioDispatcher) {
        try {
            val albums = albumApiService.getAlbums()
            // An empty answer is more likely a server mistake than an empty catalog: keep the stored albums.
            if (albums.isNotEmpty()) albumDao.replaceAlbums(albums.map(AlbumDto::toEntity))
            SyncResult.Success
        } catch (e: IOException) {
            failure(SyncError.NETWORK, e)
        } catch (e: HttpException) {
            failure(SyncError.SERVER, e)
        } catch (e: SerializationException) {
            failure(SyncError.INVALID_DATA, e)
        }
    }

    override suspend fun toggleFavorite(albumId: Int) = albumDao.toggleFavorite(albumId)

    private fun failure(error: SyncError, cause: Exception): SyncResult {
        Log.w("AlbumRepository", "Albums refresh failed: $error", cause)
        return SyncResult.Failure(error)
    }
}

package fr.leboncoin.core.domain.repository

import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.model.SyncResult
import kotlinx.coroutines.flow.Flow

interface AlbumRepository {

    /** Albums stored on the device, available offline. */
    fun observeAlbums(): Flow<List<Album>>

    /** The stored album, or null when it does not exist. */
    fun observeAlbum(id: Int): Flow<Album?>

    /** Replaces the stored albums with the remote ones. A failure or an empty answer leaves them untouched. */
    suspend fun refreshAlbums(): SyncResult

    /** Favorites are stored on the device only and survive refreshes. */
    suspend fun toggleFavorite(albumId: Int)
}

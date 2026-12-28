package fr.leboncoin.feature.albums.domain.usecases

import fr.leboncoin.core.domain.model.SyncResult
import fr.leboncoin.core.domain.repository.AlbumRepository
import javax.inject.Inject

class RefreshAlbumsUseCase @Inject constructor(
    private val repository: AlbumRepository,
) {
    suspend operator fun invoke(): SyncResult = repository.refreshAlbums()
}

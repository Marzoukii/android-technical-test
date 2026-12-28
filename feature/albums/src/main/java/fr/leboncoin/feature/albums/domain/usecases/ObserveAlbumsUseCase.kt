package fr.leboncoin.feature.albums.domain.usecases

import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.repository.AlbumRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAlbumsUseCase @Inject constructor(
    private val repository: AlbumRepository,
) {
    operator fun invoke(): Flow<List<Album>> = repository.observeAlbums()
}

package fr.leboncoin.feature.details.domain.usecases

import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.domain.repository.AlbumRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAlbumUseCase @Inject constructor(
    private val repository: AlbumRepository,
) {
    operator fun invoke(id: Int): Flow<Album?> = repository.observeAlbum(id)
}

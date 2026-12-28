package fr.leboncoin.core.domain.usecases

import fr.leboncoin.core.domain.repository.AlbumRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: AlbumRepository,
) {
    suspend operator fun invoke(albumId: Int) = repository.toggleFavorite(albumId)
}

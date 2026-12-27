package fr.leboncoin.core.data.mapper

import fr.leboncoin.core.database.entity.AlbumEntity
import fr.leboncoin.core.database.entity.AlbumWithFavorite
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.network.dto.AlbumDto

internal fun AlbumDto.toEntity() = AlbumEntity(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)

internal fun AlbumWithFavorite.toDomain() = Album(
    id = album.id,
    albumId = album.albumId,
    title = album.title,
    url = album.url,
    thumbnailUrl = album.thumbnailUrl,
    isFavorite = isFavorite,
)

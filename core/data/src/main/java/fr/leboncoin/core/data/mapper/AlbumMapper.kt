package fr.leboncoin.core.data.mapper

import fr.leboncoin.core.database.entity.AlbumEntity
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.network.dto.AlbumDto

internal fun AlbumDto.toEntity() = AlbumEntity(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)

internal fun AlbumEntity.toDomain() = Album(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)

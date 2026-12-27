package fr.leboncoin.core.database.entity

import androidx.room.Embedded

data class AlbumWithFavorite(
    @Embedded val album: AlbumEntity,
    val isFavorite: Boolean,
)

package fr.leboncoin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Kept apart from [AlbumEntity] so that replacing the albums never erases a favorite. */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
)

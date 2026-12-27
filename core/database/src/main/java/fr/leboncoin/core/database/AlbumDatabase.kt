package fr.leboncoin.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import fr.leboncoin.core.database.dao.AlbumDao
import fr.leboncoin.core.database.entity.AlbumEntity
import fr.leboncoin.core.database.entity.FavoriteEntity

@Database(entities = [AlbumEntity::class, FavoriteEntity::class], version = 1)
abstract class AlbumDatabase : RoomDatabase() {
    abstract fun albumDao(): AlbumDao
}

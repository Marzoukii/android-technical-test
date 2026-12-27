package fr.leboncoin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import fr.leboncoin.core.database.entity.AlbumEntity
import fr.leboncoin.core.database.entity.AlbumWithFavorite
import fr.leboncoin.core.database.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {

    @Query(
        """
        SELECT albums.*, favorites.id IS NOT NULL AS isFavorite
        FROM albums LEFT JOIN favorites ON favorites.id = albums.id
        ORDER BY albums.id
        """
    )
    fun observeAlbums(): Flow<List<AlbumWithFavorite>>

    @Query(
        """
        SELECT albums.*, favorites.id IS NOT NULL AS isFavorite
        FROM albums LEFT JOIN favorites ON favorites.id = albums.id
        WHERE albums.id = :id
        """
    )
    fun observeAlbum(id: Int): Flow<AlbumWithFavorite?>

    @Transaction
    suspend fun replaceAlbums(albums: List<AlbumEntity>) {
        deleteAlbums()
        insertAlbums(albums)
    }

    @Transaction
    suspend fun toggleFavorite(id: Int) {
        val wasFavorite = deleteFavorite(id) > 0
        if (!wasFavorite) insertFavorite(FavoriteEntity(id))
    }

    @Query("DELETE FROM albums")
    suspend fun deleteAlbums()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbums(albums: List<AlbumEntity>)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: Int): Int

    @Insert
    suspend fun insertFavorite(favorite: FavoriteEntity)
}

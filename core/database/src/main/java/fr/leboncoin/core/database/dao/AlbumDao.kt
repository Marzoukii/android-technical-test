package fr.leboncoin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import fr.leboncoin.core.database.entity.AlbumEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {

    @Query("SELECT * FROM albums ORDER BY id")
    fun observeAlbums(): Flow<List<AlbumEntity>>

    @Transaction
    suspend fun replaceAlbums(albums: List<AlbumEntity>) {
        deleteAlbums()
        insertAlbums(albums)
    }

    @Query("DELETE FROM albums")
    suspend fun deleteAlbums()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbums(albums: List<AlbumEntity>)
}

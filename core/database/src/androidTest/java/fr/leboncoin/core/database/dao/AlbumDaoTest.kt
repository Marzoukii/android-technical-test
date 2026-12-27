package fr.leboncoin.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.leboncoin.core.database.AlbumDatabase
import fr.leboncoin.core.database.entity.AlbumEntity
import fr.leboncoin.core.database.entity.AlbumWithFavorite
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AlbumDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        AlbumDatabase::class.java,
    ).build()
    private val dao = database.albumDao()

    @After
    fun tearDown() = database.close()

    @Test
    fun replacingAlbums_removesTheOnesThatNoLongerExist() = runTest {
        dao.replaceAlbums(listOf(album(id = 1), album(id = 2)))

        dao.replaceAlbums(listOf(album(id = 3), album(id = 2, title = "new title")))

        assertEquals(
            listOf(album(id = 2, title = "new title"), album(id = 3)),
            dao.observeAlbums().first().map(AlbumWithFavorite::album),
        )
    }

    @Test
    fun favorite_survivesAlbumsReplacement() = runTest {
        dao.replaceAlbums(listOf(album(id = 1), album(id = 2)))
        dao.toggleFavorite(2)

        dao.replaceAlbums(listOf(album(id = 1), album(id = 2)))

        assertEquals(listOf(false, true), dao.observeAlbums().first().map(AlbumWithFavorite::isFavorite))
    }

    @Test
    fun togglingTwice_removesTheFavorite() = runTest {
        dao.replaceAlbums(listOf(album(id = 1)))

        dao.toggleFavorite(1)
        dao.toggleFavorite(1)

        assertEquals(listOf(false), dao.observeAlbums().first().map(AlbumWithFavorite::isFavorite))
    }

    @Test
    fun observeAlbum_returnsNullWhenUnknown() = runTest {
        dao.replaceAlbums(listOf(album(id = 1)))

        assertEquals(album(id = 1), dao.observeAlbum(1).first()?.album)
        assertNull(dao.observeAlbum(2).first())
    }

    private fun album(id: Int, title: String = "title $id") =
        AlbumEntity(id = id, albumId = 1, title = title, url = "url", thumbnailUrl = "thumbnail")
}

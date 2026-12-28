package fr.leboncoin.feature.albums.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.adevinta.spark.SparkTheme
import fr.leboncoin.core.domain.enums.SyncError
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.feature.albums.ui.intents.AlbumsIntent
import fr.leboncoin.feature.albums.ui.states.AlbumsUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AlbumsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<AlbumsIntent>()
    private val openedAlbums = mutableListOf<Int>()
    private val album =
        Album(id = 7, albumId = 1, title = "My album", url = "", thumbnailUrl = "", isFavorite = false)

    @Test
    fun errorWithoutAlbums_offersToRetry() {
        show(AlbumsUiState(isLoading = false, error = SyncError.NETWORK))

        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(listOf<AlbumsIntent>(AlbumsIntent.Refresh), intents)
    }

    @Test
    fun errorWithStoredAlbums_keepsThemVisible() {
        show(AlbumsUiState(albums = listOf(album), isLoading = false, error = SyncError.NETWORK))

        composeRule.onNodeWithText("Retry").assertIsDisplayed()
        composeRule.onNodeWithText("My album").assertIsDisplayed()
    }

    @Test
    fun clickOnAlbum_opensIt() {
        show(AlbumsUiState(albums = listOf(album), isLoading = false))

        composeRule.onNodeWithText("My album").performClick()

        assertEquals(listOf(7), openedAlbums)
    }

    @Test
    fun clickOnFavorite_togglesItWithoutOpeningTheAlbum() {
        show(AlbumsUiState(albums = listOf(album), isLoading = false))

        composeRule.onNodeWithContentDescription("Favorite").performClick()

        assertEquals(listOf<AlbumsIntent>(AlbumsIntent.ToggleFavorite(albumId = 7)), intents)
        assertEquals(emptyList<Int>(), openedAlbums)
    }

    private fun show(uiState: AlbumsUiState) = composeRule.setContent {
        SparkTheme {
            AlbumsScreen(uiState = uiState, onIntent = intents::add, onAlbumClick = openedAlbums::add)
        }
    }
}

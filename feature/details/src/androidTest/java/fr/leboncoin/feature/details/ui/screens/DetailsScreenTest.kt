package fr.leboncoin.feature.details.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.adevinta.spark.SparkTheme
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.feature.details.ui.intents.DetailsIntent
import fr.leboncoin.feature.details.ui.states.DetailsUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DetailsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<DetailsIntent>()

    @Test
    fun favoriteAlbum_canBeToggled() {
        val album =
            Album(id = 7, albumId = 1, title = "My album", url = "", thumbnailUrl = "", isFavorite = true)
        show(DetailsUiState.Content(album))

        composeRule.onNodeWithText("My album").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Favorite").assertIsOn().performClick()

        assertEquals(listOf<DetailsIntent>(DetailsIntent.ToggleFavorite), intents)
    }

    @Test
    fun unknownAlbum_showsAMessageWithoutFavoriteButton() {
        show(DetailsUiState.NotFound)

        composeRule.onNodeWithText("This album is no longer available.").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Favorite").assertDoesNotExist()
    }

    private fun show(uiState: DetailsUiState) = composeRule.setContent {
        SparkTheme {
            DetailsScreen(uiState = uiState, onIntent = intents::add, onBackClick = {})
        }
    }
}

package fr.leboncoin.feature.albums.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adevinta.spark.ExperimentalSparkApi
import com.adevinta.spark.SparkTheme
import com.adevinta.spark.components.appbar.TopAppBar
import com.adevinta.spark.components.progress.Spinner
import com.adevinta.spark.components.scaffold.Scaffold
import com.adevinta.spark.components.text.Text
import fr.leboncoin.core.domain.enums.SyncError
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.feature.albums.R
import fr.leboncoin.feature.albums.ui.components.AlbumItem
import fr.leboncoin.feature.albums.ui.components.ErrorMessage
import fr.leboncoin.feature.albums.ui.intents.AlbumsIntent
import fr.leboncoin.feature.albums.ui.states.AlbumsUiState
import fr.leboncoin.feature.albums.viewmodels.AlbumsViewModel

@Composable
fun AlbumsRoute(
    onAlbumClick: (albumId: Int) -> Unit,
    viewModel: AlbumsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AlbumsScreen(uiState = uiState, onIntent = viewModel::onIntent, onAlbumClick = onAlbumClick)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSparkApi::class)
@Composable
internal fun AlbumsScreen(
    uiState: AlbumsUiState,
    onIntent: (AlbumsIntent) -> Unit,
    onAlbumClick: (albumId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorMessage = uiState.error?.let { stringResource(it.messageRes) }
    val onRetry = { onIntent(AlbumsIntent.Refresh) }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.albums_title)) }) },
    ) { innerPadding ->
        when {
            uiState.albums.isNotEmpty() -> Column(Modifier.padding(innerPadding.withoutBottom())) {
                if (errorMessage != null) ErrorMessage(errorMessage, onRetry)
                AlbumList(
                    albums = uiState.albums,
                    bottomInset = innerPadding.calculateBottomPadding(),
                    onAlbumClick = onAlbumClick,
                    onFavoriteClick = { onIntent(AlbumsIntent.ToggleFavorite(it)) },
                )
            }

            else -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    uiState.isLoading -> Spinner()
                    errorMessage != null -> ErrorMessage(errorMessage, onRetry)
                    else -> Text(stringResource(R.string.albums_empty))
                }
            }
        }
    }
}

@Composable
private fun AlbumList(
    albums: List<Album>,
    bottomInset: Dp,
    onAlbumClick: (albumId: Int) -> Unit,
    onFavoriteClick: (albumId: Int) -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        // The list scrolls behind the navigation bar, but its last album stops above it.
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomInset),
    ) {
        items(
            items = albums,
            key = { album -> album.id },
            contentType = { "album" },
        ) { album ->
            AlbumItem(
                album = album,
                onClick = { onAlbumClick(album.id) },
                onFavoriteClick = { onFavoriteClick(album.id) },
            )
        }
    }
}

@Composable
private fun PaddingValues.withoutBottom(): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(direction),
        top = calculateTopPadding(),
        end = calculateEndPadding(direction),
    )
}

@get:StringRes
private val SyncError.messageRes: Int
    get() = when (this) {
        SyncError.NETWORK -> R.string.albums_error_network
        SyncError.SERVER -> R.string.albums_error_server
        SyncError.INVALID_DATA -> R.string.albums_error_invalid_data
    }

@Preview
@Composable
private fun AlbumsScreenPreview() {
    SparkTheme {
        AlbumsScreen(
            uiState = AlbumsUiState(
                albums = List(3) {
                    Album(
                        id = it,
                        albumId = 1,
                        title = "Album title $it",
                        url = "",
                        thumbnailUrl = "",
                        isFavorite = it == 0,
                    )
                },
                isLoading = false,
                error = SyncError.NETWORK,
            ),
            onIntent = {},
            onAlbumClick = {},
        )
    }
}

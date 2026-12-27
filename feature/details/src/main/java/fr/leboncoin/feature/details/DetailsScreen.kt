package fr.leboncoin.feature.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adevinta.spark.ExperimentalSparkApi
import com.adevinta.spark.SparkTheme
import com.adevinta.spark.components.appbar.TopAppBar
import com.adevinta.spark.components.iconbuttons.IconButtonGhost
import com.adevinta.spark.components.iconbuttons.toggle.IconToggleButtonGhost
import com.adevinta.spark.components.iconbuttons.toggle.IconToggleButtonIcons
import com.adevinta.spark.components.progress.Spinner
import com.adevinta.spark.components.scaffold.Scaffold
import com.adevinta.spark.components.tags.TagTinted
import com.adevinta.spark.components.text.Text
import com.adevinta.spark.icons.ArrowLeft
import com.adevinta.spark.icons.LikeFill
import com.adevinta.spark.icons.LikeOutline
import com.adevinta.spark.icons.SparkIcons
import fr.leboncoin.core.domain.model.Album

private val MaxImageWidth = 480.dp

@Composable
fun DetailsRoute(
    onBackClick: () -> Unit,
    viewModel: DetailsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DetailsScreen(uiState = uiState, onIntent = viewModel::onIntent, onBackClick = onBackClick)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSparkApi::class)
@Composable
internal fun DetailsScreen(
    uiState: DetailsUiState,
    onIntent: (DetailsIntent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.details_title)) },
                navigationIcon = {
                    IconButtonGhost(
                        icon = SparkIcons.ArrowLeft,
                        onClick = onBackClick,
                        contentDescription = stringResource(R.string.details_back),
                    )
                },
                actions = {
                    if (uiState is DetailsUiState.Content) {
                        IconToggleButtonGhost(
                            checked = uiState.album.isFavorite,
                            onCheckedChange = { onIntent(DetailsIntent.ToggleFavorite) },
                            icons = IconToggleButtonIcons(
                                checked = SparkIcons.LikeFill,
                                unchecked = SparkIcons.LikeOutline,
                            ),
                            contentDescription = stringResource(R.string.details_favorite),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            when (uiState) {
                DetailsUiState.Loading -> Spinner()
                DetailsUiState.NotFound -> Text(stringResource(R.string.details_not_found))
                is DetailsUiState.Content -> AlbumDetails(uiState.album)
            }
        }
    }
}

@Composable
private fun AlbumDetails(album: Album) {
    val placeholder = ColorPainter(SparkTheme.colors.neutralContainer)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AsyncImage(
            model = album.url,
            // The title is read just after: describing the image would repeat it.
            contentDescription = null,
            modifier = Modifier.widthIn(max = MaxImageWidth).aspectRatio(1f),
            placeholder = placeholder,
            error = placeholder,
        )
        Text(text = album.title, style = SparkTheme.typography.headline1)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TagTinted(text = stringResource(R.string.details_album_number, album.albumId))
            TagTinted(text = stringResource(R.string.details_track_number, album.id))
        }
    }
}

@Preview
@Composable
private fun DetailsScreenPreview() {
    SparkTheme {
        DetailsScreen(
            uiState = DetailsUiState.Content(
                Album(id = 1, albumId = 1, title = "Album title", url = "", thumbnailUrl = "", isFavorite = true)
            ),
            onIntent = {},
            onBackClick = {},
        )
    }
}

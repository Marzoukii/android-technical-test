package fr.leboncoin.feature.albums.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.adevinta.spark.ExperimentalSparkApi
import com.adevinta.spark.SparkTheme
import com.adevinta.spark.components.card.Card
import com.adevinta.spark.components.tags.TagTinted
import com.adevinta.spark.components.text.Text
import fr.leboncoin.core.domain.model.Album
import fr.leboncoin.core.ui.FavoriteButton
import fr.leboncoin.feature.albums.R

private val ItemHeight = 120.dp

@OptIn(ExperimentalSparkApi::class)
@Composable
internal fun AlbumItem(
    album: Album,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val placeholder = ColorPainter(SparkTheme.colors.neutralContainer)

    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.heightIn(min = ItemHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = album.thumbnailUrl,
                // The title is read just after: describing the image would repeat it.
                contentDescription = null,
                modifier = Modifier.size(ItemHeight),
                placeholder = placeholder,
                error = placeholder,
                contentScale = ContentScale.Crop,
            )
            Column(
                modifier = Modifier.weight(1f).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = album.title,
                    style = SparkTheme.typography.caption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagTinted(text = stringResource(R.string.albums_album_number, album.albumId))
                    TagTinted(text = stringResource(R.string.albums_track_number, album.id))
                }
            }
            FavoriteButton(isFavorite = album.isFavorite, onClick = onFavoriteClick)
        }
    }
}

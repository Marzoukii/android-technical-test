package fr.leboncoin.feature.albums.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.adevinta.spark.ExperimentalSparkApi
import com.adevinta.spark.components.iconbuttons.toggle.IconToggleButtonGhost
import com.adevinta.spark.components.iconbuttons.toggle.IconToggleButtonIcons
import com.adevinta.spark.icons.LikeFill
import com.adevinta.spark.icons.LikeOutline
import com.adevinta.spark.icons.SparkIcons
import fr.leboncoin.feature.albums.R

@OptIn(ExperimentalSparkApi::class)
@Composable
internal fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconToggleButtonGhost(
        checked = isFavorite,
        onCheckedChange = { onClick() },
        icons = IconToggleButtonIcons(checked = SparkIcons.LikeFill, unchecked = SparkIcons.LikeOutline),
        contentDescription = stringResource(R.string.albums_favorite),
        modifier = modifier,
    )
}

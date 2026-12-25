package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import coil3.compose.AsyncImage
import com.kmpalette.rememberPaletteState
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/**
 * Tile colours already worked out, by artwork url. A tile that scrolls back into view takes its
 * colour from here at once; without it every return would flash the position colour first.
 */
private val artworkColors = mutableStateMapOf<String, Color>()

/** The brightest a tile may be and still carry its white title. */
private const val MAX_TILE_LUMINANCE = 0.32f

/**
 * A "Moods & genres" category tile: the category's name on one flat colour taken from its artwork,
 * with the artwork itself as a small square at the right.
 *
 * [artworkUrl] is null until resolved: the category list carries no artwork, so each cover costs a
 * browse of its own and arrives late, and some never arrive. Until then, and for those, the tile
 * takes the colour of its position in the grid ([colorIndex], see [categoryGradient]) and a tinted
 * block stands where the cover goes, so the tile is complete either way.
 */
@Composable
fun MoodCategoryCard(
    title: String,
    artworkUrl: String?,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val paletteState = rememberPaletteState()
    var bitmap by remember(artworkUrl) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(bitmap) {
        bitmap?.let { paletteState.generate(it) }
    }
    LaunchedEffect(artworkUrl) {
        if (artworkUrl == null) return@LaunchedEffect
        snapshotFlow { paletteState.palette }.collect { palette ->
            val picked = palette?.getColorFromPalette()
            // A palette with no usable swatch comes back fully transparent.
            if (picked != null && picked.alpha > 0f) artworkColors[artworkUrl] = picked.dimmedForWhiteText()
        }
    }
    val tileColor by animateColorAsState(
        targetValue = artworkUrl?.let { artworkColors[it] } ?: categoryGradient(colorIndex).first(),
        label = "mood_tile_color",
    )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(SonoraShapes.Media)
                .background(tileColor)
                .clickable(onClick = onClick)
                .padding(start = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = typo().titleSmall,
            color = SonoraColors.OnArtwork,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(SonoraShapes.Media)
                    .background(SonoraColors.OnArtwork.copy(alpha = 0.16f)),
        ) {
            if (artworkUrl != null) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onSuccess = {
                        if (artworkUrl !in artworkColors) bitmap = it.result.image.toImageBitmap()
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

/** This colour, darkened only as far as it needs to be for white text to stay readable on it. */
private fun Color.dimmedForWhiteText(): Color {
    val luminance = 0.299f * red + 0.587f * green + 0.114f * blue
    if (luminance <= MAX_TILE_LUMINANCE) return copy(alpha = 1f)
    val scale = MAX_TILE_LUMINANCE / luminance
    return Color(red = red * scale, green = green * scale, blue = blue * scale, alpha = 1f)
}

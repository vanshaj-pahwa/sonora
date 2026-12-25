package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/**
 * The colour of the artwork that is playing, held in one place so any screen can glow with it.
 *
 * The mini player already extracts a palette from the artwork it shows and is on screen whenever
 * something is loaded, so it is the one writer. [color] is snapshot state: reading it in
 * composition recomposes the reader when the track changes. It is [Color.Unspecified] until the
 * first artwork has been read.
 */
object ArtworkGlow {
    var color: Color by mutableStateOf(Color.Unspecified)
        private set

    /** A null colour, or the fully transparent one an empty palette yields, clears the glow. */
    fun update(color: Color?) {
        this.color = if (color == null || color.alpha == 0f) Color.Unspecified else color
    }
}

/**
 * The page background with a soft glow of [color] over it: one wide wash from the top start corner
 * and a fainter one from the end edge, both fading to nothing. Pass [ArtworkGlow.color] for the
 * artwork that is playing; [Color.Unspecified] draws the plain page.
 *
 * It draws no content of its own, so it works as a backdrop source: give it
 * `Modifier.fillMaxSize().layerBackdrop(backdrop)` and put the screen's glass parts next to it in
 * the same parent. They must be its siblings, never its children, or the glass samples the layer
 * it is drawn into.
 */
@Composable
fun ArtworkGlowBackground(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val page = MaterialTheme.colorScheme.background
    // Unspecified cannot be animated to, so no artwork is the page colour itself, which draws as
    // nothing. On a light page the colour is pulled most of the way to white to stay a tint.
    val target =
        when {
            color.isUnspecified -> page
            page.luminance() > 0.5f -> lerp(color, SonoraColors.GlassLight, 0.6f)
            else -> color
        }
    val glow by animateColorAsState(target, tween(600), label = "ArtworkGlow")
    Box(
        modifier
            .background(page)
            .drawBehind {
                if (size.minDimension <= 0f) return@drawBehind
                // The far stop is the same colour at zero alpha, not Color.Transparent: that one is
                // black, and fading toward it drags a grey band through the middle of the wash.
                val clear = glow.copy(alpha = 0f)
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = 0.55f), clear),
                        center = Offset(size.width * 0.1f, 0f),
                        radius = max(size.width, size.height * 0.6f),
                    ),
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = 0.28f), clear),
                        center = Offset(size.width, size.height * 0.62f),
                        radius = size.width * 0.8f,
                    ),
                )
            },
    )
}

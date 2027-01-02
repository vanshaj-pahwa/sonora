package app.vanshajpahwa.sonora.ui.screen.spotify

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.mainButtonColors
import app.vanshajpahwa.sonora.ui.component.quietButtonContentColor
import app.vanshajpahwa.sonora.ui.icon.Favorite
import app.vanshajpahwa.sonora.ui.icon.MusicNote
import app.vanshajpahwa.sonora.ui.icon.MusicNotesFilled
import app.vanshajpahwa.sonora.ui.icon.PlaylistPlay
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import coil3.compose.AsyncImage
import kotlin.math.abs

/** 0 at first, then springs to 1. It is 1 from the start when animations are off. */
@Composable
private fun rememberArrival(): Animatable<Float, *> {
    val reduceMotion = LocalReduceMotion.current
    val arrival = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(Unit) { arrival.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow)) }
    return arrival
}

/** Three cards that open like a hand: liked songs, a song and a playlist. */
@Composable
internal fun ImportHero(
    glass: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val open = rememberArrival()
    val (accent, onAccent) = mainButtonColors()
    val card = importCardFill(glass).compositeOver(scheme.background)
    val ink = if (glass) quietButtonContentColor() else scheme.onSurfaceVariant
    Box(modifier.fillMaxWidth().height(148.dp), contentAlignment = Alignment.Center) {
        HeroCard(SonoraIcons.Favorite, -1f, if (glass) Modifier.glassTile(0.3f, 0.22f) else Modifier.background(card), ink.copy(alpha = 0.8f)) { open.value }
        HeroCard(SonoraIcons.PlaylistPlay, 1f, if (glass) Modifier.glassTile(0.1f, 0.22f) else Modifier.background(card), ink.copy(alpha = 0.8f)) { open.value }
        HeroCard(SonoraIcons.MusicNotesFilled, 0f, if (glass) Modifier.glassTile(0.45f, 0.3f) else Modifier.background(accent), if (glass) ink else onAccent) { open.value }
    }
}

/** The fill of a card, tile or field on the import pages. */
@Composable
internal fun importCardFill(glass: Boolean): Color = if (glass) glassPageCardFill() else MaterialTheme.colorScheme.surfaceContainer

/**
 * Glass that hides the tile under it: the page with [blue] of its glow mixed in, a [light] that
 * fades downwards and a bright line along the top edge.
 */
@Composable
private fun Modifier.glassTile(
    blue: Float,
    light: Float,
): Modifier {
    val page = MaterialTheme.colorScheme.background
    val base = SonoraColors.PageGlow.copy(alpha = if (LocalIsDarkTheme.current) blue else blue * 0.4f).compositeOver(page)
    val shine = SonoraColors.GlassLight
    return background(base)
        .background(Brush.verticalGradient(listOf(shine.copy(alpha = light), shine.copy(alpha = light * 0.6f))))
        .border(1.dp, Brush.verticalGradient(0f to shine.copy(alpha = 0.45f), 0.5f to Color.Transparent), SonoraShapes.Container)
}

@Composable
private fun HeroCard(
    icon: ImageVector,
    place: Float,
    fill: Modifier,
    tint: Color,
    open: () -> Float,
) {
    Box(
        Modifier
            .size(96.dp)
            .graphicsLayer {
                translationX = place * 72.dp.toPx() * open()
                translationY = abs(place) * 10.dp.toPx() * open()
                rotationZ = place * 12f * open()
                val size = 1f - abs(place) * 0.1f
                scaleX = size
                scaleY = size
                shadowElevation = 12.dp.toPx()
                shape = SonoraShapes.Container
                clip = true
            }.then(fill),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(40.dp))
    }
}

@Composable
internal fun BigCover(
    cover: String?,
    glass: Boolean,
) {
    val arrival = rememberArrival()
    CoverTile(
        cover = cover,
        size = 232.dp,
        glass = glass,
        modifier =
            Modifier.graphicsLayer {
                val size = 0.88f + 0.12f * arrival.value
                scaleX = size
                scaleY = size
                alpha = arrival.value.coerceIn(0f, 1f)
                shadowElevation = if (cover == null) 0f else 20.dp.toPx()
                shape = SonoraShapes.Media
                clip = true
            },
    )
}

@Composable
internal fun SmallCover(
    cover: String?,
    glass: Boolean,
) = CoverTile(cover, 48.dp, glass)

/** A cover, or a note on a plain tile where there is none. */
@Composable
internal fun CoverTile(
    cover: String?,
    size: Dp,
    glass: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(size).clip(SonoraShapes.Media).background(importCardFill(glass)), contentAlignment = Alignment.Center) {
        if (cover == null) {
            Icon(
                imageVector = SonoraIcons.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size * 0.4f),
            )
        } else {
            AsyncImage(model = cover, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(size))
        }
    }
}

@Composable
internal fun SongNumber(number: Int) {
    Box(Modifier.widthIn(min = 32.dp).height(48.dp), contentAlignment = Alignment.Center) {
        Text("$number", style = typo().bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Lets a list fade out above the button under it, on any page colour. */
internal fun Modifier.fadedBottom(height: Dp = 32.dp): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val fade = height.toPx()
            drawRect(
                brush = Brush.verticalGradient(listOf(SonoraColors.Shade, Color.Transparent), startY = size.height - fade, endY = size.height),
                blendMode = BlendMode.DstIn,
            )
        }

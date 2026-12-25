package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.glass_strength_balanced
import app.vanshajpahwa.sonora.resources.glass_strength_clear
import app.vanshajpahwa.sonora.resources.glass_strength_description
import app.vanshajpahwa.sonora.resources.glass_strength_tinted
import app.vanshajpahwa.sonora.resources.glass_strength_title
import app.vanshajpahwa.sonora.ui.screen.home.SettingSegmentedRow
import app.vanshajpahwa.sonora.ui.theme.GlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalGlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.TileColors

private val PreviewHeight = 132.dp
private val PreviewBarHeight = 48.dp


/**
 * The glass strength choice: a live sample above three segments, Clear, Balanced and Tinted, as one
 * row of a settings group.
 *
 * The sample is drawn at the strength being picked, over colours and hard edges, which is where the
 * three strengths can be told apart. It keeps its own backdrop, so it can sit on a glass surface.
 *
 * @param value one of the `GLASS_STRENGTH_` values in [DataStoreManager].
 * @param onChange receives the value of the segment that was tapped.
 */
@Composable
fun GlassStrengthSetting(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options =
        listOf(
            PickerOption(DataStoreManager.GLASS_STRENGTH_CLEAR, stringResource(Res.string.glass_strength_clear)),
            PickerOption(DataStoreManager.GLASS_STRENGTH_BALANCED, stringResource(Res.string.glass_strength_balanced)),
            PickerOption(DataStoreManager.GLASS_STRENGTH_TINTED, stringResource(Res.string.glass_strength_tinted)),
        )
    // Follows the tap at once and falls back to the stored value when that arrives, so the
    // selection does not wait on the write.
    var candidate by remember(value) { mutableStateOf(value) }
    // A value this build does not know shows as Balanced, the fallback GlassStrength.fromKey applies.
    val selected = options.firstOrNull { it.value == candidate }?.value ?: DataStoreManager.GLASS_STRENGTH_BALANCED

    Column(modifier) {
        if (LocalSettingsSearchQuery.current.isBlank()) {
            GlassStrengthPreview(
                strength = GlassStrength.fromKey(selected),
                label = options.first { it.value == selected }.label,
            )
        }
        SettingSegmentedRow(
            title = stringResource(Res.string.glass_strength_title),
            options = options,
            selected = selected,
            onSelect = {
                candidate = it
                onChange(it)
            },
            searchTerms = stringResource(Res.string.glass_strength_description),
        )
    }
}

/**
 * Coloured rows with a glass bar across them. The rows are the backdrop source and the bar is their
 * sibling, never their child: glass inside the layer it samples is a render feedback loop.
 */
@Composable
private fun GlassStrengthPreview(
    strength: GlassStrength,
    label: String,
) {
    val isDark = LocalIsDarkTheme.current
    val veil = if (isDark) SonoraColors.GlassShade else SonoraColors.GlassLight
    val backdrop = rememberBackdrop(veil)
    val glass = isLiquidGlassSupported()
    Box(
        modifier =
            Modifier
                .padding(start = 16.dp, top = 12.dp, end = 16.dp)
                .fillMaxWidth()
                .height(PreviewHeight)
                .clip(SonoraShapes.Container),
    ) {
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .then(if (glass) Modifier.layerBackdrop(backdrop) else Modifier)
                    .background(
                        Brush.linearGradient(TileColors.SampleGlow),
                    ).drawBehind {
                        val tile = 22.dp.toPx()
                        val gap = 10.dp.toPx()
                        val inset = 16.dp.toPx()
                        val line = 6.dp.toPx()
                        val widths = floatArrayOf(0.52f, 0.36f, 0.6f, 0.44f)
                        var top = gap
                        var row = 0
                        while (top < size.height) {
                            drawRoundRect(
                                color = TileColors.SampleArt[row % TileColors.SampleArt.size],
                                topLeft = Offset(inset, top),
                                size = Size(tile, tile),
                                cornerRadius = CornerRadius(4.dp.toPx()),
                            )
                            drawRoundRect(
                                color = SonoraColors.OnArtwork.copy(alpha = 0.92f),
                                topLeft = Offset(inset + tile + gap, top + (tile - line) / 2f),
                                size = Size(size.width * widths[row % widths.size], line),
                                cornerRadius = CornerRadius(line / 2f),
                            )
                            top += tile + gap
                            row++
                        }
                    },
        )
        CompositionLocalProvider(LocalGlassStrength provides strength) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .height(PreviewBarHeight)
                        .then(
                            if (glass) {
                                Modifier.liquidGlass(backdrop, SonoraShapes.Capsule, interactive = false)
                            } else {
                                // Without runtime shaders there is no blur to show, only the veil.
                                Modifier
                                    .clip(SonoraShapes.Capsule)
                                    .background(veil.copy(alpha = (strength.surfaceOpacity + 0.25f).coerceAtMost(1f)))
                            },
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = typo().labelMedium,
                    color = if (isDark) SonoraColors.GlassLight else SonoraColors.GlassShade,
                    maxLines = 1,
                )
            }
        }
    }
}

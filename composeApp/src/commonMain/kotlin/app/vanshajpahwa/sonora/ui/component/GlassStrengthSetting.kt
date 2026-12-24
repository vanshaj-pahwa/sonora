package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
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
import app.vanshajpahwa.sonora.ui.theme.GlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalGlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource

private val PreviewHeight = 132.dp
private val PreviewBarHeight = 48.dp

/** Stand-ins for artwork in the sample, so the glass has colour behind it to blur. */
private val PreviewTiles =
    listOf(Color(0xFFC0392B), Color(0xFFB9770E), Color(0xFF1F7A8C), Color(0xFF6C4AB6))

/**
 * The glass strength choice: a live sample above three segments, Clear, Balanced and Tinted.
 *
 * The sample is drawn at the strength being picked, not at the one in force, so the difference
 * shows before the page is left. It keeps its own backdrop, so it can sit anywhere, including on a
 * glass surface.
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
    val title = stringResource(Res.string.glass_strength_title)
    val description = stringResource(Res.string.glass_strength_description)
    if (!settingMatchesQuery(LocalSettingsSearchQuery.current, title, description)) return

    val options =
        listOf(
            DataStoreManager.GLASS_STRENGTH_CLEAR to stringResource(Res.string.glass_strength_clear),
            DataStoreManager.GLASS_STRENGTH_BALANCED to stringResource(Res.string.glass_strength_balanced),
            DataStoreManager.GLASS_STRENGTH_TINTED to stringResource(Res.string.glass_strength_tinted),
        )
    // Follows the tap at once and falls back to the stored value when that arrives, so the sample
    // does not wait on the write.
    var candidate by remember(value) { mutableStateOf(value) }
    // A value this build does not know shows as Balanced, the fallback GlassStrength.fromKey applies.
    val selected = options.firstOrNull { it.first == candidate } ?: options[1]

    Column(modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = typo().labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = description,
            style = typo().bodyMedium,
        )
        Spacer(Modifier.height(12.dp))
        GlassStrengthPreview(
            strength = GlassStrength.fromKey(selected.first),
            label = selected.second,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(SonoraShapes.Capsule)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .selectableGroup()
                    .padding(4.dp),
        ) {
            options.forEach { (key, label) ->
                val isSelected = key == selected.first
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .clip(SonoraShapes.Capsule)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = {
                                    candidate = key
                                    onChange(key)
                                },
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = typo().labelMedium,
                        color =
                            if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        maxLines = 1,
                    )
                }
            }
        }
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
    val veil = if (isDark) Color.Black else Color.White
    val backdrop = rememberBackdrop(veil)
    val glass = isLiquidGlassSupported()
    Box(
        modifier =
            Modifier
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
                        Brush.linearGradient(
                            listOf(Color(0xFF7A2A1D), Color(0xFF1E3A5F), Color(0xFF6B4A12)),
                        ),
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
                                color = PreviewTiles[row % PreviewTiles.size],
                                topLeft = Offset(inset, top),
                                size = Size(tile, tile),
                                cornerRadius = CornerRadius(4.dp.toPx()),
                            )
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.92f),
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
                    color = if (isDark) Color.White else Color.Black,
                    maxLines = 1,
                )
            }
        }
    }
}

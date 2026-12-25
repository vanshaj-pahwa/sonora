package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.LocalAccentFill
import app.vanshajpahwa.sonora.ui.theme.LocalGlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import kotlin.math.max
import kotlin.math.min
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/**
 * One entry of a [ChoiceChipRow] or a [SwitchBar]. [key] identifies it, [label] is what is shown.
 * [icon] is drawn by chips only.
 */
@Immutable
data class Choice<T>(
    val key: T,
    val label: String,
    val icon: ImageVector? = null,
)

private val ChipHeight = 34.dp
private val ChipPadding = 13.dp
private val ChipGap = 8.dp
private val TouchHeight = 48.dp
private val FadeWidth = 32.dp

private const val SLIDE_MILLIS = 200
private const val MIN_CONTRAST = 4.5f
private const val MAX_SHADE = 0.25f

/** The most of the artwork colour the page glow ever shows, at its brightest corner. */
private const val GLOW_PEAK = 0.55f

/** How chips and switch bars are filled in the current theme. [shade] is black drawn under a fill. */
@Immutable
private data class ChoiceColors(
    val idleFill: Color,
    val idleText: Color,
    val selectedTop: Color,
    val selectedBottom: Color,
    val selectedText: Color,
    val barFill: Color,
    val edge: Color,
    val shade: Float,
)

@Composable
private fun choiceColors(): ChoiceColors {
    val dark = LocalIsDarkTheme.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    if (!rememberGlassTheme()) {
        val accent = LocalAccentFill.current
        val fill = if (dark) SonoraColors.GlassLight.copy(alpha = 0.08f) else SonoraColors.GlassShade.copy(alpha = 0.06f)
        return ChoiceColors(
            idleFill = fill,
            idleText = if (dark) SonoraColors.GlassLight else onSurface,
            selectedTop = accent.fill,
            selectedBottom = accent.fill,
            selectedText = accent.text,
            barFill = fill,
            edge = Color.Transparent,
            shade = 0f,
        )
    }
    val strength = LocalGlassStrength.current
    if (!dark) {
        return ChoiceColors(
            idleFill = SonoraColors.GlassLight.copy(alpha = 0.30f),
            idleText = onSurface,
            selectedTop = SonoraColors.GlassLight.copy(alpha = 0.70f),
            selectedBottom = SonoraColors.GlassLight.copy(alpha = 0.70f),
            selectedText = onSurface,
            barFill = SonoraColors.GlassLight.copy(alpha = 0.10f),
            edge = SonoraColors.GlassLight.copy(alpha = strength.highlightAlpha),
            shade = 0f,
        )
    }
    val page = MaterialTheme.colorScheme.background
    val artwork = ArtworkGlow.color
    val shade =
        remember(page, artwork, strength) {
            val behind = if (artwork.isUnspecified) page else lerp(page, artwork, GLOW_PEAK)
            shadeFor(behind, floor = min(strength.tintAlpha * 0.5f, MAX_SHADE))
        }
    return ChoiceColors(
        idleFill = SonoraColors.GlassLight.copy(alpha = 0.09f),
        idleText = SonoraColors.GlassLight.copy(alpha = 0.85f),
        selectedTop = SonoraColors.GlassLight.copy(alpha = 0.34f),
        selectedBottom = SonoraColors.GlassLight.copy(alpha = 0.20f),
        selectedText = SonoraColors.GlassLight,
        barFill = SonoraColors.GlassLight.copy(alpha = 0.10f),
        edge = SonoraColors.GlassLight.copy(alpha = strength.highlightAlpha),
        shade = shade,
    )
}

/**
 * How much black to put behind the glass fills so their text keeps [MIN_CONTRAST] against [behind],
 * from [floor] up to [MAX_SHADE].
 */
private fun shadeFor(
    behind: Color,
    floor: Float,
): Float {
    var shade = floor
    while (shade < MAX_SHADE) {
        val base = SonoraColors.GlassShade.copy(alpha = shade).compositeOver(behind.copy(alpha = 1f))
        val idle = SonoraColors.GlassLight.copy(alpha = 0.09f).compositeOver(base)
        // Text sits across the middle of the selected gradient.
        val selected = SonoraColors.GlassLight.copy(alpha = 0.27f).compositeOver(base)
        val idleText = SonoraColors.GlassLight.copy(alpha = 0.85f).compositeOver(idle)
        if (contrast(idleText, idle) >= MIN_CONTRAST && contrast(SonoraColors.GlassLight, selected) >= MIN_CONTRAST) break
        shade += 0.05f
    }
    return min(shade, MAX_SHADE)
}

private fun contrast(
    a: Color,
    b: Color,
): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
}

/** The selected fill: a vertical gradient, and on glass a line of light along the top edge. */
private fun DrawScope.drawSelected(
    colors: ChoiceColors,
    topLeft: Offset = Offset.Zero,
    size: Size = this.size,
) {
    val radius = CornerRadius(size.height / 2f)
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(colors.selectedTop, colors.selectedBottom),
                startY = topLeft.y,
                endY = topLeft.y + size.height,
            ),
        topLeft = topLeft,
        size = size,
        cornerRadius = radius,
    )
    if (colors.edge.alpha > 0f) {
        val line = 1.dp.toPx()
        drawRoundRect(
            brush =
                Brush.verticalGradient(
                    colors = listOf(colors.edge, colors.edge.copy(alpha = 0f)),
                    startY = topLeft.y,
                    endY = topLeft.y + size.height * 0.45f,
                ),
            topLeft = topLeft + Offset(line / 2f, line / 2f),
            size = Size(size.width - line, size.height - line),
            cornerRadius = radius,
            style = Stroke(width = line),
        )
    }
}

@Composable
private fun choiceLabelStyle(selected: Boolean): TextStyle =
    typo().bodyMedium.copy(fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)

/**
 * A capsule chip. As a filter, pass [selected] and it is announced as one of a group; with
 * [selected] null it is a plain button that does something once and never stays lit.
 *
 * Chips are never blurred, on any theme, so a row of them can sit on a glass surface.
 *
 * @param showClear draws an x after the label, for a chip whose second tap removes the choice.
 */
@Composable
fun ChoiceChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    icon: ImageVector? = null,
    showClear: Boolean = false,
) {
    val colors = choiceColors()
    val isSelected = selected == true
    val source = remember { MutableInteractionSource() }
    val textColor = if (isSelected) colors.selectedText else colors.idleText
    Box(
        modifier =
            modifier
                .heightIn(min = TouchHeight)
                .then(
                    if (selected != null) {
                        Modifier.selectable(
                            selected = selected,
                            interactionSource = source,
                            indication = null,
                            role = Role.RadioButton,
                            onClick = onClick,
                        )
                    } else {
                        Modifier.clickable(
                            interactionSource = source,
                            indication = null,
                            role = Role.Button,
                            onClick = onClick,
                        )
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
                Modifier
                    .clip(SonoraShapes.Capsule)
                    .drawBehind {
                        if (colors.shade > 0f) drawRect(SonoraColors.GlassShade.copy(alpha = colors.shade))
                        if (isSelected) drawSelected(colors) else drawRect(colors.idleFill)
                    }.indication(source, LocalIndication.current)
                    // A minimum, so the capsule grows with the largest system font sizes.
                    .heightIn(min = ChipHeight)
                    .padding(horizontal = ChipPadding, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = choiceLabelStyle(isSelected),
                color = textColor,
                maxLines = 1,
            )
            if (showClear) {
                Spacer(Modifier.width(6.dp))
                Icon(SonoraIcons.Close, contentDescription = null, tint = textColor, modifier = Modifier.size(14.dp))
            }
        }
    }
}

/**
 * A scrolling row of [ChoiceChip]s with one of them selected. The row fades out at the right edge
 * while there is more to see, and the selected chip is scrolled fully into view.
 *
 * @param clearKey the choice that draws an x while it is selected, or null for none.
 */
@Composable
fun <T> ChoiceChipRow(
    choices: List<Choice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    clearKey: T? = null,
) {
    val state = rememberLazyListState()
    val reduceMotion = LocalReduceMotion.current
    val fadePx = with(LocalDensity.current) { FadeWidth.toPx() }
    val selectedIndex = choices.indexOfFirst { it.key == selected }
    LaunchedEffect(selectedIndex, choices.size) {
        if (selectedIndex < 0) return@LaunchedEffect
        if (state.layoutInfo.visibleItemsInfo.none { it.index == selectedIndex }) {
            if (reduceMotion) state.scrollToItem(selectedIndex) else state.animateScrollToItem(selectedIndex)
        }
        val info = state.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == selectedIndex } ?: return@LaunchedEffect
        val end = info.viewportEndOffset - info.afterContentPadding
        val overflow = item.offset + item.size - (end - if (state.canScrollForward) fadePx else 0f)
        val delta =
            when {
                item.offset < 0 -> item.offset.toFloat()
                // Never past the chip's own start, for one wider than the row.
                overflow > 0f -> min(overflow, item.offset.toFloat())
                else -> 0f
            }
        if (delta != 0f) state.animateScrollBy(delta, if (reduceMotion) snap() else tween(SLIDE_MILLIS))
    }
    LazyRow(
        state = state,
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    if (state.canScrollForward) {
                        val ltr = layoutDirection == LayoutDirection.Ltr
                        val fade = min(FadeWidth.toPx(), size.width)
                        val start = if (ltr) size.width - fade else 0f
                        drawRect(
                            brush =
                                Brush.horizontalGradient(
                                    colors =
                                        if (ltr) {
                                            listOf(SonoraColors.GlassShade, Color.Transparent)
                                        } else {
                                            listOf(Color.Transparent, SonoraColors.GlassShade)
                                        },
                                    startX = start,
                                    endX = start + fade,
                                ),
                            topLeft = Offset(start, 0f),
                            size = Size(fade, size.height),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                }.selectableGroup(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(ChipGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(choices) { _, choice ->
            val isSelected = choice.key == selected
            ChoiceChip(
                label = choice.label,
                onClick = { onSelect(choice.key) },
                selected = isSelected,
                icon = choice.icon,
                showClear = isSelected && clearKey != null && choice.key == clearKey,
            )
        }
    }
}

/**
 * Two to four fixed choices in one full-width capsule; the selected part slides to the new choice.
 * When a label does not fit its part, which happens at the largest font sizes, the same choices are
 * shown as a [ChoiceChipRow].
 *
 * @param backdrop with the glass theme on, what the bar blurs. It must be a sibling of the element
 * that records it, never inside it. Without one the bar is a plain veil, which is right for a bar
 * inside scrolling content, on a sheet or on another glass surface.
 */
@Composable
fun <T> SwitchBar(
    choices: List<Choice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: PlatformBackdrop? = null,
) {
    if (choices.isEmpty()) return
    val colors = choiceColors()
    val glass = rememberGlassTheme()
    val reduceMotion = LocalReduceMotion.current
    val measurer = rememberTextMeasurer()
    val style = choiceLabelStyle(selected = true)
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val partWidth: Dp = (maxWidth - BarInset * 2) / choices.size
        val fits =
            remember(choices, style, partWidth, density) {
                val room = with(density) { (partWidth - PartPadding * 2).toPx() }
                choices.all { measurer.measure(it.label, style, maxLines = 1, softWrap = false).size.width <= room }
            }
        if (!fits) {
            ChoiceChipRow(choices, selected, onSelect, contentPadding = PaddingValues(0.dp))
            return@BoxWithConstraints
        }
        val selectedIndex = choices.indexOfFirst { it.key == selected }
        val position by animateFloatAsState(
            targetValue = max(selectedIndex, 0).toFloat(),
            animationSpec = if (reduceMotion) snap() else tween(SLIDE_MILLIS),
            label = "SwitchBarPosition",
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (glass && backdrop != null) {
                            Modifier.liquidGlassPanel(backdrop, SonoraShapes.Capsule)
                        } else {
                            Modifier.clip(SonoraShapes.Capsule)
                        },
                    ).drawBehind {
                        if (colors.shade > 0f && backdrop == null) drawRect(SonoraColors.GlassShade.copy(alpha = colors.shade))
                        drawRect(colors.barFill)
                        if (selectedIndex >= 0) {
                            val inset = BarInset.toPx()
                            val part = (size.width - inset * 2) / choices.size
                            val slot = if (layoutDirection == LayoutDirection.Ltr) position else choices.size - 1 - position
                            drawSelected(
                                colors = colors,
                                topLeft = Offset(inset + part * slot, inset),
                                size = Size(part, size.height - inset * 2),
                            )
                        }
                    }.padding(horizontal = BarInset)
                    .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            choices.forEach { choice ->
                val isSelected = choice.key == selected
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .clip(SonoraShapes.Capsule)
                            .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(choice.key) }
                            .heightIn(min = TouchHeight)
                            .padding(horizontal = PartPadding, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = choice.label,
                        style = choiceLabelStyle(isSelected),
                        color = if (isSelected) colors.selectedText else colors.idleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private val BarInset = 3.dp
private val PartPadding = 6.dp

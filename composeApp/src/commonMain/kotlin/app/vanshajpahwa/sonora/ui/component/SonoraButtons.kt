package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.ui.theme.LocalAccentFill
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo

// The three buttons of the app, all capsules. Main is the one most important action of a screen or
// sheet, Quiet is every other button with text, and QuietIconButton is Quiet as a circle. A button
// that is only text, such as Skip, is a TextButton and not one of these.

/**
 * The height of a button: 48dp on a page or sheet, 36dp inside a card or row. A 36dp button still
 * answers touches over 48dp, because a clickable smaller than the minimum touch target is hit
 * tested beyond its bounds.
 */
enum class SonoraButtonSize(
    internal val height: Dp,
    internal val iconSize: Dp,
    internal val horizontalPadding: Dp,
    internal val iconGap: Dp,
) {
    Page(height = 48.dp, iconSize = 20.dp, horizontalPadding = 20.dp, iconGap = 8.dp),
    Card(height = 36.dp, iconSize = 18.dp, horizontalPadding = 14.dp, iconGap = 6.dp),
}

/** The space between two buttons that sit side by side. */
val SonoraButtonGap = 10.dp

/** The space above and below text that wraps inside a button. */
private val WrappedTextPadding = 8.dp

private const val DISABLED_ALPHA = 0.4f

private val GlassInk = SonoraColors.Ink

/** Fill and content colour of a Main button in the current theme. */
@Composable
fun mainButtonColors(): Pair<Color, Color> {
    val glass = rememberGlassTheme()
    val dark = LocalIsDarkTheme.current
    val accent = LocalAccentFill.current
    return when {
        !glass -> accent.fill to accent.text
        dark -> SonoraColors.GlassLight to GlassInk
        else -> GlassInk to SonoraColors.GlassLight
    }
}

/** Content colour of a Quiet button in the current theme. */
@Composable
fun quietButtonContentColor(): Color = if (LocalIsDarkTheme.current) SonoraColors.GlassLight else MaterialTheme.colorScheme.onSurface

/**
 * The fill of a Quiet button. On the glass theme it is a white gradient with a light line along
 * the top edge, over a blur of [backdrop].
 *
 * @param backdrop the backdrop of a sibling source. Null on a card, a sheet or any other glass,
 * where the fill is drawn without a blur.
 */
@Composable
fun Modifier.quietButtonSurface(backdrop: PlatformBackdrop? = null): Modifier {
    val shape = SonoraShapes.Capsule
    val dark = LocalIsDarkTheme.current
    if (!rememberGlassTheme()) {
        return clip(shape).background(if (dark) SonoraColors.GlassLight.copy(alpha = 0.10f) else SonoraColors.GlassShade.copy(alpha = 0.06f))
    }
    val blurred = if (backdrop != null && isLiquidGlassSupported()) liquidGlassButtonBlur(backdrop, shape) else this
    return if (dark) {
        blurred
            .clip(shape)
            .background(Brush.verticalGradient(listOf(SonoraColors.GlassLight.copy(alpha = 0.20f), SonoraColors.GlassLight.copy(alpha = 0.11f))))
            // The brush runs out halfway down, so only the top edge carries the line.
            .border(1.dp, Brush.verticalGradient(0f to SonoraColors.GlassLight.copy(alpha = 0.35f), 0.5f to Color.Transparent), shape)
    } else {
        blurred.clip(shape).background(SonoraColors.GlassLight.copy(alpha = 0.60f))
    }
}

/**
 * The one most important action of a screen or sheet.
 *
 * @param leading drawn in place of [icon] and given the content colour, for an icon that changes
 * with state, such as play and pause.
 */
@Composable
fun MainButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    size: SonoraButtonSize = SonoraButtonSize.Page,
    leading: (@Composable (tint: Color) -> Unit)? = null,
) {
    val (fill, content) = mainButtonColors()
    val source = remember { MutableInteractionSource() }
    Row(
        modifier =
            Modifier
                .pressScale(source)
                .then(modifier)
                .height(size.height)
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .clip(SonoraShapes.Capsule)
                .background(fill)
                .clickable(
                    interactionSource = source,
                    indication = ripple(color = content),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).padding(horizontal = size.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(size.iconGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading(content)
        } else if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = content, modifier = Modifier.size(size.iconSize))
        }
        Text(
            text = text,
            color = content,
            style = typo().labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Every button with text that is not the Main one. When [text] does not fit on one line in the
 * width the button is given, the button shows [icon] alone and keeps [text] as its spoken label.
 * Without an icon the text stays and is cut with an ellipsis.
 *
 * @param backdrop the backdrop of a sibling source, blurred behind the button on the glass theme.
 * Null on a card, a sheet or any other glass. The button must never sit inside the element that
 * carries this backdrop.
 * @param contentColor for the red words of a button that deletes something.
 * @param keepText keeps the text at any width. Text too long for one line wraps and the button grows.
 */
@Composable
fun QuietButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    size: SonoraButtonSize = SonoraButtonSize.Page,
    backdrop: PlatformBackdrop? = null,
    contentColor: Color? = null,
    horizontalPadding: Dp = size.horizontalPadding,
    keepText: Boolean = false,
) {
    val content = contentColor ?: quietButtonContentColor()
    val source = remember { MutableInteractionSource() }
    Box(
        modifier =
            Modifier
                .pressScale(source)
                .then(modifier)
                .then(if (keepText) Modifier.heightIn(min = size.height) else Modifier.height(size.height))
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .quietButtonSurface(backdrop)
                .clickable(
                    interactionSource = source,
                    indication = ripple(color = content),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Layout(
            content = {
                if (icon != null) {
                    Icon(imageVector = icon, contentDescription = null, tint = content, modifier = Modifier.size(size.iconSize))
                }
                Text(
                    text = text,
                    color = content,
                    style = typo().labelLarge,
                    textAlign = TextAlign.Center,
                    maxLines = if (keepText) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.clearAndSetSemantics { contentDescription = text },
        ) { measurables, constraints ->
            val height = size.height.roundToPx()
            val padding = horizontalPadding.roundToPx()
            val iconPlaceable = if (icon != null) measurables.first().measure(Constraints()) else null
            val textMeasurable = measurables.last()
            val iconSpace = if (iconPlaceable != null) iconPlaceable.width + size.iconGap.roundToPx() else 0
            val wanted = 2 * padding + iconSpace + textMeasurable.maxIntrinsicWidth(height)
            if (!keepText && iconPlaceable != null && constraints.hasBoundedWidth && wanted > constraints.maxWidth) {
                val width = height.coerceIn(constraints.minWidth, maxOf(constraints.minWidth, constraints.maxWidth))
                layout(width, height) {
                    iconPlaceable.place((width - iconPlaceable.width) / 2, (height - iconPlaceable.height) / 2)
                }
            } else {
                val textMax =
                    if (constraints.hasBoundedWidth) {
                        (constraints.maxWidth - 2 * padding - iconSpace).coerceAtLeast(0)
                    } else {
                        Constraints.Infinity
                    }
                val textPlaceable = textMeasurable.measure(Constraints(maxWidth = textMax))
                val group = iconSpace + textPlaceable.width
                val width = (2 * padding + group).coerceIn(constraints.minWidth, maxOf(constraints.minWidth, constraints.maxWidth))
                val fullHeight = if (keepText) maxOf(height, textPlaceable.height + 2 * WrappedTextPadding.roundToPx()) else height
                layout(width, fullHeight) {
                    val start = (width - group) / 2
                    iconPlaceable?.place(start, (fullHeight - iconPlaceable.height) / 2)
                    textPlaceable.place(start + iconSpace, (fullHeight - textPlaceable.height) / 2)
                }
            }
        }
    }
}

/**
 * Quiet as a circle with only an icon.
 *
 * @param backdrop as for [QuietButton].
 * @param content drawn in place of [icon] and given the content colour, for a control that shows
 * more than a still icon, such as download progress.
 */
@Composable
fun QuietIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: SonoraButtonSize = SonoraButtonSize.Page,
    backdrop: PlatformBackdrop? = null,
    content: (@Composable (tint: Color) -> Unit)? = null,
) {
    val tint = quietButtonContentColor()
    val source = remember { MutableInteractionSource() }
    Box(
        modifier =
            Modifier
                .pressScale(source)
                .then(modifier)
                .size(size.height)
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .quietButtonSurface(backdrop)
                .clickable(
                    interactionSource = source,
                    indication = ripple(color = tint),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).then(
                    if (contentDescription != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (content != null) {
            content(tint)
        } else {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(size.iconSize + 2.dp))
        }
    }
}

/**
 * A circle in the Main colours with only an icon, [diameter] across inside a 48dp touch target.
 * For the Play of a scrolled header, where there is no room for the text of a [MainButton].
 *
 * @param content drawn in place of [icon] and given the content colour.
 */
@Composable
fun MainIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    diameter: Dp = 40.dp,
    content: (@Composable (tint: Color) -> Unit)? = null,
) {
    val (fill, tint) = mainButtonColors()
    val source = remember { MutableInteractionSource() }
    Box(
        modifier =
            Modifier
                .pressScale(source)
                .then(modifier)
                .size(48.dp)
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).then(
                    if (contentDescription != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(diameter).clip(SonoraShapes.Capsule).background(fill),
            contentAlignment = Alignment.Center,
        ) {
            if (content != null) {
                content(tint)
            } else {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
        }
    }
}

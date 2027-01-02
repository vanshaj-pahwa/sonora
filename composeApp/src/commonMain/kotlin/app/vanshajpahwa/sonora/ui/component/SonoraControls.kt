package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource

/**
 * An icon that can be pressed and has no surface of its own, for rows, bars and the player. A
 * button that stands alone on a page is a [QuietIconButton]. It shrinks while it is pressed.
 *
 * @param contentDescription left out when [content] carries its own.
 */
@Composable
fun PlainIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed = Modifier.pressScale(source).then(modifier)
    IconButton(
        onClick = onClick,
        modifier =
            if (contentDescription != null) pressed.semantics { this.contentDescription = contentDescription } else pressed,
        enabled = enabled,
        interactionSource = source,
        content = content,
    )
}

/**
 * Words that can be pressed, inside a page: "See all", "Clear", "Show more". Never on a dialog.
 *
 * @param contentPadding zero where the words line up with the text above or below them.
 */
@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
) {
    val source = remember { MutableInteractionSource() }
    TextButton(
        onClick = onClick,
        modifier = Modifier.pressScale(source).then(modifier),
        enabled = enabled,
        contentPadding = contentPadding,
        interactionSource = source,
    ) {
        Text(
            text = text,
            style = typo().labelLarge,
            color = if (enabled) color else color.copy(alpha = color.alpha * 0.4f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** On or off. In a row that is itself the target, [onCheckedChange] is null. */
@Composable
fun SonoraSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val (fill, content) = mainButtonColors()
    val scheme = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors =
            SwitchDefaults.colors(
                checkedTrackColor = fill,
                checkedThumbColor = content,
                checkedBorderColor = Color.Transparent,
                uncheckedTrackColor = scheme.onSurface.copy(alpha = 0.10f),
                uncheckedThumbColor = scheme.onSurfaceVariant,
                uncheckedBorderColor = scheme.onSurface.copy(alpha = 0.24f),
            ),
    )
}

/** The mark of a choice that can be combined with others. The row around it is the target. */
@Composable
fun CheckMark(
    checked: Boolean,
    modifier: Modifier = Modifier,
    fill: Color = mainButtonColors().first,
    tick: Color = mainButtonColors().second,
) {
    val line = rememberSurfaceDarkColors().subtitle
    Box(
        modifier
            .size(24.dp)
            .clip(CircleShape)
            .then(if (checked) Modifier.background(fill) else Modifier.border(1.5.dp, line, CircleShape)),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) Icon(SonoraIcons.Check, contentDescription = null, tint = tick, modifier = Modifier.size(16.dp))
    }
}

/** The app's slider. The player passes its own [thumb] and [track]; everything else uses these. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SonoraSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = sonoraSliderColors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    steps: Int = 0,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    thumb: @Composable (SliderState) -> Unit = {
        SliderDefaults.Thumb(interactionSource = interactionSource, colors = colors, enabled = enabled)
    },
    track: @Composable (SliderState) -> Unit = { state ->
        SliderDefaults.Track(colors = colors, enabled = enabled, sliderState = state)
    },
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        interactionSource = interactionSource,
        steps = steps,
        thumb = thumb,
        track = track,
        valueRange = valueRange,
    )
}

@Composable
fun sonoraSliderColors(): SliderColors {
    val colors = rememberSurfaceDarkColors()
    val (fill, _) = mainButtonColors()
    return SliderDefaults.colors(
        thumbColor = fill,
        activeTrackColor = fill,
        inactiveTrackColor = colors.content.copy(alpha = 0.16f),
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
    )
}

/**
 * How far something is. A null [progress] means that is not known, and the bar keeps moving.
 *
 * @param gapSize the space between the part that is done and the rest. The player's bars have one.
 */
@Composable
fun SonoraProgressBar(
    progress: (() -> Float)?,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = color.copy(alpha = 0.16f),
    gapSize: Dp = 0.dp,
) {
    if (progress == null) {
        LinearProgressIndicator(modifier = modifier, color = color, trackColor = trackColor)
    } else {
        LinearProgressIndicator(
            progress = progress,
            modifier = modifier,
            color = color,
            trackColor = trackColor,
            gapSize = gapSize,
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun fieldColors(container: Color? = null): TextFieldColors {
    val colors = rememberSurfaceDarkColors()
    val fill = container ?: colors.content.copy(alpha = 0.08f)
    return TextFieldDefaults.colors(
        focusedContainerColor = fill,
        unfocusedContainerColor = fill,
        disabledContainerColor = fill,
        errorContainerColor = fill,
        focusedTextColor = colors.content,
        unfocusedTextColor = colors.content,
        errorTextColor = colors.content,
        focusedLabelColor = colors.subtitle,
        unfocusedLabelColor = colors.subtitle,
        focusedPlaceholderColor = colors.subtitle,
        unfocusedPlaceholderColor = colors.subtitle,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
        cursorColor = MaterialTheme.colorScheme.primary,
    )
}

/**
 * Where something is typed, on a sheet or in a page. [error] replaces [help] under the field.
 *
 * @param textStyle the size of what is typed and of the [placeholder], where the usual one is too large.
 * @param container the fill, for a field that stands between cards of a page.
 */
@Composable
fun SonoraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    help: String? = null,
    error: String? = null,
    isError: Boolean = error != null,
    prefix: String? = null,
    suffix: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    textStyle: TextStyle? = null,
    container: Color? = null,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        textStyle = textStyle ?: typo().labelMedium,
        label = label?.let { { Text(it) } },
        placeholder =
            placeholder?.let {
                { if (textStyle == null) Text(it) else Text(it, style = textStyle, color = rememberSurfaceDarkColors().subtitle) }
            },
        prefix = prefix?.let { { Text(it) } },
        suffix = suffix?.let { { Text(it) } },
        leadingIcon = leading,
        trailingIcon = trailing,
        supportingText = supporting(help, error),
        isError = isError,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = SonoraShapes.Container,
        colors = fieldColors(container),
    )
}

/** [SonoraTextField] for a caller that also keeps the cursor and the selection. */
@Composable
fun SonoraTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    help: String? = null,
    error: String? = null,
    isError: Boolean = error != null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        textStyle = typo().labelMedium,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        trailingIcon = trailing,
        supportingText = supporting(help, error),
        isError = isError,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = SonoraShapes.Container,
        colors = fieldColors(),
    )
}

@Composable
private fun supporting(
    help: String?,
    error: String?,
): (@Composable () -> Unit)? {
    val text = error ?: help ?: return null
    val color = if (error != null) dangerColor() else rememberSurfaceDarkColors().subtitle
    return { Text(text = text, style = typo().bodyMedium, color = color) }
}

/**
 * The bar at the top of a page that has a plain title. It has no fill: on the glass theme a
 * [GlassPinnedBar] goes behind it, otherwise the caller puts the fill in [modifier].
 *
 * @param onBack null on a page with nothing to go back to.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SonoraTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    centered: Boolean = false,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    actions: @Composable RowScope.() -> Unit = {},
) {
    SonoraTopBar(
        title = {
            Text(text = title, style = typo().titleMedium, color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        modifier = modifier,
        navigation = {
            if (onBack != null) {
                Box(Modifier.padding(horizontal = 5.dp)) { BackButton(onBack, tint = contentColor) }
            }
        },
        centered = centered,
        windowInsets = windowInsets,
        contentColor = contentColor,
        actions = actions,
    )
}

/** [SonoraTopBar] for a title or a start button that is more than words and an arrow. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SonoraTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigation: @Composable () -> Unit = {},
    centered: Boolean = false,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors =
        TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            titleContentColor = contentColor,
            navigationIconContentColor = contentColor,
            actionIconContentColor = contentColor,
        )
    if (centered) {
        CenterAlignedTopAppBar(
            title = title,
            modifier = modifier,
            navigationIcon = navigation,
            actions = actions,
            windowInsets = windowInsets,
            colors = colors,
        )
    } else {
        TopAppBar(
            title = title,
            modifier = modifier,
            navigationIcon = navigation,
            actions = actions,
            windowInsets = windowInsets,
            colors = colors,
        )
    }
}

/** The arrow that leaves a page. */
@Composable
fun BackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    icon: ImageVector = SonoraIcons.ArrowBackIosNew,
) {
    PlainIconButton(onClick = onBack, modifier = modifier) {
        Icon(imageVector = icon, contentDescription = stringResource(Res.string.navigate_back), tint = tint, modifier = Modifier.size(24.dp))
    }
}

/** Draws [side] when every one of [labels] fits on one line of half the width, and [stacked] otherwise. */
@Composable
internal fun FitOrStack(
    labels: List<String>,
    side: @Composable () -> Unit,
    stacked: @Composable () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val style = typo().labelLarge
    BoxWithConstraints {
        val room = constraints.maxWidth / 2 - with(LocalDensity.current) { 44.dp.roundToPx() }
        val fits = labels.all { measurer.measure(it, style, maxLines = 1).size.width <= room }
        if (fits) side() else stacked()
    }
}

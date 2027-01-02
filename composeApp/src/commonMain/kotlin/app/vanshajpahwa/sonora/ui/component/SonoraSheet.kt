package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.LocalForceDarkText
import app.vanshajpahwa.sonora.ui.screen.flight.TwoButtons
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import kotlinx.coroutines.launch

/** The space between the edge of a sheet and what is on it. */
val SheetPadding = 16.dp

private val SheetBoxWidth = 480.dp

private const val DISABLED_ALPHA = 0.4f

/** A button at the foot of a [SonoraSheet]. The sheet slides away before [onClick] runs, unless [closes] is false. */
class SheetButton(
    val text: String,
    val enabled: Boolean = true,
    val closes: Boolean = true,
    val onClick: () -> Unit,
)

/** What the content of a [SonoraSheet] can ask of it. */
@Stable
class SheetControl internal constructor(
    private val onClose: (() -> Unit) -> Unit,
) {
    /** Slides the sheet away, dismisses it, then runs [then]. A second call while closing does nothing. */
    fun close(then: () -> Unit = {}) = onClose(then)
}

/**
 * The bottom sheet for picking, typing or managing something. It draws the handle, the title, the
 * background for the current theme and the buttons at the foot, and shows messages over itself.
 *
 * [content] is given the [SheetControl] that closes the sheet. It has no side padding, so that rows can be tapped from edge to edge. Text and fields use
 * [SheetPadding].
 *
 * @param title left out when [header] says what the sheet is about, for example with a cover.
 * @param scrolls false when [content] holds a lazy list, which scrolls by itself.
 * @param fullHeight whether the sheet fills the screen from the start.
 * @param box on a wide window, a narrow sheet centred over the page beside the side bar, with its
 * buttons next to each other.
 * @param solid whether nothing of the page behind shows through on the glass theme.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SonoraSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    header: (@Composable ColumnScope.(sheet: SheetControl) -> Unit)? = null,
    mainButton: SheetButton? = null,
    quietButton: SheetButton? = null,
    scrolls: Boolean = true,
    fullHeight: Boolean = false,
    solid: Boolean = false,
    box: Boolean = false,
    content: @Composable ColumnScope.(sheet: SheetControl) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val latestDismiss by rememberUpdatedState(onDismiss)
    var closing by remember { mutableStateOf(false) }
    val control =
        remember(sheetState) {
            SheetControl { then ->
                if (!closing) {
                    closing = true
                    coroutineScope.launch {
                        try {
                            sheetState.hide()
                        } finally {
                            latestDismiss()
                            then()
                        }
                    }
                }
            }
        }
    val colors = rememberSurfaceDarkColors()
    val beside = LocalSideBarInset.current
    val isBox = box && beside > 0.dp
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = if (isBox) Modifier.padding(start = beside) else Modifier,
        sheetMaxWidth = if (isBox) SheetBoxWidth else BottomSheetDefaults.SheetMaxWidth,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = colors.content,
        dragHandle = null,
        scrimColor = SonoraColors.Scrim,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            GlassSheetCard(
                modifier = modifier.fillMaxWidth().then(if (fullHeight) Modifier.fillMaxHeight() else Modifier),
                solid = solid,
            ) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
                    SheetHandle(Modifier.align(Alignment.CenterHorizontally))
                    if (title != null) {
                        Text(
                            text = title,
                            style = typo().titleMedium,
                            color = colors.content,
                            modifier =
                                Modifier
                                    .padding(horizontal = SheetPadding)
                                    .padding(top = 14.dp, bottom = 12.dp)
                                    .semantics { heading() },
                        )
                    }
                    if (header != null) header(control)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = fullHeight)
                            .then(if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                    ) {
                        content(control)
                    }
                    if (mainButton != null || quietButton != null) {
                        SheetButtons(mainButton, quietButton, control, sideBySide = isBox)
                    } else {
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
            // The sheet is a window of its own, above the message host of the page under it.
            AppSnackbarHost(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun SheetButtons(
    main: SheetButton?,
    quiet: SheetButton?,
    sheet: SheetControl,
    sideBySide: Boolean = false,
) {
    fun press(button: SheetButton) = if (button.closes) sheet.close(button.onClick) else button.onClick()
    if (sideBySide && main != null && quiet != null) {
        Box(Modifier.padding(SheetPadding)) {
            TwoButtons(
                labels = listOf(quiet.text, main.text),
                first = { QuietButton(text = quiet.text, onClick = { press(quiet) }, enabled = quiet.enabled, modifier = it) },
                second = { MainButton(text = main.text, onClick = { press(main) }, enabled = main.enabled, modifier = it) },
            )
        }
        return
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = SheetPadding).padding(top = 16.dp, bottom = 16.dp)) {
        if (main != null) {
            MainButton(text = main.text, onClick = { press(main) }, enabled = main.enabled, modifier = Modifier.fillMaxWidth())
        }
        if (main != null && quiet != null) Spacer(Modifier.height(SonoraButtonGap))
        if (quiet != null) {
            QuietButton(text = quiet.text, onClick = { press(quiet) }, enabled = quiet.enabled, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** The short bar at the top of a sheet that says it can be dragged away. */
@Composable
fun SheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier
            .padding(top = 10.dp)
            .size(width = 36.dp, height = 4.dp)
            .clip(SonoraShapes.Capsule)
            .background(rememberSurfaceDarkColors().content.copy(alpha = 0.3f)),
    )
}

/** The small grey label above a group of rows or a field on a sheet. */
@Composable
fun SheetLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = typo().bodyMedium,
        color = rememberSurfaceDarkColors().subtitle,
        modifier = modifier.padding(horizontal = SheetPadding).padding(top = 12.dp, bottom = 6.dp),
    )
}

/** Running text on a sheet. */
@Composable
fun SheetText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = typo().bodyMedium,
        color = rememberSurfaceDarkColors().subtitle,
        modifier = modifier.padding(horizontal = SheetPadding, vertical = 4.dp),
    )
}

/** Red that can be read on a card or a sheet, for the words of an action that deletes. */
@Composable
fun dangerColor(): Color =
    if (LocalIsDarkTheme.current || LocalForceDarkText.current) SonoraColors.DangerOnDark else SonoraColors.DangerOnLight

/**
 * One row of a sheet: a picture or an icon, a title, a smaller line under it and something at the
 * end. The whole row is the target.
 *
 * @param selected null for an action. True or false for one of several choices, which draws the
 * tick and tells a screen reader that this is a choice.
 * @param leading drawn in place of [icon], for a cover or a photo.
 * @param danger whether the action deletes something.
 */
@Composable
fun SheetRow(
    title: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    selected: Boolean? = null,
    enabled: Boolean = true,
    danger: Boolean = false,
    titleMaxLines: Int = 2,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = rememberSurfaceDarkColors()
    val content = if (danger) dangerColor() else colors.content
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    when {
                        onClick == null -> Modifier
                        selected != null ->
                            Modifier.selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
                        else -> Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                    },
                ).alpha(if (enabled) 1f else DISABLED_ALPHA)
                .defaultMinSize(minHeight = 52.dp)
                .padding(horizontal = SheetPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(14.dp))
        } else if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint ?: content, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = typo().labelMedium,
                color = content,
                maxLines = titleMaxLines,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(text = subtitle, style = typo().bodyMedium, color = colors.subtitle, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
        if (selected == true) {
            Spacer(Modifier.width(12.dp))
            Icon(imageVector = SonoraIcons.Check, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        }
    }
}

/** One choice of a [PickerSheet]: the stored value and the words shown for it. */
data class PickerOption<T>(
    val value: T,
    val label: String,
    val description: String? = null,
)

/** A sheet that picks one of [options]. The chosen one has a tick, and a tap picks and closes. */
@Composable
fun <T> PickerSheet(
    title: String,
    options: List<PickerOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    SonoraSheet(onDismiss = onDismiss, title = title, scrolls = false) { sheet ->
        LazyColumn(Modifier.fillMaxWidth().selectableGroup()) {
            items(options) { option ->
                SheetRow(
                    title = option.label,
                    subtitle = option.description,
                    selected = option.value == selected,
                    onClick = {
                        onSelect(option.value)
                        sheet.close()
                    },
                )
            }
        }
    }
}

/** A sheet that picks any number of [options]. Nothing is kept until the button is pressed. */
@Composable
fun <T> MultiPickerSheet(
    title: String,
    options: List<PickerOption<T>>,
    selected: Set<T>,
    buttonText: String,
    onConfirm: (Set<T>) -> Unit,
    onDismiss: () -> Unit,
) {
    var picked by remember { mutableStateOf(selected) }
    SonoraSheet(
        onDismiss = onDismiss,
        title = title,
        scrolls = false,
        mainButton = SheetButton(buttonText) { onConfirm(picked) },
    ) {
        LazyColumn(Modifier.fillMaxWidth()) {
            items(options) { option ->
                val on = option.value in picked
                SheetRow(
                    title = option.label,
                    subtitle = option.description,
                    onClick = null,
                    modifier =
                        Modifier.toggleable(value = on, role = Role.Checkbox) {
                            picked = if (it) picked + option.value else picked - option.value
                        },
                    trailing = { CheckMark(checked = on) },
                )
            }
        }
    }
}

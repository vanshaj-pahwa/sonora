package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.settings_about_setting
import app.vanshajpahwa.sonora.ui.component.Choice
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.ui.component.PickerOption
import app.vanshajpahwa.sonora.ui.component.PickerSheet
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.ui.component.SheetText
import app.vanshajpahwa.sonora.ui.component.SonoraSheet
import app.vanshajpahwa.sonora.ui.component.SonoraSwitch
import app.vanshajpahwa.sonora.ui.component.SwitchBar
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.settingMatchesQuery
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.Info
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource

private const val NO_DIVIDER = "no_divider"

/** For a row in a [SettingsGroup] that belongs to its neighbour: no line is drawn on either side. */
fun Modifier.withoutDivider(): Modifier = layoutId(NO_DIVIDER)

/**
 * A heading and the card with the rows under it. Lines between rows are drawn by the card, so a row
 * that is hidden or filtered out leaves no stray line. Each row must emit one root element.
 *
 * While a search is running the card, heading and footer go away and the rows read as a flat list.
 */
@Composable
internal fun SettingsGroup(
    title: String?,
    translucentCards: Boolean,
    footer: String? = null,
    content: @Composable () -> Unit,
) {
    if (LocalSettingsSearchQuery.current.isNotBlank()) {
        Column(Modifier.fillMaxWidth()) { content() }
        return
    }
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        if (title != null) {
            Text(
                text = title,
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp).semantics { heading() },
            )
        }
        val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        var lines by remember { mutableStateOf(emptyList<Int>()) }
        Layout(
            content = content,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(SonoraShapes.Container)
                    .background(
                        if (translucentCards) glassPageCardFill() else MaterialTheme.colorScheme.surfaceContainer,
                    ).drawBehind {
                        val inset = 16.dp.toPx()
                        lines.forEach { y ->
                            drawLine(
                                color = lineColor,
                                start = Offset(inset, y.toFloat()),
                                end = Offset(size.width - inset, y.toFloat()),
                                strokeWidth = 1.dp.toPx(),
                            )
                        }
                    },
        ) { measurables, constraints ->
            val rowConstraints = constraints.copy(minHeight = 0)
            val rows = measurables.map { it.layoutId to it.measure(rowConstraints) }.filter { it.second.height > 0 }
            var y = 0
            val found = mutableListOf<Int>()
            rows.forEachIndexed { index, (id, placeable) ->
                if (index > 0 && id != NO_DIVIDER && rows[index - 1].first != NO_DIVIDER) found += y
                y += placeable.height
            }
            lines = found
            layout(constraints.maxWidth, y) {
                var top = 0
                rows.forEach { (_, placeable) ->
                    placeable.placeRelative(0, top)
                    top += placeable.height
                }
            }
        }
        if (footer != null) {
            Text(
                text = footer,
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
            )
        }
    }
}

@Composable
internal fun settingRowVisible(
    title: String,
    vararg more: String?,
): Boolean = settingMatchesQuery(LocalSettingsSearchQuery.current, title, more.filterNotNull().joinToString(" "))

/**
 * One setting: name, at most one short [description], and what is on the right. Pass [checked] with
 * [onCheckedChange] for a switch, [value] for the current choice, or [trailing] for anything else.
 * [info] is longer text behind an info icon. [searchTerms] are extra words the settings search
 * should find the row by, such as another name people know it under.
 */
@Composable
internal fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    value: String? = null,
    info: String? = null,
    searchTerms: String? = null,
    enabled: Boolean = true,
    checked: Boolean = false,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showArrow: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    if (!settingRowVisible(title, description, value, info, searchTerms)) return
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    when {
                        onCheckedChange != null ->
                            Modifier.toggleable(
                                value = checked,
                                enabled = enabled,
                                role = Role.Switch,
                                onValueChange = onCheckedChange,
                            )
                        onClick != null -> Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                        else -> Modifier
                    },
                ).defaultMinSize(minHeight = 52.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = typo().labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (info != null) SettingInfoButton(title, info)
            }
            if (description != null) {
                Text(
                    text = description,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                )
            }
        }
        if (value != null) {
            Text(
                text = value,
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 12.dp).widthIn(max = 180.dp),
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
        if (onCheckedChange != null) {
            Spacer(Modifier.width(12.dp))
            SonoraSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
        if (showArrow) {
            Icon(
                imageVector = SonoraIcons.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp).size(16.dp),
            )
        }
    }
}

/** The info icon beside a setting's name, and the sheet with the longer text it opens. */
@Composable
private fun SettingInfoButton(
    title: String,
    text: String,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    PlainIconButton(onClick = { open = true }) {
        Icon(
            imageVector = SonoraIcons.Info,
            contentDescription = stringResource(Res.string.settings_about_setting, title),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
    if (open) {
        SonoraSheet(onDismiss = { open = false }, title = title) {
            SheetText(text)
        }
    }
}

/** A pick-one setting with more than three choices: the value on the right, a sheet on tap. */
@Composable
internal fun <T> SettingPickerRow(
    title: String,
    options: List<PickerOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    info: String? = null,
    value: String? = null,
    searchTerms: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    SettingRow(
        title = title,
        modifier = modifier,
        description = description,
        info = info,
        value = value ?: if (trailing == null) options.firstOrNull { it.value == selected }?.label.orNotSet() else null,
        searchTerms = searchTerms,
        enabled = enabled,
        onClick = { open = true },
        leading = leading,
        trailing = trailing,
    )
    if (open) {
        PickerSheet(
            title = title,
            options = options,
            selected = selected,
            onSelect = onSelect,
            onDismiss = { open = false },
        )
    }
}

/**
 * A pick-one setting with two or three short choices, side by side in one capsule. [title] names the
 * group for search, and is drawn above the control only when [showTitle] is set.
 */
@Composable
internal fun <T> SettingSegmentedRow(
    title: String,
    options: List<PickerOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    showTitle: Boolean = false,
    searchTerms: String? = null,
) {
    if (!settingRowVisible(title, options.joinToString(" ") { it.label }, searchTerms)) return
    val searching = LocalSettingsSearchQuery.current.isNotBlank()
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        if (showTitle || searching) {
            Text(
                text = title,
                style = typo().labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        SwitchBar(
            choices = options.map { Choice(it.value, it.label) },
            selected = selected,
            onSelect = onSelect,
        )
    }
}

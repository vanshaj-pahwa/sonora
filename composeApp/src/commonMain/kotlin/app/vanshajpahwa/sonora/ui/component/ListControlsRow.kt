package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.Color
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.sort
import app.vanshajpahwa.sonora.ui.icon.GridView
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.SwapVert
import app.vanshajpahwa.sonora.ui.icon.ViewList
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource

/** How a library list is ordered. [Default] is whatever order the page itself means. */
enum class ListSort {
    Default,
    Title,
    Artist,
}

/**
 * The sort and layout controls that sit between a library list's app bar and its first row.
 *
 * They live here rather than in the app bar because that bar already carries four controls; a
 * fifth and sixth would crowd it on a phone. A separate row also puts them next to the content
 * they act on, which is where the pattern reads from in Photos and Files.
 *
 * The layout button shows the layout you would *switch to*, not the one you are in. That is the
 * convention users already have from other apps, and the alternative (showing current state)
 * reads as a label rather than a button.
 */
@Composable
fun ListControlsRow(
    sort: ListSort,
    onSortChange: (ListSort) -> Unit,
    isGrid: Boolean,
    onToggleLayout: () -> Unit,
    defaultSortLabel: String,
    titleLabel: String,
    artistLabel: String,
    modifier: Modifier = Modifier,
) {
    val contentColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SortCapsule(
            selected = sort,
            options =
                listOf(
                    ListSort.Default to defaultSortLabel,
                    ListSort.Title to titleLabel,
                    ListSort.Artist to artistLabel,
                ),
            onSelect = onSortChange,
            contentColor = contentColor,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )

        RippleIconButton(
            imageVector = if (isGrid) SonoraIcons.ViewList else SonoraIcons.GridView,
            fillMaxSize = false,
            tint = contentColor,
            onClick = onToggleLayout,
        )
    }
}

/**
 * A capsule naming the current sort, opening a menu of the others. Shared by the library lists
 * and the playlist pages so every sort control looks and behaves the same.
 *
 * The touch target is at least 48dp tall even when the visible capsule is shorter.
 */
@Composable
fun <T> SortCapsule(
    selected: T,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
    containerColor: Color = Color.Transparent,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Box(
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .clip(SonoraShapes.Capsule)
                // The capsule shows only the current choice, so the action is named for a screen reader.
                .clickable(onClickLabel = stringResource(Res.string.sort), role = Role.Button) { menuOpen = true },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
                Modifier
                    .clip(SonoraShapes.Capsule)
                    .background(containerColor)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = SonoraIcons.SwapVert,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = options.firstOrNull { it.first == selected }?.second.orEmpty(),
                style = typo().bodySmall,
                color = contentColor,
            )
        }
        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
        ) {
            options.forEach { (option, label) ->
                val isCurrent = option == selected
                DropdownMenuItem(
                    // The accent alone marks the current option, which a screen reader cannot see.
                    modifier = Modifier.semantics { this.selected = isCurrent },
                    text = {
                        Text(
                            text = label,
                            style = typo().bodyMedium,
                            // The active option takes the accent rather than a tick, which
                            // keeps the row heights uniform and matches the now-playing cue.
                            color =
                                if (option == selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                        )
                    },
                    onClick = {
                        onSelect(option)
                        menuOpen = false
                    },
                )
            }
        }
    }
}

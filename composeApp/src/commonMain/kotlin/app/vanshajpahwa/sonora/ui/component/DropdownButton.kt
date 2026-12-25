package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.icon.KeyboardArrowDown
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo

/** A compact outlined chip that opens a sheet of [items]. */
@Composable
fun DropdownButton(
    defaultSelected: String = "",
    items: List<String>,
    modifier: Modifier = Modifier,
    onItemSelected: (String) -> Unit,
) {
    var expanded by rememberSaveable {
        mutableStateOf(false)
    }
    var selected by rememberSaveable {
        mutableStateOf(defaultSelected)
    }
    Box(modifier.wrapContentWidth(align = Alignment.CenterHorizontally)) {
        Row(
            modifier =
                Modifier
                    .height(36.dp)
                    .clip(SonoraShapes.Capsule)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SonoraShapes.Capsule)
                    .clickable(role = Role.DropdownList) { expanded = true }
                    .padding(start = 14.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(selected, style = typo().labelLarge, maxLines = 1)
            Icon(
                imageVector = SonoraIcons.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.padding(start = 6.dp).size(18.dp),
            )
        }
    }
    if (expanded) {
        SonoraSheet(onDismiss = { expanded = false }, scrolls = false) { sheet ->
            LazyColumn(Modifier.fillMaxWidth().selectableGroup()) {
                items(items) { item ->
                    SheetRow(
                        title = item,
                        selected = item == selected,
                        onClick = {
                            selected = item
                            onItemSelected(item)
                            sheet.close()
                        },
                    )
                }
            }
        }
    }
}

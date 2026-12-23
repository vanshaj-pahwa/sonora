package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo

/** A compact outlined chip that opens a menu of [items]. */
@OptIn(ExperimentalMaterial3Api::class)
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
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { new -> expanded = new }) {
            Row(
                modifier =
                    Modifier
                        .menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .height(36.dp)
                        .clip(SonoraShapes.Capsule)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SonoraShapes.Capsule)
                        .clickable { expanded = !expanded }
                        .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(selected, style = typo().labelLarge, maxLines = 1)
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            }
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                items.forEach { s ->
                    DropdownMenuItem(
                        text = { Text(s, style = typo().bodyMedium) },
                        onClick = {
                            selected = s
                            expanded = false
                            onItemSelected(s)
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }
    }
}

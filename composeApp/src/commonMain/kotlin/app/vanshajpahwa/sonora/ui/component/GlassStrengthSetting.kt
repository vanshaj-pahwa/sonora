package app.vanshajpahwa.sonora.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.glass_strength_balanced
import app.vanshajpahwa.sonora.resources.glass_strength_clear
import app.vanshajpahwa.sonora.resources.glass_strength_description
import app.vanshajpahwa.sonora.resources.glass_strength_tinted
import app.vanshajpahwa.sonora.resources.glass_strength_title
import app.vanshajpahwa.sonora.ui.screen.home.SettingOption
import app.vanshajpahwa.sonora.ui.screen.home.SettingSegmentedRow
import org.jetbrains.compose.resources.stringResource

/**
 * The glass strength choice: three segments, Clear, Balanced and Tinted, as one row of a settings
 * group. It has no sample of its own; the player preview on the Appearance page shows the result.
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
            SettingOption(DataStoreManager.GLASS_STRENGTH_CLEAR, stringResource(Res.string.glass_strength_clear)),
            SettingOption(DataStoreManager.GLASS_STRENGTH_BALANCED, stringResource(Res.string.glass_strength_balanced)),
            SettingOption(DataStoreManager.GLASS_STRENGTH_TINTED, stringResource(Res.string.glass_strength_tinted)),
        )
    // Follows the tap at once and falls back to the stored value when that arrives, so the
    // selection does not wait on the write.
    var candidate by remember(value) { mutableStateOf(value) }
    // A value this build does not know shows as Balanced, the fallback GlassStrength.fromKey applies.
    val selected = options.firstOrNull { it.value == candidate }?.value ?: DataStoreManager.GLASS_STRENGTH_BALANCED

    SettingSegmentedRow(
        title = stringResource(Res.string.glass_strength_title),
        options = options,
        selected = selected,
        onSelect = {
            candidate = it
            onChange(it)
        },
        modifier = modifier,
        searchTerms = stringResource(Res.string.glass_strength_description),
    )
}

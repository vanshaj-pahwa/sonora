package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.isWallpaperDynamicColorSupported
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.appearance_accent_colour
import app.vanshajpahwa.sonora.resources.appearance_artwork
import app.vanshajpahwa.sonora.resources.appearance_blurred_backdrop
import app.vanshajpahwa.sonora.resources.appearance_blurred_backdrop_description
import app.vanshajpahwa.sonora.resources.appearance_group_glass
import app.vanshajpahwa.sonora.resources.appearance_group_player
import app.vanshajpahwa.sonora.resources.appearance_group_text
import app.vanshajpahwa.sonora.resources.appearance_spin
import app.vanshajpahwa.sonora.resources.appearance_theme_system
import app.vanshajpahwa.sonora.resources.artwork_style
import app.vanshajpahwa.sonora.resources.artwork_style_note
import app.vanshajpahwa.sonora.resources.artwork_style_ring
import app.vanshajpahwa.sonora.resources.artwork_style_square
import app.vanshajpahwa.sonora.resources.blurred_backdrop
import app.vanshajpahwa.sonora.resources.blurred_backdrop_description
import app.vanshajpahwa.sonora.resources.custom_color
import app.vanshajpahwa.sonora.resources.enable_liquid_glass_effect
import app.vanshajpahwa.sonora.resources.enable_liquid_glass_effect_description
import app.vanshajpahwa.sonora.resources.font_family
import app.vanshajpahwa.sonora.resources.font_system
import app.vanshajpahwa.sonora.resources.scrolling_titles
import app.vanshajpahwa.sonora.resources.scrolling_titles_description
import app.vanshajpahwa.sonora.resources.seek_bar_line
import app.vanshajpahwa.sonora.resources.seek_bar_style
import app.vanshajpahwa.sonora.resources.seek_bar_waves
import app.vanshajpahwa.sonora.resources.spin_artwork
import app.vanshajpahwa.sonora.resources.spin_artwork_description
import app.vanshajpahwa.sonora.resources.theme
import app.vanshajpahwa.sonora.resources.theme_color
import app.vanshajpahwa.sonora.resources.theme_color_custom
import app.vanshajpahwa.sonora.resources.theme_color_default
import app.vanshajpahwa.sonora.resources.theme_color_wallpaper
import app.vanshajpahwa.sonora.resources.theme_mode_dark
import app.vanshajpahwa.sonora.resources.theme_mode_light
import app.vanshajpahwa.sonora.resources.theme_mode_system
import app.vanshajpahwa.sonora.resources.translucent_bottom_navigation_bar
import app.vanshajpahwa.sonora.resources.translucent_mini_player
import app.vanshajpahwa.sonora.resources.translucent_mini_player_description
import app.vanshajpahwa.sonora.resources.you_can_see_the_content_below_the_bottom_bar
import app.vanshajpahwa.sonora.ui.component.GlassStrengthSetting
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.ui.component.SettingChoice
import app.vanshajpahwa.sonora.ui.component.SettingChoiceRow
import app.vanshajpahwa.sonora.ui.component.WaveformTrack
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.fontFamily
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsAppearanceSection(
    viewModel: SettingsViewModel,
    sharedViewModel: SharedViewModel,
    translucentCards: Boolean,
    onPickCustomColor: () -> Unit,
) {
    val enableTranslucentNavBar by remember { viewModel.translucentBottomBar.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val enableTranslucentMiniPlayer by remember { viewModel.translucentMiniPlayer.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val enableTitleScrolling by remember { viewModel.titleScrolling.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = true)
    val enableLiquidGlass by viewModel.enableLiquidGlass.collectAsStateWithLifecycle()
    val themeMode by sharedViewModel.getThemeMode().collectAsStateWithLifecycle(DataStoreManager.THEME_MODE_DARK)
    val themeColorSource by sharedViewModel.getThemeColorSource().collectAsStateWithLifecycle(DataStoreManager.THEME_COLOR_DEFAULT)
    val fontChoice by sharedViewModel.getFontFamilyChoice().collectAsStateWithLifecycle(DataStoreManager.FONT_MANROPE)
    val blurredBackdrop by remember { sharedViewModel.getBlurredPlayerBackdrop() }.collectAsStateWithLifecycle(false)
    val seekBarStyle by sharedViewModel.getSeekBarStyle().collectAsStateWithLifecycle(DataStoreManager.SEEK_BAR_WAVES)
    val enableSpinArtwork by remember { viewModel.spinArtwork.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val artworkStyle by
        sharedViewModel
            .getPlayerArtworkStyle()
            .collectAsStateWithLifecycle(DataStoreManager.ARTWORK_STYLE_RING)
    val customThemeColorHex by sharedViewModel.getCustomThemeColor().collectAsStateWithLifecycle(DataStoreManager.DEFAULT_THEME_COLOR_HEX)

    Column(Modifier.fillMaxWidth()) {
        SettingsGroup(title = stringResource(Res.string.theme), translucentCards = translucentCards) {
            SettingSegmentedRow(
                title = stringResource(Res.string.theme),
                options =
                    listOf(
                        SettingOption(DataStoreManager.THEME_MODE_LIGHT, stringResource(Res.string.theme_mode_light)),
                        SettingOption(DataStoreManager.THEME_MODE_DARK, stringResource(Res.string.theme_mode_dark)),
                        SettingOption(DataStoreManager.THEME_MODE_SYSTEM, stringResource(Res.string.appearance_theme_system)),
                    ),
                selected = themeMode,
                onSelect = { sharedViewModel.setThemeMode(it) },
                searchTerms = stringResource(Res.string.theme_mode_system),
            )
            val customHex = "#${customThemeColorHex.takeLast(6)}"
            val isCustomColor = themeColorSource == DataStoreManager.THEME_COLOR_CUSTOM
            val colorSourceOptions =
                buildList {
                    add(SettingOption(DataStoreManager.THEME_COLOR_DEFAULT, stringResource(Res.string.theme_color_default)))
                    if (isWallpaperDynamicColorSupported()) {
                        add(SettingOption(DataStoreManager.THEME_COLOR_WALLPAPER, stringResource(Res.string.theme_color_wallpaper)))
                    }
                    add(
                        SettingOption(
                            value = DataStoreManager.THEME_COLOR_CUSTOM,
                            label = stringResource(Res.string.theme_color_custom),
                            description = customHex.takeIf { isCustomColor },
                        ),
                    )
                }
            SettingPickerRow(
                title = stringResource(Res.string.appearance_accent_colour),
                options = colorSourceOptions,
                selected = themeColorSource,
                // Custom opens the colour picker every time it is tapped, also when it is already
                // the choice, which is how the colour is changed later.
                onSelect = {
                    sharedViewModel.setThemeColorSource(it)
                    if (it == DataStoreManager.THEME_COLOR_CUSTOM) onPickCustomColor()
                },
                value = customHex.takeIf { isCustomColor },
                searchTerms =
                    listOf(
                        stringResource(Res.string.theme_color),
                        stringResource(Res.string.custom_color),
                        colorSourceOptions.joinToString(" ") { it.label },
                    ).joinToString(" "),
                trailing = {
                    Box(Modifier.size(20.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                },
            )
        }

        SettingsGroup(title = stringResource(Res.string.appearance_group_player), translucentCards = translucentCards) {
            if (LocalSettingsSearchQuery.current.isBlank()) {
                SettingsPlayerPreview(
                    sharedViewModel = sharedViewModel,
                    artworkStyle = artworkStyle,
                    spinArtwork = enableSpinArtwork,
                    seekBarStyle = seekBarStyle,
                    blurredBackdrop = blurredBackdrop,
                    modifier = Modifier.withoutDivider(),
                )
            }
            SettingChoiceSheetRow(
                title = stringResource(Res.string.appearance_artwork),
                choices = artworkChoices(),
                selected = artworkStyle,
                onSelect = { sharedViewModel.setPlayerArtworkStyle(it) },
                note = stringResource(Res.string.artwork_style_note),
                searchTerms = stringResource(Res.string.artwork_style),
            )
            // Only with the ring shape. The square has no disc to turn, so the control would be
            // present and do nothing.
            Reveal(visible = artworkStyle == DataStoreManager.ARTWORK_STYLE_RING) {
                SettingRow(
                    title = stringResource(Res.string.appearance_spin),
                    info = stringResource(Res.string.spin_artwork_description),
                    searchTerms = stringResource(Res.string.spin_artwork),
                    checked = enableSpinArtwork,
                    onCheckedChange = { viewModel.setSpinArtwork(it) },
                )
            }
            SettingChoiceSheetRow(
                title = stringResource(Res.string.seek_bar_style),
                choices = seekBarChoices(),
                selected = seekBarStyle,
                onSelect = { sharedViewModel.setSeekBarStyle(it) },
            )
            SettingRow(
                title = stringResource(Res.string.appearance_blurred_backdrop),
                description = stringResource(Res.string.appearance_blurred_backdrop_description),
                searchTerms =
                    stringResource(Res.string.blurred_backdrop) + " " + stringResource(Res.string.blurred_backdrop_description),
                checked = blurredBackdrop,
                onCheckedChange = { sharedViewModel.setBlurredPlayerBackdrop(it) },
            )
        }

        SettingsGroup(title = stringResource(Res.string.appearance_group_glass), translucentCards = translucentCards) {
            if (getPlatform() == Platform.Android) {
                SettingRow(
                    title = stringResource(Res.string.enable_liquid_glass_effect),
                    info = stringResource(Res.string.enable_liquid_glass_effect_description),
                    checked = enableLiquidGlass,
                    onCheckedChange = { viewModel.setEnableLiquidGlass(it) },
                )
                Reveal(visible = enableLiquidGlass, modifier = Modifier.withoutDivider()) {
                    val glassStrength by viewModel.glassStrength.collectAsStateWithLifecycle()
                    GlassStrengthSetting(value = glassStrength, onChange = { viewModel.setGlassStrength(it) })
                }
            }
            // Under liquid glass the bottom bar and the mini player are glass already, so these two
            // would be controls with nothing to do. Their stored values are left as they are.
            Reveal(visible = !enableLiquidGlass) {
                SettingRow(
                    title = stringResource(Res.string.translucent_bottom_navigation_bar),
                    searchTerms = stringResource(Res.string.you_can_see_the_content_below_the_bottom_bar),
                    checked = enableTranslucentNavBar,
                    onCheckedChange = { viewModel.setTranslucentBottomBar(it) },
                )
            }
            Reveal(visible = !enableLiquidGlass) {
                SettingRow(
                    title = stringResource(Res.string.translucent_mini_player),
                    searchTerms = stringResource(Res.string.translucent_mini_player_description),
                    checked = enableTranslucentMiniPlayer,
                    onCheckedChange = { viewModel.setTranslucentMiniPlayer(it) },
                )
            }
        }

        SettingsGroup(title = stringResource(Res.string.appearance_group_text), translucentCards = translucentCards) {
            FontPickerRow(
                selected = fontChoice,
                onSelect = { sharedViewModel.setFontFamilyChoice(it) },
            )
            SettingRow(
                title = stringResource(Res.string.scrolling_titles),
                info = stringResource(Res.string.scrolling_titles_description),
                checked = enableTitleScrolling,
                onCheckedChange = { viewModel.setTitleScrolling(it) },
            )
        }
    }
}

/**
 * A row that comes and goes with what it depends on. It is one root element whether shown or not,
 * and takes no height while hidden, so the group draws no line for it.
 */
@Composable
private fun Reveal(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        content()
    }
}

/**
 * A pick-one setting whose choices are pictures: the value on the right, and a sheet with the
 * [choices] drawn side by side. A tap picks the choice and closes the sheet. [note] is shown under
 * the choices.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingChoiceSheetRow(
    title: String,
    choices: List<SettingChoice>,
    selected: String,
    onSelect: (String) -> Unit,
    note: String? = null,
    searchTerms: String? = null,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    SettingRow(
        title = title,
        value = choices.firstOrNull { it.value == selected }?.label,
        searchTerms = listOfNotNull(searchTerms, note, choices.joinToString(" ") { it.label }).joinToString(" "),
        onClick = { open = true },
    )
    if (open) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val scope = rememberCoroutineScope()
        SettingsSheet(title = title, onDismiss = { open = false }, sheetState = sheetState) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp)) {
                SettingChoiceRow(
                    choices = choices,
                    selected = selected,
                    onSelect = {
                        onSelect(it)
                        scope.launch { sheetState.hide() }.invokeOnCompletion { open = false }
                    },
                )
                if (note != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = note,
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** The typeface setting. Each name in the sheet is drawn in its own typeface. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FontPickerRow(
    selected: String,
    onSelect: (String) -> Unit,
) {
    val title = stringResource(Res.string.font_family)
    val fonts =
        listOf(
            DataStoreManager.FONT_MANROPE to "Manrope",
            DataStoreManager.FONT_JAKARTA to "Plus Jakarta Sans",
            DataStoreManager.FONT_OUTFIT to "Outfit",
            DataStoreManager.FONT_SPACE_GROTESK to "Space Grotesk",
            DataStoreManager.FONT_MONTSERRAT to "Montserrat",
            DataStoreManager.FONT_INTER to "Inter",
            DataStoreManager.FONT_POPPINS to "Poppins",
            DataStoreManager.FONT_BRICOLAGE to "Bricolage Grotesque",
            DataStoreManager.FONT_FIGTREE to "Figtree",
            DataStoreManager.FONT_SYSTEM to stringResource(Res.string.font_system),
        )
    var open by rememberSaveable { mutableStateOf(false) }
    SettingRow(
        title = title,
        value = fonts.firstOrNull { it.first == selected }?.second,
        searchTerms = fonts.joinToString(" ") { it.second },
        onClick = { open = true },
    )
    if (open) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val scope = rememberCoroutineScope()
        SettingsSheet(title = title, onDismiss = { open = false }, sheetState = sheetState) {
            LazyColumn(Modifier.fillMaxWidth().selectableGroup().padding(bottom = 16.dp)) {
                items(fonts) { (key, name) ->
                    val isSelected = key == selected
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .selectable(selected = isSelected, role = Role.RadioButton) {
                                    onSelect(key)
                                    scope.launch { sheetState.hide() }.invokeOnCompletion { open = false }
                                }.defaultMinSize(minHeight = 52.dp)
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = name,
                            style = typo().labelMedium.copy(fontFamily = fontFamily(key)),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = SonoraIcons.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 12.dp).size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun seekBarChoices(): List<SettingChoice> =
    listOf(
        SettingChoice(
            value = DataStoreManager.SEEK_BAR_WAVES,
            label = stringResource(Res.string.seek_bar_waves),
        ) {
            WaveformTrack(
                progress = 0.45f,
                seed = 20260806L,
                modifier = Modifier.fillMaxWidth().height(28.dp),
                playedColor = MaterialTheme.colorScheme.primary,
                unplayedColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.26f),
            )
        },
        SettingChoice(
            value = DataStoreManager.SEEK_BAR_LINE,
            label = stringResource(Res.string.seek_bar_line),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(SonoraShapes.Container)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.26f)),
                )
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(0.45f)
                            .height(4.dp)
                            .clip(SonoraShapes.Container)
                            .background(MaterialTheme.colorScheme.primary),
                )
            }
        },
    )

@Composable
private fun artworkChoices(): List<SettingChoice> =
    listOf(
        SettingChoice(
            value = DataStoreManager.ARTWORK_STYLE_RING,
            label = stringResource(Res.string.artwork_style_ring),
        ) {
            val accent = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.size(46.dp)) {
                val stroke = 3.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)
                // Same 80 degree bottom gap and start angle the player uses, so the
                // preview reads as the control it stands for.
                drawArc(
                    color = accent.copy(alpha = 0.26f),
                    startAngle = 130f,
                    sweepAngle = 280f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = accent,
                    startAngle = 130f,
                    sweepAngle = 280f * 0.45f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                // The image, inset inside the ring exactly as it is in the player.
                drawCircle(
                    color = accent.copy(alpha = 0.55f),
                    radius = size.minDimension / 2f - 7.dp.toPx(),
                )
            }
        },
        SettingChoice(
            value = DataStoreManager.ARTWORK_STYLE_SQUARE,
            label = stringResource(Res.string.artwork_style_square),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(46.dp)
                        .clip(SonoraShapes.Media)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            )
        },
    )

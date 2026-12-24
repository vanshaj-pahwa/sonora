package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.isWallpaperDynamicColorSupported
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.artwork_style
import app.vanshajpahwa.sonora.resources.artwork_style_note
import app.vanshajpahwa.sonora.resources.artwork_style_ring
import app.vanshajpahwa.sonora.resources.artwork_style_square
import app.vanshajpahwa.sonora.resources.blurred_backdrop
import app.vanshajpahwa.sonora.resources.blurred_backdrop_description
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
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
import app.vanshajpahwa.sonora.resources.user_interface
import app.vanshajpahwa.sonora.resources.you_can_see_the_content_below_the_bottom_bar
import app.vanshajpahwa.sonora.ui.component.GlassStrengthSetting
import app.vanshajpahwa.sonora.ui.component.SettingChoice
import app.vanshajpahwa.sonora.ui.component.SettingChoiceRow
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.ui.component.WaveformTrack
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsAppearanceSection(
    viewModel: SettingsViewModel,
    sharedViewModel: SharedViewModel,
    sectionBackdrop: PlatformBackdrop?,
    onPickCustomColor: () -> Unit,
) {
    val enableTranslucentNavBar by remember { viewModel.translucentBottomBar.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val enableTranslucentMiniPlayer by remember { viewModel.translucentMiniPlayer.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val enableTitleScrolling by remember { viewModel.titleScrolling.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = true)
    val enableLiquidGlass by viewModel.enableLiquidGlass.collectAsStateWithLifecycle()
    val themeMode by sharedViewModel.getThemeMode().collectAsStateWithLifecycle(DataStoreManager.THEME_MODE_DARK)
    val themeColorSource by sharedViewModel.getThemeColorSource().collectAsStateWithLifecycle(DataStoreManager.THEME_COLOR_DEFAULT)
    val fontChoice by sharedViewModel.getFontFamilyChoice().collectAsStateWithLifecycle(DataStoreManager.FONT_MANROPE)
    val blurredBackdrop by sharedViewModel.getBlurredPlayerBackdrop().collectAsStateWithLifecycle(false)
    val seekBarStyle by sharedViewModel.getSeekBarStyle().collectAsStateWithLifecycle(DataStoreManager.SEEK_BAR_WAVES)
    val enableSpinArtwork by remember { viewModel.spinArtwork.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val artworkStyle by
        sharedViewModel
            .getPlayerArtworkStyle()
            .collectAsStateWithLifecycle(DataStoreManager.ARTWORK_STYLE_RING)
    val customThemeColorHex by sharedViewModel.getCustomThemeColor().collectAsStateWithLifecycle(DataStoreManager.DEFAULT_THEME_COLOR_HEX)

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.user_interface))
        val themeModeLabels =
            listOf(
                DataStoreManager.THEME_MODE_SYSTEM to stringResource(Res.string.theme_mode_system),
                DataStoreManager.THEME_MODE_DARK to stringResource(Res.string.theme_mode_dark),
                DataStoreManager.THEME_MODE_LIGHT to stringResource(Res.string.theme_mode_light),
            )
        SettingItem(
            title = stringResource(Res.string.theme),
            subtitle = themeModeLabels.firstOrNull { it.first == themeMode }?.second ?: "",
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.theme) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect = themeModeLabels.map { (it.first == themeMode) to it.second },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                val selected = state.selectOne?.getSelected()
                                themeModeLabels.firstOrNull { it.second == selected }?.first?.let {
                                    sharedViewModel.setThemeMode(it)
                                }
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        val colorSourceLabels =
            buildList {
                add(DataStoreManager.THEME_COLOR_DEFAULT to stringResource(Res.string.theme_color_default))
                if (isWallpaperDynamicColorSupported()) {
                    add(DataStoreManager.THEME_COLOR_WALLPAPER to stringResource(Res.string.theme_color_wallpaper))
                }
                add(DataStoreManager.THEME_COLOR_CUSTOM to stringResource(Res.string.theme_color_custom))
            }
        SettingItem(
            title = stringResource(Res.string.theme_color),
            subtitle = colorSourceLabels.firstOrNull { it.first == themeColorSource }?.second ?: "",
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.theme_color) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect = colorSourceLabels.map { (it.first == themeColorSource) to it.second },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                val selected = state.selectOne?.getSelected()
                                colorSourceLabels.firstOrNull { it.second == selected }?.first?.let {
                                    sharedViewModel.setThemeColorSource(it)
                                    if (it == DataStoreManager.THEME_COLOR_CUSTOM) {
                                        onPickCustomColor()
                                    }
                                }
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        // Both of these are visual choices, so they are picked inline as a radio group
        // rather than through a select-one dialog. The previews are the whole point of these
        // two settings, and a dialog would replace them with a list of words at the exact
        // moment the user is trying to compare them.
        val seekBarChoices =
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
        SettingItem(
            title = stringResource(Res.string.seek_bar_style),
            subtitle = seekBarChoices.firstOrNull { it.value == seekBarStyle }?.label ?: "",
            otherView = {
                SettingChoiceRow(
                    choices = seekBarChoices,
                    selected = seekBarStyle,
                    onSelect = { sharedViewModel.setSeekBarStyle(it) },
                )
            },
        )
        val artworkChoices =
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
        SettingItem(
            title = stringResource(Res.string.artwork_style),
            subtitle = artworkChoices.firstOrNull { it.value == artworkStyle }?.label ?: "",
            otherView = {
                Column {
                    SettingChoiceRow(
                        choices = artworkChoices,
                        selected = artworkStyle,
                        onSelect = { sharedViewModel.setPlayerArtworkStyle(it) },
                    )
                    Spacer(Modifier.height(10.dp))
                    // Says up front that this setting does not apply to video, rather than
                    // leaving the user to notice the shape ignoring them and assume it broke.
                    Text(
                        text = stringResource(Res.string.artwork_style_note),
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
        // Only with the ring shape. The square has no disc to turn, so the control would be
        // present and do nothing, which is worse than not offering it.
        if (artworkStyle == DataStoreManager.ARTWORK_STYLE_RING) {
            SettingItem(
                title = stringResource(Res.string.spin_artwork),
                subtitle = stringResource(Res.string.spin_artwork_description),
                switch = (enableSpinArtwork to { viewModel.setSpinArtwork(it) }),
            )
        }
        SettingItem(
            title = stringResource(Res.string.blurred_backdrop),
            subtitle = stringResource(Res.string.blurred_backdrop_description),
            switch = (blurredBackdrop to { sharedViewModel.setBlurredPlayerBackdrop(it) }),
        )
        val fontLabels =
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
        SettingItem(
            title = stringResource(Res.string.font_family),
            subtitle = fontLabels.firstOrNull { it.first == fontChoice }?.second ?: "",
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.font_family) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect = fontLabels.map { (it.first == fontChoice) to it.second },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                val selected = state.selectOne?.getSelected()
                                fontLabels.firstOrNull { it.second == selected }?.first?.let {
                                    sharedViewModel.setFontFamilyChoice(it)
                                }
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        if (themeColorSource == DataStoreManager.THEME_COLOR_CUSTOM) {
            SettingItem(
                title = stringResource(Res.string.custom_color),
                subtitle = "#${customThemeColorHex.takeLast(6)}",
                onClick = { onPickCustomColor() },
            )
        }
        SettingItem(
            title = stringResource(Res.string.translucent_bottom_navigation_bar),
            subtitle = stringResource(Res.string.you_can_see_the_content_below_the_bottom_bar),
            switch = (enableTranslucentNavBar to { viewModel.setTranslucentBottomBar(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.translucent_mini_player),
            subtitle = stringResource(Res.string.translucent_mini_player_description),
            switch = (enableTranslucentMiniPlayer to { viewModel.setTranslucentMiniPlayer(it) }),
            // The mini player is fully transparent under liquid glass already, so this would
            // be a control with nothing to do.
            isEnable = !enableLiquidGlass,
        )
        SettingItem(
            title = stringResource(Res.string.scrolling_titles),
            subtitle = stringResource(Res.string.scrolling_titles_description),
            switch = (enableTitleScrolling to { viewModel.setTitleScrolling(it) }),
        )
        if (getPlatform() == Platform.Android) {
            SettingItem(
                title = stringResource(Res.string.enable_liquid_glass_effect),
                subtitle = stringResource(Res.string.enable_liquid_glass_effect_description),
                switch = (enableLiquidGlass to { viewModel.setEnableLiquidGlass(it) }),
                isEnable = getPlatform() == Platform.Android,
            )
            if (enableLiquidGlass) {
                val glassStrength by viewModel.glassStrength.collectAsStateWithLifecycle()
                GlassStrengthSetting(value = glassStrength, onChange = { viewModel.setGlassStrength(it) })
            }
        }
    }
}

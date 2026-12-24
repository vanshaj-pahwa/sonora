package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.common.QUALITY
import app.vanshajpahwa.common.VIDEO_QUALITY
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.audio
import app.vanshajpahwa.sonora.resources.balance_media_loudness
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.download_quality
import app.vanshajpahwa.sonora.resources.normalize_volume
import app.vanshajpahwa.sonora.resources.not_available_while_casting
import app.vanshajpahwa.sonora.resources.open_system_equalizer
import app.vanshajpahwa.sonora.resources.quality
import app.vanshajpahwa.sonora.resources.settings_section_streaming_downloads
import app.vanshajpahwa.sonora.resources.skip_no_music_part
import app.vanshajpahwa.sonora.resources.skip_silent
import app.vanshajpahwa.sonora.resources.use_your_system_equalizer
import app.vanshajpahwa.sonora.resources.video_download_quality
import app.vanshajpahwa.sonora.resources.video_quality
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsStreamingSection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
) {
    val quality by viewModel.quality.collectAsStateWithLifecycle()
    val downloadQuality by viewModel.downloadQuality.collectAsStateWithLifecycle()
    val videoDownloadQuality by viewModel.videoDownloadQuality.collectAsStateWithLifecycle()
    val videoQuality by viewModel.videoQuality.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.settings_section_streaming_downloads))
        SettingItem(
            title = stringResource(Res.string.quality),
            subtitle = QUALITY.labelOf(quality),
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.quality) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    QUALITY.items.mapIndexed { i, item ->
                                        (item.toString() == quality) to QUALITY.labels[i]
                                    },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                viewModel.changeQuality(QUALITY.itemOf(state.selectOne?.getSelected()))
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = stringResource(Res.string.download_quality),
            subtitle = QUALITY.labelOf(downloadQuality),
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.download_quality) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    QUALITY.items.mapIndexed { i, item ->
                                        (item.toString() == downloadQuality) to QUALITY.labels[i]
                                    },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                QUALITY.itemOf(state.selectOne?.getSelected())?.let { viewModel.setDownloadQuality(it) }
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = stringResource(Res.string.video_quality),
            subtitle = videoQuality.orNotSet(),
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.video_quality) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    VIDEO_QUALITY.items.map { item ->
                                        (item.toString() == videoQuality) to item.toString()
                                    },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                viewModel.changeVideoQuality(state.selectOne?.getSelected() ?: "")
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = stringResource(Res.string.video_download_quality),
            subtitle = videoDownloadQuality.orNotSet(),
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.video_download_quality) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    VIDEO_QUALITY.items.map { item ->
                                        (item.toString() == videoDownloadQuality) to item.toString()
                                    },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                viewModel.setVideoDownloadQuality(state.selectOne?.getSelected() ?: "")
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
    }
}

@Composable
internal fun SettingsAudioSection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
    onOpenEqualizer: () -> Unit,
) {
    val normalizeVolume by remember { viewModel.normalizeVolume.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val skipSilent by remember { viewModel.skipSilent.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val castState by viewModel.castState.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.audio))
        SettingItem(
            title = stringResource(Res.string.normalize_volume),
            subtitle = stringResource(Res.string.balance_media_loudness),
            switch = (normalizeVolume to { viewModel.setNormalizeVolume(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.skip_silent),
            subtitle = stringResource(Res.string.skip_no_music_part),
            switch = (skipSilent to { viewModel.setSkipSilent(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.open_system_equalizer),
            subtitle =
                if (castState.isRemote) {
                    stringResource(Res.string.not_available_while_casting)
                } else {
                    stringResource(Res.string.use_your_system_equalizer)
                },
            isEnable = !castState.isRemote,
            onClick = {
                onOpenEqualizer()
            },
        )
    }
}

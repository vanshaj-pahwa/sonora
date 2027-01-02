package app.vanshajpahwa.sonora.ui.screen.home

import app.vanshajpahwa.sonora.resources.flight_tile_text
import app.vanshajpahwa.sonora.resources.flight_title
import app.vanshajpahwa.sonora.resources.download_saved_albums
import app.vanshajpahwa.sonora.resources.download_saved_albums_text
import app.vanshajpahwa.sonora.resources.download_wifi_only
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.common.QUALITY
import app.vanshajpahwa.common.VIDEO_QUALITY
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.download_quality
import app.vanshajpahwa.sonora.resources.quality
import app.vanshajpahwa.sonora.resources.settings_group_downloads
import app.vanshajpahwa.sonora.resources.settings_group_streaming
import app.vanshajpahwa.sonora.resources.video_download_quality
import app.vanshajpahwa.sonora.resources.video_quality
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.component.PickerOption

@Composable
internal fun SettingsStreamingSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
    onOpenFlight: () -> Unit,
) {
    val wifiOnly by viewModel.downloadWifiOnly.collectAsStateWithLifecycle()
    val downloadSavedAlbums by viewModel.downloadSavedAlbums.collectAsStateWithLifecycle()
    val quality by viewModel.quality.collectAsStateWithLifecycle()
    val downloadQuality by viewModel.downloadQuality.collectAsStateWithLifecycle()
    val videoDownloadQuality by viewModel.videoDownloadQuality.collectAsStateWithLifecycle()
    val videoQuality by viewModel.videoQuality.collectAsStateWithLifecycle()

    // The value of each option is the string that is stored; only the label is for reading.
    val audioOptions = QUALITY.items.mapIndexed { i, item -> PickerOption(item.toString(), QUALITY.labels[i]) }
    val videoOptions = VIDEO_QUALITY.items.map { PickerOption(it.toString(), it.toString()) }

    Column {
        SettingsGroup(
            title = stringResource(Res.string.settings_group_streaming),
            translucentCards = translucentCards,
        ) {
            SettingPickerRow(
                title = stringResource(Res.string.quality),
                options = audioOptions,
                selected = quality.orEmpty(),
                onSelect = { viewModel.changeQuality(it) },
            )
            SettingSegmentedRow(
                title = stringResource(Res.string.video_quality),
                options = videoOptions,
                selected = videoQuality.orEmpty(),
                onSelect = { viewModel.changeVideoQuality(it) },
                showTitle = true,
            )
        }
        SettingsGroup(
            title = stringResource(Res.string.settings_group_downloads),
            translucentCards = translucentCards,
        ) {
            SettingPickerRow(
                title = stringResource(Res.string.download_quality),
                options = audioOptions,
                selected = downloadQuality.orEmpty(),
                onSelect = { viewModel.setDownloadQuality(it) },
            )
            SettingSegmentedRow(
                title = stringResource(Res.string.video_download_quality),
                options = videoOptions,
                selected = videoDownloadQuality.orEmpty(),
                onSelect = { viewModel.setVideoDownloadQuality(it) },
                showTitle = true,
            )
            SettingRow(
                title = stringResource(Res.string.download_wifi_only),
                checked = wifiOnly,
                onCheckedChange = viewModel::setDownloadWifiOnly,
            )
            SettingRow(
                title = stringResource(Res.string.download_saved_albums),
                description = stringResource(Res.string.download_saved_albums_text),
                checked = downloadSavedAlbums,
                onCheckedChange = viewModel::setDownloadSavedAlbums,
            )
            SettingRow(
                title = stringResource(Res.string.flight_title),
                description = stringResource(Res.string.flight_tile_text),
                onClick = onOpenFlight,
                showArrow = true,
            )
        }
    }
}

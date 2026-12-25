package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.keep_your_youtube_playlist_offline
import app.vanshajpahwa.sonora.resources.keep_your_youtube_playlist_offline_description
import app.vanshajpahwa.sonora.resources.local_tracking_description
import app.vanshajpahwa.sonora.resources.local_tracking_title
import app.vanshajpahwa.sonora.resources.play_explicit_content
import app.vanshajpahwa.sonora.resources.play_explicit_content_description
import app.vanshajpahwa.sonora.resources.send_back_listening_data_to_google
import app.vanshajpahwa.sonora.resources.settings_group_privacy_content
import app.vanshajpahwa.sonora.resources.settings_group_privacy_listening
import app.vanshajpahwa.sonora.resources.upload_your_listening_history_to_youtube_music_server_it_will_make_yt_music_recommendation_system_better_working_only_if_logged_in
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsPrivacySection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
) {
    val keepYoutubePlaylistOffline by viewModel.keepYouTubePlaylistOffline.collectAsStateWithLifecycle()
    val localTrackingEnabled by viewModel.localTrackingEnabled.collectAsStateWithLifecycle(initialValue = false)
    val sendData by remember { viewModel.sendBackToGoogle.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val explicitContentEnabled by viewModel.explicitContentEnabled.collectAsStateWithLifecycle()

    Column {
        SettingsGroup(
            title = stringResource(Res.string.settings_group_privacy_listening),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.send_back_listening_data_to_google),
                info =
                    stringResource(
                        Res.string
                            .upload_your_listening_history_to_youtube_music_server_it_will_make_yt_music_recommendation_system_better_working_only_if_logged_in,
                    ),
                checked = sendData,
                onCheckedChange = { viewModel.setSendBackToGoogle(it) },
            )
            SettingRow(
                title = stringResource(Res.string.local_tracking_title),
                info = stringResource(Res.string.local_tracking_description),
                checked = localTrackingEnabled,
                onCheckedChange = { viewModel.setLocalTrackingEnabled(it) },
            )
        }
        SettingsGroup(
            title = stringResource(Res.string.settings_group_privacy_content),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.play_explicit_content),
                searchTerms = stringResource(Res.string.play_explicit_content_description),
                checked = explicitContentEnabled,
                onCheckedChange = { viewModel.setExplicitContentEnabled(it) },
            )
            SettingRow(
                title = stringResource(Res.string.keep_your_youtube_playlist_offline),
                searchTerms = stringResource(Res.string.keep_your_youtube_playlist_offline_description),
                checked = keepYoutubePlaylistOffline,
                onCheckedChange = { viewModel.setKeepYouTubePlaylistOffline(it) },
            )
        }
    }
}

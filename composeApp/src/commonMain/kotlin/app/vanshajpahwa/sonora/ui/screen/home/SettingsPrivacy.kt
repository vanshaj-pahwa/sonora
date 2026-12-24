package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.keep_your_youtube_playlist_offline
import app.vanshajpahwa.sonora.resources.keep_your_youtube_playlist_offline_description
import app.vanshajpahwa.sonora.resources.local_tracking_description
import app.vanshajpahwa.sonora.resources.local_tracking_title
import app.vanshajpahwa.sonora.resources.play_explicit_content
import app.vanshajpahwa.sonora.resources.play_explicit_content_description
import app.vanshajpahwa.sonora.resources.send_back_listening_data_to_google
import app.vanshajpahwa.sonora.resources.settings_section_privacy_preferences
import app.vanshajpahwa.sonora.resources.upload_your_listening_history_to_youtube_music_server_it_will_make_yt_music_recommendation_system_better_working_only_if_logged_in
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsPrivacySection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
) {
    val keepYoutubePlaylistOffline by viewModel.keepYouTubePlaylistOffline.collectAsStateWithLifecycle()
    val localTrackingEnabled by viewModel.localTrackingEnabled.collectAsStateWithLifecycle(initialValue = false)
    val sendData by remember { viewModel.sendBackToGoogle.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val explicitContentEnabled by viewModel.explicitContentEnabled.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.settings_section_privacy_preferences))
        SettingItem(
            title = stringResource(Res.string.send_back_listening_data_to_google),
            subtitle =
                stringResource(
                    Res.string
                        .upload_your_listening_history_to_youtube_music_server_it_will_make_yt_music_recommendation_system_better_working_only_if_logged_in,
                ),
            switch = (sendData to { viewModel.setSendBackToGoogle(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.play_explicit_content),
            subtitle = stringResource(Res.string.play_explicit_content_description),
            switch = (explicitContentEnabled to { viewModel.setExplicitContentEnabled(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.keep_your_youtube_playlist_offline),
            subtitle = stringResource(Res.string.keep_your_youtube_playlist_offline_description),
            switch = (keepYoutubePlaylistOffline to { viewModel.setKeepYouTubePlaylistOffline(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.local_tracking_title),
            subtitle = stringResource(Res.string.local_tracking_description),
            switch = (localTrackingEnabled to { viewModel.setLocalTrackingEnabled(it) }),
        )
        /*
        SettingItem(
            title = stringResource(Res.string.combine_local_and_youtube_liked_songs),
            subtitle = stringResource(Res.string.combine_local_and_youtube_liked_songs_description),
            switch = (combineLocalAndYouTubeLiked to { viewModel.setCombineLocalAndYouTubeLiked(it) })
        )
         */
    }
}

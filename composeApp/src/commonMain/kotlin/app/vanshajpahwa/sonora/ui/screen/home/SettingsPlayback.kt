package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.crossfade
import app.vanshajpahwa.sonora.resources.crossfade_auto
import app.vanshajpahwa.sonora.resources.crossfade_description
import app.vanshajpahwa.sonora.resources.crossfade_dj_mode
import app.vanshajpahwa.sonora.resources.crossfade_dj_mode_description
import app.vanshajpahwa.sonora.resources.crossfade_duration
import app.vanshajpahwa.sonora.resources.keep_service_alive
import app.vanshajpahwa.sonora.resources.keep_service_alive_description
import app.vanshajpahwa.sonora.resources.kill_service_on_exit
import app.vanshajpahwa.sonora.resources.kill_service_on_exit_description
import app.vanshajpahwa.sonora.resources.not_available_while_casting
import app.vanshajpahwa.sonora.resources.playback
import app.vanshajpahwa.sonora.resources.save_last_played
import app.vanshajpahwa.sonora.resources.save_last_played_track_and_queue
import app.vanshajpahwa.sonora.resources.save_playback_state
import app.vanshajpahwa.sonora.resources.save_shuffle_and_repeat_mode
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsPlaybackSection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
) {
    val savePlaybackState by remember { viewModel.savedPlaybackState.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val saveLastPlayed by remember { viewModel.saveRecentSongAndQueue.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val killServiceOnExit by remember { viewModel.killServiceOnExit.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = true)
    val keepServiceAlive by viewModel.keepServiceAlive.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.playback))
        SettingItem(
            title = stringResource(Res.string.save_playback_state),
            subtitle = stringResource(Res.string.save_shuffle_and_repeat_mode),
            switch = (savePlaybackState to { viewModel.setSavedPlaybackState(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.save_last_played),
            subtitle = stringResource(Res.string.save_last_played_track_and_queue),
            switch = (saveLastPlayed to { viewModel.setSaveLastPlayed(it) }),
        )
        if (getPlatform() == Platform.Android) {
            SettingItem(
                title = stringResource(Res.string.kill_service_on_exit),
                subtitle = stringResource(Res.string.kill_service_on_exit_description),
                switch = (killServiceOnExit to { viewModel.setKillServiceOnExit(it) }),
            )
            SettingItem(
                title = stringResource(Res.string.keep_service_alive),
                subtitle = stringResource(Res.string.keep_service_alive_description),
                switch = (keepServiceAlive to { viewModel.setKeepServiceAlive(it) }),
            )
        }
    }
}

@Composable
internal fun SettingsCrossfadeSection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
) {
    val crossfadeEnabled by viewModel.crossfadeEnabled.collectAsStateWithLifecycle()
    val crossfadeDuration by viewModel.crossfadeDuration.collectAsStateWithLifecycle()
    val crossfadeDjMode by viewModel.crossfadeDjMode.collectAsStateWithLifecycle()
    val castState by viewModel.castState.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingItem(
            title = stringResource(Res.string.crossfade),
            subtitle =
                if (castState.isRemote) {
                    stringResource(Res.string.not_available_while_casting)
                } else {
                    stringResource(Res.string.crossfade_description)
                },
            switch = (crossfadeEnabled to { viewModel.setCrossfadeEnabled(it) }),
            isEnable = !castState.isRemote,
        )
        AnimatedVisibility(visible = crossfadeEnabled) {
            Column {
                SettingItem(
                    title = stringResource(Res.string.crossfade_duration),
                    subtitle =
                        if (castState.isRemote) {
                            stringResource(Res.string.not_available_while_casting)
                        } else if (crossfadeDuration == DataStoreManager.CROSSFADE_DURATION_AUTO) {
                            stringResource(Res.string.crossfade_auto)
                        } else {
                            "${crossfadeDuration / 1000}s"
                        },
                    isEnable = !castState.isRemote,
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.crossfade_duration) },
                                selectOne =
                                    SettingAlertState.SelectData(
                                        listSelect =
                                            listOf(
                                                (crossfadeDuration == DataStoreManager.CROSSFADE_DURATION_AUTO) to
                                                    runBlocking { getString(Res.string.crossfade_auto) },
                                                (crossfadeDuration == 1000) to "1s",
                                                (crossfadeDuration == 2000) to "2s",
                                                (crossfadeDuration == 3000) to "3s",
                                                (crossfadeDuration == 5000) to "5s",
                                                (crossfadeDuration == 8000) to "8s",
                                                (crossfadeDuration == 10000) to "10s",
                                                (crossfadeDuration == 12000) to "12s",
                                                (crossfadeDuration == 15000) to "15s",
                                                (crossfadeDuration == 20000) to "20s",
                                                (crossfadeDuration == 30000) to "30s",
                                            ),
                                    ),
                                confirm =
                                    runBlocking { getString(Res.string.change) } to { state ->
                                        val duration =
                                            when (state.selectOne?.getSelected()) {
                                                runBlocking {
                                                    getString(
                                                        Res.string.crossfade_auto,
                                                    )
                                                },
                                                -> DataStoreManager.CROSSFADE_DURATION_AUTO
                                                "1s" -> 1000
                                                "2s" -> 2000
                                                "3s" -> 3000
                                                "5s" -> 5000
                                                "8s" -> 8000
                                                "10s" -> 10000
                                                "12s" -> 12000
                                                "15s" -> 15000
                                                "20s" -> 20000
                                                "30s" -> 30000
                                                else -> 5000
                                            }
                                        viewModel.setCrossfadeDuration(duration)
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
//                        if (getPlatform() == Platform.Android) {
                SettingItem(
                    title = stringResource(Res.string.crossfade_dj_mode),
                    subtitle =
                        if (castState.isRemote) {
                            stringResource(Res.string.not_available_while_casting)
                        } else {
                            stringResource(Res.string.crossfade_dj_mode_description)
                        },
                    switch = ((crossfadeDjMode) to { viewModel.setCrossfadeDjMode(it) }),
                    isEnable = !castState.isRemote,
                )
//                        }
            }
        }
    }
}

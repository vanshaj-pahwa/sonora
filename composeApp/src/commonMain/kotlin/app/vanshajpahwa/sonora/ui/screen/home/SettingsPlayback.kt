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
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.balance_media_loudness
import app.vanshajpahwa.sonora.resources.crossfade
import app.vanshajpahwa.sonora.resources.crossfade_description
import app.vanshajpahwa.sonora.resources.crossfade_dj_mode
import app.vanshajpahwa.sonora.resources.crossfade_dj_mode_description
import app.vanshajpahwa.sonora.resources.crossfade_duration
import app.vanshajpahwa.sonora.resources.keep_service_alive
import app.vanshajpahwa.sonora.resources.keep_service_alive_description
import app.vanshajpahwa.sonora.resources.kill_service_on_exit
import app.vanshajpahwa.sonora.resources.kill_service_on_exit_description
import app.vanshajpahwa.sonora.resources.menu_equalizer
import app.vanshajpahwa.sonora.resources.normalize_volume
import app.vanshajpahwa.sonora.resources.not_available_while_casting
import app.vanshajpahwa.sonora.resources.open_system_equalizer
import app.vanshajpahwa.sonora.resources.save_last_played
import app.vanshajpahwa.sonora.resources.save_last_played_track_and_queue
import app.vanshajpahwa.sonora.resources.save_playback_state
import app.vanshajpahwa.sonora.resources.save_shuffle_and_repeat_mode
import app.vanshajpahwa.sonora.resources.settings_crossfade_automatic
import app.vanshajpahwa.sonora.resources.settings_crossfade_dj_blend
import app.vanshajpahwa.sonora.resources.settings_crossfade_length
import app.vanshajpahwa.sonora.resources.settings_crossfade_seconds
import app.vanshajpahwa.sonora.resources.settings_group_between_songs
import app.vanshajpahwa.sonora.resources.settings_group_in_the_background
import app.vanshajpahwa.sonora.resources.settings_group_sound
import app.vanshajpahwa.sonora.resources.settings_group_when_i_come_back
import app.vanshajpahwa.sonora.resources.settings_keep_music_alive
import app.vanshajpahwa.sonora.resources.settings_keep_music_alive_description
import app.vanshajpahwa.sonora.resources.settings_remember_last_song_queue
import app.vanshajpahwa.sonora.resources.settings_remember_shuffle_repeat
import app.vanshajpahwa.sonora.resources.settings_same_volume
import app.vanshajpahwa.sonora.resources.settings_stop_music_on_close
import app.vanshajpahwa.sonora.resources.skip_no_music_part
import app.vanshajpahwa.sonora.resources.skip_silent
import app.vanshajpahwa.sonora.resources.use_your_system_equalizer
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.component.PickerOption

// The lengths a crossfade can be set to, in milliseconds as they are stored.
private val CROSSFADE_LENGTHS =
    listOf(DataStoreManager.CROSSFADE_DURATION_AUTO, 1000, 2000, 3000, 5000, 8000, 10000, 12000, 15000, 20000, 30000)

@Composable
private fun crossfadeLengthLabel(durationMs: Int): String =
    if (durationMs == DataStoreManager.CROSSFADE_DURATION_AUTO) {
        stringResource(Res.string.settings_crossfade_automatic)
    } else {
        pluralStringResource(Res.plurals.settings_crossfade_seconds, durationMs / 1000, durationMs / 1000)
    }

@Composable
internal fun SettingsPlaybackSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
    onOpenEqualizer: () -> Unit,
) {
    val savePlaybackState by remember { viewModel.savedPlaybackState.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val saveLastPlayed by remember { viewModel.saveRecentSongAndQueue.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val killServiceOnExit by remember { viewModel.killServiceOnExit.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = true)
    val keepServiceAlive by viewModel.keepServiceAlive.collectAsStateWithLifecycle()
    val crossfadeEnabled by viewModel.crossfadeEnabled.collectAsStateWithLifecycle()
    val crossfadeDuration by viewModel.crossfadeDuration.collectAsStateWithLifecycle()
    val crossfadeDjMode by viewModel.crossfadeDjMode.collectAsStateWithLifecycle()
    val normalizeVolume by remember { viewModel.normalizeVolume.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val skipSilent by remember { viewModel.skipSilent.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val castState by viewModel.castState.collectAsStateWithLifecycle()

    val onAndroid = getPlatform() == Platform.Android
    val casting = castState.isRemote
    val castingNote = if (casting) stringResource(Res.string.not_available_while_casting) else null
    val searching = LocalSettingsSearchQuery.current.isNotBlank()

    Column {
        SettingsGroup(
            title = stringResource(Res.string.settings_group_between_songs),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.crossfade),
                description = castingNote,
                info = stringResource(Res.string.crossfade_description),
                enabled = !casting,
                checked = crossfadeEnabled,
                onCheckedChange = { viewModel.setCrossfadeEnabled(it) },
            )
            AnimatedVisibility(visible = crossfadeEnabled) {
                SettingPickerRow(
                    // Search results are a flat list with no Crossfade row above to explain "Length".
                    title =
                        stringResource(
                            if (searching) Res.string.crossfade_duration else Res.string.settings_crossfade_length,
                        ),
                    options = CROSSFADE_LENGTHS.map { PickerOption(it, crossfadeLengthLabel(it)) },
                    selected = crossfadeDuration,
                    onSelect = { viewModel.setCrossfadeDuration(it) },
                    description = castingNote,
                    value = crossfadeLengthLabel(crossfadeDuration),
                    searchTerms =
                        stringResource(Res.string.settings_crossfade_length) + " " +
                            stringResource(Res.string.crossfade_duration),
                    enabled = !casting,
                )
            }
            AnimatedVisibility(visible = crossfadeEnabled) {
                SettingRow(
                    title = stringResource(Res.string.settings_crossfade_dj_blend),
                    description = castingNote,
                    info = stringResource(Res.string.crossfade_dj_mode_description),
                    searchTerms = stringResource(Res.string.crossfade) + " " + stringResource(Res.string.crossfade_dj_mode),
                    enabled = !casting,
                    checked = crossfadeDjMode,
                    onCheckedChange = { viewModel.setCrossfadeDjMode(it) },
                )
            }
            if (onAndroid) {
                SettingRow(
                    title = stringResource(Res.string.skip_silent),
                    searchTerms = stringResource(Res.string.skip_no_music_part),
                    checked = skipSilent,
                    onCheckedChange = { viewModel.setSkipSilent(it) },
                )
            }
        }
        if (onAndroid) {
            SettingsGroup(
                title = stringResource(Res.string.settings_group_sound),
                translucentCards = translucentCards,
            ) {
                SettingRow(
                    title = stringResource(Res.string.settings_same_volume),
                    searchTerms =
                        stringResource(Res.string.normalize_volume) + " " +
                            stringResource(Res.string.balance_media_loudness),
                    checked = normalizeVolume,
                    onCheckedChange = { viewModel.setNormalizeVolume(it) },
                )
                SettingRow(
                    title = stringResource(Res.string.menu_equalizer),
                    description = castingNote,
                    searchTerms =
                        stringResource(Res.string.open_system_equalizer) + " " +
                            stringResource(Res.string.use_your_system_equalizer),
                    enabled = !casting,
                    onClick = onOpenEqualizer,
                    showArrow = true,
                )
            }
        }
        SettingsGroup(
            title = stringResource(Res.string.settings_group_when_i_come_back),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.settings_remember_last_song_queue),
                searchTerms =
                    stringResource(Res.string.save_last_played) + " " +
                        stringResource(Res.string.save_last_played_track_and_queue),
                checked = saveLastPlayed,
                onCheckedChange = { viewModel.setSaveLastPlayed(it) },
            )
            SettingRow(
                title = stringResource(Res.string.settings_remember_shuffle_repeat),
                searchTerms =
                    stringResource(Res.string.save_playback_state) + " " +
                        stringResource(Res.string.save_shuffle_and_repeat_mode),
                checked = savePlaybackState,
                onCheckedChange = { viewModel.setSavedPlaybackState(it) },
            )
        }
        if (onAndroid) {
            SettingsGroup(
                title = stringResource(Res.string.settings_group_in_the_background),
                translucentCards = translucentCards,
            ) {
                SettingRow(
                    title = stringResource(Res.string.settings_stop_music_on_close),
                    searchTerms =
                        stringResource(Res.string.kill_service_on_exit) + " " +
                            stringResource(Res.string.kill_service_on_exit_description),
                    checked = killServiceOnExit,
                    onCheckedChange = { viewModel.setKillServiceOnExit(it) },
                )
                SettingRow(
                    title = stringResource(Res.string.settings_keep_music_alive),
                    description = stringResource(Res.string.settings_keep_music_alive_description),
                    searchTerms =
                        stringResource(Res.string.keep_service_alive) + " " +
                            stringResource(Res.string.keep_service_alive_description),
                    checked = keepServiceAlive,
                    onCheckedChange = { viewModel.setKeepServiceAlive(it) },
                )
            }
        }
    }
}

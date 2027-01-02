package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.spotify.SpotifyLibrary
import app.vanshajpahwa.domain.spotify.SpotifyLogin
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.log_in_to_spotify
import app.vanshajpahwa.sonora.resources.log_out_from_spotify
import app.vanshajpahwa.sonora.resources.spotify
import app.vanshajpahwa.sonora.resources.spotify_account
import app.vanshajpahwa.sonora.resources.spotify_canvas
import app.vanshajpahwa.sonora.resources.spotify_canvas_text
import app.vanshajpahwa.sonora.resources.spotify_canvas_wifi
import app.vanshajpahwa.sonora.resources.spotify_import
import app.vanshajpahwa.sonora.resources.spotify_import_text
import app.vanshajpahwa.sonora.resources.spotify_log_in_again
import app.vanshajpahwa.sonora.resources.spotify_log_out_text
import app.vanshajpahwa.sonora.resources.spotify_log_out_title
import app.vanshajpahwa.sonora.resources.spotify_lyrics
import app.vanshajpahwa.sonora.resources.spotify_lyrics_text
import app.vanshajpahwa.sonora.resources.spotify_notice
import app.vanshajpahwa.sonora.ui.component.ConfirmDialog
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** The Spotify login and what it is used for. */
@Composable
internal fun SettingsSpotifySection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
    onLogIn: () -> Unit,
    onImport: () -> Unit,
    spotify: SpotifyLibrary = koinInject(),
) {
    val login by remember(spotify) { spotify.login }.collectAsStateWithLifecycle(null)
    val account by remember(spotify) { spotify.account }.collectAsStateWithLifecycle(null)
    val lyrics by viewModel.spotifyLyrics.collectAsStateWithLifecycle()
    val canvas by viewModel.spotifyCanvas.collectAsStateWithLifecycle()
    val canvasWifiOnly by viewModel.spotifyCanvasWifiOnly.collectAsStateWithLifecycle()
    var confirmLogOut by rememberSaveable { mutableStateOf(false) }

    SettingsGroup(
        title = stringResource(Res.string.spotify),
        translucentCards = translucentCards,
        footer = stringResource(Res.string.spotify_notice),
    ) {
        when (login) {
            SpotifyLogin.None -> SettingRow(title = stringResource(Res.string.log_in_to_spotify), onClick = onLogIn, showArrow = true)
            SpotifyLogin.Expired -> SettingRow(title = stringResource(Res.string.spotify_log_in_again), onClick = onLogIn, showArrow = true)
            else -> Unit
        }
        if (login == SpotifyLogin.Active) {
            SettingRow(title = stringResource(Res.string.spotify_account), description = account)
            SettingRow(
                title = stringResource(Res.string.spotify_lyrics),
                description = stringResource(Res.string.spotify_lyrics_text),
                checked = lyrics,
                onCheckedChange = { viewModel.setSpotifyLyrics(it) },
            )
            SettingRow(
                title = stringResource(Res.string.spotify_canvas),
                description = stringResource(Res.string.spotify_canvas_text),
                checked = canvas,
                onCheckedChange = { viewModel.setSpotifyCanvas(it) },
            )
            AnimatedVisibility(visible = canvas) {
                Column {
                    SettingRow(
                        title = stringResource(Res.string.spotify_canvas_wifi),
                        checked = canvasWifiOnly,
                        onCheckedChange = { viewModel.setSpotifyCanvasWifiOnly(it) },
                    )
                }
            }
        }
        SettingRow(
            title = stringResource(Res.string.spotify_import),
            description = stringResource(Res.string.spotify_import_text),
            onClick = onImport,
            showArrow = true,
        )
        if (login == SpotifyLogin.Active || login == SpotifyLogin.Expired) {
            SettingRow(title = stringResource(Res.string.log_out_from_spotify), onClick = { confirmLogOut = true })
        }
    }

    if (confirmLogOut) {
        ConfirmDialog(
            title = stringResource(Res.string.spotify_log_out_title),
            text = stringResource(Res.string.spotify_log_out_text),
            confirmText = stringResource(Res.string.log_out_from_spotify),
            onConfirm = {
                confirmLogOut = false
                viewModel.setSpotifyLogIn(false)
            },
            onDismiss = { confirmLogOut = false },
            danger = true,
        )
    }
}

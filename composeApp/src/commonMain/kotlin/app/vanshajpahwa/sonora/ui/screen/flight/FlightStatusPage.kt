package app.vanshajpahwa.sonora.ui.screen.flight

import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Error
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.Airplane
import app.vanshajpahwa.sonora.ui.icon.HardDrive
import app.vanshajpahwa.sonora.ui.icon.WifiOff
import app.vanshajpahwa.sonora.ui.icon.Wifi
import app.vanshajpahwa.sonora.ui.icon.Sync
import app.vanshajpahwa.sonora.ui.icon.PlayArrowFilled
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.flight_some_failed
import app.vanshajpahwa.sonora.resources.flight_some_ready
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.flight_ready_text
import app.vanshajpahwa.sonora.resources.flight_ready_title
import app.vanshajpahwa.sonora.resources.flight_saving_now
import app.vanshajpahwa.sonora.resources.flight_leave
import app.vanshajpahwa.sonora.resources.flight_left
import app.vanshajpahwa.sonora.resources.flight_progress
import app.vanshajpahwa.sonora.resources.flight_full_text
import app.vanshajpahwa.sonora.resources.flight_full_title
import app.vanshajpahwa.sonora.resources.flight_connection_text
import app.vanshajpahwa.sonora.resources.flight_connection_title
import app.vanshajpahwa.sonora.resources.flight_wifi_text
import app.vanshajpahwa.sonora.resources.flight_wifi_title
import app.vanshajpahwa.sonora.resources.flight_progress_saved
import app.vanshajpahwa.sonora.resources.flight_keep_going
import app.vanshajpahwa.sonora.resources.flight_stop_text
import app.vanshajpahwa.sonora.resources.flight_stop_title
import app.vanshajpahwa.sonora.resources.flight_skip_failed
import app.vanshajpahwa.sonora.resources.flight_retry_songs
import app.vanshajpahwa.sonora.resources.flight_done
import app.vanshajpahwa.sonora.resources.flight_free_up_space
import app.vanshajpahwa.sonora.resources.flight_mobile_use
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.flight_stop
import app.vanshajpahwa.sonora.resources.flight_title
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.mediaservice.handler.FlightPhase
import app.vanshajpahwa.domain.mediaservice.handler.FlightSong
import app.vanshajpahwa.domain.mediaservice.handler.FlightStatus
import app.vanshajpahwa.sonora.expect.openStorageSettings
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.component.ConfirmDialog
import app.vanshajpahwa.sonora.ui.component.FitOrStack
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.MainButton
import app.vanshajpahwa.sonora.ui.component.QuietButton
import app.vanshajpahwa.sonora.ui.component.SonoraButtonGap
import app.vanshajpahwa.sonora.ui.component.SonoraProgressBar
import app.vanshajpahwa.sonora.ui.component.SonoraSpinner
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.ui.component.dangerColor
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.screen.home.storageSizeText
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** How far the music for a flight is, and what can be done about it. */
@Composable
internal fun FlightStatusPage(
    status: FlightStatus,
    glass: Boolean,
    backdrop: PlatformBackdrop,
    onBack: () -> Unit,
    onStop: () -> Unit,
    onUseMobileData: () -> Unit,
    onRetry: () -> Unit,
    onSkip: () -> Unit,
    onPlay: () -> Unit,
    onDone: () -> Unit,
) {
    var askToStop by rememberSaveable { mutableStateOf(false) }

    GlassPageBody(glassTheme = glass, backdrop = backdrop, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            SonoraTopBar(title = stringResource(Res.string.flight_title), onBack = onBack)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (status.phase) {
                    FlightPhase.Ready -> ReadyBody(status, glass)
                    FlightPhase.SomeFailed -> FailedBody(status)
                    else -> RunningBody(status, glass)
                }
            }
            Column(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(SonoraButtonGap),
            ) {
                val stop = stringResource(Res.string.flight_stop)
                val play = stringResource(Res.string.play)
                val askStop = { askToStop = true }
                when (status.phase) {
                    FlightPhase.Downloading, FlightPhase.WaitingForConnection ->
                        QuietButton(text = stop, onClick = askStop, modifier = Modifier.fillMaxWidth())

                    FlightPhase.WaitingForWifi -> {
                        val use = stringResource(Res.string.flight_mobile_use)
                        TwoButtons(
                            labels = listOf(stop, use),
                            first = { QuietButton(text = stop, onClick = askStop, modifier = it) },
                            second = { QuietButton(text = use, onClick = onUseMobileData, modifier = it) },
                        )
                    }

                    FlightPhase.PhoneFull -> {
                        val free = stringResource(Res.string.flight_free_up_space)
                        TwoButtons(
                            labels = listOf(stop, free),
                            first = { QuietButton(text = stop, onClick = askStop, modifier = it) },
                            second = { MainButton(text = free, onClick = { openStorageSettings() }, modifier = it) },
                        )
                    }

                    FlightPhase.Ready -> {
                        val done = stringResource(Res.string.flight_done)
                        TwoButtons(
                            labels = listOf(done, play),
                            first = { QuietButton(text = done, onClick = onDone, modifier = it) },
                            second = { MainButton(text = play, onClick = onPlay, icon = SonoraIcons.PlayArrowFilled, modifier = it) },
                        )
                    }

                    FlightPhase.SomeFailed -> {
                        MainButton(
                            text = pluralStringResource(Res.plurals.flight_retry_songs, status.failed.size, status.failed.size),
                            onClick = onRetry,
                            icon = SonoraIcons.Sync,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        val skip = stringResource(Res.string.flight_skip_failed)
                        TwoButtons(
                            labels = listOf(skip, play),
                            first = { QuietButton(text = skip, onClick = onSkip, modifier = it) },
                            second = {
                                QuietButton(
                                    text = play,
                                    onClick = onPlay,
                                    icon = SonoraIcons.PlayArrowFilled,
                                    enabled = status.done > 0,
                                    modifier = it,
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    // The download may finish while the question is open, and then there is nothing left to stop.
    if (askToStop && status.running) {
        ConfirmDialog(
            title = stringResource(Res.string.flight_stop_title),
            text = pluralStringResource(Res.plurals.flight_stop_text, status.done, status.done),
            confirmText = stringResource(Res.string.flight_keep_going),
            onConfirm = { askToStop = false },
            dismissText = stringResource(Res.string.flight_stop),
            onDismissButton = {
                askToStop = false
                onStop()
            },
            onDismiss = { askToStop = false },
        )
    }
}

@Composable
internal fun TwoButtons(
    labels: List<String>,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
) {
    FitOrStack(
        labels = labels,
        side = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SonoraButtonGap)) {
                first(Modifier.weight(1f))
                second(Modifier.weight(1f))
            }
        },
        stacked = {
            Column(verticalArrangement = Arrangement.spacedBy(SonoraButtonGap)) {
                second(Modifier.fillMaxWidth())
                first(Modifier.fillMaxWidth())
            }
        },
    )
}

private class RunningText(
    val icon: ImageVector,
    val title: String,
    val text: String,
    val note: String,
)

@Composable
private fun RunningBody(
    status: FlightStatus,
    glass: Boolean,
) {
    val saved = pluralStringResource(Res.plurals.flight_progress_saved, status.total, status.done, status.total)
    val downloading = status.phase == FlightPhase.Downloading
    val words =
        when (status.phase) {
            FlightPhase.WaitingForWifi ->
                RunningText(
                    SonoraIcons.Wifi,
                    stringResource(Res.string.flight_wifi_title),
                    saved,
                    stringResource(Res.string.flight_wifi_text),
                )

            FlightPhase.WaitingForConnection ->
                RunningText(
                    SonoraIcons.WifiOff,
                    stringResource(Res.string.flight_connection_title),
                    saved,
                    stringResource(Res.string.flight_connection_text),
                )

            FlightPhase.PhoneFull ->
                RunningText(
                    SonoraIcons.HardDrive,
                    stringResource(Res.string.flight_full_title),
                    saved,
                    stringResource(Res.string.flight_full_text),
                )

            else ->
                RunningText(
                    SonoraIcons.Airplane,
                    pluralStringResource(Res.plurals.flight_progress, status.total, status.done, status.total),
                    stringResource(Res.string.flight_left, storageSizeText(status.bytesLeft)),
                    stringResource(Res.string.flight_leave),
                )
        }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(40.dp))
        FlightHeadline(icon = words.icon, title = words.title, text = words.text, glass = glass)
        Spacer(Modifier.height(24.dp))
        val scheme = MaterialTheme.colorScheme
        SonoraProgressBar(
            progress = { status.done.toFloat() / status.total.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth(),
            color = if (downloading) scheme.primary else scheme.onSurfaceVariant,
        )
        val saving = status.saving
        if (downloading && saving != null) {
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth().clip(SonoraShapes.Container).background(flightFill(glass)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SongWords(
                    song = saving,
                    over = stringResource(Res.string.flight_saving_now),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                SonoraSpinner(size = 20.dp, strokeWidth = 2.dp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(text = words.note, style = typo().bodySmall, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ReadyBody(
    status: FlightStatus,
    glass: Boolean,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        FlightHeadline(
            icon = SonoraIcons.Check,
            title = stringResource(Res.string.flight_ready_title),
            text =
                stringResource(
                    Res.string.flight_ready_text,
                    pluralStringResource(Res.plurals.n_song, status.total, status.total),
                    flightLength(status.trip.songs.sumOf { it.seconds.toLong() }),
                ),
            glass = glass,
            accent = true,
        )
    }
}

@Composable
private fun FailedBody(status: FlightStatus) {
    LazyColumn(Modifier.fillMaxSize()) {
        item(key = "words") {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)) {
                Text(
                    text = pluralStringResource(Res.plurals.flight_some_ready, status.total, status.done, status.total),
                    style = typo().titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.flight_some_failed, status.failed.size),
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(status.failed, key = { it.videoId }) { song ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SongWords(song = song, under = song.artist, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                Icon(SonoraIcons.Error, contentDescription = null, tint = dangerColor(), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SongWords(
    song: FlightSong,
    modifier: Modifier = Modifier,
    over: String? = null,
    under: String? = null,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            model = song.thumbnail,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            modifier = Modifier.size(44.dp).clip(SonoraShapes.Media),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            if (over != null) Text(text = over, style = typo().bodySmall, color = muted, maxLines = 1)
            Text(
                text = song.title,
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!under.isNullOrBlank()) {
                Text(text = under, style = typo().bodySmall, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

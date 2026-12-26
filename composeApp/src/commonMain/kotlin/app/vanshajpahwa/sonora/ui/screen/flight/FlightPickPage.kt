package app.vanshajpahwa.sonora.ui.screen.flight

import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.History
import app.vanshajpahwa.sonora.ui.icon.TrendingUp
import app.vanshajpahwa.sonora.ui.icon.FavoriteBorder
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.MusicNote
import app.vanshajpahwa.sonora.ui.icon.WifiOff
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.flight_download_songs
import app.vanshajpahwa.sonora.resources.flight_free_up_space
import app.vanshajpahwa.sonora.resources.download
import app.vanshajpahwa.sonora.resources.flight_free_space
import app.vanshajpahwa.sonora.resources.flight_connect
import app.vanshajpahwa.sonora.resources.flight_not_enough_space
import app.vanshajpahwa.sonora.resources.flight_pick_one
import app.vanshajpahwa.sonora.resources.quality
import app.vanshajpahwa.sonora.resources.flight_list_size
import app.vanshajpahwa.sonora.resources.flight_list_on_phone
import app.vanshajpahwa.sonora.resources.flight_reading
import app.vanshajpahwa.sonora.resources.flight_played_songs
import app.vanshajpahwa.sonora.resources.most_played
import app.vanshajpahwa.sonora.resources.flight_liked_songs
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.flight_empty_search
import app.vanshajpahwa.sonora.resources.flight_empty_text
import app.vanshajpahwa.sonora.resources.flight_empty_title
import app.vanshajpahwa.sonora.resources.flight_mobile_wait
import app.vanshajpahwa.sonora.resources.flight_mobile_use
import app.vanshajpahwa.sonora.resources.flight_mobile_text
import app.vanshajpahwa.sonora.resources.flight_mobile_title
import app.vanshajpahwa.sonora.resources.flight_playlists_and_albums
import app.vanshajpahwa.sonora.resources.flight_your_music
import app.vanshajpahwa.sonora.resources.flight_pick_text
import app.vanshajpahwa.sonora.resources.state_offline_body
import app.vanshajpahwa.sonora.resources.flight_title
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.common.QUALITY
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.sonora.expect.openStorageSettings
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.component.CheckMark
import app.vanshajpahwa.sonora.ui.component.ConfirmDialog
import app.vanshajpahwa.sonora.ui.component.FitOrStack
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.GlassSheetSurface
import app.vanshajpahwa.sonora.ui.component.MainButton
import app.vanshajpahwa.sonora.ui.component.OfflineNotice
import app.vanshajpahwa.sonora.ui.component.PickerOption
import app.vanshajpahwa.sonora.ui.component.PickerSheet
import app.vanshajpahwa.sonora.ui.component.PlaylistCollageArtwork
import app.vanshajpahwa.sonora.ui.component.QuietButton
import app.vanshajpahwa.sonora.ui.component.SonoraButtonGap
import app.vanshajpahwa.sonora.ui.component.SonoraSpinner
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.ui.component.dangerColor
import app.vanshajpahwa.sonora.ui.screen.home.storageSizeText
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.FlightPick
import app.vanshajpahwa.sonora.viewModel.FlightRow
import app.vanshajpahwa.sonora.viewModel.FlightRowKind
import app.vanshajpahwa.sonora.viewModel.FlightRowState
import app.vanshajpahwa.sonora.viewModel.FlightViewModel
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Below this much free space a download pauses, so it is not on offer either. */
private const val KEPT_FREE = 200L * 1024 * 1024

@Composable
internal fun FlightPickPage(
    viewModel: FlightViewModel,
    glass: Boolean,
    backdrop: PlatformBackdrop,
    onBack: () -> Unit,
    onOpenDownloaded: () -> Unit,
    onSearch: () -> Unit,
) {
    val pick by viewModel.pick.collectAsStateWithLifecycle()
    var askAboutData by rememberSaveable { mutableStateOf(false) }
    var barHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val rows = pick.rows

    Box(Modifier.fillMaxSize()) {
        GlassPageBody(glassTheme = glass, backdrop = backdrop, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                SonoraTopBar(title = stringResource(Res.string.flight_title), onBack = onBack)
                when {
                    rows == null -> Unit
                    rows.isEmpty() -> NothingToPick(glass, onSearch)
                    else ->
                        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = barHeight + 16.dp)) {
                            if (pick.network == NetworkKind.None) {
                                item(key = "offline") {
                                    OfflineNotice(
                                        text = stringResource(Res.string.state_offline_body),
                                        icon = SonoraIcons.WifiOff,
                                        glass = glass,
                                        onClick = onOpenDownloaded,
                                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
                                    )
                                }
                            }
                            item(key = "words") {
                                Text(
                                    text = stringResource(Res.string.flight_pick_text),
                                    style = typo().bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                            val (lists, builtIn) = rows.partition { it.kind == FlightRowKind.Playlist }
                            if (builtIn.isNotEmpty()) {
                                item(key = "music") { GroupTitle(stringResource(Res.string.flight_your_music)) }
                                items(builtIn, key = { it.id }) { PickRow(it, glass) { viewModel.toggle(it.id) } }
                            }
                            if (lists.isNotEmpty()) {
                                item(key = "lists") { GroupTitle(stringResource(Res.string.flight_playlists_and_albums)) }
                                items(lists, key = { it.id }) { PickRow(it, glass) { viewModel.toggle(it.id) } }
                            }
                        }
                }
            }
        }
        if (!rows.isNullOrEmpty()) {
            GlassSheetSurface(
                backdrop = backdrop.takeIf { glass },
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .onSizeChanged { barHeight = with(density) { it.height.toDp() } },
            ) {
                PickBar(
                    pick = pick,
                    onQuality = viewModel::setQuality,
                    onDownload = {
                        if (pick.network == NetworkKind.Metered && pick.wifiOnly) askAboutData = true else viewModel.start(false)
                    },
                )
            }
        }
    }

    if (askAboutData) {
        ConfirmDialog(
            title = stringResource(Res.string.flight_mobile_title),
            text = stringResource(Res.string.flight_mobile_text, storageSizeText(pick.bytes)),
            confirmText = stringResource(Res.string.flight_mobile_use),
            onConfirm = {
                askAboutData = false
                viewModel.start(useMobileData = true)
            },
            dismissText = stringResource(Res.string.flight_mobile_wait),
            onDismissButton = {
                askAboutData = false
                viewModel.start(useMobileData = false)
            },
            onDismiss = { askAboutData = false },
        )
    }
}

@Composable
private fun NothingToPick(
    glass: Boolean,
    onSearch: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FlightHeadline(
            icon = SonoraIcons.MusicNote,
            title = stringResource(Res.string.flight_empty_title),
            text = stringResource(Res.string.flight_empty_text),
            glass = glass,
        )
        Spacer(Modifier.height(20.dp))
        QuietButton(text = stringResource(Res.string.flight_empty_search), onClick = onSearch, icon = SonoraIcons.Search)
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text = text,
        style = typo().titleSmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 4.dp).semantics { heading() },
    )
}

@Composable
private fun PickRow(
    row: FlightRow,
    glass: Boolean,
    onToggle: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val songs = pluralStringResource(Res.plurals.n_song, row.songs, row.songs)
    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (row.state == FlightRowState.Open) {
                    Modifier.toggleable(value = row.picked, role = Role.Checkbox, onValueChange = { onToggle() })
                } else {
                    Modifier
                },
            ).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon =
            when (row.kind) {
                FlightRowKind.Liked -> SonoraIcons.FavoriteBorder
                FlightRowKind.MostPlayed -> SonoraIcons.TrendingUp
                FlightRowKind.Played -> SonoraIcons.History
                FlightRowKind.Playlist -> SonoraIcons.MusicNote.takeIf { row.covers.isEmpty() }
            }
        val art = Modifier.size(44.dp).clip(SonoraShapes.Media)
        if (icon == null) {
            PlaylistCollageArtwork(customCover = null, covers = row.covers, modifier = art)
        } else {
            Box(art.background(flightFill(glass)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = scheme.onSurface, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text =
                    when (row.kind) {
                        FlightRowKind.Liked -> stringResource(Res.string.flight_liked_songs)
                        FlightRowKind.MostPlayed -> stringResource(Res.string.most_played)
                        FlightRowKind.Played -> stringResource(Res.string.flight_played_songs)
                        FlightRowKind.Playlist -> row.title
                    },
                style = typo().titleSmall,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    when (row.state) {
                        FlightRowState.Reading -> stringResource(Res.string.flight_reading)
                        FlightRowState.OnPhone -> stringResource(Res.string.flight_list_on_phone, songs)
                        FlightRowState.Open ->
                            stringResource(Res.string.flight_list_size, songs, flightLength(row.seconds), storageSizeText(row.bytes))
                    },
                style = typo().bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            when (row.state) {
                FlightRowState.Reading -> SonoraSpinner(size = 20.dp, strokeWidth = 2.dp)
                FlightRowState.OnPhone -> CheckMark(checked = true, fill = scheme.primary, tick = scheme.onPrimary)
                FlightRowState.Open -> CheckMark(checked = row.picked)
            }
        }
    }
}

/** The total of what is ticked, and the button that saves it. */
@Composable
private fun PickBar(
    pick: FlightPick,
    onQuality: (String) -> Unit,
    onDownload: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    var pickQuality by rememberSaveable { mutableStateOf(false) }
    val options = remember { QUALITY.items.mapIndexed { i, item -> PickerOption(item.toString(), QUALITY.labels[i]) } }
    val quality = options.firstOrNull { it.value == pick.quality }?.label.orEmpty()
    val roomLeft = (pick.freeBytes - KEPT_FREE).coerceAtLeast(0L)
    val nothing = pick.songs == 0
    val tooBig = !nothing && !pick.reading && pick.bytes > roomLeft
    val isOffline = pick.network == NetworkKind.None

    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { pickQuality = true }
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.quality),
                style = typo().bodyMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(text = quality.substringBefore(","), style = typo().labelMedium, color = scheme.onSurface)
            Spacer(Modifier.width(8.dp))
            Icon(SonoraIcons.ArrowForwardIos, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(
                text =
                    when {
                        pick.reading -> stringResource(Res.string.flight_reading)
                        nothing -> stringResource(Res.string.flight_pick_one)
                        else ->
                            stringResource(
                                Res.string.flight_list_size,
                                pluralStringResource(Res.plurals.n_song, pick.songs, pick.songs),
                                flightLength(pick.seconds),
                                storageSizeText(pick.bytes),
                            )
                    },
                style = typo().titleSmall,
                color = scheme.onSurface,
            )
            Text(
                text =
                    when {
                        tooBig -> stringResource(Res.string.flight_not_enough_space, storageSizeText(pick.bytes), storageSizeText(roomLeft))
                        isOffline -> stringResource(Res.string.flight_connect)
                        else -> stringResource(Res.string.flight_free_space, storageSizeText(pick.freeBytes))
                    },
                style = typo().bodySmall,
                color = if (tooBig) dangerColor() else scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            val plain = stringResource(Res.string.download)
            if (tooBig) {
                val free = stringResource(Res.string.flight_free_up_space)
                FitOrStack(
                    labels = listOf(free, plain),
                    side = {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SonoraButtonGap)) {
                            QuietButton(text = free, onClick = { openStorageSettings() }, modifier = Modifier.weight(1f))
                            MainButton(text = plain, onClick = {}, enabled = false, icon = SonoraIcons.Download, modifier = Modifier.weight(1f))
                        }
                    },
                    stacked = {
                        Column(verticalArrangement = Arrangement.spacedBy(SonoraButtonGap)) {
                            QuietButton(text = free, onClick = { openStorageSettings() }, modifier = Modifier.fillMaxWidth())
                            MainButton(text = plain, onClick = {}, enabled = false, icon = SonoraIcons.Download, modifier = Modifier.fillMaxWidth())
                        }
                    },
                )
            } else {
                MainButton(
                    text = if (nothing || pick.reading) plain else pluralStringResource(Res.plurals.flight_download_songs, pick.songs, pick.songs),
                    onClick = onDownload,
                    enabled = !nothing && !pick.reading && !isOffline,
                    icon = SonoraIcons.Download,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (pickQuality) {
        PickerSheet(
            title = stringResource(Res.string.quality),
            options = options,
            selected = pick.quality,
            onSelect = onQuality,
            onDismiss = { pickQuality = false },
        )
    }
}

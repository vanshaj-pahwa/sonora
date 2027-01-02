package app.vanshajpahwa.sonora.ui.screen.spotify

import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.WindowInsets
import app.vanshajpahwa.sonora.resources.spotify_import_login_both
import app.vanshajpahwa.sonora.ui.component.LocalSideBarInset
import androidx.compose.runtime.remember
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.spotify.ImportStatus
import app.vanshajpahwa.domain.spotify.ImportStatus.Phase
import app.vanshajpahwa.domain.spotify.SourceList
import app.vanshajpahwa.domain.spotify.SourceSong
import app.vanshajpahwa.domain.spotify.SpotifyLogin
import app.vanshajpahwa.sonora.extension.formatSecondsLabel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.duration_hours_minutes
import app.vanshajpahwa.sonora.resources.duration_minutes
import app.vanshajpahwa.sonora.resources.flight_done
import app.vanshajpahwa.sonora.resources.log_in_to_spotify
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.spotify_import_album_saved
import app.vanshajpahwa.sonora.resources.spotify_import_bad_file
import app.vanshajpahwa.sonora.resources.spotify_import_busy
import app.vanshajpahwa.sonora.resources.spotify_import_continue
import app.vanshajpahwa.sonora.resources.spotify_import_count
import app.vanshajpahwa.sonora.resources.spotify_import_file
import app.vanshajpahwa.sonora.resources.spotify_import_file_text
import app.vanshajpahwa.sonora.resources.spotify_import_find
import app.vanshajpahwa.sonora.resources.spotify_import_found
import app.vanshajpahwa.sonora.resources.spotify_import_heading
import app.vanshajpahwa.sonora.resources.spotify_import_intro
import app.vanshajpahwa.sonora.resources.spotify_import_kept
import app.vanshajpahwa.sonora.resources.spotify_import_leave
import app.vanshajpahwa.sonora.resources.spotify_import_link
import app.vanshajpahwa.sonora.resources.spotify_import_link_help
import app.vanshajpahwa.sonora.resources.spotify_import_liked
import app.vanshajpahwa.sonora.resources.spotify_import_liked_text
import app.vanshajpahwa.sonora.resources.spotify_import_login
import app.vanshajpahwa.sonora.resources.spotify_import_missing
import app.vanshajpahwa.sonora.resources.spotify_import_no_answer
import app.vanshajpahwa.sonora.resources.spotify_import_not_found
import app.vanshajpahwa.sonora.resources.spotify_import_not_link
import app.vanshajpahwa.sonora.resources.spotify_import_open_album
import app.vanshajpahwa.sonora.resources.spotify_import_open_playlist
import app.vanshajpahwa.sonora.resources.spotify_import_other_ways
import app.vanshajpahwa.sonora.resources.spotify_import_paste
import app.vanshajpahwa.sonora.resources.spotify_import_paused
import app.vanshajpahwa.sonora.resources.spotify_import_running
import app.vanshajpahwa.sonora.resources.spotify_import_songs
import app.vanshajpahwa.sonora.resources.spotify_import_start
import app.vanshajpahwa.sonora.resources.spotify_import_stopped
import app.vanshajpahwa.sonora.resources.spotify_log_in_again
import app.vanshajpahwa.sonora.resources.spotify_notice
import app.vanshajpahwa.sonora.ui.component.CheckMark
import app.vanshajpahwa.sonora.ui.component.MainButton
import app.vanshajpahwa.sonora.ui.component.QuietButton
import app.vanshajpahwa.sonora.ui.component.SonoraButtonGap
import app.vanshajpahwa.sonora.ui.component.SonoraButtonSize
import app.vanshajpahwa.sonora.ui.component.SonoraProgressBar
import app.vanshajpahwa.sonora.ui.component.SonoraSpinner
import app.vanshajpahwa.sonora.ui.component.SonoraTextField
import app.vanshajpahwa.sonora.ui.component.dangerColor
import app.vanshajpahwa.sonora.ui.component.mainButtonColors
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.ContentPaste
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.FavoriteBorder
import app.vanshajpahwa.sonora.ui.icon.Folder
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.screen.flight.TwoButtons
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.ImportPick
import app.vanshajpahwa.sonora.viewModel.ImportProblem
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The widest a single column of these pages gets, and the width from which two stand side by side. */
private val ColumnWidth = 480.dp
private val TwoColumnsFrom = 560.dp

/** The ways in: a link, the listener's liked songs, or the file Spotify sends. */
@Composable
internal fun ColumnScope.ImportPickBody(
    pick: ImportPick,
    login: SpotifyLogin?,
    glass: Boolean,
    text: String,
    onText: (String) -> Unit,
    onPaste: () -> Unit,
    onOpenLink: () -> Unit,
    onOpenLiked: () -> Unit,
    onOpenFile: () -> Unit,
    onLogIn: () -> Unit,
) {
    val focus = LocalFocusManager.current
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val openLink = {
        focus.clearFocus()
        onOpenLink()
    }
    Column(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(16.dp)
            .wrapContentWidth()
            .widthIn(max = ColumnWidth),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ImportHero(glass)
        Text(
            text = stringResource(Res.string.spotify_import_heading),
            style = typo().titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().semantics { heading() },
        )
        Text(
            text = stringResource(Res.string.spotify_import_intro),
            style = typo().bodyMedium,
            color = muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        )
        val needsLogin = login == SpotifyLogin.None || login == SpotifyLogin.Expired
        when (login) {
            SpotifyLogin.Active -> {
                SonoraTextField(
                    value = text,
                    onValueChange = onText,
                    placeholder = stringResource(Res.string.spotify_import_link),
                    help = stringResource(Res.string.spotify_import_link_help),
                    error = pick.problem?.takeIf { it != ImportProblem.BadFile }?.let { problemText(it) },
                    enabled = !pick.looking,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { if (text.isNotBlank()) openLink() }),
                    textStyle = typo().bodyMedium,
                    container = importCardFill(glass),
                    trailing = {
                        QuietButton(
                            text = stringResource(Res.string.spotify_import_paste),
                            onClick = {
                                focus.clearFocus()
                                onPaste()
                            },
                            icon = SonoraIcons.ContentPaste,
                            enabled = !pick.looking,
                            size = SonoraButtonSize.Card,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    },
                )
                if (text.isNotBlank() && !pick.looking) {
                    MainButton(text = stringResource(Res.string.spotify_import_find), onClick = openLink, modifier = Modifier.fillMaxWidth())
                }
            }

            SpotifyLogin.None, SpotifyLogin.Expired -> {
                val logIn = stringResource(if (login == SpotifyLogin.None) Res.string.log_in_to_spotify else Res.string.spotify_log_in_again)
                ImportCard(glass) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(Res.string.spotify_import_login_both), style = typo().titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(stringResource(Res.string.spotify_notice), style = typo().bodySmall, color = muted)
                        Spacer(Modifier.height(8.dp))
                        MainButton(text = logIn, onClick = onLogIn, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            null -> Unit
        }
        // The card above already says what the login opens.
        if (!needsLogin) {
            Text(
                text = stringResource(Res.string.spotify_import_other_ways),
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 12.dp).semantics { heading() },
            )
        }
        ImportCard(glass) {
            if (!needsLogin) {
                WayRow(
                    icon = SonoraIcons.FavoriteBorder,
                    title = stringResource(Res.string.spotify_import_liked),
                    text = stringResource(Res.string.spotify_import_liked_text),
                    onClick = onOpenLiked,
                    enabled = login != null && !pick.looking,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = WAY_TEXT_START, end = 16.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                )
            }
            WayRow(
                icon = SonoraIcons.Folder,
                title = stringResource(Res.string.spotify_import_file),
                text = stringResource(Res.string.spotify_import_file_text),
                onClick = onOpenFile,
                enabled = !pick.looking,
            )
        }
        if (pick.problem == ImportProblem.BadFile) {
            Text(problemText(ImportProblem.BadFile), style = typo().bodySmall, color = dangerColor())
        }
        if (pick.looking) SonoraSpinner(modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp))
    }
}

private val WAY_TEXT_START = 56.dp

@Composable
private fun ImportCard(
    glass: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) = Column(Modifier.fillMaxWidth().clip(SonoraShapes.Container).background(importCardFill(glass)), content = content)

@Composable
private fun WayRow(
    icon: ImageVector,
    title: String,
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = scheme.onSurface, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = typo().titleSmall, color = scheme.onSurface)
            Text(text, style = typo().bodySmall, color = scheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Icon(SonoraIcons.ArrowForwardIos, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun problemText(problem: ImportProblem) =
    stringResource(
        when (problem) {
            ImportProblem.NotALink -> Res.string.spotify_import_not_link
            ImportProblem.NotFound -> Res.string.spotify_import_not_found
            ImportProblem.NeedsLogin -> Res.string.spotify_import_login
            ImportProblem.Busy -> Res.string.spotify_import_busy
            ImportProblem.NoAnswer -> Res.string.spotify_import_no_answer
            ImportProblem.BadFile -> Res.string.spotify_import_bad_file
        },
    )

/** What a link or file holds, before any of it is looked up. */
@Composable
internal fun ColumnScope.ImportPreviewBody(
    pick: ImportPick,
    glass: Boolean,
    onToggle: (String) -> Unit,
    onImport: () -> Unit,
) {
    val songs = pick.found.filter { it.id in pick.chosen }.sumOf { it.songs.size }
    val importButton = @Composable {
        MainButton(
            text = if (songs == 0) stringResource(Res.string.spotify_import_start) else pluralStringResource(Res.plurals.spotify_import_songs, songs, songs),
            onClick = onImport,
            icon = SonoraIcons.Download,
            enabled = songs > 0,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    val only = pick.found.singleOrNull()
    val listState = rememberLazyListState()
    Columns(
        isSplit = only != null,
        side = {
            if (only != null) {
                ListHead(only, glass)
                importButton()
            }
        },
        list = { isSplit ->
            LazyColumn(Modifier.weight(1f).fillMaxWidth().fadedBottom(), state = listState, contentPadding = listPadding(isSplit)) {
                if (only != null) {
                    // Empty beside the cover, so that a song keeps its place in the list when a phone is folded.
                    item(key = "head") { if (isSplit) Spacer(Modifier.height(1.dp)) else ListHead(only, glass) }
                    itemsIndexed(only.songs) { index, song ->
                        SongRow(song, albumArtist = only.by) { if (only.isAlbum) SongNumber(index + 1) else SmallCover(song.cover, glass) }
                    }
                } else {
                    items(pick.found, key = { it.id }) { list ->
                        ChoiceRow(list, checked = list.id in pick.chosen, glass = glass, onClick = { onToggle(list.id) })
                    }
                }
            }
            if (!isSplit) ButtonArea { importButton() }
        },
    )
}

/**
 * One centred column, or on a wide page with [isSplit] two: [side] stands still at the start while
 * [list] scrolls beside it. [list] is told which of the two it is drawn for.
 */
@Composable
private fun ColumnScope.Columns(
    isSplit: Boolean,
    side: @Composable ColumnScope.() -> Unit,
    list: @Composable ColumnScope.(isSplit: Boolean) -> Unit,
) {
    val isSideBar = LocalSideBarInset.current > 0.dp
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        val split = isSplit && isSideBar && maxWidth >= TwoColumnsFrom
        Row(if (isSideBar && !split) Modifier.widthIn(max = ColumnWidth) else Modifier) {
            if (split) {
                Column(
                    Modifier.width(SideWidth).fillMaxHeight().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 16.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = side,
                )
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f).fillMaxHeight()) { list(split) }
        }
    }
}

/** Beside the cover the list ends at the foot of the window and not at a button. */
@Composable
private fun listPadding(isSplit: Boolean) =
    PaddingValues(bottom = 24.dp + if (isSplit) WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() else 0.dp)

private val SideWidth = 296.dp

@Composable
private fun ListHead(
    list: SourceList,
    glass: Boolean,
) {
    val songs = pluralStringResource(Res.plurals.n_song, list.songs.size, list.songs.size)
    val minutes = list.songs.sumOf { it.seconds } / 60
    val length =
        when {
            minutes == 0 -> null
            minutes < 60 -> stringResource(Res.string.duration_minutes, minutes)
            else -> stringResource(Res.string.duration_hours_minutes, minutes / 60, minutes % 60)
        }
    Column(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BigCover(list.cover, glass)
        Spacer(Modifier.height(24.dp))
        Text(
            text = list.title,
            style = typo().titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        list.by?.let {
            Spacer(Modifier.height(4.dp))
            Text(text = it, style = typo().titleSmall, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = listOfNotNull(songs, length).joinToString(", "),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ChoiceRow(
    list: SourceList,
    checked: Boolean,
    glass: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Checkbox, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SmallCover(list.cover, glass)
        Spacer(Modifier.width(12.dp))
        Words(list.title, pluralStringResource(Res.plurals.n_song, list.songs.size, list.songs.size), Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        CheckMark(checked = checked)
    }
}

@Composable
private fun SongRow(
    song: SourceSong,
    onSearch: (() -> Unit)? = null,
    /** The artist named at the top of the page, which is not said again. */
    albumArtist: String? = null,
    leading: @Composable () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onSearch != null) Modifier.clickable(role = Role.Button, onClick = onSearch) else Modifier)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(12.dp))
        val artists = song.artists.joinToString(", ")
        Words(song.title, if (artists.equals(albumArtist, ignoreCase = true)) "" else artists, Modifier.weight(1f))
        if (onSearch == null && song.seconds > 0) {
            Spacer(Modifier.width(12.dp))
            Text(formatSecondsLabel(song.seconds.toLong()), style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (onSearch != null) {
            Spacer(Modifier.width(12.dp))
            Icon(SonoraIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun Words(
    title: String,
    under: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(title, style = typo().titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (under.isNotBlank()) {
            Text(under, style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** How far an import is, and what was not found. */
@Composable
internal fun ColumnScope.ImportStatusBody(
    status: ImportStatus,
    glass: Boolean,
    onPause: () -> Unit,
    onContinue: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onSearch: (SourceSong) -> Unit,
    onDone: () -> Unit,
) {
    val isWide = LocalSideBarInset.current > 0.dp
    val finished = status.phase == Phase.Finished
    val album = status.albumId
    val playlist = status.playlistId
    val count = stringResource(Res.string.spotify_import_count, status.done, status.total)
    val progress by animateFloatAsState(
        targetValue = status.done.toFloat() / status.total.coerceAtLeast(1),
        animationSpec = if (LocalReduceMotion.current) snap() else tween(500),
    )
    val covers = remember { CoverPile() }
    val listState = rememberLazyListState()
    val head = @Composable {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FoundCovers(status = status, covers = covers, glass = glass)
                Spacer(Modifier.height(24.dp))
                Text(
                    text =
                        when (status.phase) {
                            Phase.Running -> stringResource(Res.string.spotify_import_running)
                            Phase.Paused -> stringResource(Res.string.spotify_import_paused)
                            Phase.Stopped -> stringResource(Res.string.spotify_import_stopped)
                            Phase.Finished ->
                                if (album != null && playlist == null) {
                                    stringResource(Res.string.spotify_import_album_saved)
                                } else {
                                    stringResource(Res.string.spotify_import_found, status.found, status.total)
                                }
                        },
                    style = typo().titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = status.title,
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (!finished) {
                    Text(
                        text = count,
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(24.dp))
                    SonoraProgressBar(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = mainButtonColors().first,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(if (status.phase == Phase.Running) Res.string.spotify_import_leave else Res.string.spotify_import_kept),
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
    }
    val buttons = @Composable { stacked: Boolean ->
        val done = stringResource(Res.string.flight_done)
        when (status.phase) {
            Phase.Running -> QuietButton(text = stringResource(Res.string.pause), onClick = onPause, modifier = Modifier.fillMaxWidth())

            Phase.Paused, Phase.Stopped -> {
                val go = stringResource(Res.string.spotify_import_continue)
                TwoButtons(
                    labels = listOf(done, go),
                    first = { QuietButton(text = done, onClick = onDone, modifier = it) },
                    second = { MainButton(text = go, onClick = onContinue, modifier = it) },
                )
            }

            Phase.Finished -> {
                val open = stringResource(if (playlist == null) Res.string.spotify_import_open_album else Res.string.spotify_import_open_playlist)
                val action = playlist?.let { { onOpenPlaylist(it) } } ?: album?.let { { onOpenAlbum(it) } }
                if (action == null) {
                    MainButton(text = done, onClick = onDone, modifier = Modifier.fillMaxWidth())
                } else {
                    val openButton = @Composable { modifier: Modifier -> MainButton(text = open, onClick = action, modifier = modifier) }
                    val doneButton = @Composable { modifier: Modifier -> QuietButton(text = done, onClick = onDone, modifier = modifier) }
                    if (stacked) {
                        openButton(Modifier.fillMaxWidth())
                        Spacer(Modifier.height(SonoraButtonGap))
                        doneButton(Modifier.fillMaxWidth())
                    } else {
                        TwoButtons(labels = listOf(done, open), first = doneButton, second = openButton)
                    }
                }
            }
        }
    }
    val isSplit = finished && status.missing.isNotEmpty()
    Columns(
        isSplit = isSplit,
        side = {
            head()
            buttons(true)
        },
        list = { split ->
            LazyColumn(Modifier.weight(1f).fillMaxWidth().fadedBottom(), state = listState, contentPadding = listPadding(split)) {
                item(key = "head") { if (split) Spacer(Modifier.height(1.dp)) else head() }
                if (finished && isWide && !isSplit) {
                    item(key = "buttons") {
                        Column(Modifier.fillMaxWidth().wrapContentWidth().width(SideWidth)) { buttons(true) }
                    }
                }
                if (status.missing.isNotEmpty() && status.phase != Phase.Running) {
                    item(key = "missing") {
                        Text(
                            text = stringResource(Res.string.spotify_import_missing),
                            style = typo().titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).semantics { heading() },
                        )
                    }
                    itemsIndexed(status.missing) { _, song -> SongRow(song, onSearch = { onSearch(song) }) { SmallCover(song.cover, glass) } }
                }
            }
            if (!split && !(finished && isWide && !isSplit)) ButtonArea { buttons(false) }
        },
    )
}

@Composable
private fun ButtonArea(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(SonoraButtonGap),
        content = content,
    )
}

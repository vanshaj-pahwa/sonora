package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.mediaservice.alexa.EchoChoice
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.add_to_queue
import app.vanshajpahwa.sonora.resources.albums
import app.vanshajpahwa.sonora.resources.alexa_choose
import app.vanshajpahwa.sonora.resources.alexa_choose_hint
import app.vanshajpahwa.sonora.resources.alexa_play_all
import app.vanshajpahwa.sonora.resources.alexa_search
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.resources.playlists
import app.vanshajpahwa.sonora.resources.search
import app.vanshajpahwa.sonora.resources.songs
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.QueueMusic
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Speaker
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.EchoBrowseViewModel
import app.vanshajpahwa.sonora.viewModel.EchoFound
import app.vanshajpahwa.sonora.viewModel.EchoLibrary
import app.vanshajpahwa.sonora.viewModel.EchoOpened
import app.vanshajpahwa.sonora.viewModel.EchoPick
import app.vanshajpahwa.sonora.viewModel.EchoPickKind
import org.jetbrains.compose.resources.stringResource

private val CardWidth = 116.dp
private val CardGap = 12.dp

/** The library as rows of covers. A tap opens one, and nothing plays before a song or Play all is pressed. */
fun LazyListScope.echoChooser(
    library: EchoLibrary,
    onSearch: () -> Unit,
    onOpen: (EchoPick) -> Unit,
) {
    item(key = "choose") {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                SectionTitle(stringResource(Res.string.alexa_choose))
                Text(
                    text = stringResource(Res.string.alexa_choose_hint),
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PlainIconButton(onClick = onSearch, contentDescription = stringResource(Res.string.search)) {
                Icon(SonoraIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
            }
        }
    }
    listOf(
        Res.string.playlists to library.playlists,
        Res.string.albums to library.albums,
        Res.string.artists to library.artists,
    ).forEach { (title, picks) ->
        if (picks.isNotEmpty()) {
            item(key = "choose ${title.key}") {
                Text(
                    text = stringResource(title),
                    style = typo().titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 10.dp).semantics { heading() },
                )
                PickRow(picks, onOpen)
            }
        }
    }
}

@Composable
private fun PickRow(
    picks: List<EchoPick>,
    onOpen: (EchoPick) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(CardGap),
    ) {
        items(picks, key = { it.key }) { pick ->
            if (pick.kind == EchoPickKind.Artist) {
                HomeArtistBubble(name = pick.title, thumbnail = pick.cover, size = CardWidth, onClick = { onOpen(pick) })
            } else {
                HomeTrackCard(
                    title = pick.title,
                    subtitle = pick.subtitle.orEmpty(),
                    thumbnail = pick.cover,
                    onPlay = { onOpen(pick) },
                    modifier = Modifier.width(CardWidth),
                )
            }
        }
    }
}

/** The search and the opened albums, artists and playlists, one sheet for all of them. */
@Composable
fun EchoBrowseSheet(
    viewModel: EchoBrowseViewModel,
    opened: List<EchoOpened>,
    found: EchoFound?,
    hasSearch: Boolean,
    onPlay: (EchoChoice) -> Unit,
    onAdd: (List<Track>) -> Unit,
    onDismiss: () -> Unit,
) {
    val page = opened.lastOrNull()
    var typed by rememberSaveable { mutableStateOf("") }
    SonoraSheet(
        onDismiss = onDismiss,
        modifier = Modifier.statusBarsPadding(),
        title = if (page == null) stringResource(Res.string.alexa_choose) else null,
        header =
            page?.let {
                { _ -> PageHeader(it, canGoBack = hasSearch || opened.size > 1, onBack = viewModel::back) }
            },
        scrolls = false,
        fullHeight = true,
    ) { sheet ->
        val play: (EchoChoice) -> Unit = { choice -> sheet.close { onPlay(choice) } }
        if (page != null) {
            OpenedPage(page, viewModel, play, onAdd)
        } else {
            SearchPage(typed, { typed = it }, found, viewModel, play, onAdd)
        }
    }
}

@Composable
private fun PageHeader(
    page: EchoOpened,
    canGoBack: Boolean,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = if (canGoBack) 4.dp else SheetPadding, end = SheetPadding, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (canGoBack) {
            PlainIconButton(onClick = onBack, contentDescription = stringResource(Res.string.navigate_back)) {
                Icon(SonoraIcons.ArrowBackIosNew, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        EchoCover(page.pick.cover, 64.dp, if (page.pick.kind == EchoPickKind.Artist) CircleShape else SonoraShapes.Media)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = page.pick.title,
                style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            page.pick.subtitle?.takeIf { it.isNotBlank() }?.let { OneLine(it, isTitle = false) }
        }
    }
}

@Composable
private fun OpenedPage(
    page: EchoOpened,
    viewModel: EchoBrowseViewModel,
    onPlay: (EchoChoice) -> Unit,
    onAdd: (List<Track>) -> Unit,
) {
    val songs = page.songs
    LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(bottom = 24.dp)) {
        when {
            page.hasFailed -> item { ErrorState(onRetry = viewModel::retry) }
            songs == null -> items(SKELETONS) { SkeletonRow() }
            songs.isEmpty() -> item { NoResultsState(page.pick.title) }
            else -> {
                fun choice(index: Int) = EchoChoice(songs, index, page.pick.title, page.pick.cover)
                item(key = "play") {
                    MainButton(
                        text = stringResource(Res.string.alexa_play_all),
                        icon = SonoraIcons.Speaker,
                        onClick = { onPlay(choice(0)) },
                        modifier = Modifier.padding(horizontal = SheetPadding).padding(bottom = 8.dp).fillMaxWidth(),
                    )
                    QuietButton(
                        text = stringResource(Res.string.add_to_queue),
                        icon = SonoraIcons.QueueMusic,
                        onClick = { onAdd(songs) },
                        modifier = Modifier.padding(horizontal = SheetPadding).padding(bottom = 12.dp).fillMaxWidth(),
                    )
                }
                val shown = if (page.albums.isEmpty()) songs.size else minOf(songs.size, SONGS_BEFORE_ALBUMS)
                items(count = shown) { EchoSongRow(songs[it], onClick = { onPlay(choice(it)) }) { AddButton { onAdd(listOf(songs[it])) } } }
                if (page.albums.isNotEmpty()) {
                    item(key = "albums") {
                        SectionTitle(stringResource(Res.string.albums), Modifier.padding(start = 16.dp, top = 20.dp, bottom = 12.dp))
                        PickRow(page.albums, viewModel::open)
                        Spacer(Modifier.height(16.dp))
                    }
                }
                items(count = songs.size - shown) { EchoSongRow(songs[shown + it], onClick = { onPlay(choice(shown + it)) }) { AddButton { onAdd(listOf(songs[shown + it])) } } }
            }
        }
    }
}

@Composable
private fun SearchPage(
    typed: String,
    onType: (String) -> Unit,
    found: EchoFound?,
    viewModel: EchoBrowseViewModel,
    onPlay: (EchoChoice) -> Unit,
    onAdd: (List<Track>) -> Unit,
) {
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) { if (found == null) focus.requestFocus() }
    SonoraTextField(
        value = typed,
        onValueChange = onType,
        placeholder = stringResource(Res.string.alexa_search),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions =
            KeyboardActions(onSearch = {
                focusManager.clearFocus()
                viewModel.search(typed)
            }),
        trailing =
            if (typed.isEmpty()) {
                null
            } else {
                {
                    PlainIconButton(
                        onClick = {
                            onType("")
                            viewModel.clearSearch()
                            focus.requestFocus()
                        },
                        contentDescription = stringResource(Res.string.clear),
                    ) { Icon(SonoraIcons.Close, contentDescription = null, modifier = Modifier.size(20.dp)) }
                }
            },
        modifier = Modifier.padding(horizontal = SheetPadding).padding(bottom = 12.dp).focusRequester(focus),
    )
    LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(bottom = 24.dp)) {
        when {
            found == null -> Unit
            found.isLoading -> items(SKELETONS) { SkeletonRow() }
            found.hasFailed -> item { ErrorState(onRetry = { viewModel.search(found.query) }) }
            found.isEmpty -> item { NoResultsState(found.query) }
            else -> {
                listOf(
                    Res.string.artists to found.artists,
                    Res.string.albums to found.albums,
                    Res.string.playlists to found.playlists,
                ).filter { it.second.isNotEmpty() }.forEach { (title, picks) ->
                    item(key = title.key) {
                        SectionTitle(stringResource(title), Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp))
                        PickRow(picks, viewModel::open)
                    }
                }
                if (found.songs.isNotEmpty()) {
                    item(key = "songs") {
                        SectionTitle(stringResource(Res.string.songs), Modifier.padding(start = 16.dp, top = 20.dp, bottom = 6.dp))
                    }
                    // One found song goes on with similar ones, so the other results do not follow it.
                    items(found.songs, key = Track::videoId) { song ->
                        EchoSongRow(song, onClick = { onPlay(EchoChoice(listOf(song), from = song.title, cover = song.cover)) }) {
                            AddButton { onAdd(listOf(song)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) =
    PlainIconButton(onClick = onClick, contentDescription = stringResource(Res.string.add_to_queue)) {
        Icon(
            imageVector = SonoraIcons.QueueMusic,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.semantics { heading() },
    )
}

private const val SKELETONS = 8
private const val SONGS_BEFORE_ALBUMS = 5

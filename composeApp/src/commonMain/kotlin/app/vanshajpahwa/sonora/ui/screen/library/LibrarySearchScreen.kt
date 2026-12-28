package app.vanshajpahwa.sonora.ui.screen.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.common.LibraryPlaylistFilter
import app.vanshajpahwa.common.LibraryTab
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.type.RecentlyType
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.albums
import app.vanshajpahwa.sonora.resources.artist
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.library_playlist_menu
import app.vanshajpahwa.sonora.resources.library_playlist_type_and_count
import app.vanshajpahwa.sonora.resources.library_search
import app.vanshajpahwa.sonora.resources.library_search_all
import app.vanshajpahwa.sonora.resources.library_search_all_for
import app.vanshajpahwa.sonora.resources.library_search_nothing
import app.vanshajpahwa.sonora.resources.library_search_nothing_text
import app.vanshajpahwa.sonora.resources.library_search_recent
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.playlist
import app.vanshajpahwa.sonora.resources.playlists
import app.vanshajpahwa.sonora.resources.song
import app.vanshajpahwa.sonora.resources.songs
import app.vanshajpahwa.sonora.ui.component.BackButton
import app.vanshajpahwa.sonora.ui.component.EmptyListState
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.GlassPinnedBar
import app.vanshajpahwa.sonora.ui.component.LibraryPlaylistListRow
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.canPlayNow
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.glassSearchFieldBackground
import app.vanshajpahwa.sonora.ui.component.libraryRowTitle
import app.vanshajpahwa.sonora.ui.component.pinnedBarBackground
import app.vanshajpahwa.sonora.ui.component.playOrExplain
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.icon.ArrowForward
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.LibraryHit
import app.vanshajpahwa.sonora.viewModel.LibraryPlaylistRow
import app.vanshajpahwa.sonora.viewModel.LibrarySearchViewModel
import app.vanshajpahwa.sonora.viewModel.LibraryViewModel
import app.vanshajpahwa.sonora.viewModel.SearchViewModel
import coil3.compose.AsyncImage
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private val CoverSize = 56.dp

/** Playlists, songs, albums and artists of the library, found while typing. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarySearchScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: LibrarySearchViewModel = koinViewModel(),
    searchViewModel: SearchViewModel = koinInject(),
) {
    // The Library page this was opened from has the playlists of the account, which are not in the
    // database, and it knows which tab is open.
    val libraryEntry = remember(navController) { runCatching { navController.getBackStackEntry(LibraryDestination) }.getOrNull() }
    val library: LibraryViewModel = if (libraryEntry != null) koinViewModel(viewModelStoreOwner = libraryEntry) else koinViewModel()
    val tab by library.currentTab.collectAsStateWithLifecycle()
    val rows by library.playlistRows.collectAsStateWithLifecycle()
    val covers by library.localPlaylistCovers.collectAsStateWithLifecycle()
    LaunchedEffect(rows) { viewModel.setPlaylists(rows) }

    var typed by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(typed) { viewModel.search(typed) }
    val query = typed.trim()
    val found by viewModel.results.collectAsStateWithLifecycle()
    val recent by viewModel.recentlyOpened.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    OpenKeyboardOnce(focusRequester)

    var menuSong by remember { mutableStateOf<SongEntity?>(null) }
    var menuPlaylistId by remember { mutableStateOf<Long?>(null) }

    val searchAll = {
        focusManager.clearFocus()
        searchViewModel.openWith(query)
        navController.navigate(SearchDestination) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
        }
    }
    val glass = rememberGlassTheme()
    val backdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val hazeState = rememberHazeState(blurEnabled = true)
    val listState = rememberLazyListState()
    var barHeightPx by rememberSaveable { mutableIntStateOf(0) }
    val barHeight = with(LocalDensity.current) { barHeightPx.toDp() }
    val isScrolled by remember { derivedStateOf { listState.canScrollBackward } }

    // Another search is another list, so it starts from its top. The list also holds on to its
    // first row, and rows that arrive above that one later would stay out of sight.
    val isDragged by listState.interactionSource.collectIsDraggedAsState()
    var wasDragged by remember(query) { mutableStateOf(false) }
    LaunchedEffect(isDragged) { if (isDragged) wasDragged = true }
    LaunchedEffect(query, recent, found) { if (!wasDragged) listState.requestScrollToItem(0) }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect { if (it) focusManager.clearFocus() }
    }

    Box(Modifier.fillMaxSize()) {
        GlassPageBody(glass, backdrop, Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().hazeSource(hazeState),
                contentPadding =
                    PaddingValues(
                        top = barHeight,
                        bottom = max(innerPadding.calculateBottomPadding(), WindowInsets.ime.asPaddingValues().calculateBottomPadding()),
                    ),
            ) {
                val results = found
                if (query.isEmpty()) {
                    val opened = recent.orEmpty()
                    if (opened.isNotEmpty()) {
                        section("recent", Res.string.library_search_recent)
                        items(opened) { item ->
                            RecentRow(
                                item = item,
                                onOpen = {
                                    when (item) {
                                        is SongEntity -> viewModel.play(item)
                                        is ArtistEntity -> navController.navigate(ArtistDestination(item.channelId))
                                        is AlbumEntity -> navController.navigate(AlbumDestination(item.browseId))
                                        is PlaylistEntity -> navController.navigate(PlaylistDestination(item.id))
                                    }
                                },
                                onSongMenu = {
                                    focusManager.clearFocus()
                                    menuSong = it
                                },
                            )
                        }
                    }
                    item(key = "end") { EndOfPage() }
                    return@LazyColumn
                }
                if (results == null) return@LazyColumn
                // The answer for the letters before these stays up until the new one is there.
                if (results.isEmpty) {
                    if (results.query == query) {
                        item(key = "nothing") {
                            EmptyListState(
                                title = stringResource(Res.string.library_search_nothing),
                                message = stringResource(Res.string.library_search_nothing_text),
                                actionLabel = stringResource(Res.string.library_search_all),
                                glass = glass,
                                onAction = searchAll,
                            )
                        }
                    }
                    return@LazyColumn
                }

                fun collections(
                    key: String,
                    hits: List<LibraryHit<LibraryPlaylistRow>>,
                ) = items(hits, key = { "$key ${it.item.key}" }) { hit ->
                    val item = hit.item.sources[hit.item.shownAs(LibraryPlaylistFilter.ALL)]
                    LibraryPlaylistListRow(
                        row = hit.item,
                        filter = LibraryPlaylistFilter.ALL,
                        collageCovers = (item as? LocalPlaylistEntity)?.let { covers[it.id] }.orEmpty(),
                        onClick = { openLibraryPlaylist(navController, it) },
                        styledTitle = item?.libraryRowTitle()?.stressed(hit.marks),
                        onMenu =
                            if (item is LocalPlaylistEntity) {
                                {
                                    focusManager.clearFocus()
                                    menuPlaylistId = item.id
                                }
                            } else {
                                null
                            },
                    )
                }

                fun playlists() {
                    if (results.playlists.isEmpty()) return
                    section("playlists", Res.string.playlists)
                    collections("playlist", results.playlists)
                }

                if (tab == LibraryTab.PLAYLISTS) playlists()
                if (results.songs.isNotEmpty()) {
                    section("songs", Res.string.songs)
                    items(results.songs, key = { "song ${it.item.videoId}" }) { hit ->
                        SongRow(
                            song = hit.item,
                            title = hit.item.title.stressed(hit.marks),
                            onPlay = { viewModel.play(hit.item) },
                            onMenu = {
                                focusManager.clearFocus()
                                menuSong = hit.item
                            },
                        )
                    }
                }
                if (tab != LibraryTab.PLAYLISTS) playlists()
                if (results.albums.isNotEmpty()) {
                    section("albums", Res.string.albums)
                    collections("album", results.albums)
                }
                if (results.artists.isNotEmpty()) {
                    section("artists", Res.string.artists)
                    items(results.artists, key = { "artist ${it.item.channelId}" }) { hit ->
                        MatchRow(
                            title = hit.item.name.stressed(hit.marks),
                            subtitle = stringResource(Res.string.artist),
                            cover = hit.item.thumbnails,
                            isRound = true,
                            onClick = { navController.navigate(ArtistDestination(hit.item.channelId)) },
                        )
                    }
                }
                item(key = "search_all") { SearchAllRow(query, searchAll) }
                item(key = "end") { EndOfPage() }
            }
        }
        Box {
            GlassPinnedBar(backdrop = backdrop.takeIf { glass }, visible = { isScrolled }, modifier = Modifier.matchParentSize())
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .then(if (glass) Modifier else Modifier.pinnedBarBackground(null, hazeState))
                        .onSizeChanged { barHeightPx = it.height }
                        .statusBarsPadding()
                        .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(onBack = { navController.navigateUp() }, tint = MaterialTheme.colorScheme.onBackground)
                SearchBarDefaults.InputField(
                    query = typed,
                    onQueryChange = { typed = it },
                    onSearch = { focusManager.clearFocus() },
                    expanded = false,
                    onExpandedChange = {},
                    modifier =
                        Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .then(
                                if (glass) {
                                    // Glass never sits on glass, so over a scrolled list the field has a plain fill.
                                    Modifier.glassSearchFieldBackground(
                                        backdrop = backdrop.takeIf { !isScrolled },
                                        fallbackColor = glassPageCardFill(),
                                    )
                                } else {
                                    Modifier.clip(SonoraShapes.Capsule).background(SearchBarDefaults.colors().containerColor)
                                },
                            ),
                    placeholder = { Text(stringResource(Res.string.library_search), style = typo().labelMedium) },
                    leadingIcon = { Icon(SonoraIcons.Search, contentDescription = null) },
                    trailingIcon =
                        if (typed.isEmpty()) {
                            null
                        } else {
                            {
                                PlainIconButton(
                                    onClick = {
                                        typed = ""
                                        focusRequester.requestFocus()
                                    },
                                    contentDescription = stringResource(Res.string.clear),
                                ) {
                                    Icon(SonoraIcons.Close, contentDescription = null)
                                }
                            }
                        },
                )
            }
        }
    }

    menuSong?.let { song ->
        NowPlayingBottomSheet(onDismiss = { menuSong = null }, navController = navController, song = song)
    }
    LibraryPlaylistMenu(library, menuPlaylistId, onDismiss = { menuPlaylistId = null })
}

/** Raises the keyboard when the page opens, and not again after a rotation or on the way back to it. */
@Composable
private fun OpenKeyboardOnce(focusRequester: FocusRequester) {
    var isDone by rememberSaveable { mutableStateOf(false) }
    val windowInfo = LocalWindowInfo.current
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (isDone) return@LaunchedEffect
        // The keyboard is refused until the window has input focus.
        snapshotFlow { windowInfo.isWindowFocused }.first { it }
        withFrameNanos { }
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
        isDone = true
    }
}

private fun LazyListScope.section(
    key: String,
    title: StringResource,
) = item(key = "title $key") {
    Text(
        text = stringResource(title),
        style = typo().titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp).semantics { heading() },
    )
}

/** The name with the letters that were typed in bold and the rest lighter. */
private fun String.stressed(marks: List<IntRange>): AnnotatedString =
    buildAnnotatedString {
        append(this@stressed)
        addStyle(SpanStyle(fontWeight = FontWeight.Normal), 0, length)
        marks.forEach { addStyle(SpanStyle(fontWeight = FontWeight.Bold), it.first, it.last + 1) }
    }

@Composable
private fun RecentRow(
    item: RecentlyType,
    onOpen: () -> Unit,
    onSongMenu: (SongEntity) -> Unit,
) {
    when (item) {
        is SongEntity -> SongRow(item, AnnotatedString(item.title), onOpen, onMenu = { onSongMenu(item) })
        is ArtistEntity ->
            MatchRow(AnnotatedString(item.name), stringResource(Res.string.artist), item.thumbnails, isRound = true, onClick = onOpen)
        is AlbumEntity ->
            MatchRow(
                title = AnnotatedString(item.title),
                subtitle = typeAnd(stringResource(Res.string.album), item.artistName?.connectArtists()),
                cover = item.thumbnails,
                onClick = onOpen,
            )
        is PlaylistEntity -> {
            val count = item.tracks?.size?.takeIf { it > 0 } ?: item.trackCount
            MatchRow(
                title = AnnotatedString(item.title),
                subtitle =
                    typeAnd(
                        stringResource(Res.string.playlist),
                        if (count > 0) pluralStringResource(Res.plurals.n_song, count, count) else null,
                    ),
                cover = item.thumbnails,
                onClick = onOpen,
            )
        }
    }
}

@Composable
private fun typeAnd(
    type: String,
    more: String?,
): String = if (more.isNullOrBlank()) type else stringResource(Res.string.library_playlist_type_and_count, type, more)

@Composable
private fun SongRow(
    song: SongEntity,
    title: AnnotatedString,
    onPlay: () -> Unit,
    onMenu: () -> Unit,
) {
    val playable = canPlayNow(song.videoId)
    MatchRow(
        title = title,
        subtitle = typeAnd(stringResource(Res.string.song), song.artistName?.connectArtists()),
        cover = song.thumbnails,
        modifier = Modifier.alpha(if (playable) 1f else 0.4f),
        onMenu = onMenu,
        onClick = playOrExplain(playable, onPlay),
    )
}

/** One song, album, artist or playlist, drawn like the rows of the Playlists tab. */
@Composable
private fun MatchRow(
    title: AnnotatedString,
    subtitle: String,
    cover: String?,
    modifier: Modifier = Modifier,
    isRound: Boolean = false,
    onMenu: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = cover,
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(CoverSize).clip(if (isRound) CircleShape else SonoraShapes.Media),
        )
        Column(
            modifier = Modifier.weight(1f).heightIn(min = CoverSize).padding(start = 12.dp, end = 8.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onMenu != null) {
            RippleIconButton(
                imageVector = SonoraIcons.MoreVert,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = stringResource(Res.string.library_playlist_menu, title.text),
                onClick = onMenu,
            )
        } else {
            Spacer(Modifier.width(16.dp))
        }
    }
}

@Composable
private fun SearchAllRow(
    query: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(CoverSize), contentAlignment = Alignment.Center) {
            Icon(SonoraIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(24.dp))
        }
        Text(
            text = stringResource(Res.string.library_search_all_for, query),
            style = typo().titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        )
        Icon(SonoraIcons.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(24.dp))
    }
}

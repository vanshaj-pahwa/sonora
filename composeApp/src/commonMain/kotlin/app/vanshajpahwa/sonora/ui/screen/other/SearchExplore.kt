package app.vanshajpahwa.sonora.ui.screen.other

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vanshajpahwa.common.CHART_SUPPORTED_COUNTRY
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.mood.Mood
import app.vanshajpahwa.domain.data.model.mood.MoodItem
import app.vanshajpahwa.domain.data.model.mood.MoodSection
import app.vanshajpahwa.domain.data.type.RecentlyType
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.artist
import app.vanshajpahwa.sonora.resources.chart
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.hide
import app.vanshajpahwa.sonora.resources.moods_and_genres
import app.vanshajpahwa.sonora.resources.mono
import app.vanshajpahwa.sonora.resources.new_releases
import app.vanshajpahwa.sonora.resources.play_all
import app.vanshajpahwa.sonora.resources.playlist
import app.vanshajpahwa.sonora.resources.search_browse
import app.vanshajpahwa.sonora.resources.search_recent
import app.vanshajpahwa.sonora.resources.search_trending_in
import app.vanshajpahwa.sonora.resources.song
import app.vanshajpahwa.sonora.resources.trending
import app.vanshajpahwa.sonora.ui.component.ChartTrackRow
import app.vanshajpahwa.sonora.ui.component.ChoiceChip
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.HomeGutter
import app.vanshajpahwa.sonora.ui.component.OfflineCard
import app.vanshajpahwa.sonora.ui.component.QuietButton
import app.vanshajpahwa.sonora.ui.component.SonoraButtonSize
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.component.quietButtonContentColor
import app.vanshajpahwa.sonora.ui.component.quietButtonSurface
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Album
import app.vanshajpahwa.sonora.ui.icon.MusicNote
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.TrendingUp
import app.vanshajpahwa.sonora.ui.icon.PlayArrow
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.CHART_TOP_TRACKS_SHOWN
import app.vanshajpahwa.sonora.viewModel.ChartTopTracks
import app.vanshajpahwa.sonora.viewModel.SearchViewModel
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.TileColors

/** Rows under "Recent" on the landing page, opened items and typed searches together. */
private const val RECENT_ROWS = 3

/**
 * The search screen before anything is typed: what was opened or searched last, the way into New
 * releases, Charts and Moods & genres, the moods themselves as chips, and the chart for the
 * user's region.
 */
@Composable
fun SearchExplore(
    state: LazyListState,
    topPadding: Dp,
    history: List<String>,
    recentlyOpened: List<RecentlyType>,
    mood: Mood?,
    trending: ChartTopTracks?,
    currentVideoId: String?,
    onSearch: (String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onOpenRecent: (RecentlyType) -> Unit,
    onOpenNewReleases: () -> Unit,
    onOpenCharts: () -> Unit,
    onOpenMoodsGenres: () -> Unit,
    onOpenMood: (MoodItem) -> Unit,
    onPlayTrending: (Int) -> Unit,
    onMoreTrending: (Track) -> Unit,
    // The search view model is a single instance, so this is the one the screen itself holds.
    searchViewModel: SearchViewModel = koinInject(),
    // While true the offline card leads the page; [glass] picks its fill.
    offline: Boolean = false,
    glass: Boolean = false,
    onOpenDownloaded: () -> Unit = {},
) {
    val moods = remember(mood) { moodsForHour(mood, now().time.hour) }
    // Opened items lead, but one row is held back for a typed search when there is one, so the
    // list shows both kinds and Clear always has something visible to clear.
    val opened =
        remember(recentlyOpened, history.isEmpty()) {
            recentlyOpened
                .filter { it is ArtistEntity || it is AlbumEntity || it is PlaylistEntity || it is SongEntity }
                .take(if (history.isEmpty()) RECENT_ROWS else RECENT_ROWS - 1)
        }
    val queries = history.take(RECENT_ROWS - opened.size)

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // No item keys: sections arrive at different times, and keyed items would hold the scroll
        // position on whichever loaded first, opening the screen part way down.
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(top = topPadding + 12.dp, bottom = 24.dp),
        ) {
            if (offline) {
                item {
                    OfflineCard(
                        onOpenDownloaded = onOpenDownloaded,
                        modifier = Modifier.padding(horizontal = HomeGutter).padding(bottom = 18.dp),
                        glass = glass,
                    )
                }
            }
            if (opened.isNotEmpty() || queries.isNotEmpty()) {
                item {
                    LandingHeader(
                        title = stringResource(Res.string.search_recent),
                        modifier = Modifier.padding(bottom = 6.dp),
                    ) {
                        // Clears typed searches, so it is only offered when there are some.
                        if (history.isNotEmpty()) {
                            Text(
                                text = stringResource(Res.string.clear),
                                style = typo().bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                modifier =
                                    Modifier
                                        .clip(SonoraShapes.Container)
                                        .clickable(onClick = onClearHistory)
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                            )
                        }
                    }
                    opened.forEach { entity ->
                        // No remove button on these: nothing deletes one entry from the opened
                        // list without also deleting the item or its play count.
                        when (entity) {
                            is ArtistEntity ->
                                RecentRow(
                                    title = entity.name,
                                    subtitle = stringResource(Res.string.artist),
                                    onClick = { onOpenRecent(entity) },
                                ) { RecentArt(entity.thumbnails, circular = true) }

                            is AlbumEntity ->
                                RecentRow(
                                    title = entity.title,
                                    subtitle = typeLine(stringResource(Res.string.album), entity.artistName?.connectArtists()),
                                    onClick = { onOpenRecent(entity) },
                                ) { RecentArt(entity.thumbnails, circular = false) }

                            is PlaylistEntity ->
                                RecentRow(
                                    title = entity.title,
                                    subtitle = typeLine(stringResource(Res.string.playlist), entity.author),
                                    onClick = { onOpenRecent(entity) },
                                ) { RecentArt(entity.thumbnails, circular = false) }

                            is SongEntity ->
                                RecentRow(
                                    title = entity.title,
                                    subtitle = typeLine(stringResource(Res.string.song), entity.artistName?.connectArtists()),
                                    onClick = { onOpenRecent(entity) },
                                ) { RecentArt(entity.thumbnails, circular = false) }

                            else -> Unit
                        }
                    }
                    queries.forEach { query ->
                        RecentRow(
                            title = query,
                            subtitle = null,
                            onClick = { onSearch(query) },
                            onRemove = { onDeleteHistory(query) },
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(RecentArtSize)
                                        .quietButtonSurface(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = SonoraIcons.Search,
                                    contentDescription = null,
                                    tint = quietButtonContentColor(),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
            item {
                LandingHeader(
                    title = stringResource(Res.string.search_browse),
                    modifier = Modifier.padding(bottom = 10.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = HomeGutter),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BrowseTile(
                        title = stringResource(Res.string.new_releases),
                        colors = TileColors.NewReleases,
                        glyph = SonoraIcons.Album,
                        onClick = onOpenNewReleases,
                        modifier = Modifier.weight(1f),
                    )
                    BrowseTile(
                        title = stringResource(Res.string.chart),
                        colors = TileColors.Charts,
                        glyph = SonoraIcons.TrendingUp,
                        onClick = onOpenCharts,
                        modifier = Modifier.weight(1f),
                    )
                    BrowseTile(
                        title = stringResource(Res.string.moods_and_genres),
                        colors = TileColors.Moods,
                        glyph = SonoraIcons.MusicNote,
                        onClick = onOpenMoodsGenres,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (moods.isNotEmpty()) {
                item {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = HomeGutter)
                                .padding(top = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Each one opens its page, so none of them is ever shown as selected.
                        moods.forEach { moodItem ->
                            ChoiceChip(label = moodItem.title, onClick = { onOpenMood(moodItem) })
                        }
                    }
                }
            }
            if (trending != null) {
                item {
                    LandingHeader(
                        title =
                            if (trending.region == GLOBAL_REGION) {
                                stringResource(Res.string.trending)
                            } else {
                                stringResource(Res.string.search_trending_in, regionName(trending.region))
                            },
                        modifier = Modifier.padding(top = 22.dp, bottom = 6.dp),
                    ) {
                        QuietButton(
                            text = stringResource(Res.string.play_all),
                            onClick = { onPlayTrending(0) },
                            icon = SonoraIcons.PlayArrow,
                            size = SonoraButtonSize.Card,
                        )
                    }
                }
                itemsIndexed(trending.tracks.take(CHART_TOP_TRACKS_SHOWN)) { index, track ->
                    ChartTrackRow(
                        rank = index + 1,
                        track = track,
                        isPlaying = track.videoId == currentVideoId,
                        onClick = { onPlayTrending(index) },
                        onMore = { onMoreTrending(track) },
                    )
                }
            }
            item { EndOfPage() }
        }
    }
}

private const val GLOBAL_REGION = "ZZ"

/** The country's own name for a chart region code; the code itself when it is not in the list. */
private fun regionName(code: String): String {
    val index = CHART_SUPPORTED_COUNTRY.items.indexOf(code)
    return CHART_SUPPORTED_COUNTRY.itemsData.getOrNull(index) ?: code
}

/** A section heading on the landing page, with room for one control at its right. */
@Composable
private fun LandingHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = HomeGutter),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        trailing()
    }
}

private val RecentArtSize = 40.dp

@Composable
private fun RecentArt(
    url: String?,
    circular: Boolean,
) {
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        placeholder = rememberHolderPainter(),
        error = rememberHolderPainter(),
        modifier = Modifier.size(RecentArtSize).clip(if (circular) CircleShape else SonoraShapes.Media),
    )
}

/** One recent entry. [onRemove] is null where the entry cannot be removed on its own. */
@Composable
private fun RecentRow(
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
    art: @Composable () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                // The remove button brings 12dp of its own around the glyph, which lands the
                // glyph on the gutter.
                .padding(start = HomeGutter, end = if (onRemove != null) 4.dp else HomeGutter)
                // A floor, so the two lines are not cut at a large system font size.
                .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        art()
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onRemove != null) {
            RippleIconButton(
                imageVector = SonoraIcons.Close,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = stringResource(Res.string.hide),
                onClick = onRemove,
            )
        }
    }
}

private val BrowseTileHeight = 92.dp

/**
 * A tile into one of the browse pages: its pair of [colors], the app mark at the top left, a large
 * faint [glyph] running off the bottom right corner, and the label at the bottom left.
 */
@Composable
private fun BrowseTile(
    title: String,
    colors: List<Color>,
    glyph: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .height(BrowseTileHeight)
                .clip(SonoraShapes.Container)
                .background(Brush.linearGradient(colors))
                .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = glyph,
            contentDescription = null,
            tint = SonoraColors.OnArtwork.copy(alpha = 0.22f),
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 14.dp, y = 12.dp)
                    .size(70.dp)
                    .rotate(-14f),
        )
        // The bars fill a little over half of the drawable, so this inset puts their left edge on
        // the label's.
        Icon(
            painter = painterResource(Res.drawable.mono),
            contentDescription = null,
            tint = SonoraColors.OnArtwork.copy(alpha = 0.9f),
            modifier = Modifier.align(Alignment.TopStart).padding(start = 3.dp, top = 4.dp).size(28.dp),
        )
        BrowseTileLabel(
            text = title,
            modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 10.dp, vertical = 9.dp),
        )
    }
}

private val BrowseTileLabelFloor = 10.sp

/**
 * The tile's name on one line. A third of a phone's width is too narrow for the longest name at
 * full size, so the text steps down until it fits and is drawn only once it has settled.
 */
@Composable
private fun BrowseTileLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val style = typo().titleSmall.copy(fontWeight = FontWeight.SemiBold)
    var size by remember(text) { mutableStateOf(style.fontSize.takeIf { it.isSp } ?: 14.sp) }
    var settled by remember(text) { mutableStateOf(false) }
    val atFloor = size.value <= BrowseTileLabelFloor.value
    Text(
        text = text,
        style = style,
        fontSize = size,
        color = SonoraColors.OnArtwork,
        maxLines = 1,
        softWrap = false,
        // Clipped while measuring, since an ellipsis would hide that the text did not fit.
        overflow = if (atFloor) TextOverflow.Ellipsis else TextOverflow.Clip,
        onTextLayout = { result ->
            if (result.didOverflowWidth && !atFloor) {
                size = (size.value * 0.92f).sp
            } else {
                settled = true
            }
        },
        modifier = modifier.drawWithContent { if (settled) drawContent() },
    )
}

private val MoodNames =
    setOf("chill", "commute", "energize", "feel good", "focus", "gaming", "party", "romance", "sad", "sleep", "workout")

/**
 * The section of YouTube's list that holds the moods, found by its contents rather than its position
 * or title: a signed-in account gets a "For you" section in front, and titles are localised.
 */
private fun moodSection(mood: Mood?): MoodSection? =
    mood?.sections?.maxByOrNull { section -> section.items.count { it.title.lowercase() in MoodNames } }

/**
 * Every section for the Moods & genres page: the moods first with the hour's picks at the front, then
 * the rest, each tile once. A signed-in account's "For you" section repeats tiles from both, so a tile
 * already shown earlier is left out.
 */
fun moodPageSections(
    mood: Mood?,
    hour: Int,
): List<MoodSection> {
    val moods = moodSection(mood)
    val ordered = moods?.let { listOf(it.copy(items = moodsForHour(mood, hour))) }.orEmpty()
    val shown = mutableSetOf<String>()
    return (ordered + mood?.sections.orEmpty().filter { it !== moods })
        .map { section -> section.copy(items = section.items.filter { shown.add(it.params) }) }
        .filter { it.items.isNotEmpty() }
}

/**
 * YouTube's mood tiles, the ones suited to the hour first. Matched on YouTube's own titles, so a mood
 * the feed does not carry is simply not promoted. Same hour boundaries as the Home greeting.
 */
private fun moodsForHour(
    mood: Mood?,
    hour: Int,
): List<MoodItem> {
    val preferred =
        when (hour) {
            in 5..11 -> listOf("Energize", "Commute", "Feel good")
            in 12..16 -> listOf("Focus", "Workout", "Feel good")
            in 17..21 -> listOf("Party", "Romance", "Chill")
            else -> listOf("Chill", "Sleep", "Sad")
        }
    val moods = moodSection(mood)?.items.orEmpty().distinctBy { it.params }
    val promoted = preferred.mapNotNull { name -> moods.firstOrNull { it.title.equals(name, ignoreCase = true) } }
    return (promoted + moods).distinctBy { it.params }
}

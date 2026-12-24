package app.vanshajpahwa.sonora.ui.screen.other

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vanshajpahwa.common.CHART_SUPPORTED_COUNTRY
import app.vanshajpahwa.domain.data.model.mood.Mood
import app.vanshajpahwa.domain.data.model.mood.MoodItem
import app.vanshajpahwa.domain.data.model.mood.MoodSection
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.albums_and_singles
import app.vanshajpahwa.sonora.resources.chart
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.global
import app.vanshajpahwa.sonora.resources.monochrome
import app.vanshajpahwa.sonora.resources.moods_and_genres
import app.vanshajpahwa.sonora.resources.new_releases
import app.vanshajpahwa.sonora.resources.recent_searches
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.HomeGutter
import app.vanshajpahwa.sonora.ui.component.HomeSectionHeader
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.seed
import app.vanshajpahwa.sonora.ui.theme.typo
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The search screen before anything is typed: recent searches and the way into New releases, Charts
 * and Moods & genres.
 */
@Composable
fun SearchExplore(
    state: LazyListState,
    topPadding: Dp,
    history: List<String>,
    mood: Mood?,
    moodArtwork: Map<String, String>,
    onRequestArtwork: (String) -> Unit,
    newReleaseCovers: List<String>,
    chartRegion: String?,
    onSearch: (String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onOpenNewReleases: () -> Unit,
    onOpenCharts: () -> Unit,
    onOpenMoodsGenres: () -> Unit,
) {
    val moods = remember(mood) { moodsForHour(mood, now().time.hour) }
    val cardMoods = moods.take(3)
    cardMoods.forEach { item -> LaunchedEffect(item.params) { onRequestArtwork(item.params) } }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // No item keys: sections arrive at different times, and keyed items would hold the scroll
        // position on whichever loaded first, opening the screen part way down.
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(top = topPadding + 12.dp, bottom = 24.dp),
        ) {
            if (history.isNotEmpty()) {
                item {
                    HomeSectionHeader(
                        title = stringResource(Res.string.recent_searches),
                        actionLabel = stringResource(Res.string.clear),
                        onAction = onClearHistory,
                    )
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = HomeGutter, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        history.take(10).forEach { query ->
                            HistoryChip(query, onClick = { onSearch(query) }, onDelete = { onDeleteHistory(query) })
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
            item {
                Column(
                    modifier = Modifier.padding(horizontal = HomeGutter),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WideCard(
                        title = stringResource(Res.string.new_releases),
                        subtitle = stringResource(Res.string.albums_and_singles),
                        colors = listOf(Color(0xFF1D3557), Color(0xFF2B5282)),
                        covers = newReleaseCovers,
                        onClick = onOpenNewReleases,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HalfCard(
                            title = stringResource(Res.string.chart),
                            subtitle = chartRegion?.let { regionName(it) },
                            colors = listOf(Color(0xFF3A1F5D), Color(0xFF5B2F8F)),
                            onClick = onOpenCharts,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "#1",
                                style = typo().displaySmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.5).sp),
                                color = Color.White.copy(alpha = 0.22f),
                            )
                        }
                        HalfCard(
                            title = stringResource(Res.string.moods_and_genres),
                            subtitle = cardMoods.joinToString(", ") { it.title }.ifBlank { null },
                            colors = listOf(Color(0xFF5A2A1B), Color(0xFF8F4A2F)),
                            onClick = onOpenMoodsGenres,
                            modifier = Modifier.weight(1f),
                        ) { CoverStack(cardMoods.mapNotNull { moodArtwork[it.params] }, size = 44.dp, step = 16.dp) }
                    }
                }
            }
            item { EndOfPage() }
        }
    }
}

@Composable
private fun regionName(code: String): String {
    if (code == "ZZ") return stringResource(Res.string.global)
    val index = CHART_SUPPORTED_COUNTRY.items.indexOf(code)
    return CHART_SUPPORTED_COUNTRY.itemsData.getOrNull(index) ?: stringResource(Res.string.global)
}

@Composable
private fun HistoryChip(
    query: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .height(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)), CircleShape)
                .clickable(onClick = onClick)
                .padding(start = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = query,
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 180.dp),
        )
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SonoraIcons.Close,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun CardText(
    title: String,
    subtitle: String?,
) {
    Text(
        text = title,
        style = typo().titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    if (subtitle != null) {
        Text(
            text = subtitle,
            style = typo().bodySmall,
            color = Color.White.copy(alpha = 0.75f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** Text on the left, covers on the right, side by side so neither can sit over the other. */
@Composable
private fun WideCard(
    title: String,
    subtitle: String,
    colors: List<Color>,
    covers: List<String>,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(colors))
                .clickable(onClick = onClick)
                .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            CardText(title, subtitle)
            Spacer(Modifier.weight(1f))
            SonoraMark()
        }
        Spacer(Modifier.width(12.dp))
        CoverStack(covers)
    }
}

/** Text at the top, art at the bottom right, stacked so neither can sit over the other. */
@Composable
private fun HalfCard(
    title: String,
    subtitle: String?,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    art: @Composable () -> Unit,
) {
    Column(
        modifier =
            modifier
                .height(136.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(colors))
                .clickable(onClick = onClick)
                .padding(16.dp),
    ) {
        CardText(title, subtitle)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.Bottom) {
            SonoraMark()
            Spacer(Modifier.weight(1f))
            art()
        }
    }
}

/**
 * The Sonora mark, as on the mood tiles. The drawable is the themed launcher icon, authored black with
 * its own margin, so it is tinted here and pulled back by that margin to line up with the text.
 */
@Composable
private fun SonoraMark() {
    Image(
        painter = painterResource(Res.drawable.monochrome),
        contentDescription = null,
        colorFilter = ColorFilter.tint(seed),
        modifier = Modifier.offset(x = (-6).dp, y = 6.dp).size(30.dp),
    )
}

/** Up to three covers overlapping from the left, the newest on top. */
@Composable
private fun CoverStack(
    urls: List<String>,
    size: Dp = 64.dp,
    step: Dp = 22.dp,
) {
    val shown = urls.take(3)
    Box(Modifier.width(size + step * 2).height(size), contentAlignment = Alignment.CenterEnd) {
        shown.forEachIndexed { index, url ->
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .offset(x = -step * (shown.size - 1 - index))
                        .size(size)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.2f)),
            )
        }
    }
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

package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.common.CHART_SUPPORTED_COUNTRY
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.home.chart.ItemArtist
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.chart
import app.vanshajpahwa.sonora.resources.charts_see_all_count
import app.vanshajpahwa.sonora.resources.error
import app.vanshajpahwa.sonora.resources.global
import app.vanshajpahwa.sonora.resources.play_all
import app.vanshajpahwa.sonora.resources.see_all
import app.vanshajpahwa.sonora.resources.top_artists
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.ChartTrackRow
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.GlassPinnedBar
import app.vanshajpahwa.sonora.ui.component.HomeItemContentPlaylist
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.PlayAllCapsule
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.CHART_TOP_TRACKS_SHOWN
import app.vanshajpahwa.sonora.viewModel.ChartsViewModel
import coil3.compose.AsyncImage
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun ChartsScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: ChartsViewModel = koinViewModel(),
) {
    val hazeState = rememberHazeState()
    val glassTheme = rememberGlassTheme()
    val pageBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val listState = rememberLazyListState()
    val regions by viewModel.regions.collectAsStateWithLifecycle()
    val selected by viewModel.selected.collectAsStateWithLifecycle()
    val chart by viewModel.chart.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val topTracks by viewModel.topTracks.collectAsStateWithLifecycle()
    val currentVideoId by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    var sheetSong by remember { mutableStateOf<SongEntity?>(null) }
    val openArtist: (ItemArtist) -> Unit = { navController.navigate(ArtistDestination(channelId = it.browseId)) }

    sheetSong?.let { song ->
        NowPlayingBottomSheet(
            onDismiss = { sheetSong = null },
            navController = navController,
            song = song,
        )
    }

    Box(Modifier.fillMaxSize()) {
        GlassPageBody(glassTheme, pageBackdrop, Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().hazeSource(hazeState),
                contentPadding = PaddingValues(top = innerPadding.calculateTopPadding() + 64.dp),
            ) {
                // The gap under the switch belongs to the switch, so loading, the error and the first
                // section all start the same distance below it. Without a switch the gap stands alone.
                if (regions.size > 1) {
                    item(key = "tabs") {
                        Row(
                            modifier =
                                Modifier
                                    .padding(start = 16.dp, end = 16.dp, bottom = SectionGap)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            regions.forEach { code ->
                                val on = code == selected
                                Text(
                                    text = regionName(code),
                                    style = typo().labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier =
                                        Modifier
                                            .clip(CircleShape)
                                            .background(if (on) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { viewModel.select(code) }
                                            .padding(horizontal = 18.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                } else {
                    item(key = "top_gap") { Spacer(Modifier.height(SectionGap)) }
                }
                val data = chart
                when {
                    loading -> item(key = "loading") { CenterLoadingBox(Modifier.fillMaxWidth().height(320.dp)) }
                    data == null ->
                        item(key = "error") {
                            Text(
                                text = stringResource(Res.string.error),
                                style = typo().bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    else -> {
                        val top = topTracks
                        if (top != null) {
                            item(key = "top_tracks_title") {
                                SectionTitle(top.title) {
                                    PlayAllCapsule(label = stringResource(Res.string.play_all)) { viewModel.playTopTrack(0) }
                                }
                            }
                            itemsIndexed(
                                top.tracks.take(CHART_TOP_TRACKS_SHOWN),
                                key = { index, track -> "top_${index}_${track.videoId}" },
                            ) { index, track ->
                                ChartTrackRow(
                                    rank = index + 1,
                                    track = track,
                                    isPlaying = track.videoId == currentVideoId,
                                    onClick = { viewModel.playTopTrack(index) },
                                    onMore = { sheetSong = track.toSongEntity() },
                                )
                            }
                            item(key = "top_tracks_see_all") {
                                val count = top.tracks.size
                                Text(
                                    text =
                                        if (count > CHART_TOP_TRACKS_SHOWN) {
                                            stringResource(Res.string.charts_see_all_count, count)
                                        } else {
                                            stringResource(Res.string.see_all)
                                        },
                                    style = typo().bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 10.dp)
                                            .clip(SonoraShapes.Container)
                                            .clickable {
                                                navController.navigate(
                                                    PlaylistDestination(playlistId = top.playlistId, isYourYouTubePlaylist = false),
                                                )
                                            }.padding(horizontal = 6.dp, vertical = 8.dp),
                                )
                            }
                        }
                        data.listChartItem.filter { it.playlists.isNotEmpty() }.forEachIndexed { index, section ->
                            item(key = "pl_${section.title}") {
                                Column(Modifier.padding(top = if (index == 0 && top == null) 0.dp else SectionGap)) {
                                    SectionTitle(section.title)
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                    ) {
                                        items(section.playlists, key = { it.id + it.title }) { playlist ->
                                            HomeItemContentPlaylist(
                                                onClick = {
                                                    navController.navigate(
                                                        PlaylistDestination(playlistId = playlist.id, isYourYouTubePlaylist = false),
                                                    )
                                                },
                                                data = playlist,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        val artists = data.artists.itemArtists
                        artists.firstOrNull()?.let { leader ->
                            item(key = "artists_title") {
                                Column(Modifier.padding(top = 24.dp)) {
                                    SectionTitle(stringResource(Res.string.top_artists))
                                    LeaderRow(leader) { openArtist(leader) }
                                }
                            }
                            items(artists.drop(1).take(19), key = { "artist_" + it.browseId }) { artist ->
                                ArtistRankRow(artist) { openArtist(artist) }
                            }
                        }
                    }
                }
                item(key = "end") { EndOfPage() }
            }
        }

        GlassPinnedBar(
            backdrop = pageBackdrop.takeIf { glassTheme },
            visible = { listState.canScrollBackward },
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(innerPadding.calculateTopPadding() + 64.dp),
        )
        TopAppBar(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .then(
                        if (glassTheme) {
                            Modifier
                        } else {
                            Modifier.hazeEffect(state = hazeState, style = HazeMaterials.ultraThin()) { blurEnabled = true }
                        },
                    ),
            title = {
                Text(
                    text = stringResource(Res.string.chart),
                    style = typo().titleMedium,
                )
            },
            navigationIcon = {
                Box(Modifier.padding(horizontal = 5.dp)) {
                    RippleIconButton(
                        SonoraIcons.ArrowBackIosNew,
                        Modifier.size(32.dp),
                        true,
                        tint = MaterialTheme.colorScheme.onSurface,
                    ) {
                        navController.navigateUp()
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
    }
}

/** The space between one block of the page and the next. */
private val SectionGap = 20.dp

@Composable
private fun regionName(code: String): String {
    if (code == ChartsViewModel.GLOBAL) return stringResource(Res.string.global)
    val index = CHART_SUPPORTED_COUNTRY.items.indexOf(code)
    return CHART_SUPPORTED_COUNTRY.itemsData.getOrNull(index) ?: code
}

@Composable
private fun SectionTitle(
    text: String,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

/** The No. 1 artist, set apart from the list below it with a larger portrait and rank. */
@Composable
private fun LeaderRow(
    artist: ItemArtist,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Portrait(artist, 120)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "1",
                style = typo().displayLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-2).sp),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = artist.title,
                style = typo().titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (artist.subscribers.isNotBlank()) {
                Text(
                    text = artist.subscribers,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ArtistRankRow(
    artist: ItemArtist,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = artist.rank,
            style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(32.dp),
        )
        Portrait(artist, 48)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = artist.title,
                style = typo().titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (artist.subscribers.isNotBlank()) {
                Text(
                    text = artist.subscribers,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun Portrait(
    artist: ItemArtist,
    sizeDp: Int,
) {
    AsyncImage(
        model = artist.thumbnails.lastOrNull()?.url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier =
            Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    )
}

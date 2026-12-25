package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.home_picks_because
import app.vanshajpahwa.sonora.resources.home_picks_mix
import app.vanshajpahwa.sonora.resources.home_picks_start
import app.vanshajpahwa.sonora.resources.you_might_also_like
import app.vanshajpahwa.sonora.ui.component.HomeArtistBubble
import app.vanshajpahwa.sonora.ui.component.HomeGutter
import app.vanshajpahwa.sonora.ui.component.HomeSectionHeader
import app.vanshajpahwa.sonora.ui.component.HomeTrackCard
import app.vanshajpahwa.sonora.ui.component.SpeedDialTile
import app.vanshajpahwa.sonora.ui.screen.other.largerArtwork
import app.vanshajpahwa.sonora.viewModel.FirstRunArtist
import app.vanshajpahwa.sonora.viewModel.HomePicksState
import org.jetbrains.compose.resources.stringResource

/** Up to this many mixes share the row's width. More than that and the row scrolls. */
private const val MIXES_ACROSS = 3

/**
 * The Home sections for the artists picked on first run: a mix for each pick, music by one of
 * them, and artists related to them. A section with nothing to show is left out, and each one
 * closes with the gap the other Home sections leave under themselves.
 */
@Composable
fun HomePicksSections(
    state: HomePicksState,
    nowPlayingVideoId: String,
    onPlayMix: (FirstRunArtist) -> Unit,
    onPlaySong: (Int) -> Unit,
    onSongMenu: (Track) -> Unit,
    onOpenRelease: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
) {
    Column {
        if (state.mixes.isNotEmpty()) {
            HomeSectionHeader(title = stringResource(Res.string.home_picks_start))
            Spacer(Modifier.height(12.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val spacing = 8.dp
                val tileWidth =
                    if (state.mixes.size <= MIXES_ACROSS) {
                        ((maxWidth - HomeGutter * 2 - spacing * (MIXES_ACROSS - 1)) / MIXES_ACROSS).coerceAtMost(160.dp)
                    } else {
                        rowItemWidth(maxWidth, spacing, visible = 3.4f, max = 144.dp)
                    }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = HomeGutter),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    items(state.mixes, key = { it.id }) { pick ->
                        Box(modifier = Modifier.width(tileWidth)) {
                            SpeedDialTile(
                                title = stringResource(Res.string.home_picks_mix, pick.name),
                                thumbnail = pick.thumbnail,
                                isPlaying = false,
                                onClick = { onPlayMix(pick) },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }
        state.because?.let { because ->
            HomeSectionHeader(title = stringResource(Res.string.home_picks_because, because.artistName))
            Spacer(Modifier.height(12.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val spacing = 12.dp
                val cardWidth = rowItemWidth(maxWidth, spacing, visible = 2.9f, max = 160.dp)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = HomeGutter),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    itemsIndexed(because.tracks, key = { _, track -> track.videoId }) { index, track ->
                        HomeTrackCard(
                            title = track.title,
                            subtitle = null,
                            thumbnail = largerArtwork(track.thumbnails?.lastOrNull()?.url),
                            modifier = Modifier.width(cardWidth),
                            isPlaying = track.videoId == nowPlayingVideoId,
                            onPlay = { onPlaySong(index) },
                            onLongClick = { onSongMenu(track) },
                        )
                    }
                    items(because.releases, key = { it.browseId }) { release ->
                        HomeTrackCard(
                            title = release.title,
                            subtitle = null,
                            thumbnail = largerArtwork(release.thumbnail),
                            modifier = Modifier.width(cardWidth),
                            onPlay = { onOpenRelease(release.browseId) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }
        if (state.related.isNotEmpty()) {
            HomeSectionHeader(title = stringResource(Res.string.you_might_also_like))
            Spacer(Modifier.height(12.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val spacing = 16.dp
                val bubbleSize = rowItemWidth(maxWidth, spacing, visible = 3.4f, max = 144.dp)
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = HomeGutter),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    state.related.forEach { artist ->
                        HomeArtistBubble(
                            name = artist.title,
                            thumbnail = artist.thumbnails.lastOrNull()?.url,
                            size = bubbleSize,
                            onClick = { onOpenArtist(artist.browseId) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }
    }
}

/**
 * Width of one item in a sideways scrolling row, so that [visible] of them fit in [rowWidth] after
 * the leading gutter. The fraction is the part of the last one left showing at the screen edge.
 */
private fun rowItemWidth(
    rowWidth: Dp,
    spacing: Dp,
    visible: Float,
    max: Dp,
): Dp = ((rowWidth - HomeGutter - spacing * visible.toInt()) / visible).coerceIn(56.dp, max)

package app.vanshajpahwa.sonora.ui.component

import app.vanshajpahwa.sonora.resources.new_playlist
import androidx.compose.foundation.background
import androidx.compose.animation.Crossfade
import androidx.compose.ui.text.style.TextOverflow
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.PodcastsEntity
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.type.ChartItem
import app.vanshajpahwa.domain.data.type.PlaylistType
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.extension.barExpandedFlow
import app.vanshajpahwa.sonora.extension.angledGradientBackground
import app.vanshajpahwa.sonora.ui.icon.Add
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.LocalPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PodcastDestination
import app.vanshajpahwa.sonora.ui.theme.seed
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.create
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.no_songs_yet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal inline fun <reified T> GridLibraryPlaylist(
    navController: NavController,
    contentPadding: PaddingValues,
    data: LocalResource<List<T>>,
    emptyText: StringResource,
    noinline onScrolling: (onTop: Boolean) -> Unit = { _ -> },
    // Told whether the grid has scrolled content under a bar pinned over its top edge.
    noinline onContentUnderBar: (Boolean) -> Unit = { _ -> },
    // Given the scroll state of the grid, for a caller that scrolls it.
    noinline onState: @Composable (LazyGridState) -> Unit = { _ -> },
    noinline createNewPlaylist: (() -> Unit)? = null,
    // Song covers for each local playlist id, drawn as its tile's collage.
    localPlaylistCovers: Map<Long, List<String>> = emptyMap(),
    // True on a page with the artwork glow behind it: the new playlist tile takes the page card veil.
    glass: Boolean = false,
    noinline onReload: () -> Unit,
) {
    Logger.w("GridLibraryPlaylist", "Generic Type: ${T::class.simpleName}")
    val state = rememberLazyGridState()
    onState(state)

    LaunchedEffect(state) {
        state.barExpandedFlow().collect { onScrolling.invoke(it) }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.canScrollBackward }.collect { onContentUnderBar(it) }
    }
    val pullToRefreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        modifier = Modifier.fillMaxSize(),
        state = pullToRefreshState,
        onRefresh = onReload,
        isRefreshing = data is LocalResource.Loading,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullToRefreshState,
                isRefreshing = data is LocalResource.Loading,
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(
                            top = contentPadding.calculateTopPadding(),
                        ),
                containerColor = PullToRefreshDefaults.indicatorContainerColor,
                color = PullToRefreshDefaults.indicatorColor,
                maxDistance = PullToRefreshDefaults.PositionalThreshold,
            )
        },
    ) {
        Crossfade(targetState = data) { data ->
            val list = (data as? LocalResource.Success)?.data ?: emptyList()
            if ((data is LocalResource.Success && list.isNotEmpty()) || createNewPlaylist != null) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                // Every tile pads its own artwork by 8dp, so an 8dp grid edge puts the first cover
                // on the 16dp gutter the chip row above uses, with 16dp between covers.
                val layoutDirection = LocalLayoutDirection.current
                val startInset = contentPadding.calculateStartPadding(layoutDirection)
                val endInset = contentPadding.calculateEndPadding(layoutDirection)
                val gridWidth = maxWidth - startInset - endInset - 16.dp
                val columnCount = (gridWidth / 172.dp).toInt().coerceAtLeast(2)
                val tileSize = gridWidth / columnCount - 16.dp
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columnCount),
                    contentPadding =
                        PaddingValues(
                            start = startInset + 8.dp,
                            top = contentPadding.calculateTopPadding(),
                            end = endInset + 8.dp,
                            bottom = contentPadding.calculateBottomPadding(),
                        ),
                    state = state,
                ) {
                    if (createNewPlaylist != null) {
                        item {
                            val interactionSource = remember { MutableInteractionSource() }
                            Box(
                                modifier =
                                    Modifier.clickable(
                                        interactionSource = interactionSource,
                                        indication = pageCardIndication(glass),
                                    ) {
                                        createNewPlaylist()
                                    },
                            ) {
                                // Same padding as the playlist cards beside it, so the tops line up.
                                Column(
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Box(
                                        Modifier
                                            .size(tileSize)
                                            .aspectRatio(1f)
                                            .clip(SonoraShapes.Container)
                                            .then(
                                                if (glass) {
                                                    Modifier.glassPageCardBackground(interactionSource)
                                                } else {
                                                    Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                                },
                                            ),
                                        Alignment.Center,
                                    ) {
                                        Icon(
                                            modifier = Modifier.size(40.dp),
                                            imageVector = SonoraIcons.Add,
                                            tint = MaterialTheme.colorScheme.primary,
                                            contentDescription = null,
                                        )
                                    }
                                    Text(
                                        text = stringResource(Res.string.new_playlist),
                                        style = typo().titleSmall,
                                        // Sits on the page background, not on the tile, so it has
                                        // to follow the theme — hard-coded white vanished in light
                                        // theme while every other tile label stayed readable.
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier =
                                            Modifier
                                                .width(tileSize)
                                                .wrapContentHeight(align = Alignment.CenterVertically)
                                                .padding(top = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                    items(list) { item ->
                        if (item !is PlaylistType) {
                            return@items
                        }
                        val localPlaylist = item as? LocalPlaylistEntity
                        val localSongCount = localPlaylist?.tracks?.size ?: 0
                        HomeItemContentPlaylist(
                            onClick = {
                                when (item) {
                                    is ChartItem -> {
                                        navController.navigate(
                                            PlaylistDestination(
                                                playlistId = item.ytPlaylistId,
                                                isYourYouTubePlaylist = false,
                                            ),
                                        )
                                    }

                                    is LocalPlaylistEntity -> {
                                        navController.navigate(
                                            LocalPlaylistDestination(
                                                item.id,
                                            ),
                                        )
                                    }

                                    is PlaylistsResult -> {
                                        navController.navigate(
                                            PlaylistDestination(
                                                item.browseId,
                                                isYourYouTubePlaylist = true,
                                            ),
                                        )
                                    }

                                    is AlbumEntity -> {
                                        navController.navigate(
                                            AlbumDestination(
                                                item.browseId,
                                            ),
                                        )
                                    }

                                    is PlaylistEntity -> {
                                        navController.navigate(
                                            PlaylistDestination(
                                                item.id,
                                            ),
                                        )
                                    }

                                    is PodcastsEntity -> {
                                        navController.navigate(
                                            PodcastDestination(
                                                podcastId = item.podcastId,
                                            ),
                                        )
                                    }
                                }
                            },
                            data = item,
                            thumbSize = tileSize,
                            collageCovers = localPlaylist?.let { localPlaylistCovers[it.id].orEmpty() },
                            subtitleOverride =
                                when {
                                    localPlaylist == null -> null
                                    localSongCount == 0 -> stringResource(Res.string.no_songs_yet)
                                    else -> pluralStringResource(Res.plurals.n_song, localSongCount, localSongCount)
                                },
                            plainEmptyCover = localPlaylist != null,
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EndOfPage()
                    }
                }
                }
            } else if (data is LocalResource.Loading) {
                CenterLoadingBox(
                    Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(emptyText),
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
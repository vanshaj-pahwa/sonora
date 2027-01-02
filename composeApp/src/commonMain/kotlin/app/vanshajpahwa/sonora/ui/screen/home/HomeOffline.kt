package app.vanshajpahwa.sonora.ui.screen.home

import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Sync
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.Folder
import app.vanshajpahwa.sonora.ui.icon.PlayArrowFilled
import app.vanshajpahwa.sonora.ui.icon.WifiOff
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.most_played
import app.vanshajpahwa.sonora.resources.flight_liked_songs
import app.vanshajpahwa.sonora.resources.state_error_retry
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.speed_dial
import app.vanshajpahwa.sonora.resources.offline_played_songs_text
import app.vanshajpahwa.sonora.resources.see_all
import app.vanshajpahwa.sonora.resources.flight_played_songs
import app.vanshajpahwa.sonora.resources.offline_saved_on_phone
import app.vanshajpahwa.sonora.resources.offline_local_files_text
import app.vanshajpahwa.sonora.resources.local_files
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.state_offline_body
import app.vanshajpahwa.sonora.resources.offline_nothing_saved
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.sonora.ui.component.HomeGutter
import app.vanshajpahwa.sonora.ui.component.HomeSectionHeader
import app.vanshajpahwa.sonora.ui.component.HomeTripletRow
import app.vanshajpahwa.sonora.ui.component.MainButton
import app.vanshajpahwa.sonora.ui.component.OfflineNotice
import app.vanshajpahwa.sonora.ui.component.PlaylistCollageArtwork
import app.vanshajpahwa.sonora.ui.component.QuietButton
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.component.SonoraButtonSize
import app.vanshajpahwa.sonora.ui.component.SpeedDialTile
import app.vanshajpahwa.sonora.ui.component.TileCard
import app.vanshajpahwa.sonora.ui.component.TileText
import app.vanshajpahwa.sonora.ui.component.playOrExplain
import app.vanshajpahwa.sonora.ui.component.pressScale
import app.vanshajpahwa.sonora.ui.navigation.destination.home.LocalFilesDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.LocalPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibraryDynamicPlaylistType
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.OfflineHomeViewModel
import app.vanshajpahwa.sonora.viewModel.OfflineList
import app.vanshajpahwa.sonora.viewModel.OfflineListKind
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val SectionGap = 26.dp
private const val PLAYED_SHOWN = 3
private const val SPEED_DIAL_SHOWN = 9

/** Home while there is no connection: only what plays right now, and nothing that needs loading. */
@Composable
internal fun HomeOffline(
    navController: NavController,
    glass: Boolean,
    speedDial: List<SongEntity>,
    accountSongs: Set<String>,
    nowPlayingVideoId: String,
    onPlaySpeedDial: (SongEntity) -> Unit,
    onSongMenu: (SongEntity) -> Unit,
    onTryAgain: () -> Unit,
    viewModel: OfflineHomeViewModel = koinViewModel(),
) {
    val home by viewModel.home.collectAsStateWithLifecycle()
    val current = home
    val openList: (LibraryDynamicPlaylistType) -> Unit = {
        navController.navigate(LibraryDynamicPlaylistDestination(type = it.toStringParams()))
    }
    Column(Modifier.fillMaxWidth()) {
        OfflineNotice(
            text = stringResource(if (current?.isEmpty == true) Res.string.offline_nothing_saved else Res.string.state_offline_body),
            icon = SonoraIcons.WifiOff,
            glass = glass,
            modifier = Modifier.padding(horizontal = HomeGutter),
            button =
                if (current == null || current.isEmpty) {
                    null
                } else {
                    {
                        MainButton(
                            text = stringResource(Res.string.play),
                            onClick = viewModel::playSaved,
                            icon = SonoraIcons.PlayArrowFilled,
                            size = SonoraButtonSize.Card,
                        )
                    }
                },
        )
        if (current == null) return@Column
        Spacer(Modifier.height(if (current.isEmpty) 16.dp else SectionGap))

        if (current.isEmpty) {
            TileCard(
                icon = SonoraIcons.Folder,
                title = stringResource(Res.string.local_files),
                glass = glass,
                onClick = { navController.navigate(LocalFilesDestination) },
                modifier = Modifier.padding(horizontal = HomeGutter),
            ) { TileText(stringResource(Res.string.offline_local_files_text)) }
            Spacer(Modifier.height(SectionGap))
        }
        if (current.lists.isNotEmpty()) {
            HomeSectionHeader(title = stringResource(Res.string.offline_saved_on_phone))
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = HomeGutter),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(current.lists, key = { "${it.kind}:${it.id}" }) { list ->
                    SavedListCard(
                        list = list,
                        onClick = {
                            when (list.kind) {
                                OfflineListKind.Liked -> openList(LibraryDynamicPlaylistType.Favorite)
                                OfflineListKind.MostPlayed -> openList(LibraryDynamicPlaylistType.MostPlayed)
                                OfflineListKind.Own -> navController.navigate(LocalPlaylistDestination(id = list.id.toLong()))
                                OfflineListKind.Playlist -> navController.navigate(PlaylistDestination(playlistId = list.id))
                                OfflineListKind.Album -> navController.navigate(AlbumDestination(browseId = list.id))
                            }
                        },
                    )
                }
            }
            Spacer(Modifier.height(SectionGap))
        }
        if (current.played.isNotEmpty()) {
            HomeSectionHeader(
                title = stringResource(Res.string.flight_played_songs),
                actionLabel = stringResource(Res.string.see_all).takeIf { current.played.size > PLAYED_SHOWN },
                onAction = { openList(LibraryDynamicPlaylistType.Played) },
            )
            Text(
                text = pluralStringResource(Res.plurals.offline_played_songs_text, current.played.size, current.played.size),
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = HomeGutter),
            )
            Spacer(Modifier.height(6.dp))
            current.played.take(PLAYED_SHOWN).forEach { song ->
                SongFullWidthItems(
                    songEntity = song,
                    isPlaying = song.videoId == nowPlayingVideoId,
                    modifier = Modifier.fillMaxWidth(),
                    onMoreClickListener = { onSongMenu(song) },
                    onClickListener = { viewModel.playPlayed(song) },
                    showDownloadBadge = false,
                )
            }
            Spacer(Modifier.height(SectionGap - 6.dp))
        }
        val dial = speedDial.filter { current.ids.canPlay(it.videoId) || it.videoId in accountSongs }.take(SPEED_DIAL_SHOWN)
        if (dial.isNotEmpty()) {
            HomeSectionHeader(title = stringResource(Res.string.speed_dial))
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                dial.chunked(3).forEach { row ->
                    HomeTripletRow(row) { song ->
                        SpeedDialTile(
                            title = song.title,
                            thumbnail = song.thumbnails,
                            isPlaying = song.videoId == nowPlayingVideoId,
                            onClick = playOrExplain(current.ids.canPlay(song.videoId)) { onPlaySpeedDial(song) },
                            onLongClick = { onSongMenu(song) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(SectionGap))
        }
        if (current.downloaded.isNotEmpty()) {
            TileCard(
                icon = SonoraIcons.Download,
                title = stringResource(Res.string.downloaded),
                glass = glass,
                onClick = { openList(LibraryDynamicPlaylistType.Downloaded) },
                modifier = Modifier.padding(horizontal = HomeGutter),
            ) { TileText(pluralStringResource(Res.plurals.n_song, current.downloaded.size, current.downloaded.size)) }
            Spacer(Modifier.height(SectionGap))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            QuietButton(text = stringResource(Res.string.state_error_retry), onClick = onTryAgain, icon = SonoraIcons.Sync)
        }
    }
}

@Composable
private fun SavedListCard(
    list: OfflineList,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Column(
        Modifier
            .pressScale(source)
            .width(132.dp)
            .clip(SonoraShapes.Media)
            .clickable(interactionSource = source, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.Start,
    ) {
        PlaylistCollageArtwork(
            customCover = null,
            covers = list.covers,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(SonoraShapes.Media),
        )
        Spacer(Modifier.height(7.dp))
        Text(
            text =
                when (list.kind) {
                    OfflineListKind.Liked -> stringResource(Res.string.flight_liked_songs)
                    OfflineListKind.MostPlayed -> stringResource(Res.string.most_played)
                    else -> list.title
                },
            style = typo().titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = pluralStringResource(Res.plurals.n_song, list.songs, list.songs),
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

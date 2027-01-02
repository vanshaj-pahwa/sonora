package app.vanshajpahwa.sonora.ui.component

import androidx.compose.runtime.SideEffect
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.sonora.extension.toCompactCount
import app.vanshajpahwa.sonora.resources.menu_equalizer
import app.vanshajpahwa.sonora.resources.menu_speed
import app.vanshajpahwa.sonora.resources.menu_timer
import app.vanshajpahwa.sonora.resources.sleep_timer_short
import app.vanshajpahwa.sonora.resources.sleep_timer_end_short
import app.vanshajpahwa.sonora.resources.lyrics
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.save_queue_title
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.SwipeToDismissBox
import app.vanshajpahwa.sonora.resources.playlist_name
import app.vanshajpahwa.sonora.resources.create
import app.vanshajpahwa.sonora.resources.new_playlist
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.animation.AnimatedVisibility
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.ui.screen.MiniPlayer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.data.model.download.DownloadProgress
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.model.searchResult.songs.Artist
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.utils.FilterState
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.isRadioPlaylistId
import app.vanshajpahwa.domain.utils.toListName
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.copyToClipboard
import app.vanshajpahwa.sonora.expect.shareUrl
import app.vanshajpahwa.sonora.expect.ui.photoPickerResult
import app.vanshajpahwa.sonora.extension.displayNameRes
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.ui.icon.AccessAlarm
import app.vanshajpahwa.sonora.ui.icon.Add
import app.vanshajpahwa.sonora.ui.icon.AddCircleOutline
import app.vanshajpahwa.sonora.ui.icon.AddPhotoAlternate
import app.vanshajpahwa.sonora.ui.icon.Album
import app.vanshajpahwa.sonora.ui.icon.CheckCircle
import app.vanshajpahwa.sonora.ui.icon.ContentCopy
import app.vanshajpahwa.sonora.ui.icon.Delete
import app.vanshajpahwa.sonora.ui.icon.Done
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.DownloadForOffline
import app.vanshajpahwa.sonora.ui.icon.DownloadForOfflineOutlined
import app.vanshajpahwa.sonora.ui.icon.Downloading
import app.vanshajpahwa.sonora.ui.icon.Edit
import app.vanshajpahwa.sonora.ui.icon.Favorite
import app.vanshajpahwa.sonora.ui.icon.FavoriteBorder
import app.vanshajpahwa.sonora.ui.icon.KeyboardArrowDown
import app.vanshajpahwa.sonora.ui.icon.KeyboardDoubleArrowDown
import app.vanshajpahwa.sonora.ui.icon.KeyboardDoubleArrowUp
import app.vanshajpahwa.sonora.ui.icon.Lyrics
import app.vanshajpahwa.sonora.ui.icon.PeopleAlt
import app.vanshajpahwa.sonora.ui.icon.PlayArrow
import app.vanshajpahwa.sonora.ui.icon.PlaylistAdd
import app.vanshajpahwa.sonora.ui.icon.QueueMusic
import app.vanshajpahwa.sonora.ui.icon.Remove
import app.vanshajpahwa.sonora.ui.icon.Sensors
import app.vanshajpahwa.sonora.ui.icon.SwapVert
import app.vanshajpahwa.sonora.ui.icon.Share
import app.vanshajpahwa.sonora.ui.icon.HandTap
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Speed
import app.vanshajpahwa.sonora.ui.icon.Sync
import app.vanshajpahwa.sonora.ui.icon.SyncDisabled
import app.vanshajpahwa.sonora.ui.icon.Tune
import app.vanshajpahwa.sonora.expect.ui.openEqResult
import app.vanshajpahwa.sonora.ui.icon.Update
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.LocalPlaylistDestination
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.NowPlayingBottomSheetUIEvent
import app.vanshajpahwa.sonora.viewModel.NowPlayingBottomSheetViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.big_controls
import app.vanshajpahwa.sonora.resources.lyrics_edit
import app.vanshajpahwa.sonora.resources.add_to_a_playlist
import app.vanshajpahwa.sonora.resources.cancel_download
import app.vanshajpahwa.sonora.resources.remove_download
import app.vanshajpahwa.sonora.resources.add_to_queue
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.go_to_album
import app.vanshajpahwa.sonora.resources.go_to_artist
import app.vanshajpahwa.sonora.resources.better_lyrics
import app.vanshajpahwa.sonora.resources.bitrate
import app.vanshajpahwa.sonora.resources.bpm
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.resources.dev_cookie_copy
import app.vanshajpahwa.sonora.resources.codec
import app.vanshajpahwa.sonora.resources.copied_to_clipboard
import app.vanshajpahwa.sonora.resources.delete
import app.vanshajpahwa.sonora.resources.delete_playlist
import app.vanshajpahwa.sonora.resources.delete_song_from_playlist
import app.vanshajpahwa.sonora.resources.description
import app.vanshajpahwa.sonora.resources.download
import app.vanshajpahwa.sonora.resources.download_speed
import app.vanshajpahwa.sonora.resources.download_this_song_video_file_to_your_device
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.downloading
import app.vanshajpahwa.sonora.resources.downloading_audio
import app.vanshajpahwa.sonora.resources.downloading_video
import app.vanshajpahwa.sonora.resources.edit_thumbnail
import app.vanshajpahwa.sonora.resources.edit_title
import app.vanshajpahwa.sonora.resources.endless_queue
import app.vanshajpahwa.sonora.resources.error_occurred
import app.vanshajpahwa.sonora.resources.itag
import app.vanshajpahwa.sonora.resources.key
import app.vanshajpahwa.sonora.resources.like
import app.vanshajpahwa.sonora.resources.like_and_dislike
import app.vanshajpahwa.sonora.resources.liked
import app.vanshajpahwa.sonora.resources.list_all_cookies_of_this_page
import app.vanshajpahwa.sonora.resources.lrclib
import app.vanshajpahwa.sonora.resources.main_lyrics_provider
import app.vanshajpahwa.sonora.resources.merging_audio_and_video
import app.vanshajpahwa.sonora.resources.mime_type
import app.vanshajpahwa.sonora.resources.move_down
import app.vanshajpahwa.sonora.resources.move_up
import app.vanshajpahwa.sonora.resources.no_playlist_found
import app.vanshajpahwa.sonora.resources.now_playing_upper
import app.vanshajpahwa.sonora.resources.pitch
import app.vanshajpahwa.sonora.resources.play_next
import app.vanshajpahwa.sonora.resources.playback_pitch_decrease
import app.vanshajpahwa.sonora.resources.playback_pitch_increase
import app.vanshajpahwa.sonora.resources.playback_speed
import app.vanshajpahwa.sonora.resources.playback_speed_decrease
import app.vanshajpahwa.sonora.resources.playback_speed_increase
import app.vanshajpahwa.sonora.resources.playback_speed_pitch
import app.vanshajpahwa.sonora.resources.plays
import app.vanshajpahwa.sonora.resources.processing
import app.vanshajpahwa.sonora.resources.player_playing_from
import app.vanshajpahwa.sonora.resources.queue
import app.vanshajpahwa.sonora.resources.queue_move
import app.vanshajpahwa.sonora.resources.queue_move_down_short
import app.vanshajpahwa.sonora.resources.queue_move_up_short
import app.vanshajpahwa.sonora.resources.queue_next_from_radio
import app.vanshajpahwa.sonora.resources.queue_next_in_queue
import app.vanshajpahwa.sonora.resources.queue_remove_from_queue
import app.vanshajpahwa.sonora.resources.queue_section_now_playing
import app.vanshajpahwa.sonora.resources.radio
import app.vanshajpahwa.sonora.resources.save
import app.vanshajpahwa.sonora.resources.save_to_local_playlist
import app.vanshajpahwa.sonora.resources.saved_to_local_playlist
import app.vanshajpahwa.sonora.resources.scale
import app.vanshajpahwa.sonora.resources.set
import app.vanshajpahwa.sonora.resources.share
import app.vanshajpahwa.sonora.resources.share_url
import app.vanshajpahwa.sonora.resources.sonora_lyrics
import app.vanshajpahwa.sonora.resources.sleep_minutes
import app.vanshajpahwa.sonora.resources.sleep_timer_off
import app.vanshajpahwa.sonora.resources.sleep_timer_warning
import app.vanshajpahwa.sonora.resources.sort_by
import app.vanshajpahwa.sonora.resources.start_radio
import app.vanshajpahwa.sonora.resources.sync
import app.vanshajpahwa.sonora.resources.sync_first
import app.vanshajpahwa.sonora.resources.synced
import app.vanshajpahwa.sonora.resources.title
import app.vanshajpahwa.sonora.resources.to_download_folder
import app.vanshajpahwa.sonora.resources.unknown
import app.vanshajpahwa.sonora.resources.update_playlist
import app.vanshajpahwa.sonora.resources.warning
import app.vanshajpahwa.sonora.resources.your_discord_token
import app.vanshajpahwa.sonora.resources.your_playlists
import app.vanshajpahwa.sonora.resources.your_sp_dc_param_of_spotify_cookie
import app.vanshajpahwa.sonora.resources.your_youtube_cookie
import app.vanshajpahwa.sonora.resources.your_youtube_playlists
import app.vanshajpahwa.sonora.resources.youtube_transcript
import app.vanshajpahwa.sonora.resources.youtube_url
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.heading
import app.vanshajpahwa.domain.mediaservice.SongFileSaver
import app.vanshajpahwa.sonora.resources.save_to_device
import org.koin.compose.getKoin
import app.vanshajpahwa.sonora.resources.sleep_timer_remove
import app.vanshajpahwa.sonora.ui.icon.FileAudio
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/** What [SleepTimerBottomSheet] passes for "end of the current song" in place of a number of minutes. */
const val END_OF_SONG_SENTINEL = Int.MAX_VALUE

@ExperimentalMaterial3Api
@Composable
fun InfoPlayerBottomSheet(
    onDismiss: () -> Unit,
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val songEntity by sharedViewModel.nowPlayingState.map { it?.songEntity }.collectAsState(null)
    val format by sharedViewModel.format.collectAsState(null)
    val downloadProgress by sharedViewModel.downloadFileProgress.collectAsStateWithLifecycle()
    val colors = rememberSurfaceDarkColors()
    val unknown = stringResource(Res.string.unknown)

    if (downloadProgress != DownloadProgress.INIT) {
        val finished = downloadProgress.isDone || downloadProgress.isError
        val close: (() -> Unit)? = if (finished) ({ sharedViewModel.downloadFileDone() }) else null
        ProgressDialog(
            title = stringResource(Res.string.downloading),
            text = downloadProgressText(downloadProgress),
            showProgress = !finished,
            closeText = if (finished) stringResource(Res.string.close) else null,
            onDismiss = close,
        )
    }

    SonoraSheet(
        onDismiss = onDismiss,
        modifier = Modifier.statusBarsPadding(),
        header = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SheetPadding)
                        .padding(top = 14.dp, bottom = 12.dp),
            ) {
                Text(
                    text = stringResource(Res.string.now_playing_upper),
                    style = typo().bodyMedium,
                    color = colors.subtitle,
                )
                Text(
                    text = screenDataState.nowPlayingTitle,
                    style = typo().titleMedium,
                    color = colors.content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .semantics { heading() },
                )
            }
        },
    ) {
        InfoEntry(stringResource(Res.string.title), screenDataState.nowPlayingTitle)
        InfoEntry(stringResource(Res.string.artists), screenDataState.artistName)
        InfoEntry(stringResource(Res.string.album), songEntity?.albumName ?: unknown)
        InfoEntry(stringResource(Res.string.itag), format?.itag?.toString() ?: unknown)
        InfoEntry(stringResource(Res.string.mime_type), format?.mimeType ?: unknown)
        InfoEntry(stringResource(Res.string.codec), format?.codecs ?: unknown)
        InfoEntry(stringResource(Res.string.bitrate), format?.bitrate?.toString() ?: unknown)
        InfoEntry(stringResource(Res.string.bpm), format?.bpm?.toString() ?: unknown)
        InfoEntry(stringResource(Res.string.key), format?.musicKey ?: unknown)
        InfoEntry(stringResource(Res.string.scale), format?.keyScale ?: unknown)
        InfoEntry(
            stringResource(Res.string.plays),
            screenDataState.songInfoData?.viewCount?.toCompactCount() ?: unknown,
        )
        InfoEntry(
            stringResource(Res.string.like),
            stringResource(
                Res.string.like_and_dislike,
                (screenDataState.songInfoData?.like ?: 0).toCompactCount(),
                (screenDataState.songInfoData?.dislike ?: 0).toCompactCount(),
            ),
        )
        // Heading and body together, or neither. A label over the words "No description"
        // spends two rows saying there is nothing here.
        val songDescription = screenDataState.songInfoData?.description?.takeIf { it.isNotBlank() }
        if (songDescription != null) {
            InfoEntry(stringResource(Res.string.description), songDescription, oneLine = false)
        }
        SheetLabel(stringResource(Res.string.youtube_url))
        Text(
            text =
                buildAnnotatedString {
                    withLink(
                        LinkAnnotation.Url(
                            "https://music.youtube.com/watch?v=${songEntity?.videoId}",
                            TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline)),
                        ),
                    ) {
                        append("https://music.youtube.com/watch?v=${songEntity?.videoId}")
                    }
                },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetPadding)
                    .titleMarquee(
                        iterations = Int.MAX_VALUE,
                        animationMode = MarqueeAnimationMode.Immediately,
                    ).focusable(),
            style = typo().labelMedium,
            color = colors.content,
        )
        // A song has "Save to device" in its menu, which only writes the sound of a video.
        val koin = getKoin()
        val menuSavesSongs = remember(koin) { koin.getOrNull<SongFileSaver>()?.isSupported == true }
        if (screenDataState.isVideo || !menuSavesSongs) {
            QuietButton(
                text = stringResource(Res.string.download_this_song_video_file_to_your_device),
                onClick = { screenDataState.bitmap?.let { sharedViewModel.downloadFile(bitmap = it) } },
                modifier =
                    Modifier
                        .padding(horizontal = SheetPadding)
                        .padding(top = 16.dp),
                icon = SonoraIcons.Download,
                enabled = screenDataState.bitmap != null,
            )
        }
    }
}

/** One fact on the song info sheet: a small label over its value. */
@Composable
private fun InfoEntry(
    label: String,
    value: String,
    oneLine: Boolean = true,
) {
    SheetLabel(label)
    Text(
        text = value,
        style = typo().labelMedium,
        color = rememberSurfaceDarkColors().content,
        maxLines = if (oneLine) 1 else Int.MAX_VALUE,
        overflow = TextOverflow.Ellipsis,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = SheetPadding)
                .then(
                    if (oneLine) {
                        Modifier
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                    } else {
                        Modifier
                    },
                ),
    )
}

/** What the download of the playing song is doing, as the lines of its progress card. */
@Composable
private fun downloadProgressText(progress: DownloadProgress): String =
    when {
        progress.isMerging -> stringResource(Res.string.merging_audio_and_video)

        progress.isError -> stringResource(Res.string.error_occurred) + "\n" + progress.errorMessage

        progress.isDone ->
            stringResource(Res.string.downloaded) +
                stringResource(Res.string.to_download_folder).replace("\"", "")

        else ->
            listOfNotNull(
                if (progress.audioDownloadProgress != 0f) {
                    stringResource(Res.string.downloading_audio, (progress.audioDownloadProgress * 100).toString() + "%")
                } else {
                    null
                },
                if (progress.videoDownloadProgress != 0f) {
                    stringResource(Res.string.downloading_video, (progress.videoDownloadProgress * 100).toString() + "%")
                } else {
                    null
                },
                if (progress.downloadSpeed != 0) {
                    stringResource(Res.string.download_speed, progress.downloadSpeed.toString() + " kb/s")
                } else {
                    null
                },
            ).joinToString("\n")
    }

// Rows of the queue list that are not tracks. Zero and up is a track's index in the queue.
private const val QUEUE_ROW_NOW_PLAYING = -1
private const val QUEUE_ROW_NEXT_IN_QUEUE = -2
private const val QUEUE_ROW_RADIO = -3

/**
 * The queue as list rows: every track by its index, with a heading row in front of each section.
 *
 * Tracks before the playing one stay above "Now playing" without a heading, so they can still be
 * tapped to go back. After it come the tracks the user queued, then the rest. In a radio the rest
 * sits under the radio row. In a plain list everything after the playing track is the queue, and the
 * radio row closes the list as the switch alone.
 */
private fun buildQueueRows(
    size: Int,
    current: Int,
    userQueued: Int,
    tailIsRadio: Boolean,
): List<Int> {
    val rows = ArrayList<Int>(size + 3)
    if (current !in 0 until size) {
        // Nothing to hang the sections on, so the list is shown plain.
        for (i in 0 until size) rows.add(i)
        rows.add(QUEUE_ROW_RADIO)
        return rows
    }
    for (i in 0 until current) rows.add(i)
    rows.add(QUEUE_ROW_NOW_PLAYING)
    rows.add(current)
    val lastQueued =
        if (tailIsRadio) {
            (current + userQueued.coerceAtLeast(0)).coerceAtMost(size - 1)
        } else {
            size - 1
        }
    if (lastQueued > current) {
        rows.add(QUEUE_ROW_NEXT_IN_QUEUE)
        for (i in current + 1..lastQueued) rows.add(i)
    }
    rows.add(QUEUE_ROW_RADIO)
    for (i in lastQueued + 1 until size) rows.add(i)
    return rows
}

/** The rows of the queue list, the tracks they point into, and a key for each row. */
private class QueueView(
    val rows: List<Int>,
    val tracks: List<Track>,
    val keys: List<String>,
)

/**
 * A key per row that stays with its song when the song moves. A song can be queued more than once,
 * so the second and later copies carry their count.
 */
private fun queueRowKeys(
    rows: List<Int>,
    tracks: List<Track>,
): List<String> {
    val seen = HashMap<String, Int>()
    return rows.map { index ->
        val id = tracks.getOrNull(index)?.videoId
        if (index < 0 || id == null) {
            "section$index"
        } else {
            val copy = seen.getOrElse(id) { 0 }
            seen[id] = copy + 1
            "$id#$copy"
        }
    }
}

/**
 * Turns a drag from one list row to another into a track move, or null when nothing should move.
 *
 * The list counts heading rows and the player does not, so both ends are translated here. A heading
 * is never the thing being moved. A drop on a heading lands beside it, on the side the drag came
 * from. A drop on the playing track's own position is pushed off it, to the side the dragged song
 * started on, so nothing is ever dropped into "Now playing".
 */
private fun queueMoveFor(
    rows: List<Int>,
    fromRow: Int,
    toRow: Int,
    current: Int,
): Pair<Int, Int>? {
    val from = rows.getOrNull(fromRow)?.takeIf { it >= 0 } ?: return null
    val hovered = rows.getOrNull(toRow)
    var to =
        when {
            // Past the last row, over the loading row or the footer.
            hovered == null -> rows.lastOrNull { it >= 0 }
            hovered >= 0 -> hovered
            toRow > fromRow -> rows.subList(0, toRow).lastOrNull { it >= 0 }
            else -> rows.subList(toRow + 1, rows.size).firstOrNull { it >= 0 }
        } ?: return null
    if (to == current && from != current) to = if (from > current) current + 1 else current - 1
    return if (to == from || to < 0) null else Pair(from, to)
}

/**
 * A heading over one part of the queue list. [trailing] carries the switch on the radio row.
 * [filled] is false on the glass sheet, where a heading has no fill of its own.
 */
@Composable
private fun QueueSectionHeader(
    title: String?,
    subtitle: String? = null,
    filled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = rememberSurfaceDarkColors()
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .then(if (filled) Modifier.background(colors.container) else Modifier)
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (title != null) {
                Text(text = title, style = typo().labelMedium, color = colors.content, maxLines = 1)
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = typo().bodyMedium,
                    color = if (title != null) colors.subtitle else colors.content,
                    maxLines = 2,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

/** What TalkBack says a tap does, for a button whose visible label is too short to say it. */
private fun Modifier.clickLabel(label: String): Modifier = semantics { onClick(label = label, action = null) }

/** Room left above the glass queue sheet, under the status bar: a top bar and a little air. */
private val QueueGlassTopGap = 80.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class, ExperimentalCoroutinesApi::class, ExperimentalFoundationApi::class)
@Composable
fun QueueBottomSheet(
    onDismiss: () -> Unit,
    // The playlist picker and the artist and album rows need one. Without it the row menu leaves
    // them out.
    navController: NavController? = null,
    // Runs when the row menu navigates away, so the screen that opened the queue can close too.
    onNavigateToOtherScreen: () -> Unit = {},
    sharedViewModel: SharedViewModel = koinInject(),
    musicServiceHandler: MediaPlayerHandler = koinInject<MediaPlayerHandler>(),
    dataStoreManager: DataStoreManager = koinInject(),
) {
    val coroutineScope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    val windowInsets = WindowInsets.systemBars
    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )
    val lazyListState = rememberLazyListState()
    var shouldShowQueueItemBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showSaveQueueSheet by rememberSaveable { mutableStateOf(false) }
    var clickMoreIndex by rememberSaveable { mutableIntStateOf(0) }
    val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val songEntity by sharedViewModel.nowPlayingState.map { it?.songEntity }.collectAsState(null)
    val queueData by musicServiceHandler.queueData.collectAsStateWithLifecycle()
    // The sheet is its own window, so the player's glass cannot sample the app's backdrop. It samples
    // the queue list over the sheet's surface colour instead, which is what blurs the rows under it.
    val queueBackdrop = rememberBackdrop(rememberSurfaceDarkColors().container)
    // With the glass theme on the queue is a glass sheet under the header of the screen it opened
    // from: no bar of its own, no fill behind its rows, and no mini player floating over them.
    val glassTheme = rememberGlassTheme(sharedViewModel)
    val queue by remember {
        derivedStateOf {
            queueData?.data?.listTracks ?: emptyList()
        }
    }
    val loadMoreState by remember {
        derivedStateOf {
            queueData?.queueState ?: QueueData.StateSource.STATE_CREATED
        }
    }
    val endlessQueueEnable by dataStoreManager.endlessQueue.map { it == DataStoreManager.TRUE }.collectAsState(false)

    val nowPlayingItem by musicServiceHandler.nowPlaying.collectAsStateWithLifecycle()
    val movedSongIndex by musicServiceHandler.currentSongIndex.collectAsStateWithLifecycle()
    val userQueuedAhead by musicServiceHandler.userQueuedAheadCount.collectAsStateWithLifecycle()
    val controlState by musicServiceHandler.controlState.collectAsStateWithLifecycle()
    val playingVideoId = songEntity?.videoId
    // Where the playing track sits in the list. The handler's position is read again whenever
    // anything that can move it changes, and is checked against the playing id because the two are
    // published separately and can disagree for a moment.
    val currentIndex =
        remember(queue, playingVideoId, nowPlayingItem, movedSongIndex, userQueuedAhead) {
            val live = musicServiceHandler.currentOrderIndex()
            when {
                queue.isEmpty() -> -1
                playingVideoId == null -> live.takeIf { it in queue.indices } ?: -1
                queue.getOrNull(live)?.videoId == playingVideoId -> live
                else -> queue.indexOfFirst { it.videoId == playingVideoId }
            }
        }
    // No track records where it came from, so the split is by position. What follows the songs the
    // user queued counts as radio when the queue is a radio, or once the endless queue has taken
    // over a list that ran out. Anything else is a list the user picked, and all of it is the queue.
    val queueInfo = queueData?.data
    val tailIsRadio =
        queueInfo?.isRecommendation == true ||
            queueInfo?.playlistType == PlaylistType.RADIO ||
            queueInfo?.playlistId?.isRadioPlaylistId() == true
    // Shuffle plays in its own order, where "the next few rows" are not the next few songs, so the
    // count of queued songs is not shown as a section there.
    val shownUserQueued = if (controlState.isShuffle) 0 else userQueuedAhead
    val queueRows =
        remember(queue.size, currentIndex, shownUserQueued, tailIsRadio) {
            buildQueueRows(
                size = queue.size,
                current = currentIndex,
                userQueued = shownUserQueued,
                tailIsRadio = tailIsRadio,
            )
        }
    val liveView =
        remember(queueRows, queue) {
            QueueView(rows = queueRows, tracks = queue, keys = queueRowKeys(queueRows, queue))
        }
    // What the list shows. During a drag, and until the player has taken the drop, that is the queue
    // as it stood when the drag began: a song ending or more songs loading moves rows and headings,
    // and must not do so under the finger.
    val heldView = remember { arrayOf(liveView) }
    val latestLiveView by rememberUpdatedState(liveView)
    val latestCurrentIndex by rememberUpdatedState(currentIndex)
    val reorderState =
        rememberReorderState(
            list = lazyListState,
            canLift = { row -> (heldView[0].rows.getOrNull(row) ?: -1) >= 0 },
            canDrop = { origin, target ->
                target == origin || queueMoveFor(heldView[0].rows, origin, target, latestCurrentIndex)?.second == heldView[0].rows.getOrNull(target)
            },
            onDrop = { fromRow, toRow ->
                val held = heldView[0]
                val live = latestLiveView.tracks
                val move =
                    queueMoveFor(held.rows, fromRow, toRow, latestCurrentIndex)?.takeIf { (from, to) ->
                        // Only if both ends still hold the songs they held when the drag began.
                        live.getOrNull(from)?.videoId == held.tracks.getOrNull(from)?.videoId &&
                            live.getOrNull(to)?.videoId == held.tracks.getOrNull(to)?.videoId
                    }
                if (move != null) {
                    coroutineScope.launch { musicServiceHandler.swap(move.first, move.second) }
                }
            },
        )
    val shownView = if (reorderState.isHolding) heldView[0] else liveView
    SideEffect { if (!reorderState.isHolding) heldView[0] = liveView }
    LaunchedEffect(queue) { reorderState.release() }

    val shouldLoadMore =
        remember {
            derivedStateOf {
                val layoutInfo = lazyListState.layoutInfo
                val lastVisibleItem =
                    layoutInfo.visibleItemsInfo.lastOrNull()
                        ?: return@derivedStateOf true

                lastVisibleItem.index >= layoutInfo.totalItemsCount - 3 && layoutInfo.totalItemsCount > 0
            }
        }

    // Convert the state into a cold flow and collect
    LaunchedEffect(shouldLoadMore) {
        snapshotFlow { shouldLoadMore.value }
            .collect {
                // if should load more, then invoke loadMore
                if (it && loadMoreState == QueueData.StateSource.STATE_INITIALIZED) musicServiceHandler.loadMore()
            }
    }

    LaunchedEffect(queue) {
        Logger.w("QueueBottomSheet", "queue: ${queue.size} tracks")
    }

    DisposableEffect(Unit) {
        // Opens on the "Now playing" heading, which sits directly above the playing row.
        val target =
            queueRows
                .indexOf(QUEUE_ROW_NOW_PLAYING)
                .takeIf { it > -1 } ?: 0
        Logger.d("QueueBottomSheet", "currentSongIndex: $currentIndex, row: $target")
        coroutineScope.launch {
            lazyListState.requestScrollToItem(target)
        }
        onDispose { }
    }

    val showQueueItemBottomSheet: (Int) -> Unit = { index ->
        clickMoreIndex = index
        shouldShowQueueItemBottomSheet = true
    }

    var saveSong by remember { mutableStateOf<SongEntity?>(null) }
    if (shouldShowQueueItemBottomSheet) {
        QueueItemBottomSheet(
            onDismiss = { shouldShowQueueItemBottomSheet = false },
            index = clickMoreIndex,
            musicServiceHandler = musicServiceHandler,
            onAddToPlaylist = navController?.let { { song: SongEntity -> saveSong = song } },
            navController = navController,
            onNavigateToOtherScreen = {
                onDismiss()
                onNavigateToOtherScreen()
            },
        )
    }
    val songToSave = saveSong
    if (navController != null && songToSave != null) {
        NowPlayingBottomSheet(
            onDismiss = { saveSong = null },
            navController = navController,
            song = songToSave,
            startInAddToPlaylist = true,
        )
    }

    // This sheet and the player under it are each a window over the app, so both close before the
    // playlist page can be seen.
    val openSavedPlaylist: ((Long) -> Unit)? =
        navController?.let { nav ->
            { playlistId: Long ->
                onDismiss()
                onNavigateToOtherScreen()
                sharedViewModel.setNowPlayingOpen(false)
                nav.navigate(LocalPlaylistDestination(playlistId))
            }
        }
    var tracksForExistingPlaylist by remember { mutableStateOf<List<Track>?>(null) }
    if (showSaveQueueSheet) {
        val suggestedName by produceState<String?>(null) { value = sharedViewModel.suggestedQueuePlaylistName() }
        // A playlist holds a song once, so repeats in the queue are not counted or saved.
        val wholeQueue = remember(queue) { queue.distinctBy { it.videoId } }
        val upNext =
            remember(queue, currentIndex) {
                if (currentIndex < 0) emptyList() else queue.drop(currentIndex + 1).distinctBy { it.videoId }
            }
        suggestedName?.let { suggested ->
            SaveQueueSheet(
                suggestedName = suggested,
                wholeQueue = wholeQueue,
                upNext = upNext,
                onDismiss = { showSaveQueueSheet = false },
                onSave = { name, tracks -> sharedViewModel.saveQueueAsPlaylist(name, tracks, openSavedPlaylist) },
                onAddToExisting = { tracks -> tracksForExistingPlaylist = tracks },
            )
        }
    }
    val tracksToAdd = tracksForExistingPlaylist
    if (tracksToAdd != null) {
        val localPlaylists by produceState(emptyList<LocalPlaylistEntity>()) { value = sharedViewModel.localPlaylists() }
        AddToPlaylistModalBottomSheet(
            isBottomSheetVisible = true,
            listLocalPlaylist = localPlaylists,
            listYouTubePlaylist = emptyList(),
            onClick = { playlist -> sharedViewModel.addQueueToPlaylist(playlist, tracksToAdd) },
            onYTPlaylistClick = {},
            onDismiss = { tracksForExistingPlaylist = null },
        )
    }

    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        containerColor = if (glassTheme) Color.Transparent else rememberSurfaceDarkColors().container,
        contentColor = Color.Transparent,
        dragHandle = {},
        scrimColor = SonoraColors.Scrim,
        sheetState = sheetState,
        modifier =
            Modifier
                .fillMaxHeight()
                .then(
                    if (glassTheme) {
                        // The glass sheet stops short of the top, so the header of the screen
                        // underneath stays in view above it. The padding is outside the sheet, so
                        // a tap there lands on the scrim and closes the queue.
                        Modifier.padding(
                            top = with(localDensity) { windowInsets.getTop(localDensity).toDp() } + QueueGlassTopGap,
                        )
                    } else {
                        Modifier
                    },
                ),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        shape = RectangleShape,
    ) {
        GlassSheetCard(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            shape = if (glassTheme) SonoraShapes.SheetTop else RectangleShape,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    if (glassTheme) {
                        // No backdrop source: its only reader is the mini player, which the glass
                        // sheet does not show.
                        Modifier
                    } else {
                        Modifier.layerBackdrop(queueBackdrop).padding(
                            top =
                                with(localDensity) {
                                    windowInsets.getTop(localDensity).toDp()
                                },
                        )
                    },
            ) {
                if (glassTheme) {
                    SheetHandle(Modifier.align(Alignment.CenterHorizontally))
                    Spacer(modifier = Modifier.height(4.dp))
                } else {
                    SonoraTopBar(
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        title = {
                            // Left aligned, eyebrow over title, the shape every other header in the
                            // app uses. Centred text with the source beneath it read as a dialog
                            // rather than as a screen.
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = stringResource(Res.string.player_playing_from),
                                    style = typo().bodySmall,
                                    color = rememberSurfaceDarkColors().content.copy(alpha = 0.6f),
                                    maxLines = 1,
                                )
                                Text(
                                    text = screenDataState.playlistName,
                                    style = typo().titleMedium,
                                    color = rememberSurfaceDarkColors().content,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .wrapContentHeight(align = Alignment.CenterVertically)
                                            .titleMarquee(
                                                iterations = Int.MAX_VALUE,
                                                animationMode = MarqueeAnimationMode.Immediately,
                                            ).focusable(),
                                )
                            }
                        },
                        navigation = {
                            PlainIconButton(onClick = {
                                coroutineScope.launch {
                                    sheetState.hide()
                                    onDismiss()
                                }
                            }) {
                                Icon(
                                    imageVector = SonoraIcons.KeyboardArrowDown,
                                    contentDescription = stringResource(Res.string.close),
                                    tint = rememberSurfaceDarkColors().content,
                                )
                            }
                        },
                        actions = {
                            Box(
                                modifier = Modifier.size(32.dp),
                            )
                        },
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.queue),
                        style = typo().titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    QuietButton(
                        text = stringResource(Res.string.save),
                        onClick = { showSaveQueueSheet = true },
                        modifier = Modifier.clickLabel(stringResource(Res.string.save_queue_title)),
                        enabled = queue.isNotEmpty(),
                        icon = SonoraIcons.PlaylistAdd,
                        size = SonoraButtonSize.Card,
                    )
                    Spacer(Modifier.width(SonoraButtonGap))
                    QuietButton(
                        text = stringResource(Res.string.clear),
                        onClick = { sharedViewModel.clearUpcoming() },
                        enabled = queue.size > 1,
                        size = SonoraButtonSize.Card,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    horizontalAlignment = Alignment.Start,
                    state = lazyListState,
                    modifier = Modifier.reorderGestures(reorderState),
                ) {
                    // The row index is the list's and is what the drag state works in. The track index
                    // is the player's and is what every action on a song takes. They differ by the
                    // heading rows above, so the two are kept apart by name throughout.
                    val origin = reorderState.origin
                    val target = reorderState.target
                    items(
                        count = shownView.rows.size,
                        key = { shownView.keys[reorderedRow(it, origin, target)] },
                        contentType = { shownView.rows[reorderedRow(it, origin, target)].coerceAtMost(0) },
                    ) { rowIndex ->
                        val trackIndex = shownView.rows[reorderedRow(rowIndex, origin, target)]
                        val track = shownView.tracks.getOrNull(trackIndex)
                        if (trackIndex < 0) {
                            // Headings slide aside with the songs, though they cannot be lifted.
                            ReorderableRow(state = reorderState, row = rowIndex) {
                                when (trackIndex) {
                                    QUEUE_ROW_NOW_PLAYING ->
                                        QueueSectionHeader(
                                            title = stringResource(Res.string.queue_section_now_playing),
                                            filled = !glassTheme,
                                        )

                                    QUEUE_ROW_NEXT_IN_QUEUE ->
                                        QueueSectionHeader(
                                            title = stringResource(Res.string.queue_next_in_queue),
                                            filled = !glassTheme,
                                        )

                                    QUEUE_ROW_RADIO ->
                                        QueueSectionHeader(
                                            title =
                                                if (tailIsRadio && currentIndex >= 0) {
                                                    stringResource(Res.string.queue_next_from_radio)
                                                } else {
                                                    null
                                                },
                                            subtitle = stringResource(Res.string.endless_queue),
                                            filled = !glassTheme,
                                        ) {
                                            SonoraSwitch(
                                                checked = endlessQueueEnable,
                                                onCheckedChange = {
                                                    coroutineScope.launch {
                                                        dataStoreManager.setEndlessQueue(it)
                                                    }
                                                },
                                            )
                                        }
                                }
                            }
                        } else if (track != null) {
                            ReorderableRow(state = reorderState, row = rowIndex) { isDragging ->
                                val isCurrent = trackIndex == currentIndex
                                // The swipe state outlives a move, so it reads the position through this.
                                val latestTrackIndex by rememberUpdatedState(trackIndex)
                                val rowFill = rememberSurfaceDarkColors().container
                                val dismissState =
                                    rememberSwipeToDismissBoxState(
                                        confirmValueChange = { value ->
                                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                                sharedViewModel.removeFromQueue(latestTrackIndex)
                                                true
                                            } else {
                                                false
                                            }
                                        },
                                    )
                                // The list restores saved state by key, so a row brought back by Undo
                                // would otherwise reappear still swiped away.
                                LaunchedEffect(Unit) {
                                    if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                                        dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                                    }
                                }
                                // Swipe left removes, as in most players. The playing song stays put.
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    enableDismissFromEndToStart = !isCurrent,
                                    backgroundContent = {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .then(
                                                        if (glassTheme) {
                                                            // A row on the glass sheet has no fill
                                                            // to cover this, so it is drawn only
                                                            // while the row is being swiped.
                                                            Modifier.graphicsLayer {
                                                                alpha =
                                                                    if (dismissState.dismissDirection ==
                                                                        SwipeToDismissBoxValue.EndToStart
                                                                    ) {
                                                                        1f
                                                                    } else {
                                                                        0f
                                                                    }
                                                            }
                                                        } else {
                                                            Modifier
                                                        },
                                                    ).background(MaterialTheme.colorScheme.errorContainer)
                                                    .padding(horizontal = 24.dp),
                                            contentAlignment = Alignment.CenterEnd,
                                        ) {
                                            Icon(
                                                imageVector = SonoraIcons.Delete,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                            )
                                        }
                                    },
                                ) {
                                    // A video's artwork is wider than it is tall, or is one of
                                    // YouTube's 16:9 frame files; a song's is square.
                                    val art = track.thumbnails?.lastOrNull()
                                    val isVideoArt =
                                        art != null &&
                                            (
                                                art.width > art.height ||
                                                    art.url.contains("hq720") ||
                                                    art.url.contains("maxresdefault")
                                            )
                                    SongFullWidthItems(
                                        track = track,
                                        isPlaying = isCurrent,
                                        showDuration = true,
                                        shouldShowDragHandle = true,
                                        thumbnailSlot = if (isVideoArt) ThumbnailShape.Video else ThumbnailShape.Square,
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .then(
                                                    if (glassTheme) {
                                                        // Plain on the glass sheet. A row that is
                                                        // lifted or swiped takes the fill back, to
                                                        // cover the rows and the delete colour it
                                                        // passes over.
                                                        Modifier.drawBehind {
                                                            if (isDragging ||
                                                                dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
                                                            ) {
                                                                drawRect(rowFill)
                                                            }
                                                        }
                                                    } else {
                                                        Modifier.background(rowFill)
                                                    },
                                                ),
                                        onClickListener = { videoId ->
                                            if (videoId == track.videoId) {
                                                musicServiceHandler.playMediaItemInMediaSource(trackIndex)
                                            }
                                        },
                                        onMoreClickListener = {
                                            showQueueItemBottomSheet(trackIndex)
                                        },
                                        // Long press on the queue starts the drag to reorder.
                                        longPressOpensMenu = false,
                                    )
                                }
                            }
                        }
                    }
                    item {
                        if (loadMoreState == QueueData.StateSource.STATE_INITIALIZING) {
                            CenterLoadingBox(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(80.dp),
                            )
                        }
                    }
                    item {
                        EndOfPage()
                    }
                }
            }
            // Floated over the list rather than placed after it, so the controls stay reachable
            // while scrolling a long queue. Tapping it closes the sheet, which returns to the player
            // it was opened from rather than stacking another copy of the same screen on top.
            if (!glassTheme) {
                MiniPlayer(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .height(56.dp),
                    backdrop = queueBackdrop,
                    onClick = {
                        coroutineScope.launch {
                            sheetState.hide()
                            onDismiss()
                        }
                    },
                    onClose = {
                        sharedViewModel.stopPlayer()
                        onDismiss()
                    },
                )
            }
            // The sheet is its own window, so Undo has to be shown in it, above the mini player
            // when there is one.
            AppSnackbarHost(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (glassTheme) 12.dp else 72.dp),
            )
            }
        }
    }
}

private enum class QueueItemAction {
    PLAY_NEXT,
    ADD_TO_PLAYLIST,
    GO_TO_ARTIST,
    GO_TO_ALBUM,
    START_RADIO,
    SHARE,
    MOVE,
    REMOVE,
}

@Composable
@ExperimentalMaterial3Api
fun QueueItemBottomSheet(
    onDismiss: () -> Unit,
    index: Int,
    musicServiceHandler: MediaPlayerHandler = koinInject<MediaPlayerHandler>(),
    radioViewModel: NowPlayingBottomSheetViewModel = koinViewModel(),
    onAddToPlaylist: ((SongEntity) -> Unit)? = null,
    // The artist and album rows need one. Without it they are left out.
    navController: NavController? = null,
    // Runs just before the menu navigates away, so whatever is showing the queue can close.
    onNavigateToOtherScreen: () -> Unit = {},
) {
    val track =
        musicServiceHandler.queueData.value
            ?.data
            ?.listTracks
            ?.getOrNull(index)
    // The queue lists tracks in play order, so positions are compared in that order too.
    val currentIndex = musicServiceHandler.currentOrderIndex()
    val isCurrent = index == currentIndex
    val radioWord = stringResource(Res.string.radio)
    val shareTitle = stringResource(Res.string.share_url)
    val coroutineScope = rememberCoroutineScope()
    // The menu model holds one song at a time and is shared with the other song menus. It is pointed
    // at this row so Like has a song to act on, and its state is only used once it reports this
    // row's id back. Until then the artist and album come from the queue's own copy of the track.
    val uiState by radioViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(track?.videoId) {
        track?.let { radioViewModel.setSongEntity(it.toSongEntity()) }
    }
    val loaded = uiState.songUIState.takeIf { it.videoId.isNotEmpty() && it.videoId == track?.videoId }
    val artists = loaded?.listArtists ?: track?.artists.orEmpty()
    val onlyArtistId = artists.singleOrNull()?.id?.takeIf { it.isNotBlank() }
    val albumId = (if (loaded != null) loaded.album else track?.album)?.id?.takeIf { it.isNotBlank() }
    var pickArtist by remember { mutableStateOf(false) }
    if (pickArtist && navController != null) {
        ArtistModalBottomSheet(
            isBottomSheetVisible = true,
            artists = artists,
            navController = navController,
            onNavigateToOtherScreen = onNavigateToOtherScreen,
            onDismiss = {
                pickArtist = false
                onDismiss()
            },
        )
    }
    val listAction = QueueItemAction.entries
    // The artist picker replaces the menu rather than stacking on it.
    if (!pickArtist) {
        SonoraSheet(
            onDismiss = onDismiss,
            scrolls = false,
            header = {
                if (track != null) {
                    SongSheetHeader(
                        thumbnail = track.thumbnails?.lastOrNull()?.url,
                        title = track.title,
                        artists = track.artists.toListName().connectArtists(),
                    ) {
                        // Like acts on the song the menu model holds, so it waits for that to be
                        // this row's song.
                        if (loaded != null) {
                            HeartCheckBox(checked = loaded.liked, size = 32) {
                                radioViewModel.onUIEvent(NowPlayingBottomSheetUIEvent.ToggleLike)
                            }
                        }
                    }
                }
            },
        ) { sheet ->
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                val queueSize =
                    musicServiceHandler.queueData.value
                        ?.data
                        ?.listTracks
                        ?.size ?: 0
                val canMoveUp = index > 0 && index < queueSize
                val canMoveDown = index >= 0 && index < queueSize - 1
                items(listAction) { action ->
                    val hidden =
                        when (action) {
                            // Already playing, or already next.
                            QueueItemAction.PLAY_NEXT -> index == currentIndex || index == currentIndex + 1 || currentIndex < 0
                            QueueItemAction.ADD_TO_PLAYLIST -> track == null || onAddToPlaylist == null
                            QueueItemAction.GO_TO_ARTIST -> navController == null || artists.isEmpty()
                            QueueItemAction.GO_TO_ALBUM -> navController == null || albumId == null
                            QueueItemAction.START_RADIO, QueueItemAction.SHARE -> track == null
                            QueueItemAction.MOVE -> !canMoveUp && !canMoveDown
                            // The playing song is skipped, not taken out from under itself.
                            QueueItemAction.REMOVE -> isCurrent
                        }
                    if (hidden) return@items
                    if (action == QueueItemAction.MOVE) {
                        // One row for both directions, set off from the actions above it.
                        SheetDivider()
                        SheetRow(
                            title = stringResource(Res.string.queue_move),
                            onClick = null,
                            icon = SonoraIcons.SwapVert,
                            titleMaxLines = 1,
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    QuietButton(
                                        text = stringResource(Res.string.queue_move_up_short),
                                        modifier = Modifier.clickLabel(stringResource(Res.string.move_up)),
                                        onClick = {
                                            coroutineScope.launch {
                                                musicServiceHandler.moveItemUp(index)
                                            }
                                            sheet.close()
                                        },
                                        enabled = canMoveUp,
                                        icon = SonoraIcons.KeyboardDoubleArrowUp,
                                        size = SonoraButtonSize.Card,
                                    )
                                    Spacer(modifier = Modifier.width(SonoraButtonGap))
                                    QuietButton(
                                        text = stringResource(Res.string.queue_move_down_short),
                                        modifier = Modifier.clickLabel(stringResource(Res.string.move_down)),
                                        onClick = {
                                            coroutineScope.launch {
                                                musicServiceHandler.moveItemDown(index)
                                            }
                                            sheet.close()
                                        },
                                        enabled = canMoveDown,
                                        icon = SonoraIcons.KeyboardDoubleArrowDown,
                                        size = SonoraButtonSize.Card,
                                    )
                                }
                            },
                        )
                        return@items
                    }
                    SheetRow(
                        title =
                            stringResource(
                                when (action) {
                                    QueueItemAction.PLAY_NEXT -> Res.string.play_next
                                    QueueItemAction.ADD_TO_PLAYLIST -> Res.string.add_to_a_playlist
                                    QueueItemAction.GO_TO_ARTIST -> if (onlyArtistId != null) Res.string.go_to_artist else Res.string.artists
                                    QueueItemAction.GO_TO_ALBUM -> Res.string.go_to_album
                                    QueueItemAction.START_RADIO -> Res.string.start_radio
                                    QueueItemAction.SHARE -> Res.string.share
                                    QueueItemAction.MOVE -> Res.string.queue_move
                                    QueueItemAction.REMOVE -> Res.string.queue_remove_from_queue
                                },
                            ),
                        icon =
                            when (action) {
                                QueueItemAction.PLAY_NEXT -> SonoraIcons.PlayArrow
                                QueueItemAction.ADD_TO_PLAYLIST -> SonoraIcons.PlaylistAdd
                                QueueItemAction.GO_TO_ARTIST -> SonoraIcons.PeopleAlt
                                QueueItemAction.GO_TO_ALBUM -> SonoraIcons.Album
                                QueueItemAction.START_RADIO -> SonoraIcons.Sensors
                                QueueItemAction.SHARE -> SonoraIcons.Share
                                QueueItemAction.MOVE -> SonoraIcons.SwapVert
                                QueueItemAction.REMOVE -> SonoraIcons.Delete
                            },
                        onClick = {
                            when (action) {
                                QueueItemAction.REMOVE -> {
                                    musicServiceHandler.removeMediaItem(index)
                                    sheet.close()
                                }

                                QueueItemAction.PLAY_NEXT -> {
                                    // Taking a row out from above the current song shifts it up one.
                                    val target = if (index > currentIndex) currentIndex + 1 else currentIndex
                                    coroutineScope.launch {
                                        musicServiceHandler.swap(index, target)
                                    }
                                    sheet.close()
                                }

                                QueueItemAction.ADD_TO_PLAYLIST -> {
                                    track?.let { onAddToPlaylist?.invoke(it.toSongEntity()) }
                                    sheet.close()
                                }

                                // The two rows that leave the queue do not slide this
                                // menu away first: navigating closes the queue under it.
                                QueueItemAction.GO_TO_ARTIST -> {
                                    // A picker with one row is a wasted tap.
                                    if (onlyArtistId != null) {
                                        onNavigateToOtherScreen()
                                        navController?.navigate(ArtistDestination(onlyArtistId))
                                    } else {
                                        pickArtist = true
                                    }
                                }

                                QueueItemAction.GO_TO_ALBUM -> {
                                    if (albumId != null) {
                                        onNavigateToOtherScreen()
                                        navController?.navigate(AlbumDestination(browseId = albumId))
                                    }
                                }

                                QueueItemAction.START_RADIO -> {
                                    track?.let {
                                        radioViewModel.onUIEvent(
                                            NowPlayingBottomSheetUIEvent.StartRadio(
                                                videoId = it.videoId,
                                                name = "\"${it.title}\" $radioWord",
                                            ),
                                        )
                                    }
                                    sheet.close()
                                }

                                QueueItemAction.SHARE -> {
                                    track?.let { shareUrl(shareTitle, "https://music.youtube.com/watch?v=${it.videoId}") }
                                    sheet.close()
                                }

                                QueueItemAction.MOVE -> {}
                            }
                        },
                    )
                }
            }
        }
    }
}

/** The thin line between two groups of rows on a sheet. */
@Composable
private fun SheetDivider() {
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth().padding(horizontal = SheetPadding, vertical = 4.dp),
        color = rememberSurfaceDarkColors().content.copy(alpha = 0.12f),
    )
}

/** The cover, title and artists at the top of a song's menu. [trailing] sits at the end of the row. */
@Composable
private fun SongSheetHeader(
    thumbnail: String?,
    title: String,
    artists: String,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = rememberSurfaceDarkColors()
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = SheetPadding)
                .padding(top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(thumbnail)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .diskCacheKey(thumbnail)
                    .crossfade(550)
                    .build(),
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            contentDescription = null,
            contentScale = ContentScale.Inside,
            modifier =
                Modifier
                    .clip(SonoraShapes.Media)
                    .size(width = 60.dp, height = 45.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style = typo().labelMedium,
                color = colors.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.titleMarquee(animationMode = MarqueeAnimationMode.Immediately),
            )
            Text(
                text = artists,
                style = typo().bodyMedium,
                color = colors.subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.titleMarquee(animationMode = MarqueeAnimationMode.Immediately),
            )
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
    SheetDivider()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NowPlayingBottomSheet(
    onDismiss: () -> Unit,
    navController: NavController,
    song: SongEntity?,
    viewModel: NowPlayingBottomSheetViewModel = koinViewModel(),
    setSleepTimerEnable: Boolean = false,
    changeMainLyricsProviderEnable: Boolean = false,
    onNavigateToOtherScreen: () -> Unit = {},
    onDelete: (() -> Unit)? = null,
    onLibraryDelete: (() -> Unit)? = null,
    // Opens straight on the playlist picker and closes with it, for a dedicated Save button.
    startInAddToPlaylist: Boolean = false,
    onBigControls: (() -> Unit)? = null,
    onEditLyrics: (() -> Unit)? = null,
    dataStoreManager: DataStoreManager = koinInject<DataStoreManager>(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var addToAPlaylist by remember { mutableStateOf(startInAddToPlaylist) }
    var artist by remember { mutableStateOf(false) }
    var mainLyricsProvider by remember { mutableStateOf(false) }
    var sleepTimer by remember { mutableStateOf(false) }
    var sleepTimerWarning by remember { mutableStateOf(false) }
    var isBottomSheetVisible by rememberSaveable { mutableStateOf(false) }
    var changePlaybackSpeedPitch by remember { mutableStateOf(false) }
    val mediaPlayerHandler = koinInject<MediaPlayerHandler>()
    val nowPlayingTrack by mediaPlayerHandler.nowPlayingState.collectAsStateWithLifecycle()
    // A null song means the menu was opened for whatever is playing.
    val isCurrentSong =
        song == null ||
            song.videoId == (nowPlayingTrack.songEntity?.videoId ?: nowPlayingTrack.track?.videoId)
    val equalizerLauncher = openEqResult(mediaPlayerHandler.player.audioSessionId)
    val crossfadeEnabled by dataStoreManager.crossfadeEnabled.collectAsState(DataStoreManager.FALSE)
    val radioWord = stringResource(Res.string.radio)

    LaunchedEffect(uiState) {
        if (uiState.songUIState.videoId.isNotEmpty() && !isBottomSheetVisible) {
            isBottomSheetVisible = true
        }
    }

    LaunchedEffect(key1 = song) {
        viewModel.setSongEntity(song)
    }

    // The playlist lists are read once rather than observed, and this view model outlives the
    // sheet, so a playlist made since it was created would be missing without a fresh read.
    LaunchedEffect(addToAPlaylist) {
        if (addToAPlaylist) viewModel.resetPlaylists()
    }

    if (changePlaybackSpeedPitch) {
        val playbackSpeed by dataStoreManager.playbackSpeed.collectAsState(1f)
        val pitch by dataStoreManager.pitch.collectAsState(0)
        PlaybackSpeedPitchBottomSheet(
            onDismiss = { changePlaybackSpeedPitch = false },
            playbackSpeed = playbackSpeed,
            pitch = pitch,
        ) { speed, p ->
            viewModel.onUIEvent(
                NowPlayingBottomSheetUIEvent.ChangePlaybackSpeedPitch(
                    speed = speed,
                    pitch = p,
                ),
            )
        }
    }

    if (addToAPlaylist) {
        AddToPlaylistModalBottomSheet(
            isBottomSheetVisible = true,
            listLocalPlaylist = uiState.listLocalPlaylist,
            listYouTubePlaylist = uiState.listYouTubePlaylist,
            onDismiss = {
                addToAPlaylist = false
                onDismiss()
            },
            onClick = {
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToPlaylist(it.id))
            },
            onYTPlaylistClick = {
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToYouTubePlaylist(it.browseId))
            },
            videoId = uiState.songUIState.videoId,
            onCreatePlaylist = {
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.CreatePlaylistAndAdd(it))
            },
        )
    }
    if (artist) {
        ArtistModalBottomSheet(
            isBottomSheetVisible = true,
            artists = uiState.songUIState.listArtists,
            navController = navController,
            onNavigateToOtherScreen = onNavigateToOtherScreen,
            onDismiss = {
                artist = false
                onDismiss()
            },
        )
    }

    if (sleepTimer) {
        SleepTimerBottomSheet(onDismiss = { sleepTimer = false }) { minutes: Int ->
            if (setSleepTimerEnable) {
                viewModel.onUIEvent(
                    NowPlayingBottomSheetUIEvent.SetSleepTimer(
                        cancel = false,
                        minutes = minutes,
                    ),
                )
            }
        }
    }

    if (sleepTimerWarning) {
        ConfirmDialog(
            title = stringResource(Res.string.warning),
            text = stringResource(Res.string.sleep_timer_warning),
            confirmText = stringResource(Res.string.sleep_timer_remove),
            onConfirm = {
                sleepTimerWarning = false
                viewModel.onUIEvent(
                    NowPlayingBottomSheetUIEvent.SetSleepTimer(
                        cancel = true,
                    ),
                )
            },
            onDismiss = { sleepTimerWarning = false },
        )
    }

    if (mainLyricsProvider) {
        val providers =
            listOf(
                PickerOption(DataStoreManager.SONORA, stringResource(Res.string.sonora_lyrics)),
                PickerOption(DataStoreManager.LRCLIB, stringResource(Res.string.lrclib)),
                PickerOption(DataStoreManager.YOUTUBE, stringResource(Res.string.youtube_transcript)),
                PickerOption(DataStoreManager.BETTER_LYRICS, stringResource(Res.string.better_lyrics)),
            )
        PickerSheet(
            title = stringResource(Res.string.main_lyrics_provider),
            options = providers,
            selected = providers.firstOrNull { it.value == uiState.mainLyricsProvider }?.value ?: DataStoreManager.SONORA,
            onSelect = { viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.ChangeLyricsProvider(it)) },
            onDismiss = { mainLyricsProvider = false },
        )
    }

    // A picker replaces the menu rather than stacking on it, so it gets the height it needs.
    if (isBottomSheetVisible && !startInAddToPlaylist && !addToAPlaylist && !artist) {
        SonoraSheet(
            onDismiss = onDismiss,
            header = {
                SongSheetHeader(
                    thumbnail = uiState.songUIState.thumbnails,
                    title = uiState.songUIState.title,
                    artists =
                        uiState.songUIState.listArtists
                            .toListName()
                            .connectArtists(),
                )
            },
        ) { sheet ->
            if (onBigControls != null) {
                ActionButton(
                    icon = SonoraIcons.HandTap,
                    text = Res.string.big_controls,
                ) {
                    onBigControls()
                }
            }
            if (onEditLyrics != null) {
                ActionButton(
                    icon = SonoraIcons.Edit,
                    text = Res.string.lyrics_edit,
                ) {
                    sheet.close(onEditLyrics)
                }
            }
            if (onDelete != null) {
                ActionButton(
                    icon = SonoraIcons.Delete,
                    text = Res.string.delete_song_from_playlist,
                ) {
                    onDelete()
                    sheet.close()
                }
            }
            if (onLibraryDelete != null) {
                ActionButton(
                    icon = SonoraIcons.Delete,
                    text = Res.string.delete,
                ) {
                    onLibraryDelete()
                    sheet.close()
                }
            }
            CheckBoxActionButton(
                defaultChecked = uiState.songUIState.liked,
                isHeartIcon = true,
                onChangeListener = {
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.ToggleLike)
                },
            )
            ActionButton(
                icon =
                    when (uiState.songUIState.downloadState) {
                        DownloadState.STATE_NOT_DOWNLOADED -> SonoraIcons.DownloadForOfflineOutlined
                        DownloadState.STATE_DOWNLOADING -> SonoraIcons.Downloading
                        DownloadState.STATE_DOWNLOADED -> SonoraIcons.DownloadForOffline
                        DownloadState.STATE_PREPARING -> SonoraIcons.Downloading
                        else -> SonoraIcons.DownloadForOfflineOutlined
                    },
                // The symbol is neutral, so the downloaded state names its own colour.
                iconColor =
                    if (uiState.songUIState.downloadState == DownloadState.STATE_DOWNLOADED) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Unspecified
                    },
                text =
                    when (uiState.songUIState.downloadState) {
                        DownloadState.STATE_NOT_DOWNLOADED -> Res.string.download
                        // Named for what a tap does, not for the state the icon already shows.
                        DownloadState.STATE_DOWNLOADING -> Res.string.cancel_download
                        DownloadState.STATE_DOWNLOADED -> Res.string.remove_download
                        DownloadState.STATE_PREPARING -> Res.string.cancel_download
                        else -> Res.string.download
                    },
            ) {
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.Download)
            }
            // A song from the phone's own files is already one.
            if (viewModel.canSaveToDevice && !uiState.songUIState.videoId.startsWith("content:")) {
                ActionButton(
                    icon = SonoraIcons.FileAudio,
                    text = Res.string.save_to_device,
                ) {
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.SaveToDevice)
                    sheet.close()
                }
            }
            ActionButton(
                icon = SonoraIcons.PlaylistAdd,
                text = Res.string.add_to_a_playlist,
            ) {
                viewModel.resetPlaylists()
                addToAPlaylist = true
            }
            // Left out for the playing song, which has no place to be queued behind itself.
            if (!isCurrentSong) {
                ActionButton(
                    icon = SonoraIcons.PlayArrow,
                    text = Res.string.play_next,
                ) {
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.PlayNext)
                    sheet.close()
                }
                ActionButton(
                    icon = SonoraIcons.QueueMusic,
                    text = Res.string.add_to_queue,
                ) {
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToQueue)
                    sheet.close()
                }
            }
            // Hidden rather than disabled when the item carried no artist or album, which
            // search suggestions often do: a row that cannot do anything is noise.
            val artists = uiState.songUIState.listArtists
            val onlyArtistId = artists.singleOrNull()?.id?.takeIf { it.isNotBlank() }
            if (artists.isNotEmpty()) {
                ActionButton(
                    icon = SonoraIcons.PeopleAlt,
                    text = if (onlyArtistId != null) Res.string.go_to_artist else Res.string.artists,
                ) {
                    // A picker with one row is a wasted tap.
                    if (onlyArtistId != null) {
                        onNavigateToOtherScreen()
                        navController.navigate(ArtistDestination(onlyArtistId))
                    } else {
                        artist = true
                    }
                }
            }
            if (uiState.songUIState.album != null) {
                ActionButton(
                    icon = SonoraIcons.Album,
                    // An action label, not the album's name: a single usually shares its
                    // title with the song, so the bare name read as a second copy of it.
                    text = Res.string.go_to_album,
                ) {
                    uiState.songUIState.album?.id?.let { id ->
                        onNavigateToOtherScreen()
                        navController.navigate(AlbumDestination(browseId = id))
                    }
                }
            }
            ActionButton(
                icon = SonoraIcons.Sensors,
                text = Res.string.start_radio,
            ) {
                viewModel.onUIEvent(
                    NowPlayingBottomSheetUIEvent.StartRadio(
                        videoId = uiState.songUIState.videoId,
                        name = "\"${uiState.songUIState.title}\" $radioWord",
                    ),
                )
                sheet.close()
            }
            // Song actions above, player tools below as one row, which keeps the sheet short.
            SheetDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                if (changeMainLyricsProviderEnable) {
                    ToolButton(icon = SonoraIcons.Lyrics, label = stringResource(Res.string.lyrics)) {
                        mainLyricsProvider = true
                    }
                }
                if (setSleepTimerEnable) {
                    val sleepTimerState = uiState.sleepTimer
                    // timeRemaining > 0 is a countdown, -1 is end of song, 0 is off
                    val isEndOfSong = sleepTimerState.timeRemaining == -1
                    val isRunning = sleepTimerState.timeRemaining > 0 || isEndOfSong
                    ToolButton(
                        icon = SonoraIcons.AccessAlarm,
                        label =
                            when {
                                isEndOfSong -> stringResource(Res.string.sleep_timer_end_short)
                                isRunning -> stringResource(Res.string.sleep_timer_short, sleepTimerState.timeRemaining.toString())
                                else -> stringResource(Res.string.menu_timer)
                            },
                        tint = if (isRunning) MaterialTheme.colorScheme.primary else null,
                    ) {
                        if (isRunning) sleepTimerWarning = true else sleepTimer = true
                    }
                    ToolButton(
                        icon = SonoraIcons.Speed,
                        label = stringResource(Res.string.menu_speed),
                        enable = crossfadeEnabled != DataStoreManager.TRUE,
                    ) {
                        changePlaybackSpeedPitch = true
                    }
                    if (getPlatform() != Platform.Desktop) {
                        ToolButton(icon = SonoraIcons.Tune, label = stringResource(Res.string.menu_equalizer)) {
                            equalizerLauncher.launch()
                        }
                    }
                }
                ToolButton(icon = SonoraIcons.Share, label = stringResource(Res.string.share)) {
                    viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.Share)
                }
            }
        }
    }
}

/** A row of a menu sheet: an icon and the name of what a tap does. */
@Composable
fun ActionButton(
    icon: ImageVector,
    text: StringResource?,
    textString: String? = null,
    iconColor: Color = Color.Unspecified,
    enable: Boolean = true,
    onClick: () -> Unit,
) {
    SheetRow(
        title = if (text != null) stringResource(text) else textString ?: "",
        onClick = onClick,
        icon = icon,
        iconTint = iconColor.takeIf { it != Color.Unspecified },
        enabled = enable,
    )
}

/** A round 48dp tool with a short label under it, for the row at the foot of the song menu. */
@Composable
private fun ToolButton(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    enable: Boolean = true,
    onClick: () -> Unit,
) {
    val c = rememberSurfaceDarkColors()
    val color = if (!enable) c.disabled else tint ?: c.content
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier
                .width(68.dp)
                .clip(SonoraShapes.Container)
                .then(if (enable) Modifier.clickable { onClick() } else Modifier)
                .padding(vertical = 6.dp),
    ) {
        Box(
            modifier = Modifier.size(48.dp).quietButtonSurface(),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        }
        Text(
            text = label,
            style = typo().labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/** The Like row of a menu sheet. It keeps its own state from [defaultChecked] on. */
@Composable
fun CheckBoxActionButton(
    defaultChecked: Boolean,
    isHeartIcon: Boolean,
    onChangeListener: (checked: Boolean) -> Unit,
) {
    var stateChecked by remember { mutableStateOf(defaultChecked) }
    SheetRow(
        title =
            if (stateChecked) {
                stringResource(Res.string.liked)
            } else {
                stringResource(Res.string.like)
            },
        onClick = {
            stateChecked = !stateChecked
            onChangeListener(stateChecked)
        },
        leading = {
            // HeartCheckBox insets its glyph by 4dp, so a 32dp heart centred on a 24dp slot draws
            // the same 24dp glyph as the icon of every other row. The 2dp makes up for the
            // narrower gap a row leaves after a picture.
            Box(Modifier.padding(end = 2.dp).size(24.dp), contentAlignment = Alignment.Center) {
                if (isHeartIcon) {
                    Box(Modifier.requiredSize(32.dp)) {
                        HeartCheckBox(checked = stateChecked, size = 32)
                    }
                } else {
                    Crossfade(stateChecked) {
                        Icon(
                            imageVector = if (it) SonoraIcons.CheckCircle else SonoraIcons.AddCircleOutline,
                            contentDescription = null,
                            tint = rememberSurfaceDarkColors().content,
                        )
                    }
                }
            }
        },
    )
}

@Composable
fun HeartCheckBox(
    size: Int = 24,
    checked: Boolean,
    tint: Color = rememberSurfaceDarkColors().content,
    onStateChange: (() -> Unit)? = null,
) {
    val label = stringResource(Res.string.like)
    Box(
        modifier =
            Modifier
                .size(size.dp)
                .clip(CircleShape)
                .then(
                    // With no callback the heart is a picture inside a row that carries the label
                    // and takes the tap, so it is not a control of its own.
                    if (onStateChange != null) {
                        Modifier
                            .toggleable(value = checked, role = Role.Switch) { onStateChange() }
                            .semantics { contentDescription = label }
                    } else {
                        Modifier
                    },
                ),
    ) {
        Crossfade(targetState = checked, modifier = Modifier.fillMaxSize()) {
            if (it) {
                Image(
                    imageVector = SonoraIcons.Favorite,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    colorFilter = ColorFilter.tint(SonoraColors.Liked),
                )
            } else {
                Image(
                    imageVector = SonoraIcons.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    colorFilter = ColorFilter.tint(tint),
                )
            }
        }
    }
}

@ExperimentalMaterial3Api
@Composable
fun PlaybackSpeedPitchBottomSheet(
    onDismiss: () -> Unit,
    playbackSpeed: Float,
    pitch: Int,
    onSet: (playbackSpeed: Float, pitch: Int) -> Unit,
) {
    SonoraSheet(onDismiss = onDismiss, title = stringResource(Res.string.playback_speed_pitch)) {
        StepperRow(
            icon = SonoraIcons.Speed,
            label = stringResource(Res.string.playback_speed),
            value = "x${String.format("%.1f", playbackSpeed)}",
            decreaseLabel = stringResource(Res.string.playback_speed_decrease),
            increaseLabel = stringResource(Res.string.playback_speed_increase),
            onDecrease = {
                val newSpeed = (kotlin.math.floor((playbackSpeed - 0.1f) * 10f) / 10f).coerceIn(0.2f, 2f)
                onSet(newSpeed, pitch)
            },
            onIncrease = {
                val newSpeed = (kotlin.math.floor((playbackSpeed + 0.1f) * 10f) / 10f).coerceIn(0.2f, 2f)
                onSet(newSpeed, pitch)
            },
        )
        // No pitch row on desktop, where the player cannot change pitch apart from speed.
        if (getPlatform() != Platform.Desktop) {
            StepperRow(
                icon = SonoraIcons.Tune,
                label = stringResource(Res.string.pitch),
                value = "$pitch",
                decreaseLabel = stringResource(Res.string.playback_pitch_decrease),
                increaseLabel = stringResource(Res.string.playback_pitch_increase),
                onDecrease = { onSet(playbackSpeed, (pitch - 1).coerceIn(-12, 12)) },
                onIncrease = { onSet(playbackSpeed, (pitch + 1).coerceIn(-12, 12)) },
            )
        }
    }
}

/** A value on a sheet with a button on each side of it that moves it one step. */
@Composable
private fun StepperRow(
    icon: ImageVector,
    label: String,
    value: String,
    decreaseLabel: String,
    increaseLabel: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    val colors = rememberSurfaceDarkColors()
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = SheetPadding, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.content, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = typo().labelMedium,
            color = colors.content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        PlainIconButton(onClick = onDecrease, contentDescription = decreaseLabel) {
            Icon(SonoraIcons.Remove, contentDescription = null, tint = colors.content)
        }
        Text(
            text = value,
            style = typo().titleMedium,
            color = colors.content,
            modifier = Modifier.widthIn(min = 60.dp),
            textAlign = TextAlign.Center,
        )
        PlainIconButton(onClick = onIncrease, contentDescription = increaseLabel) {
            Icon(SonoraIcons.Add, contentDescription = null, tint = colors.content)
        }
    }
}

/** One choice of the sleep timer sheet: a filled tile, tinted with the accent when [selected]. */
@Composable
private fun SleepChoiceTile(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = rememberSurfaceDarkColors()
    Box(
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .clip(SonoraShapes.Container)
                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else colors.content.copy(alpha = 0.08f))
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = typo().bodySmall,
            color = if (selected) MaterialTheme.colorScheme.primary else colors.subtitle,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

/**
 * Picks when the music stops: after some minutes, typed or one of the presets, or at the end of
 * the song, which [onSetTimer] is told with [END_OF_SONG_SENTINEL].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerBottomSheet(
    onDismiss: () -> Unit,
    onSetTimer: (minutes: Int) -> Unit,
) {
    // -1 = nothing selected, Int.MAX_VALUE = End of Song, else = minutes
    var selectedPreset by rememberSaveable { mutableIntStateOf(-1) }
    var showCustomInput by rememberSaveable { mutableStateOf(false) }
    var customMinutes by rememberSaveable { mutableStateOf("") }

    data class Preset(
        val label: String,
        val minutes: Int,
    )

    val presets =
        listOf(
            Preset("5 min", 5),
            Preset("10 min", 10),
            Preset("15 min", 15),
            Preset("30 min", 30),
            Preset("45 min", 45),
            Preset("1 hour", 60),
        )

    val isSetEnabled =
        when {
            selectedPreset == END_OF_SONG_SENTINEL -> true
            selectedPreset > 0 && !showCustomInput -> true
            showCustomInput && (customMinutes.toIntOrNull() ?: 0) > 0 -> true
            else -> false
        }

    SonoraSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.sleep_timer_off),
        mainButton =
            SheetButton(text = stringResource(Res.string.set), enabled = isSetEnabled) {
                val custom = customMinutes.toIntOrNull() ?: 0
                when {
                    selectedPreset == END_OF_SONG_SENTINEL -> onSetTimer(END_OF_SONG_SENTINEL)
                    showCustomInput -> if (custom > 0) onSetTimer(custom) else Unit
                    selectedPreset > 0 -> onSetTimer(selectedPreset)
                    else -> Unit
                }
            },
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = SheetPadding)) {
            Column(modifier = Modifier.fillMaxWidth().selectableGroup()) {
                presets.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { preset ->
                            SleepChoiceTile(
                                label = preset.label,
                                selected = selectedPreset == preset.minutes && !showCustomInput,
                                modifier = Modifier.weight(1f),
                            ) {
                                selectedPreset = preset.minutes
                                showCustomInput = false
                                customMinutes = ""
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SleepChoiceTile(
                        label = "End of song",
                        selected = selectedPreset == END_OF_SONG_SENTINEL && !showCustomInput,
                        modifier = Modifier.weight(1f),
                    ) {
                        selectedPreset = END_OF_SONG_SENTINEL
                        showCustomInput = false
                        customMinutes = ""
                    }
                    SleepChoiceTile(
                        label = "Custom",
                        selected = showCustomInput,
                        modifier = Modifier.weight(1f),
                    ) {
                        showCustomInput = true
                        selectedPreset = -1
                    }
                }
            }
            AnimatedVisibility(visible = showCustomInput) {
                SonoraTextField(
                    value = customMinutes,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 4) {
                            customMinutes = value
                        }
                    },
                    modifier = Modifier.padding(top = 12.dp),
                    label = stringResource(Res.string.sleep_minutes),
                    suffix = "min",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistModalBottomSheet(
    isBottomSheetVisible: Boolean,
    listLocalPlaylist: List<LocalPlaylistEntity>,
    listYouTubePlaylist: List<PlaylistsResult>,
    videoId: String? = null,
    onClick: (LocalPlaylistEntity) -> Unit,
    onYTPlaylistClick: (PlaylistsResult) -> Unit,
    onDismiss: () -> Unit,
    onCreatePlaylist: ((String) -> Unit)? = null,
) {
    if (isBottomSheetVisible) {
        SonoraSheet(
            onDismiss = onDismiss,
            // The keyboard pushes a long list up, and the sheet must stop under the status bar.
            modifier = Modifier.statusBarsPadding(),
            title = stringResource(Res.string.add_to_a_playlist),
            scrolls = false,
        ) { sheet ->
            var isYouTubePlaylistClicked by remember { mutableStateOf(false) }
            var tabPickedByUser by remember { mutableStateOf(false) }
            // Both lists load after the sheet opens. Until the user picks a tab, show
            // YouTube playlists when there is nothing local to add to.
            LaunchedEffect(listLocalPlaylist.isEmpty(), listYouTubePlaylist.isEmpty()) {
                if (!tabPickedByUser) {
                    isYouTubePlaylistClicked = listLocalPlaylist.isEmpty() && listYouTubePlaylist.isNotEmpty()
                }
            }
            if (listYouTubePlaylist.isNotEmpty()) {
                SwitchBar(
                    choices =
                        listOf(
                            Choice(false, stringResource(Res.string.your_playlists)),
                            Choice(true, stringResource(Res.string.your_youtube_playlists)),
                        ),
                    selected = isYouTubePlaylistClicked,
                    onSelect = {
                        tabPickedByUser = true
                        isYouTubePlaylistClicked = it
                    },
                    modifier = Modifier.padding(horizontal = SheetPadding).padding(bottom = 8.dp),
                )
            }

            if (onCreatePlaylist != null && !isYouTubePlaylistClicked) {
                NewPlaylistRow(
                    onCreate = { title ->
                        onCreatePlaylist(title)
                        sheet.close()
                    },
                )
            }

            val localEmpty = listLocalPlaylist.isEmpty() && !isYouTubePlaylistClicked
            val youTubeEmpty = listYouTubePlaylist.isEmpty() && isYouTubePlaylistClicked
            if (localEmpty || youTubeEmpty) {
                // The New playlist row already offers the way out of an empty local list.
                if (!(localEmpty && onCreatePlaylist != null)) {
                    SheetText(stringResource(Res.string.no_playlist_found))
                }
            } else {
                Crossfade(isYouTubePlaylistClicked) { clicked ->
                    if (clicked) {
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            items(listYouTubePlaylist) { playlist ->
                                SheetRow(
                                    title = playlist.title,
                                    icon = SonoraIcons.PlaylistAdd,
                                    onClick = {
                                        onYTPlaylistClick(playlist)
                                        sheet.close()
                                    },
                                )
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            items(listLocalPlaylist) { playlist ->
                                val alreadyIn = playlist.tracks?.contains(videoId) == true
                                SheetRow(
                                    title = playlist.title,
                                    icon = if (alreadyIn) SonoraIcons.Done else SonoraIcons.PlaylistAdd,
                                    enabled = !alreadyIn,
                                    onClick = {
                                        onClick(playlist)
                                        sheet.close()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewPlaylistRow(onCreate: (String) -> Unit) {
    var editing by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    if (!editing) {
        SheetRow(
            title = stringResource(Res.string.new_playlist),
            icon = SonoraIcons.Add,
            onClick = { editing = true },
        )
    } else {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = SheetPadding, vertical = 6.dp),
        ) {
            SonoraTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                label = stringResource(Res.string.playlist_name),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (title.isNotBlank()) onCreate(title) }),
            )
            Spacer(modifier = Modifier.width(8.dp))
            MainButton(
                text = stringResource(Res.string.create),
                onClick = { onCreate(title) },
                enabled = title.isNotBlank(),
                size = SonoraButtonSize.Card,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistModalBottomSheet(
    isBottomSheetVisible: Boolean,
    artists: List<Artist>,
    navController: NavController,
    onNavigateToOtherScreen: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (isBottomSheetVisible) {
        SonoraSheet(
            onDismiss = onDismiss,
            title = stringResource(Res.string.artists),
            scrolls = false,
        ) {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(artists) { artist ->
                    SheetRow(
                        title = artist.name,
                        icon = SonoraIcons.PeopleAlt,
                        onClick = {
                            val id = artist.id
                            if (!id.isNullOrBlank()) {
                                onNavigateToOtherScreen()
                                navController.navigate(ArtistDestination(id))
                            }
                        },
                    )
                }
            }
        }
    }
}

/** Types a new title for a playlist. [onSave] runs once the sheet has closed. */
@Composable
private fun EditTitleSheet(
    current: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var newTitle by remember { mutableStateOf(current) }
    SonoraSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.edit_title),
        mainButton =
            SheetButton(text = stringResource(Res.string.save), enabled = newTitle.isNotBlank()) {
                onSave(newTitle)
            },
    ) {
        SonoraTextField(
            value = newTitle,
            onValueChange = { newTitle = it },
            modifier = Modifier.padding(horizontal = SheetPadding),
            label = stringResource(Res.string.title),
            singleLine = false,
        )
    }
}

@Composable
@ExperimentalMaterial3Api
fun PlaylistBottomSheet(
    onDismiss: () -> Unit,
    playlistId: String,
    playlistName: String,
    isYourYouTubePlaylist: Boolean,
    onEditTitle: (newTitle: String) -> Unit = {},
    onSaveToLocal: () -> Unit,
    onAddToQueue: (() -> Unit)? = null,
    localPlaylistRepository: LocalPlaylistRepository = koinInject(),
) {
    var isSavedToLocal by remember { mutableStateOf(false) }
    var showEditTitle by remember { mutableStateOf(false) }

    LaunchedEffect(true) {
        localPlaylistRepository.getAllLocalPlaylists().collect {
            isSavedToLocal = it.any { playlist -> playlist.youtubePlaylistId == playlistId }
        }
    }

    // The title sheet replaces the menu rather than stacking on it.
    if (showEditTitle) {
        EditTitleSheet(
            current = playlistName,
            onDismiss = { showEditTitle = false },
            onSave = { newTitle ->
                onEditTitle(newTitle)
                onDismiss()
            },
        )
    } else {
        SonoraSheet(onDismiss = onDismiss, title = playlistName.takeIf { it.isNotBlank() }) { sheet ->
            if (onAddToQueue != null) {
                ActionButton(
                    icon = SonoraIcons.QueueMusic,
                    text = Res.string.add_to_queue,
                ) {
                    onAddToQueue()
                    sheet.close()
                }
            }
            if (isYourYouTubePlaylist) {
                ActionButton(icon = SonoraIcons.Edit, text = Res.string.edit_title) {
                    showEditTitle = true
                }
                ActionButton(
                    icon =
                        if (isSavedToLocal) {
                            SonoraIcons.SyncDisabled
                        } else {
                            SonoraIcons.Sync
                        },
                    text =
                        if (isSavedToLocal) {
                            Res.string.saved_to_local_playlist
                        } else {
                            Res.string.save_to_local_playlist
                        },
                    enable = !isSavedToLocal,
                ) {
                    onSaveToLocal.invoke()
                    sheet.close()
                }
            }
            val shareTitle = stringResource(Res.string.share)
            ActionButton(icon = SonoraIcons.Share, text = Res.string.share) {
                // An album is given by its page, which a playlist link does not open.
                val url =
                    if (playlistId.startsWith("MPREb")) {
                        "https://music.youtube.com/browse/$playlistId"
                    } else {
                        "https://music.youtube.com/playlist?list=${playlistId.replaceFirst("VL", "")}"
                    }
                shareUrl(shareTitle, url)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalPlaylistBottomSheet(
    isBottomSheetVisible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    ytPlaylistId: String? = null,
    onEditTitle: (newTitle: String) -> Unit,
    onEditThumbnail: (newThumbnailUri: String) -> Unit,
    onAddToQueue: () -> Unit,
    onSync: () -> Unit,
    onUpdatePlaylist: () -> Unit,
    onDelete: () -> Unit,
) {
    var showEditTitle by remember { mutableStateOf(false) }
    val resultLauncher =
        photoPickerResult {
            it?.let { onEditThumbnail(it) }
        }
    // The title sheet replaces the menu rather than stacking on it.
    if (showEditTitle) {
        EditTitleSheet(
            current = title,
            onDismiss = { showEditTitle = false },
            onSave = { newTitle ->
                onEditTitle(newTitle)
                onDismiss()
            },
        )
    } else if (isBottomSheetVisible) {
        SonoraSheet(onDismiss = onDismiss, title = title.takeIf { it.isNotBlank() }) { sheet ->
            ActionButton(icon = SonoraIcons.Edit, text = Res.string.edit_title) {
                showEditTitle = true
            }
            ActionButton(icon = SonoraIcons.AddPhotoAlternate, text = Res.string.edit_thumbnail) {
                resultLauncher.launch()
            }
            ActionButton(icon = SonoraIcons.QueueMusic, text = Res.string.add_to_queue) {
                onAddToQueue()
            }
            ActionButton(
                icon =
                    if (ytPlaylistId != null) {
                        SonoraIcons.SyncDisabled
                    } else {
                        SonoraIcons.Sync
                    },
                text =
                    if (ytPlaylistId != null) {
                        Res.string.synced
                    } else {
                        Res.string.sync
                    },
            ) {
                onSync()
            }
            ActionButton(
                icon = SonoraIcons.Update,
                text = Res.string.update_playlist,
                enable = (ytPlaylistId != null),
            ) {
                onUpdatePlaylist()
            }
            ActionButton(icon = SonoraIcons.Delete, text = Res.string.delete_playlist) {
                onDelete()
                sheet.close()
            }
            val shareTitle = stringResource(Res.string.share_url)
            ActionButton(
                icon = SonoraIcons.Share,
                text = if (ytPlaylistId != null) Res.string.share else Res.string.sync_first,
                enable = (ytPlaylistId != null),
            ) {
                val url = "https://music.youtube.com/playlist?list=${ytPlaylistId?.replaceFirst("VL", "")}"
                shareUrl(shareTitle, url)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortPlaylistBottomSheet(
    selectedState: FilterState,
    onDismiss: () -> Unit,
    onSortChanged: (FilterState) -> Unit,
) {
    val filterOptions =
        listOf(
            FilterState.CustomOrder,
            FilterState.NewerFirst,
            FilterState.OlderFirst,
            FilterState.Title,
        )
    PickerSheet(
        title = stringResource(Res.string.sort_by),
        options = filterOptions.map { PickerOption(it, stringResource(it.displayNameRes())) },
        selected = selectedState,
        onSelect = onSortChanged,
        onDismiss = onDismiss,
    )
}

/** Takes a cookie or a token typed by hand. Nothing typed here is logged or shown anywhere else. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevLogInBottomSheet(
    onDismiss: () -> Unit,
    type: DevLogInType,
    onDone: (String) -> Unit,
) {
    var value by rememberSaveable { mutableStateOf("") }
    val processing = stringResource(Res.string.processing)

    SonoraSheet(
        onDismiss = onDismiss,
        title = stringResource(type.titleRes),
        mainButton =
            SheetButton(text = stringResource(Res.string.set), enabled = value.isNotBlank()) {
                AppSnackbar.show(AppSnackbarMessage(processing))
                onDone(value)
            },
    ) {
        SonoraTextField(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier.padding(horizontal = SheetPadding),
        )
    }
}

/** Lists the cookies of a sign-in page so that one can be copied. They are never logged. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevCookieLogInBottomSheet(
    onDismiss: () -> Unit,
    type: DevLogInType,
    cookies: List<Pair<String, String?>>,
) {
    val colors = rememberSurfaceDarkColors()
    val copied = stringResource(Res.string.copied_to_clipboard)
    val copyLabel = stringResource(Res.string.dev_cookie_copy)

    SonoraSheet(onDismiss = onDismiss, title = stringResource(Res.string.list_all_cookies_of_this_page)) {
        cookies.forEach { cookie ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(start = SheetPadding, end = 4.dp, top = 4.dp, bottom = 4.dp),
            ) {
                Text(text = cookie.first, style = typo().labelMedium, color = colors.content, modifier = Modifier.weight(1f))
                SelectionContainer(modifier = Modifier.weight(2f)) {
                    Text(text = cookie.second ?: "", style = typo().bodyMedium, color = colors.subtitle)
                }
                PlainIconButton(
                    onClick = {
                        copyToClipboard(cookie.first, cookie.second ?: "")
                        AppSnackbar.show(AppSnackbarMessage(copied))
                    },
                    contentDescription = copyLabel,
                ) {
                    Icon(imageVector = SonoraIcons.ContentCopy, contentDescription = null, tint = colors.content)
                }
            }
        }
    }
}

sealed class DevLogInType {
    data object Spotify : DevLogInType()

    data object YouTube : DevLogInType()

    data object Discord : DevLogInType()

    val titleRes: StringResource
        get() =
            when (this) {
                is Spotify -> Res.string.your_sp_dc_param_of_spotify_cookie
                is YouTube -> Res.string.your_youtube_cookie
                is Discord -> Res.string.your_discord_token
            }

}

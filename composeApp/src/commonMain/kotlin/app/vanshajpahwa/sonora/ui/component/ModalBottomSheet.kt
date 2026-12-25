package app.vanshajpahwa.sonora.ui.component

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
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import app.vanshajpahwa.sonora.resources.playlist_name
import app.vanshajpahwa.sonora.resources.create
import app.vanshajpahwa.sonora.resources.new_playlist
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.layout.imePadding
import androidx.compose.animation.AnimatedVisibility
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheetDefaults
import app.vanshajpahwa.sonora.ui.component.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import app.vanshajpahwa.sonora.ui.component.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import app.vanshajpahwa.sonora.ui.component.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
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
import app.vanshajpahwa.sonora.extension.greyScale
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
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Speed
import app.vanshajpahwa.sonora.ui.icon.Sync
import app.vanshajpahwa.sonora.ui.icon.SyncDisabled
import app.vanshajpahwa.sonora.ui.icon.Tune
import app.vanshajpahwa.sonora.expect.ui.openEqResult
import app.vanshajpahwa.sonora.resources.open_system_equalizer
import app.vanshajpahwa.sonora.ui.icon.Update
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.LocalPlaylistDestination
import app.vanshajpahwa.sonora.ui.theme.seed
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.NowPlayingBottomSheetUIEvent
import app.vanshajpahwa.sonora.viewModel.NowPlayingBottomSheetViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import multiplatform.network.cmptoast.ToastGravity
import multiplatform.network.cmptoast.showToast
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.add_to_a_playlist
import app.vanshajpahwa.sonora.resources.cancel_download
import app.vanshajpahwa.sonora.resources.remove_download
import app.vanshajpahwa.sonora.resources.add_to_queue
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.go_to_album
import app.vanshajpahwa.sonora.resources.go_to_artist
import app.vanshajpahwa.sonora.resources.baseline_downloaded
import app.vanshajpahwa.sonora.resources.better_lyrics
import app.vanshajpahwa.sonora.resources.bitrate
import app.vanshajpahwa.sonora.resources.bpm
import app.vanshajpahwa.sonora.resources.can_not_be_empty
import app.vanshajpahwa.sonora.resources.cancel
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
import app.vanshajpahwa.sonora.resources.no_album
import app.vanshajpahwa.sonora.resources.no_playlist_found
import app.vanshajpahwa.sonora.resources.now_playing
import app.vanshajpahwa.sonora.resources.now_playing_upper
import app.vanshajpahwa.sonora.resources.ok
import app.vanshajpahwa.sonora.resources.pitch
import app.vanshajpahwa.sonora.resources.play_next
import app.vanshajpahwa.sonora.resources.playback_pitch_decrease
import app.vanshajpahwa.sonora.resources.playback_pitch_increase
import app.vanshajpahwa.sonora.resources.playback_speed
import app.vanshajpahwa.sonora.resources.playback_speed_decrease
import app.vanshajpahwa.sonora.resources.playback_speed_increase
import app.vanshajpahwa.sonora.resources.playback_speed_pitch
import app.vanshajpahwa.sonora.resources.playback_speed_pitch_disabled
import app.vanshajpahwa.sonora.resources.playlist_name_cannot_be_empty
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
import app.vanshajpahwa.sonora.resources.sleep_timer
import app.vanshajpahwa.sonora.resources.sleep_timer_end_of_song
import app.vanshajpahwa.sonora.resources.sleep_timer_off
import app.vanshajpahwa.sonora.resources.sleep_timer_set_error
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
import app.vanshajpahwa.sonora.resources.yes
import app.vanshajpahwa.sonora.resources.your_discord_token
import app.vanshajpahwa.sonora.resources.your_playlists
import app.vanshajpahwa.sonora.resources.your_sp_dc_param_of_spotify_cookie
import app.vanshajpahwa.sonora.resources.your_youtube_cookie
import app.vanshajpahwa.sonora.resources.your_youtube_playlists
import app.vanshajpahwa.sonora.resources.youtube_transcript
import app.vanshajpahwa.sonora.resources.youtube_url

// ─────────────────────────────────────────────────────────────────────────────
// Sentinel value used by SleepTimerBottomSheet to signal "end of current song"
// Handle this in NowPlayingBottomSheetViewModel / SharedViewModel:
//   if (minutes == END_OF_SONG_SENTINEL) → stop after current track finishes
// ─────────────────────────────────────────────────────────────────────────────
const val END_OF_SONG_SENTINEL = Int.MAX_VALUE

@ExperimentalMaterial3Api
@Composable
fun InfoPlayerBottomSheet(
    onDismiss: () -> Unit,
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val coroutineScope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    val windowInsets = WindowInsets.systemBars
    val scrollState = rememberScrollState()
    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )

    val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val songEntity by sharedViewModel.nowPlayingState.map { it?.songEntity }.collectAsState(null)
    val format by sharedViewModel.format.collectAsState(null)
    val downloadProgress by sharedViewModel.downloadFileProgress.collectAsStateWithLifecycle()

    if (downloadProgress != DownloadProgress.INIT) {
        Box(modifier = Modifier.fillMaxSize()) {
            BasicAlertDialog(
                onDismissRequest = { },
                modifier = Modifier.wrapContentSize(),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = rememberSurfaceDarkColors().container,
                    tonalElevation = AlertDialogDefaults.TonalElevation,
                    shadowElevation = 1.dp,
                ) {
                    Column(
                        Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 20.dp,
                        ),
                    ) {
                        Text(
                            stringResource(Res.string.downloading),
                            style = typo().headlineMedium,
                        )
                        Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (!downloadProgress.isDone && !downloadProgress.isError) {
                                SonoraSpinner()
                                Spacer(Modifier.size(15.dp))
                            }
                            Crossfade(downloadProgress) {
                                if (it.isMerging) {
                                    Text(
                                        text = stringResource(Res.string.merging_audio_and_video),
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        style = typo().bodyMedium,
                                    )
                                } else if (it.isError) {
                                    Column {
                                        Text(
                                            text = stringResource(Res.string.error_occurred),
                                            modifier = Modifier.padding(vertical = 5.dp),
                                            style = typo().bodyMedium,
                                        )
                                        Text(
                                            text = downloadProgress.errorMessage,
                                            modifier = Modifier.padding(bottom = 5.dp),
                                            maxLines = 2,
                                            style = typo().bodyMedium,
                                        )
                                    }
                                } else if (it.isDone) {
                                    Text(
                                        text =
                                            stringResource(Res.string.downloaded) +
                                                stringResource(Res.string.to_download_folder)
                                                    .replace("\"", ""),
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        style = typo().bodyMedium,
                                    )
                                } else {
                                    Column {
                                        if (it.audioDownloadProgress != 0f) {
                                            Text(
                                                text =
                                                    stringResource(
                                                        Res.string.downloading_audio,
                                                        (downloadProgress.audioDownloadProgress * 100).toString() + "%",
                                                    ),
                                                modifier = Modifier.padding(vertical = 5.dp),
                                                style = typo().bodyMedium,
                                            )
                                        }
                                        if (it.videoDownloadProgress != 0f) {
                                            Text(
                                                text =
                                                    stringResource(
                                                        Res.string.downloading_video,
                                                        (downloadProgress.videoDownloadProgress * 100).toString() + "%",
                                                    ),
                                                modifier = Modifier.padding(vertical = 5.dp),
                                                style = typo().bodyMedium,
                                            )
                                        }
                                        if (downloadProgress.downloadSpeed != 0) {
                                            Text(
                                                text =
                                                    stringResource(
                                                        Res.string.download_speed,
                                                        downloadProgress.downloadSpeed.toString() + " kb/s",
                                                    ),
                                                modifier = Modifier.padding(vertical = 5.dp),
                                                style = typo().bodyMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Crossfade(downloadProgress) {
                            if (it.isError) {
                                Column {
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(onClick = {
                                        sharedViewModel.downloadFileDone()
                                    }) { Text(stringResource(Res.string.ok)) }
                                }
                            }
                            if (it.isDone) {
                                Column {
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(onClick = {
                                        sharedViewModel.downloadFileDone()
                                    }) { Text(stringResource(Res.string.ok)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        containerColor = rememberSurfaceDarkColors().container,
        contentColor = Color.Transparent,
        dragHandle = {},
        scrimColor = Color.Black.copy(alpha = .5f),
        sheetState = sheetState,
        modifier = Modifier.fillMaxHeight(),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        shape = RectangleShape,
    ) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            shape = RectangleShape,
            colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().container),
        ) {
            Column(
                modifier =
                    Modifier
                        .verticalScroll(scrollState)
                        .padding(
                            top =
                                with(localDensity) {
                                    windowInsets.getTop(localDensity).toDp()
                                },
                        ),
            ) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    colors =
                        TopAppBarDefaults.topAppBarColors().copy(
                            containerColor = Color.Transparent,
                        ),
                    title = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = stringResource(Res.string.now_playing_upper),
                                style = typo().bodyMedium,
                                color = rememberSurfaceDarkColors().content,
                            )
                            Text(
                                text = screenDataState.nowPlayingTitle,
                                style = typo().labelMedium,
                                color = rememberSurfaceDarkColors().content,
                                textAlign = TextAlign.Center,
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
                    navigationIcon = {
                        IconButton(onClick = {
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
                            modifier = Modifier.size(48.dp),
                        )
                    },
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.title),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = screenDataState.nowPlayingTitle,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .padding(horizontal = 10.dp)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.artists),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = screenDataState.artistName,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.album),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = songEntity?.albumName ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.itag),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.itag?.toString() ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.mime_type),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.mimeType ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.codec),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.codecs ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.bitrate),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.bitrate?.toString() ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.bpm),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.bpm?.toString() ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.key),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.musicKey ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.scale),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = format?.keyScale ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = stringResource(Res.string.plays),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text = screenDataState.songInfoData?.viewCount?.toCompactCount() ?: stringResource(Res.string.unknown),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.like),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
                Text(
                    text =
                        stringResource(
                            Res.string.like_and_dislike,
                            (screenDataState.songInfoData?.like ?: 0).toCompactCount(),
                            (screenDataState.songInfoData?.dislike ?: 0).toCompactCount(),
                        ),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable()
                            .padding(horizontal = 10.dp),
                    style = typo().bodyMedium,
                    textAlign = TextAlign.Center,
                )
                // Heading and body together, or neither. A label over the words "No description"
                // spends two rows saying there is nothing here.
                val songDescription = screenDataState.songInfoData?.description?.takeIf { it.isNotBlank() }
                if (songDescription != null) {
                    Text(
                        text = stringResource(Res.string.description),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        style = typo().labelMedium,
                        color = rememberSurfaceDarkColors().content,
                    )
                    Text(
                        text = songDescription,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(align = Alignment.CenterVertically)
                                .padding(horizontal = 10.dp),
                        style = typo().bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = stringResource(Res.string.youtube_url),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    style = typo().labelMedium,
                    color = rememberSurfaceDarkColors().content,
                )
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
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable(),
                    style = typo().bodyMedium,
                    textAlign = TextAlign.Center,
                )
                OutlinedButton(
                    enabled = screenDataState.bitmap != null,
                    onClick = {
                        sharedViewModel.downloadFile(
                            bitmap = screenDataState.bitmap ?: return@OutlinedButton,
                        )
                    },
                    modifier =
                        Modifier
                            .wrapContentSize()
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 10.dp),
                ) {
                    Text(text = stringResource(Res.string.download_this_song_video_file_to_your_device))
                }
                Spacer(modifier = Modifier.height(10.dp))

                EndOfModalBottomSheet()
            }
        }
    }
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

/** A pill button for the queue sheet and its row menu, coloured for their always-dark surface. */
@Composable
private fun QueueCapsule(
    label: String,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClickLabel: String? = null,
    onClick: () -> Unit,
) {
    val colors = rememberSurfaceDarkColors()
    val tint = if (enabled) colors.content else colors.disabled
    Row(
        modifier =
            Modifier
                .clip(SonoraShapes.Capsule)
                .background(colors.content.copy(alpha = 0.10f))
                .clickable(enabled = enabled, onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text = label, style = typo().bodySmall, color = tint, maxLines = 1)
    }
}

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
    // True while the row handle owns the drag, so the long-press drag on the same touch stands aside.
    val handleDrag = remember { booleanArrayOf(false) }
    var overscrollJob by remember { mutableStateOf<Job?>(null) }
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
    // The drag state and the gesture blocks below are created once, so they read the rows through
    // these rather than capturing the first list.
    val latestQueueRows by rememberUpdatedState(queueRows)
    val latestCurrentIndex by rememberUpdatedState(currentIndex)
    // The rows as they stood when the drag in hand began. A song ending mid drag moves the headings,
    // and the row the drag started on may then hold a different track, so such a drop is ignored.
    val rowsAtDragStart = remember { arrayOfNulls<List<Int>>(1) }
    val dragDropState =
        rememberDragDropState(lazyListState) { fromRow, toRow ->
            val rows = latestQueueRows
            if (rowsAtDragStart[0] === rows) {
                queueMoveFor(rows, fromRow, toRow, latestCurrentIndex)?.let { (from, to) ->
                    coroutineScope.launch {
                        musicServiceHandler.swap(from, to)
                    }
                }
            }
        }
    // Run straight after the drag state picks up the list row under the finger. That row can be a
    // heading, which must not be dragged, so anything that is not a track is put down again.
    val acceptDragStart: () -> Boolean = {
        val rows = latestQueueRows
        val row = dragDropState.currentIndexOfDraggedItem
        val isTrack = row != null && (rows.getOrNull(row) ?: -1) >= 0
        if (isTrack) {
            rowsAtDragStart[0] = rows
        } else {
            dragDropState.onDragInterrupted()
        }
        isTrack
    }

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
        scrimColor = Color.Black.copy(alpha = .5f),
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
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(60.dp)
                                .height(4.dp)
                                .clip(SonoraShapes.Capsule)
                                .background(rememberSurfaceDarkColors().handle),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                } else {
                    TopAppBar(
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        colors =
                            TopAppBarDefaults.topAppBarColors().copy(
                                containerColor = Color.Transparent,
                            ),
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
                        navigationIcon = {
                            IconButton(onClick = {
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
                    QueueCapsule(
                        label = stringResource(Res.string.save),
                        enabled = queue.isNotEmpty(),
                        icon = SonoraIcons.PlaylistAdd,
                        onClickLabel = stringResource(Res.string.save_queue_title),
                    ) { showSaveQueueSheet = true }
                    Spacer(Modifier.width(8.dp))
                    QueueCapsule(
                        label = stringResource(Res.string.clear),
                        enabled = queue.size > 1,
                    ) { sharedViewModel.clearUpcoming() }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    horizontalAlignment = Alignment.Start,
                    state = lazyListState,
                    modifier =
                        Modifier
                            .pointerInput(Unit) {
                                // The handle at the end of each row drags straight away. It claims
                                // the gesture in the Initial pass, before the list can turn it into
                                // a scroll.
                                val handleZone = 48.dp.toPx()
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    if (down.position.x < size.width - handleZone) return@awaitEachGesture
                                    dragDropState.onDragStart(down.position)
                                    if (!acceptDragStart()) return@awaitEachGesture
                                    down.consume()
                                    handleDrag[0] = true
                                    while (true) {
                                        val change =
                                            awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
                                                ?: break
                                        if (!change.pressed) break
                                        val delta = change.positionChange()
                                        change.consume()
                                        dragDropState.onDrag(delta)
                                        if (overscrollJob?.isActive != true) {
                                            dragDropState
                                                .checkForOverScroll()
                                                .takeIf { it != 0f }
                                                ?.let {
                                                    overscrollJob =
                                                        coroutineScope.launch {
                                                            dragDropState.state.animateScrollBy(
                                                                it * 1.3f,
                                                                tween(easing = FastOutLinearInEasing),
                                                            )
                                                        }
                                                }
                                        }
                                    }
                                    dragDropState.onDragInterrupted(true)
                                    overscrollJob?.cancel()
                                    handleDrag[0] = false
                                }
                            }.pointerInput(Unit) {
                                detectDragGesturesAfterLongPress(
                                    onDrag = { change, offset ->
                                        if (handleDrag[0]) return@detectDragGesturesAfterLongPress
                                        Logger.d("QueueBottomSheet", "onDrag $offset")
                                        change.consume()
                                        dragDropState.onDrag(offset = offset)

                                        if (overscrollJob?.isActive == true) {
                                            return@detectDragGesturesAfterLongPress
                                        }

                                        dragDropState
                                            .checkForOverScroll()
                                            .takeIf { it != 0f }
                                            ?.let {
                                                overscrollJob =
                                                    coroutineScope.launch {
                                                        dragDropState.state.animateScrollBy(
                                                            it * 1.3f,
                                                            tween(easing = FastOutLinearInEasing),
                                                        )
                                                    }
                                            }
                                            ?: run { overscrollJob?.cancel() }
                                    },
                                    onDragStart = { offset ->
                                        if (handleDrag[0]) return@detectDragGesturesAfterLongPress
                                        Logger.d("QueueBottomSheet", "onDragStart $offset")
                                        dragDropState.onDragStart(offset)
                                        acceptDragStart()
                                    },
                                    onDragEnd = {
                                        if (handleDrag[0]) return@detectDragGesturesAfterLongPress
                                        Logger.d("QueueBottomSheet", "onDragEnd")
                                        dragDropState.onDragInterrupted(true)
                                        overscrollJob?.cancel()
                                    },
                                    onDragCancel = {
                                        if (handleDrag[0]) return@detectDragGesturesAfterLongPress
                                        Logger.d("QueueBottomSheet", "onDragCancel")
                                        dragDropState.onDragInterrupted()
                                        overscrollJob?.cancel()
                                    },
                                )
                            },
                ) {
                    // The row index is the list's and is what the drag state works in. The track index
                    // is the player's and is what every action on a song takes. They differ by the
                    // heading rows above, so the two are kept apart by name throughout.
                    itemsIndexed(
                        queueRows,
                        key = { _, trackIndex ->
                            if (trackIndex >= 0) trackIndex.toString() + queue.getOrNull(trackIndex)?.videoId else "section$trackIndex"
                        },
                        contentType = { _, trackIndex -> if (trackIndex >= 0) 0 else trackIndex },
                    ) { rowIndex, trackIndex ->
                        val track = queue.getOrNull(trackIndex)
                        if (trackIndex == QUEUE_ROW_NOW_PLAYING) {
                            QueueSectionHeader(
                                title = stringResource(Res.string.queue_section_now_playing),
                                filled = !glassTheme,
                            )
                        } else if (trackIndex == QUEUE_ROW_NEXT_IN_QUEUE) {
                            QueueSectionHeader(
                                title = stringResource(Res.string.queue_next_in_queue),
                                filled = !glassTheme,
                            )
                        } else if (trackIndex == QUEUE_ROW_RADIO) {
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
                                Switch(
                                    checked = endlessQueueEnable,
                                    onCheckedChange = {
                                        coroutineScope.launch {
                                            dataStoreManager.setEndlessQueue(it)
                                        }
                                    },
                                )
                            }
                        } else if (track != null) {
                            DraggableItem(
                                dragDropState = dragDropState,
                                index = rowIndex,
                                modifier = Modifier,
                            ) { isDragging ->
                                val isCurrent = trackIndex == currentIndex
                                val rowFill = rememberSurfaceDarkColors().container
                                val dismissState =
                                    rememberSwipeToDismissBoxState(
                                        confirmValueChange = { value ->
                                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                                sharedViewModel.removeFromQueue(trackIndex)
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
    val modelBottomSheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }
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
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            GlassSheetCard(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                shape = SonoraShapes.SheetTop,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier =
                            Modifier
                                .width(60.dp)
                                .height(4.dp),
                        colors =
                            CardDefaults.cardColors().copy(
                                containerColor = rememberSurfaceDarkColors().handle,
                            ),
                        shape = SonoraShapes.Capsule,
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    if (track != null) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 65.dp)
                                    .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val thumb = track.thumbnails?.lastOrNull()?.url
                            AsyncImage(
                                model =
                                    ImageRequest
                                        .Builder(LocalPlatformContext.current)
                                        .data(thumb)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .diskCacheKey(thumb)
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
                            Spacer(modifier = Modifier.width(20.dp))
                            Column(
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = track.title,
                                    style = typo().labelMedium,
                                    color = rememberSurfaceDarkColors().content,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.titleMarquee(animationMode = MarqueeAnimationMode.Immediately),
                                )
                                Text(
                                    text = track.artists.toListName().connectArtists(),
                                    style = typo().bodyMedium,
                                    color = rememberSurfaceDarkColors().subtitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.titleMarquee(animationMode = MarqueeAnimationMode.Immediately),
                                )
                            }
                            // Like acts on the song the menu model holds, so it waits for that to be
                            // this row's song.
                            if (loaded != null) {
                                Spacer(modifier = Modifier.width(12.dp))
                                HeartCheckBox(checked = loaded.liked, size = 32) {
                                    radioViewModel.onUIEvent(NowPlayingBottomSheetUIEvent.ToggleLike)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            thickness = 1.dp,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    LazyColumn {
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
                                HorizontalDivider(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                    thickness = 1.dp,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(SonoraIcons.SwapVert, null, tint = rememberSurfaceDarkColors().content)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(Res.string.queue_move),
                                        style = typo().labelSmall,
                                        modifier = Modifier.weight(1f),
                                    )
                                    QueueCapsule(
                                        label = stringResource(Res.string.queue_move_up_short),
                                        enabled = canMoveUp,
                                        icon = SonoraIcons.KeyboardDoubleArrowUp,
                                        onClickLabel = stringResource(Res.string.move_up),
                                    ) {
                                        hideModalBottomSheet()
                                        coroutineScope.launch {
                                            musicServiceHandler.moveItemUp(index)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    QueueCapsule(
                                        label = stringResource(Res.string.queue_move_down_short),
                                        enabled = canMoveDown,
                                        icon = SonoraIcons.KeyboardDoubleArrowDown,
                                        onClickLabel = stringResource(Res.string.move_down),
                                    ) {
                                        hideModalBottomSheet()
                                        coroutineScope.launch {
                                            musicServiceHandler.moveItemDown(index)
                                        }
                                    }
                                }
                                return@items
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            when (action) {
                                                QueueItemAction.REMOVE -> {
                                                    hideModalBottomSheet()
                                                    musicServiceHandler.removeMediaItem(index)
                                                }

                                                QueueItemAction.PLAY_NEXT -> {
                                                    hideModalBottomSheet()
                                                    // Taking a row out from above the current song shifts it up one.
                                                    val target = if (index > currentIndex) currentIndex + 1 else currentIndex
                                                    coroutineScope.launch {
                                                        musicServiceHandler.swap(index, target)
                                                    }
                                                }

                                                QueueItemAction.ADD_TO_PLAYLIST -> {
                                                    hideModalBottomSheet()
                                                    track?.let { onAddToPlaylist?.invoke(it.toSongEntity()) }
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
                                                    hideModalBottomSheet()
                                                    track?.let {
                                                        radioViewModel.onUIEvent(
                                                            NowPlayingBottomSheetUIEvent.StartRadio(
                                                                videoId = it.videoId,
                                                                name = "\"${it.title}\" $radioWord",
                                                            ),
                                                        )
                                                    }
                                                }

                                                QueueItemAction.SHARE -> {
                                                    hideModalBottomSheet()
                                                    track?.let { shareUrl(shareTitle, "https://music.youtube.com/watch?v=${it.videoId}") }
                                                }

                                                QueueItemAction.MOVE -> {}
                                            }
                                        },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier =
                                        Modifier
                                            .padding(20.dp)
                                            .align(Alignment.CenterStart),
                                ) {
                                    Icon(
                                        imageVector =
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
                                        contentDescription = null,
                                        tint = rememberSurfaceDarkColors().content,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text =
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
                                        style = typo().labelSmall,
                                    )
                                }
                            }
                        }
                        item {
                            EndOfModalBottomSheet()
                        }
                    }
                }
            }
        }
    }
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
    dataStoreManager: DataStoreManager = koinInject<DataStoreManager>(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }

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
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            onDismissRequest = { sleepTimerWarning = false },
            confirmButton = {
                TextButton(onClick = {
                    sleepTimerWarning = false
                    viewModel.onUIEvent(
                        NowPlayingBottomSheetUIEvent.SetSleepTimer(
                            cancel = true,
                        ),
                    )
                }) {
                    Text(text = stringResource(Res.string.yes), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { sleepTimerWarning = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
            title = {
                Text(text = stringResource(Res.string.warning), style = typo().labelSmall)
            },
            text = {
                Text(text = stringResource(Res.string.sleep_timer_warning), style = typo().bodyMedium)
            },
        )
    }

    if (mainLyricsProvider) {
        var selected by remember {
            mutableIntStateOf(
                when (uiState.mainLyricsProvider) {
                    DataStoreManager.SONORA -> 0
                    DataStoreManager.LRCLIB -> 1
                    DataStoreManager.YOUTUBE -> 2
                    DataStoreManager.BETTER_LYRICS -> 3
                    else -> 0
                },
            )
        }

        AlertDialog(
            onDismissRequest = { mainLyricsProvider = false },
            containerColor = rememberSurfaceDarkColors().container,
            title = {
                Text(
                    text = stringResource(Res.string.main_lyrics_provider),
                    style = typo().titleMedium,
                )
            },
            text = {
                Column {
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxWidth()
                                .clickable { selected = 0 },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == 0, onClick = { selected = 0 })
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = stringResource(Res.string.sonora_lyrics), style = typo().labelSmall)
                    }
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxWidth()
                                .clickable { selected = 1 },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == 1, onClick = { selected = 1 })
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = stringResource(Res.string.lrclib), style = typo().labelSmall)
                    }
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxWidth()
                                .clickable { selected = 2 },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == 2, onClick = { selected = 2 })
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = stringResource(Res.string.youtube_transcript), style = typo().labelSmall)
                    }
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .fillMaxWidth()
                                .clickable { selected = 3 },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == 3, onClick = { selected = 3 })
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = stringResource(Res.string.better_lyrics), style = typo().labelSmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onUIEvent(
                            NowPlayingBottomSheetUIEvent.ChangeLyricsProvider(
                                when (selected) {
                                    0 -> DataStoreManager.SONORA
                                    1 -> DataStoreManager.LRCLIB
                                    2 -> DataStoreManager.YOUTUBE
                                    3 -> DataStoreManager.BETTER_LYRICS
                                    else -> DataStoreManager.SONORA
                                },
                            ),
                        )
                        mainLyricsProvider = false
                    },
                ) {
                    Text(text = stringResource(Res.string.yes), style = typo().labelSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { mainLyricsProvider = false }) {
                    Text(text = stringResource(Res.string.cancel), style = typo().labelSmall)
                }
            },
        )
    }

    // A picker replaces the menu rather than stacking on it, so it gets the height it needs.
    if (isBottomSheetVisible && !startInAddToPlaylist && !addToAPlaylist && !artist) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            GlassSheetCard(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                shape = SonoraShapes.SheetTop,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier =
                            Modifier
                                .width(60.dp)
                                .height(4.dp),
                        colors =
                            CardDefaults.cardColors().copy(
                                containerColor = rememberSurfaceDarkColors().handle,
                            ),
                        shape = SonoraShapes.Capsule,
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 65.dp)
                                .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val thumb = uiState.songUIState.thumbnails
                        AsyncImage(
                            model =
                                ImageRequest
                                    .Builder(LocalPlatformContext.current)
                                    .data(thumb)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .diskCacheKey(thumb)
                                    .crossfade(550)
                                    .build(),
                            placeholder = rememberHolderPainter(),
                            error = rememberHolderPainter(),
                            contentDescription = null,
                            contentScale = ContentScale.Inside,
                            modifier =
                                Modifier
                                    .align(Alignment.CenterVertically)
                                    .clip(SonoraShapes.Media)
                                    .size(width = 60.dp, height = 45.dp),
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = uiState.songUIState.title,
                                style = typo().labelMedium,
                                // typo() bakes a colour into the style, computed from the app's own
                                // scheme — on this always-dark sheet that reads as washed out next
                                // to the ActionButton rows below, which take their colour from here.
                                color = rememberSurfaceDarkColors().content,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier =
                                    Modifier
                                        .wrapContentHeight(Alignment.CenterVertically)
                                        .titleMarquee(animationMode = MarqueeAnimationMode.Immediately)
                                        .focusable(),
                            )
                            Text(
                                text =
                                    uiState.songUIState.listArtists
                                        .toListName()
                                        .connectArtists(),
                                style = typo().bodyMedium,
                                color = rememberSurfaceDarkColors().subtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier =
                                    Modifier
                                        .wrapContentHeight(Alignment.CenterVertically)
                                        .titleMarquee(animationMode = MarqueeAnimationMode.Immediately)
                                        .focusable(),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        thickness = 1.dp,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Crossfade(targetState = onDelete != null) {
                        if (it) {
                            ActionButton(
                                icon = SonoraIcons.Delete,
                                text = Res.string.delete_song_from_playlist,
                            ) {
                                hideModalBottomSheet()
                                onDelete?.invoke()
                            }
                        }
                    }
                    Crossfade(targetState = onLibraryDelete != null) {
                        if (it) {
                            ActionButton(
                                icon = SonoraIcons.Delete,
                                text = Res.string.delete,
                            ) {
                                hideModalBottomSheet()
                                onLibraryDelete?.invoke()
                            }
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
                            hideModalBottomSheet()
                        }
                        ActionButton(
                            icon = SonoraIcons.QueueMusic,
                            text = Res.string.add_to_queue,
                        ) {
                            viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToQueue)
                            hideModalBottomSheet()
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
                    if (uiState.songUIState.album != null) ActionButton(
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
                    ActionButton(
                        icon = SonoraIcons.Sensors,
                        text = Res.string.start_radio,
                    ) {
                        viewModel.onUIEvent(
                            NowPlayingBottomSheetUIEvent.StartRadio(
                                videoId = uiState.songUIState.videoId,
                                name = "\"${uiState.songUIState.title}\" ${runBlocking { getString(Res.string.radio) }}",
                            ),
                        )
                        hideModalBottomSheet()
                    }
                    // Song actions above, player tools below as one row, so the sheet no longer
                    // runs to thirteen full-width rows.
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                        color = rememberSurfaceDarkColors().content.copy(alpha = 0.12f),
                    )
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
                                tint = if (isRunning) seed else null,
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
                    EndOfModalBottomSheet()
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    icon: ImageVector,
    text: StringResource?,
    textString: String? = null,
    textColor: Color? = null,
    iconColor: Color = Color.Unspecified,
    enable: Boolean = true,
    onClick: () -> Unit,
) {
    val c = rememberSurfaceDarkColors()
    val resolvedIconColor = if (iconColor == Color.Unspecified) c.content else iconColor
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .wrapContentHeight(Alignment.CenterVertically)
                .then(
                    if (enable) Modifier.clickable { onClick.invoke() } else Modifier.greyScale(),
                ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            Image(
                imageVector = icon,
                contentDescription = null,
                modifier =
                    Modifier
                        .wrapContentSize(Alignment.Center)
                        .padding(12.dp),
                colorFilter =
                    if (enable) {
                        ColorFilter.tint(resolvedIconColor)
                    } else {
                        ColorFilter.tint(c.disabled)
                    },
            )
            Text(
                text = if (text != null) stringResource(text) else textString ?: "",
                style = typo().labelSmall,
                color = if (enable) textColor ?: c.content else c.disabled,
                modifier =
                    Modifier
                        .padding(start = 10.dp)
                        .wrapContentHeight(Alignment.CenterVertically),
            )
        }
    }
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
            modifier = Modifier.size(48.dp).clip(CircleShape).background(c.content.copy(alpha = 0.08f)),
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

@Composable
fun CheckBoxActionButton(
    defaultChecked: Boolean,
    isHeartIcon: Boolean,
    onChangeListener: (checked: Boolean) -> Unit,
) {
    var stateChecked by remember { mutableStateOf(defaultChecked) }
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable {
                    stateChecked = !stateChecked
                    onChangeListener(stateChecked)
                },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
        ) {
            // HeartCheckBox insets its glyph by 4dp, so a 32dp box with 8dp around it draws the
            // same 24dp glyph in the same 48dp slot as every ActionButton icon.
            Box(Modifier.padding(if (isHeartIcon) 8.dp else 12.dp)) {
                if (isHeartIcon) {
                    HeartCheckBox(checked = stateChecked, size = 32)
                } else {
                    Crossfade(stateChecked) {
                        if (it) {
                            Icon(SonoraIcons.CheckCircle, null)
                        } else {
                            Icon(SonoraIcons.AddCircleOutline, null)
                        }
                    }
                }
            }
            Text(
                text =
                    if (stateChecked) {
                        stringResource(Res.string.liked)
                    } else {
                        stringResource(Res.string.like)
                    },
                style = typo().labelSmall,
                // Matches [ActionButton], which this sits directly above in every sheet that uses
                // both — without it the label alone falls back to the colour typo() carries.
                color = rememberSurfaceDarkColors().content,
                modifier =
                    Modifier
                        .padding(start = 10.dp)
                        .wrapContentHeight(Alignment.CenterVertically),
            )
        }
    }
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
                    colorFilter = ColorFilter.tint(Color(0xFFD10000)),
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
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        GlassSheetCard(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Card(
                    modifier = Modifier.width(40.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = SonoraShapes.Capsule,
                ) {}
                Spacer(modifier = Modifier.height(16.dp))
                // Playback Speed row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        imageVector = SonoraIcons.Speed,
                        contentDescription = stringResource(Res.string.playback_speed),
                        modifier = Modifier.size(24.dp),
                        colorFilter = ColorFilter.tint(rememberSurfaceDarkColors().subtitle),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = {
                            val newSpeed = (kotlin.math.floor((playbackSpeed - 0.1f) * 10f) / 10f).coerceIn(0.2f, 2f)
                            onSet(
                                newSpeed,
                                pitch,
                            )
                        },
                    ) {
                        Icon(
                            SonoraIcons.Remove,
                            contentDescription = stringResource(Res.string.playback_speed_decrease),
                            tint = rememberSurfaceDarkColors().subtitle,
                        )
                    }
                    Text(
                        text = "x${String.format("%.1f", playbackSpeed)}",
                        style = typo().titleMedium,
                        color = rememberSurfaceDarkColors().subtitle,
                        modifier = Modifier.widthIn(min = 60.dp),
                        textAlign = TextAlign.Center,
                    )
                    IconButton(
                        onClick = {
                            val newSpeed = (kotlin.math.floor((playbackSpeed + 0.1f) * 10f) / 10f).coerceIn(0.2f, 2f)
                            onSet(
                                newSpeed,
                                pitch,
                            )
                        },
                    ) {
                        Icon(
                            SonoraIcons.Add,
                            contentDescription = stringResource(Res.string.playback_speed_increase),
                            tint = rememberSurfaceDarkColors().subtitle,
                        )
                    }
                }
                // Pitch row — hidden on Desktop (LibVLC doesn't support independent pitch control)
                if (getPlatform() != Platform.Desktop) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            SonoraIcons.Tune,
                            contentDescription = stringResource(Res.string.pitch),
                            modifier = Modifier.size(24.dp),
                            tint = rememberSurfaceDarkColors().subtitle,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                val newPitch = (pitch - 1).coerceIn(-12, 12)
                                onSet(playbackSpeed, newPitch)
                            },
                        ) {
                            Icon(
                                SonoraIcons.Remove,
                                contentDescription = stringResource(Res.string.playback_pitch_decrease),
                                tint = rememberSurfaceDarkColors().subtitle,
                            )
                        }
                        Text(
                            text = "$pitch",
                            style = typo().titleMedium,
                            color = rememberSurfaceDarkColors().subtitle,
                            modifier = Modifier.widthIn(min = 60.dp),
                            textAlign = TextAlign.Center,
                        )
                        IconButton(
                            onClick = {
                                val newPitch = (pitch + 1).coerceIn(-12, 12)
                                onSet(playbackSpeed, newPitch)
                            },
                        ) {
                            Icon(
                                SonoraIcons.Add,
                                contentDescription = stringResource(Res.string.playback_pitch_increase),
                                tint = rememberSurfaceDarkColors().subtitle,
                            )
                        }
                    }
                }
                EndOfModalBottomSheet()
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// REDESIGNED SleepTimerBottomSheet
// Quick presets (5, 10, 15, 30, 45 min, 1 hour) + End of Song + Custom input
// Passes END_OF_SONG_SENTINEL (Int.MAX_VALUE) for "End of Song" option.
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerBottomSheet(
    onDismiss: () -> Unit,
    onSetTimer: (minutes: Int) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)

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

    // Whether the Set button should be enabled
    val isSetEnabled =
        when {
            selectedPreset == END_OF_SONG_SENTINEL -> true
            selectedPreset > 0 && !showCustomInput -> true
            showCustomInput && (customMinutes.toIntOrNull() ?: 0) > 0 -> true
            else -> false
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        GlassSheetCard(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Drag handle
                Card(
                    modifier = Modifier.width(40.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().disabled),
                    shape = SonoraShapes.Capsule,
                ) {}

                Spacer(modifier = Modifier.height(16.dp))

                // Title row with alarm icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        imageVector = SonoraIcons.AccessAlarm,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(seed),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.sleep_timer_off),
                        style = typo().titleMedium,
                        color = rememberSurfaceDarkColors().content,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Preset grid: 3 columns × 2 rows ──────────────────────
                val presetRows = presets.chunked(3)
                presetRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { preset ->
                            val isSelected = selectedPreset == preset.minutes && !showCustomInput
                            OutlinedButton(
                                onClick = {
                                    selectedPreset = preset.minutes
                                    showCustomInput = false
                                    customMinutes = ""
                                },
                                modifier = Modifier.weight(1f),
                                shape = SonoraShapes.Container,
                                colors =
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) seed.copy(alpha = 0.15f) else Color.Transparent,
                                    ),
                                border =
                                    BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) seed else rememberSurfaceDarkColors().disabled,
                                    ),
                                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                            ) {
                                Text(
                                    text = preset.label,
                                    style = typo().bodySmall,
                                    color = if (isSelected) seed else rememberSurfaceDarkColors().subtitle,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // ── End of Song + Custom row ─────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // End of Song
                    val isEndSelected = selectedPreset == END_OF_SONG_SENTINEL && !showCustomInput
                    OutlinedButton(
                        onClick = {
                            selectedPreset = END_OF_SONG_SENTINEL
                            showCustomInput = false
                            customMinutes = ""
                        },
                        modifier = Modifier.weight(1f),
                        shape = SonoraShapes.Container,
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isEndSelected) seed.copy(alpha = 0.15f) else Color.Transparent,
                            ),
                        border =
                            BorderStroke(
                                width = if (isEndSelected) 1.5.dp else 1.dp,
                                color = if (isEndSelected) seed else rememberSurfaceDarkColors().disabled,
                            ),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                    ) {
                        Text(
                            text = "End of song",
                            style = typo().bodySmall,
                            color = if (isEndSelected) seed else rememberSurfaceDarkColors().subtitle,
                            fontWeight = if (isEndSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }

                    // Custom
                    val isCustomSelected = showCustomInput
                    OutlinedButton(
                        onClick = {
                            showCustomInput = true
                            selectedPreset = -1
                        },
                        modifier = Modifier.weight(1f),
                        shape = SonoraShapes.Container,
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isCustomSelected) seed.copy(alpha = 0.15f) else Color.Transparent,
                            ),
                        border =
                            BorderStroke(
                                width = if (isCustomSelected) 1.5.dp else 1.dp,
                                color = if (isCustomSelected) seed else rememberSurfaceDarkColors().disabled,
                            ),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                    ) {
                        Text(
                            text = "Custom",
                            style = typo().bodySmall,
                            color = if (isCustomSelected) seed else rememberSurfaceDarkColors().subtitle,
                            fontWeight = if (isCustomSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }

                // ── Custom input (animated expand) ───────────────────────
                AnimatedVisibility(visible = showCustomInput) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customMinutes,
                            onValueChange = { value ->
                                if (value.all { it.isDigit() } && value.length <= 4) {
                                    customMinutes = value
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(Res.string.sleep_minutes),
                                    style = typo().bodySmall,
                                )
                            },
                            suffix = {
                                Text(
                                    text = "min",
                                    style = typo().bodySmall,
                                    color = rememberSurfaceDarkColors().disabled,
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = SonoraShapes.Container,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Set button ───────────────────────────────────────────
                Button(
                    onClick = {
                        when {
                            selectedPreset == END_OF_SONG_SENTINEL -> {
                                onSetTimer(END_OF_SONG_SENTINEL)
                                coroutineScope.launch {
                                    modelBottomSheetState.hide()
                                    onDismiss()
                                }
                            }
                            showCustomInput -> {
                                val mins = customMinutes.toIntOrNull() ?: 0
                                if (mins > 0) {
                                    onSetTimer(mins)
                                    coroutineScope.launch {
                                        modelBottomSheetState.hide()
                                        onDismiss()
                                    }
                                } else {
                                    showToast(
                                        runBlocking { getString(Res.string.sleep_timer_set_error) },
                                        ToastGravity.Bottom,
                                    )
                                }
                            }
                            selectedPreset > 0 -> {
                                onSetTimer(selectedPreset)
                                coroutineScope.launch {
                                    modelBottomSheetState.hide()
                                    onDismiss()
                                }
                            }
                            else -> {
                                showToast(
                                    runBlocking { getString(Res.string.sleep_timer_set_error) },
                                    ToastGravity.Bottom,
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = SonoraShapes.Container,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = seed,
                            disabledContainerColor = seed.copy(alpha = 0.3f),
                        ),
                    enabled = isSetEnabled,
                ) {
                    Text(
                        text = stringResource(Res.string.set),
                        style = typo().labelSmall,
                        color = rememberSurfaceDarkColors().content,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                EndOfModalBottomSheet()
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
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }
    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            GlassSheetCard(
                modifier =
                    Modifier
                        .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                        .fillMaxWidth()
                        .wrapContentHeight(),
                shape = BottomSheetDefaults.ExpandedShape,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp).imePadding(),
                ) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = SonoraShapes.Capsule,
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))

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
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                        )
                    }

                    if (onCreatePlaylist != null && !isYouTubePlaylistClicked) {
                        NewPlaylistRow(
                            onCreate = { title ->
                                onCreatePlaylist(title)
                                hideModalBottomSheet()
                            },
                        )
                    }

                    val localEmpty = listLocalPlaylist.isEmpty() && !isYouTubePlaylistClicked
                    val youTubeEmpty = listYouTubePlaylist.isEmpty() && isYouTubePlaylistClicked
                    if (localEmpty || youTubeEmpty) {
                        // The New playlist row already offers the way out of an empty local list.
                        if (!(localEmpty && onCreatePlaylist != null)) {
                            Text(
                                text = stringResource(Res.string.no_playlist_found),
                                style = typo().labelSmall,
                                modifier = Modifier.padding(20.dp),
                                color = rememberSurfaceDarkColors().disabled,
                            )
                        }
                    } else {
                        Crossfade(isYouTubePlaylistClicked) { clicked ->
                            if (clicked) {
                                LazyColumn {
                                    items(listYouTubePlaylist) { playlist ->
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp)
                                                    .clickable(onClick = {
                                                        onYTPlaylistClick(playlist)
                                                        hideModalBottomSheet()
                                                    }),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(12.dp).align(Alignment.CenterStart),
                                            ) {
                                                Icon(
                                                    imageVector = SonoraIcons.PlaylistAdd,
                                                    contentDescription = null,
                                                    tint = rememberSurfaceDarkColors().content,
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = playlist.title,
                                                    style = typo().labelSmall,
                                                    color = rememberSurfaceDarkColors().content,
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                LazyColumn {
                                    items(listLocalPlaylist) { playlist ->
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp)
                                                    .clickable(
                                                        enabled = playlist.tracks?.contains(videoId) != true,
                                                        onClick = {
                                                            onClick(playlist)
                                                            hideModalBottomSheet()
                                                        },
                                                    ),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(12.dp).align(Alignment.CenterStart),
                                            ) {
                                                Crossfade(targetState = playlist.tracks?.contains(videoId) == true) {
                                                    if (it) {
                                                        Icon(imageVector = SonoraIcons.Done, contentDescription = null, tint = rememberSurfaceDarkColors().disabled)
                                                    } else {
                                                        Icon(
                                                            imageVector = SonoraIcons.PlaylistAdd,
                                                            contentDescription = null,
                                                            tint = rememberSurfaceDarkColors().content,
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = playlist.title,
                                                    style = typo().labelSmall,
                                                    color = if (playlist.tracks?.contains(videoId) == true) rememberSurfaceDarkColors().disabled else rememberSurfaceDarkColors().content,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    EndOfModalBottomSheet()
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
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { editing = true },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(12.dp).align(Alignment.CenterStart),
            ) {
                Icon(imageVector = SonoraIcons.Add, contentDescription = null, tint = rememberSurfaceDarkColors().content)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(Res.string.new_playlist),
                    style = typo().labelSmall,
                    color = rememberSurfaceDarkColors().content,
                )
            }
        }
    } else {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(text = stringResource(Res.string.playlist_name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (title.isNotBlank()) onCreate(title) }),
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(
                onClick = { onCreate(title) },
                enabled = title.isNotBlank(),
            ) {
                Text(text = stringResource(Res.string.create))
            }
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
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }
    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            GlassSheetCard(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = SonoraShapes.SheetTop,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = SonoraShapes.Capsule,
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    LazyColumn {
                        items(artists) { artist ->
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val id = artist.id
                                            if (!id.isNullOrBlank()) {
                                                onNavigateToOtherScreen()
                                                navController.navigate(ArtistDestination(id))
                                            }
                                        },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(20.dp).align(Alignment.CenterStart),
                                ) {
                                    Icon(
                                        imageVector = SonoraIcons.PeopleAlt,
                                        contentDescription = null,
                                        tint = rememberSurfaceDarkColors().content,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = artist.name, style = typo().labelSmall)
                                }
                            }
                        }
                        item { EndOfModalBottomSheet() }
                    }
                }
            }
        }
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
    val coroutineScope = rememberCoroutineScope()
    var isSavedToLocal by remember { mutableStateOf(false) }
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }
    var showEditTitle by remember { mutableStateOf(false) }
    if (showEditTitle) {
        var newTitle by remember { mutableStateOf(playlistName) }
        val showEditTitleSheetState =
            rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val hideEditTitleBottomSheet: () -> Unit =
            {
                coroutineScope.launch {
                    showEditTitleSheetState.hide()
                    onDismiss()
                }
            }
        ModalBottomSheet(
            onDismissRequest = { showEditTitle = false },
            sheetState = showEditTitleSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            GlassSheetCard(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = SonoraShapes.SheetTop,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = SonoraShapes.Capsule,
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { s -> newTitle = s },
                        label = { Text(text = stringResource(Res.string.title)) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    val playlistNameError = stringResource(Res.string.playlist_name_cannot_be_empty)
                    TextButton(
                        onClick = {
                            if (newTitle.isBlank()) {
                                showToast(playlistNameError, ToastGravity.Bottom)
                            } else {
                                onEditTitle(newTitle)
                                hideEditTitleBottomSheet()
                                hideModalBottomSheet()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
                    ) {
                        Text(text = stringResource(Res.string.save))
                    }
                    EndOfModalBottomSheet()
                }
            }
        }
    }

    LaunchedEffect(true) {
        localPlaylistRepository.getAllLocalPlaylists().collect {
            isSavedToLocal = it.any { playlist -> playlist.youtubePlaylistId == playlistId }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0) },
    ) {
        GlassSheetCard(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(5.dp))
                Card(
                    modifier = Modifier.width(60.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = SonoraShapes.Capsule,
                ) {}
                Spacer(modifier = Modifier.height(5.dp))
                if (onAddToQueue != null) {
                    ActionButton(
                        icon = SonoraIcons.QueueMusic,
                        text = Res.string.add_to_queue,
                    ) {
                        onAddToQueue()
                        hideModalBottomSheet()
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
                        hideModalBottomSheet()
                    }
                }
                val shareTitle = stringResource(Res.string.share)
                ActionButton(icon = SonoraIcons.Share, text = Res.string.share) {
                    val url = "https://music.youtube.com/playlist?list=${playlistId.replaceFirst("VL", "")}"
                    shareUrl(shareTitle, url)
                }
                EndOfModalBottomSheet()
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
    val coroutineScope = rememberCoroutineScope()
    var showEditTitle by remember { mutableStateOf(false) }
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hideModalBottomSheet: () -> Unit =
        {
            coroutineScope.launch {
                modelBottomSheetState.hide()
                onDismiss()
            }
        }
    val resultLauncher =
        photoPickerResult {
            it?.let { onEditThumbnail(it) }
        }
    if (showEditTitle) {
        var newTitle by remember { mutableStateOf(title) }
        val showEditTitleSheetState =
            rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val hideEditTitleBottomSheet: () -> Unit =
            {
                coroutineScope.launch {
                    showEditTitleSheetState.hide()
                    onDismiss()
                }
            }
        ModalBottomSheet(
            onDismissRequest = { showEditTitle = false },
            sheetState = showEditTitleSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            GlassSheetCard(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = SonoraShapes.SheetTop,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = SonoraShapes.Capsule,
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { s -> newTitle = s },
                        label = { Text(text = stringResource(Res.string.title)) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    val playlistNameError = stringResource(Res.string.playlist_name_cannot_be_empty)
                    TextButton(
                        onClick = {
                            if (newTitle.isBlank()) {
                                showToast(playlistNameError, ToastGravity.Bottom)
                            } else {
                                onEditTitle(newTitle)
                                hideEditTitleBottomSheet()
                                hideModalBottomSheet()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
                    ) {
                        Text(text = stringResource(Res.string.save))
                    }
                    EndOfModalBottomSheet()
                }
            }
        }
    }
    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = modelBottomSheetState,
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            dragHandle = null,
            scrimColor = Color.Black.copy(alpha = .5f),
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            GlassSheetCard(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = SonoraShapes.SheetTop,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Card(
                        modifier = Modifier.width(60.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                        shape = SonoraShapes.Capsule,
                    ) {}
                    Spacer(modifier = Modifier.height(5.dp))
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
                        hideModalBottomSheet()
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
                    EndOfModalBottomSheet()
                }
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
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val filterOptions =
        remember {
            listOf(
                FilterState.CustomOrder,
                FilterState.NewerFirst,
                FilterState.OlderFirst,
                FilterState.Title,
            )
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        GlassSheetCard(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(5.dp))
                Card(
                    modifier = Modifier.width(60.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = SonoraShapes.Capsule,
                ) {}
                Text(
                    stringResource(Res.string.sort_by),
                    style = typo().labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                        Modifier
                            .padding(start = 16.dp, top = 16.dp, bottom = 24.dp)
                            .align(Alignment.Start),
                )
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
                    items(filterOptions, key = { it.hashCode() }) { filterOption ->
                        val isSelected = filterOption == selectedState
                        Row(
                            Modifier
                                .padding(vertical = 4.dp)
                                .selectable(selected = isSelected, role = Role.RadioButton) {
                                    onSortChanged(filterOption)
                                    onDismiss()
                                }.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(filterOption.displayNameRes()),
                                style = typo().labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) seed else rememberSurfaceDarkColors().content,
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            if (isSelected) {
                                Image(
                                    imageVector = SonoraIcons.Done,
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(seed),
                                    modifier = Modifier.size(32.dp),
                                )
                            } else {
                                Spacer(modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
                EndOfModalBottomSheet()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevLogInBottomSheet(
    onDismiss: () -> Unit,
    type: DevLogInType,
    onDone: (String) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var value by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        GlassSheetCard(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(5.dp))
                Card(
                    modifier = Modifier.width(60.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = SonoraShapes.Capsule,
                ) {}
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = runBlocking { type.getTitle() }, style = typo().labelSmall)
                Spacer(modifier = Modifier.height(5.dp))
                OutlinedTextField(
                    value = value,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    onValueChange = { value = it },
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(5.dp))
                TextButton(
                    onClick = {
                        if (value.isNotEmpty() && value.isNotBlank()) {
                            showToast(runBlocking { getString(Res.string.processing) }, ToastGravity.Bottom)
                            onDismiss()
                            onDone(value)
                        } else {
                            showToast(runBlocking { getString(Res.string.can_not_be_empty) }, ToastGravity.Bottom)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                ) {
                    Text(text = stringResource(Res.string.set), style = typo().labelSmall)
                }
                Spacer(modifier = Modifier.height(5.dp))
                EndOfModalBottomSheet()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevCookieLogInBottomSheet(
    onDismiss: () -> Unit,
    type: DevLogInType,
    cookies: List<Pair<String, String?>>,
) {
    val clipboardManager = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    val modelBottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modelBottomSheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        GlassSheetCard(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(5.dp))
                Card(
                    modifier = Modifier.width(60.dp).height(4.dp),
                    colors = CardDefaults.cardColors().copy(containerColor = rememberSurfaceDarkColors().handle),
                    shape = SonoraShapes.Capsule,
                ) {}
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.list_all_cookies_of_this_page),
                    style = typo().labelSmall,
                )
                cookies.forEach { cookie ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(text = cookie.first, style = typo().bodyMedium, modifier = Modifier.weight(1f))
                        SelectionContainer(modifier = Modifier.weight(2f)) {
                            Text(text = cookie.second ?: "", style = typo().bodyMedium)
                        }
                        val copied = stringResource(Res.string.copied_to_clipboard)
                        IconButton(onClick = {
                            copyToClipboard(cookie.first, cookie.second ?: "")
                            showToast(copied, ToastGravity.Bottom)
                        }) {
                            Icon(imageVector = SonoraIcons.ContentCopy, contentDescription = stringResource(Res.string.dev_cookie_copy))
                        }
                    }
                }
                EndOfModalBottomSheet()
            }
        }
    }
}

@Composable
fun EndOfModalBottomSheet() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(
                    WindowInsets.navigationBars
                        .asPaddingValues()
                        .calculateBottomPadding()
                        .value
                        .toInt()
                        .dp + 8.dp,
                ),
    ) {}
}

sealed class DevLogInType {
    data object Spotify : DevLogInType()

    data object YouTube : DevLogInType()

    data object Discord : DevLogInType()

    suspend fun getTitle(): String =
        when (this) {
            is Spotify -> getString(Res.string.your_sp_dc_param_of_spotify_cookie)
            is YouTube -> getString(Res.string.your_youtube_cookie)
            is Discord -> getString(Res.string.your_discord_token)
        }
}
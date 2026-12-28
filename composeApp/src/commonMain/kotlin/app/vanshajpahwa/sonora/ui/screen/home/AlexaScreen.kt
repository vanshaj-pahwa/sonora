package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaMode
import app.vanshajpahwa.domain.mediaservice.alexa.EchoChoice
import app.vanshajpahwa.domain.mediaservice.alexa.EchoPlaying
import app.vanshajpahwa.domain.mediaservice.alexa.EchoTurn
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.artworkScrimBrush
import app.vanshajpahwa.sonora.extension.formatDuration
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.extension.toImmersiveBackground
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.alexa_mode
import app.vanshajpahwa.sonora.resources.alexa_paused
import app.vanshajpahwa.sonora.resources.alexa_playing
import app.vanshajpahwa.sonora.resources.alexa_plays_after_next
import app.vanshajpahwa.sonora.resources.alexa_plays_next
import app.vanshajpahwa.sonora.resources.alexa_ask_for_queue
import app.vanshajpahwa.sonora.resources.alexa_ready
import app.vanshajpahwa.sonora.resources.alexa_starts_after_next
import app.vanshajpahwa.sonora.resources.alexa_starts_after_song
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.resources.alexa_say
import app.vanshajpahwa.sonora.resources.alexa_say_album
import app.vanshajpahwa.sonora.resources.alexa_say_artist
import app.vanshajpahwa.sonora.resources.alexa_say_playlist
import app.vanshajpahwa.sonora.resources.alexa_say_queue
import app.vanshajpahwa.sonora.resources.alexa_say_song
import app.vanshajpahwa.sonora.resources.alexa_say_while_playing
import app.vanshajpahwa.sonora.ui.component.ArtworkGlow
import app.vanshajpahwa.sonora.ui.component.DETAIL_FADE_SHARE
import app.vanshajpahwa.sonora.ui.component.DetailHeader
import app.vanshajpahwa.sonora.ui.component.DetailHeaderState
import app.vanshajpahwa.sonora.ui.component.EchoBrowseSheet
import app.vanshajpahwa.sonora.ui.component.EchoCover
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.OneLine
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.ui.component.echoChooser
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.SonoraProgressBar
import app.vanshajpahwa.sonora.ui.component.detailHeaderHeight
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage
import app.vanshajpahwa.sonora.ui.component.ECHO_FIRST_SONGS
import app.vanshajpahwa.sonora.ui.component.EchoQueueActions
import app.vanshajpahwa.sonora.ui.component.echoUpNext
import app.vanshajpahwa.sonora.ui.component.rememberEchoReorder
import app.vanshajpahwa.sonora.ui.component.reorderGestures
import app.vanshajpahwa.sonora.resources.alexa_added
import app.vanshajpahwa.sonora.resources.alexa_added_waiting
import app.vanshajpahwa.sonora.resources.alexa_cleared
import app.vanshajpahwa.sonora.resources.removed_from_queue
import app.vanshajpahwa.sonora.resources.undo
import app.vanshajpahwa.domain.mediaservice.alexa.EchoOrder
import app.vanshajpahwa.sonora.ui.component.fadeOutBottom
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Speaker
import app.vanshajpahwa.sonora.ui.screen.other.largerArtwork
import app.vanshajpahwa.sonora.ui.theme.ForceDarkContent
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.bigTitleStyle
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.EchoBrowseViewModel
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.kmpalette.rememberPaletteState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * What the Echo plays and what follows, then the settings of Alexa mode. With a song it is an
 * artwork page like an album, dark in both themes. Without one it shows what can be said to Alexa.
 */
@Composable
internal fun AlexaScreen(
    mode: AlexaMode,
    navController: NavController,
    innerPadding: PaddingValues,
    viewModel: SettingsViewModel = koinViewModel(),
    browse: EchoBrowseViewModel = koinViewModel(),
) {
    val song by mode.playing.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val page: @Composable () -> Unit = {
        AlexaPage(mode, song, listState, innerPadding, viewModel, browse, onBack = { navController.navigateUp() })
    }
    if (song != null) ForceDarkContent { page() } else page()

    val alertData by viewModel.alertData.collectAsStateWithLifecycle()
    alertData?.let { SettingAlertSheet(alert = it, onChange = viewModel::setAlertData) }
}

// The cover and the heading of Up next.
private const val ROWS_BEFORE_SONGS = 2

@Composable
private fun AlexaPage(
    mode: AlexaMode,
    song: EchoPlaying?,
    listState: LazyListState,
    innerPadding: PaddingValues,
    viewModel: SettingsViewModel,
    browse: EchoBrowseViewModel,
    onBack: () -> Unit,
) {
    val upNext by mode.upNext.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    val order by mode.order.collectAsStateWithLifecycle(EchoOrder())
    val actions =
        remember(mode, viewModel) {
            fun say(message: StringResource) {
                scope.launch { viewModel.makeToast(getString(message)) }
            }
            EchoQueueActions(
                onPlayNext = { next ->
                    mode.playNext(next)
                    say(if (next.isRightAfter) Res.string.alexa_plays_next else Res.string.alexa_plays_after_next)
                },
                onRemove = { next ->
                    mode.remove(next)
                    scope.launch {
                        AppSnackbar.show(
                            AppSnackbarMessage(getString(Res.string.removed_from_queue), getString(Res.string.undo)) { mode.putBack(next) },
                        )
                    }
                },
                onMove = mode::move,
                onShuffle = mode::setShuffle,
                onLoop = mode::setLoop,
                onClear = {
                    mode.clear()
                    say(Res.string.alexa_cleared)
                },
            )
        }
    val onPage = remember(upNext) { upNext.take(ECHO_FIRST_SONGS) }
    val reorder = rememberEchoReorder(listState, onPage, firstRow = ROWS_BEFORE_SONGS, actions.onMove)
    var showsAll by remember { mutableStateOf(false) }
    // An empty queue takes the sheet away, and it must not come back with the next song.
    LaunchedEffect(upNext.isEmpty()) { if (upNext.isEmpty()) showsAll = false }
    val waiting by mode.waiting.collectAsStateWithLifecycle()
    val library by browse.library.collectAsStateWithLifecycle()
    val opened by browse.opened.collectAsStateWithLifecycle()
    val found by browse.found.collectAsStateWithLifecycle()
    var searches by remember { mutableStateOf(false) }
    val headerState = remember(listState) { DetailHeaderState { listState.firstVisibleItemIndex > 0 } }
    val titleReached by remember { derivedStateOf { headerState.playReached } }

    val glass = rememberGlassTheme()
    val background = MaterialTheme.colorScheme.background
    val backdrop = rememberBackdrop(background)
    val cover = largerArtwork(song?.cover)
    val colors = rememberCoverColors(cover)
    val pageColor by animateColorAsState(
        targetValue = if (song != null) colors?.page ?: background else background,
        animationSpec = if (LocalReduceMotion.current) snap() else tween(COLOR_MILLIS),
    )

    Box(Modifier.fillMaxSize()) {
        GlassPageBody(
            glassTheme = glass,
            backdrop = backdrop,
            modifier = Modifier.fillMaxSize(),
            glowColor = if (song != null) colors?.glow ?: Color.Unspecified else ArtworkGlow.color,
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                modifier =
                    Modifier
                        .fillMaxSize()
                        .then(if (glass) Modifier else Modifier.background(pageColor))
                        .reorderGestures(reorder.state),
            ) {
                item(key = "top") {
                    if (song != null) {
                        SongOnEcho(song, cover, pageColor, glass, headerState.playModifier)
                    } else {
                        Column { WhatToSay(waiting, onForget = mode::forgetWaiting) }
                    }
                }
                echoUpNext(
                    songs = upNext,
                    reorder = reorder,
                    order = order,
                    actions = actions,
                    showsAll = showsAll,
                    onShowAll = { showsAll = it },
                )
                echoChooser(library, onSearch = { searches = true }, onOpen = browse::open)
                item(key = "settings") {
                    Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp)) {
                        SettingsAlexaSection(viewModel = viewModel, translucentCards = glass || song != null, mode = mode)
                    }
                }
                item(key = "end") { EndOfPage(height = 96.dp) }
            }
        }
        DetailHeader(
            title = song?.title ?: stringResource(Res.string.alexa_mode),
            state = headerState,
            visible = { song == null || titleReached },
            isPlaying = false,
            onPlay = null,
            onBack = onBack,
            color = pageColor,
            pictureUrl = cover,
            backdrop = backdrop.takeIf { glass },
            overPhoto = song != null,
        )
    }
    if (searches || opened.isNotEmpty()) {
        EchoBrowseSheet(
            viewModel = browse,
            opened = opened,
            found = found,
            hasSearch = searches,
            onAdd = { songs ->
                val turn = mode.add(songs)
                scope.launch {
                    viewModel.makeToast(
                        getString(if (turn == EchoTurn.WhenAsked) Res.string.alexa_added_waiting else Res.string.alexa_added),
                    )
                }
            },
            onPlay = { choice ->
                val turn = mode.play(choice)
                scope.launch {
                    if (turn == EchoTurn.WhenAsked) listState.animateScrollToItem(0)
                    viewModel.makeToast(
                        getString(
                            when (turn) {
                                EchoTurn.AfterThisSong -> Res.string.alexa_starts_after_song
                                EchoTurn.AfterNextSong -> Res.string.alexa_starts_after_next
                                EchoTurn.WhenAsked -> Res.string.alexa_ask_for_queue
                            },
                        ),
                    )
                }
            },
            onDismiss = {
                searches = false
                browse.closeAll()
            },
        )
    }
}

@Composable
private fun SongOnEcho(
    song: EchoPlaying,
    cover: String?,
    pageColor: Color,
    glass: Boolean,
    topModifier: Modifier,
) {
    val height = getScreenSizeInfo().detailHeaderHeight()
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(height)) {
            Crossfade(
                targetState = cover,
                animationSpec = if (LocalReduceMotion.current) snap() else tween(COLOR_MILLIS),
                modifier = Modifier.fillMaxSize().then(if (glass) Modifier.fadeOutBottom(0.3f) else Modifier),
            ) { url ->
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    placeholder = rememberHolderPainter(),
                    error = rememberHolderPainter(),
                    fallback = rememberHolderPainter(),
                    modifier = Modifier.fillMaxSize(),
                )
            }
            // Keeps the clock and the back arrow readable on a bright cover.
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(Brush.verticalGradient(listOf(SonoraColors.Shade.copy(alpha = 0.45f), Color.Transparent))),
            )
            if (!glass) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(height * DETAIL_FADE_SHARE)
                        .background(artworkScrimBrush(pageColor)),
                )
            }
            Column(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = topModifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(SonoraIcons.Speaker, contentDescription = null, tint = SonoraColors.OnArtwork, modifier = Modifier.size(17.dp))
                    Text(
                        text = stringResource(if (song.isPlaying) Res.string.alexa_playing else Res.string.alexa_paused),
                        style = typo().bodyMedium,
                        color = SonoraColors.OnArtwork,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = song.title,
                    style = typo().titleLarge,
                    color = SonoraColors.OnArtwork,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                if (song.artist.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        style = typo().titleSmall,
                        color = SonoraColors.OnArtworkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        SongProgress(song)
        Text(
            text = stringResource(Res.string.alexa_say_while_playing),
            style = typo().bodySmall,
            color = SonoraColors.OnArtworkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        )
    }
}

@OptIn(ExperimentalTime::class)
@Composable
private fun SongProgress(song: EchoPlaying) {
    val length = song.lengthMs?.takeIf { it > 0 } ?: return
    var now by remember(song) { mutableLongStateOf(Clock.System.now().toEpochMilliseconds()) }
    LaunchedEffect(song) {
        while (song.isPlaying) {
            now = Clock.System.now().toEpochMilliseconds()
            delay(1_000)
        }
    }
    val position = song.positionAt(now)
    Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp)) {
        SonoraProgressBar(
            progress = { (position.toFloat() / length).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
            color = SonoraColors.OnArtwork,
            trackColor = SonoraColors.OnArtwork.copy(alpha = 0.24f),
        )
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(position, length).forEach {
                Text(text = formatDuration(it), style = typo().bodySmall, color = SonoraColors.OnArtworkMuted)
            }
        }
    }
}

/**
 * One sentence whose last part changes, to show that songs, artists, albums and playlists all work.
 * While something is [waiting] it stands still at the words that start it.
 */
@Composable
private fun WhatToSay(
    waiting: EchoChoice?,
    onForget: () -> Unit,
) {
    val endings =
        listOf(
            Res.string.alexa_say_song,
            Res.string.alexa_say_artist,
            Res.string.alexa_say_album,
            Res.string.alexa_say_playlist,
            Res.string.alexa_say_queue,
        ).map { stringResource(it) }
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(waiting != null) {
        if (waiting != null) index = endings.lastIndex
        while (waiting == null) {
            delay(ENDING_MILLIS)
            index = (index + 1) % endings.size
        }
    }
    val start = stringResource(Res.string.alexa_say)
    val reduceMotion = LocalReduceMotion.current
    Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
    Spacer(Modifier.height(96.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            // Read once as a whole. The changing part would interrupt a screen reader.
            .clearAndSetSemantics { contentDescription = "$start ${if (waiting != null) endings.last() else endings.first()}" },
    ) {
        Text(text = start, style = bigTitleStyle(), color = MaterialTheme.colorScheme.onBackground)
        AnimatedContent(
            targetState = index,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(snap()) togetherWith fadeOut(snap())
                } else {
                    (fadeIn(tween(240, 80)) + slideInVertically(tween(320)) { it / 2 }) togetherWith
                        (fadeOut(tween(160)) + slideOutVertically(tween(240)) { -it / 2 })
                }
            },
        ) {
            Text(
                text = endings[it],
                style = bigTitleStyle(),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = bigTitleStyle().fontSize),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (waiting != null) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EchoCover(waiting.cover, 56.dp)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                OneLine(waiting.from.orEmpty(), isTitle = true)
                OneLine(stringResource(Res.string.alexa_ready), isTitle = false)
            }
            PlainIconButton(onClick = onForget, contentDescription = stringResource(Res.string.close)) {
                Icon(SonoraIcons.Close, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

private class CoverColors(
    val page: Color,
    val glow: Color,
)

/** The colours of the last cover stay until those of the new one are known. */
@Composable
private fun rememberCoverColors(url: String?): CoverColors? {
    val context = LocalPlatformContext.current
    val palette = rememberPaletteState()
    var colors by remember { mutableStateOf<CoverColors?>(null) }
    LaunchedEffect(url) {
        if (url == null) {
            colors = null
            return@LaunchedEffect
        }
        val request =
            ImageRequest
                .Builder(context)
                .data(url)
                .diskCacheKey(url)
                .size(COVER_PX)
                .build()
        (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.let {
            palette.generate(it.image.toImageBitmap())
            colors = CoverColors(palette.palette.toImmersiveBackground(), palette.palette.getColorFromPalette())
        }
    }
    return colors
}

private const val COVER_PX = 256
private const val COLOR_MILLIS = 600
private const val ENDING_MILLIS = 3_000L

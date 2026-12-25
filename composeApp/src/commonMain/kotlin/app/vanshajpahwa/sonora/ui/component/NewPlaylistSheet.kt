package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import app.vanshajpahwa.sonora.ui.component.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.create
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.new_playlist
import app.vanshajpahwa.sonora.resources.new_playlist_create_with_songs
import app.vanshajpahwa.sonora.resources.new_playlist_name_label
import app.vanshajpahwa.sonora.resources.new_playlist_source_empty
import app.vanshajpahwa.sonora.resources.new_playlist_source_empty_hint
import app.vanshajpahwa.sonora.resources.new_playlist_source_liked
import app.vanshajpahwa.sonora.resources.new_playlist_start_with
import app.vanshajpahwa.sonora.resources.playlist_idea_chill
import app.vanshajpahwa.sonora.resources.playlist_idea_focus
import app.vanshajpahwa.sonora.resources.playlist_idea_gym
import app.vanshajpahwa.sonora.resources.playlist_idea_late_night
import app.vanshajpahwa.sonora.resources.playlist_idea_party
import app.vanshajpahwa.sonora.resources.playlist_idea_road_trip
import app.vanshajpahwa.sonora.resources.queue
import app.vanshajpahwa.sonora.ui.icon.CheckCircle
import app.vanshajpahwa.sonora.ui.icon.QueueMusic
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.NewPlaylistSource
import app.vanshajpahwa.sonora.viewModel.NewPlaylistSources
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The sheet that names a new playlist and picks what it starts with.
 *
 * The queue and the liked songs are only offered while they hold something, and with neither the
 * whole "Start with" block is left out: one option is not a choice.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPlaylistSheet(
    sources: NewPlaylistSources,
    onDismiss: () -> Unit,
    onCreate: (name: String, source: NewPlaylistSource) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var name by rememberSaveable { mutableStateOf("") }
    var chosenSource by remember { mutableStateOf(NewPlaylistSource.Empty) }

    // A source that emptied while the sheet was open falls back to an empty playlist.
    val source =
        when {
            chosenSource == NewPlaylistSource.Queue && sources.queueCount == 0 -> NewPlaylistSource.Empty
            chosenSource == NewPlaylistSource.LikedSongs && sources.likedCount == 0 -> NewPlaylistSource.Empty
            else -> chosenSource
        }
    val songCount =
        when (source) {
            NewPlaylistSource.Empty -> 0
            NewPlaylistSource.Queue -> sources.queueCount
            NewPlaylistSource.LikedSongs -> sources.likedCount
        }
    val sourceCovers =
        when (source) {
            NewPlaylistSource.Empty -> emptyList<String>()
            NewPlaylistSource.Queue -> sources.queueCovers
            NewPlaylistSource.LikedSongs -> sources.likedCovers
        }
    val canCreate = name.isNotBlank()

    val hide: () -> Unit = {
        coroutineScope.launch {
            sheetState.hide()
            onDismiss()
        }
    }
    val create: () -> Unit = {
        if (canCreate) {
            onCreate(name.trim(), source)
            hide()
        }
    }

    LaunchedEffect(Unit) {
        // The sheet opens in its own window, and the keyboard only comes up for a window that has
        // focus, so the request waits for the sheet to settle.
        delay(150)
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
    ) {
        GlassSheetCard(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
            solidColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(modifier = Modifier.navigationBarsPadding().imePadding()) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier =
                        Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp),
                    colors =
                        CardDefaults.cardColors().copy(
                            containerColor = MaterialTheme.colorScheme.outline,
                        ),
                    shape = SonoraShapes.Capsule,
                ) {}
                Text(
                    text = stringResource(Res.string.new_playlist),
                    style = typo().titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 16.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NewPlaylistCoverPreview(name = name.trim(), covers = sourceCovers)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.new_playlist_name_label),
                            style = typo().bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        BasicTextField(
                            value = name,
                            onValueChange = { name = it },
                            singleLine = true,
                            textStyle = typo().titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions =
                                KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Done,
                                ),
                            keyboardActions = KeyboardActions(onDone = { create() }),
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 6.dp)
                                    .focusRequester(focusRequester),
                        )
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
                Row(
                    modifier =
                        Modifier
                            .padding(top = 16.dp)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        stringResource(Res.string.playlist_idea_road_trip),
                        stringResource(Res.string.playlist_idea_gym),
                        stringResource(Res.string.playlist_idea_late_night),
                        stringResource(Res.string.playlist_idea_chill),
                        stringResource(Res.string.playlist_idea_party),
                        stringResource(Res.string.playlist_idea_focus),
                    ).forEach { idea ->
                        Chip(
                            isSelected = name.trim() == idea,
                            text = idea,
                        ) {
                            name = idea
                        }
                    }
                }
                if (sources.queueCount > 0 || sources.likedCount > 0) {
                    Text(
                        text = stringResource(Res.string.new_playlist_start_with),
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StartWithCard(
                            title = stringResource(Res.string.new_playlist_source_empty),
                            subtitle = stringResource(Res.string.new_playlist_source_empty_hint),
                            covers = emptyList(),
                            selected = source == NewPlaylistSource.Empty,
                            onClick = { chosenSource = NewPlaylistSource.Empty },
                            modifier = Modifier.weight(1f),
                        )
                        if (sources.queueCount > 0) {
                            StartWithCard(
                                title = stringResource(Res.string.queue),
                                subtitle =
                                    pluralStringResource(
                                        Res.plurals.n_song,
                                        sources.queueCount,
                                        sources.queueCount,
                                    ),
                                covers = sources.queueCovers,
                                selected = source == NewPlaylistSource.Queue,
                                onClick = { chosenSource = NewPlaylistSource.Queue },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (sources.likedCount > 0) {
                            StartWithCard(
                                title = stringResource(Res.string.new_playlist_source_liked),
                                subtitle =
                                    pluralStringResource(
                                        Res.plurals.n_song,
                                        sources.likedCount,
                                        sources.likedCount,
                                    ),
                                covers = sources.likedCovers,
                                selected = source == NewPlaylistSource.LikedSongs,
                                onClick = { chosenSource = NewPlaylistSource.LikedSongs },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = hide) {
                        Text(
                            text = stringResource(Res.string.cancel),
                            style = typo().labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(SonoraShapes.Capsule)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = if (canCreate) 1f else 0.38f),
                                ).clickable(enabled = canCreate, role = Role.Button, onClick = create),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text =
                                if (songCount > 0) {
                                    pluralStringResource(
                                        Res.plurals.new_playlist_create_with_songs,
                                        songCount,
                                        songCount,
                                    )
                                } else {
                                    stringResource(Res.string.create)
                                },
                            style = typo().labelLarge,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * The artwork the playlist starts with: the covers of the songs it will hold, drawn as the library
 * draws them. With none it is a flat colour taken from the name with its first letter, or a neutral
 * tile before any is typed.
 */
@Composable
private fun NewPlaylistCoverPreview(
    name: String,
    covers: List<String>,
) {
    val background =
        if (name.isEmpty()) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            playlistTitleGradient(name).first()
        }
    Crossfade(
        targetState = covers,
        modifier =
            Modifier
                .size(72.dp)
                .clip(SonoraShapes.Container),
    ) { shown ->
        if (shown.isNotEmpty()) {
            PlaylistCollageArtwork(
                customCover = null,
                covers = shown,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(background),
                contentAlignment = Alignment.Center,
            ) {
                if (name.isEmpty()) {
                    Icon(
                        imageVector = SonoraIcons.QueueMusic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                } else {
                    Text(
                        text = name.take(1).uppercase(),
                        style = typo().titleLarge,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun StartWithCard(
    title: String,
    subtitle: String,
    covers: List<String>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = SonoraShapes.Container
    Column(
        modifier =
            modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .then(
                    if (selected) {
                        Modifier.border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = shape)
                    } else {
                        Modifier
                    },
                ).selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (covers.isEmpty()) {
                Box(
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clip(SonoraShapes.Media)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    // Three fit beside the check mark, however many the source carries.
                    covers.take(3).forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            placeholder = rememberHolderPainter(),
                            error = rememberHolderPainter(),
                            modifier =
                                Modifier
                                    .size(24.dp)
                                    .clip(SonoraShapes.Media),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            if (selected) {
                Icon(
                    imageVector = SonoraIcons.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = typo().titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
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
}

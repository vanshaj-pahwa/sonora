package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.create
import app.vanshajpahwa.sonora.resources.new_playlist
import app.vanshajpahwa.sonora.resources.new_playlist_create_with_songs
import app.vanshajpahwa.sonora.resources.new_playlist_name_label
import app.vanshajpahwa.sonora.resources.new_playlist_source_empty
import app.vanshajpahwa.sonora.resources.new_playlist_source_liked
import app.vanshajpahwa.sonora.resources.new_playlist_start_with
import app.vanshajpahwa.sonora.resources.playlist_idea_chill
import app.vanshajpahwa.sonora.resources.playlist_idea_focus
import app.vanshajpahwa.sonora.resources.playlist_idea_gym
import app.vanshajpahwa.sonora.resources.playlist_idea_late_night
import app.vanshajpahwa.sonora.resources.playlist_idea_party
import app.vanshajpahwa.sonora.resources.playlist_idea_road_trip
import app.vanshajpahwa.sonora.resources.playlist_name
import app.vanshajpahwa.sonora.resources.queue
import app.vanshajpahwa.sonora.resources.save_queue_add_to_existing
import app.vanshajpahwa.sonora.resources.save_queue_save_songs
import app.vanshajpahwa.sonora.resources.save_queue_songs_to_save
import app.vanshajpahwa.sonora.resources.save_queue_title
import app.vanshajpahwa.sonora.resources.save_queue_up_next_only
import app.vanshajpahwa.sonora.resources.save_queue_whole
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.QueueMusic
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.NewPlaylistSource
import app.vanshajpahwa.sonora.viewModel.NewPlaylistSources
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val SheetSidePadding = 24.dp
private const val COLLAGE_COVERS = 4

/**
 * The sheet that names a new playlist and picks what it starts with.
 *
 * The queue and the liked songs are only offered while they hold something, and with neither the
 * whole "Start with" block is left out: one option is not a choice.
 */
@Composable
fun NewPlaylistSheet(
    sources: NewPlaylistSources,
    onDismiss: () -> Unit,
    onCreate: (name: String, source: NewPlaylistSource) -> Unit,
) {
    var name by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue("")) }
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
    val trimmed = name.text.trim()

    PlaylistSheetShell(
        title = stringResource(Res.string.new_playlist),
        nameLabel = stringResource(Res.string.new_playlist_name_label),
        name = name,
        onNameChange = { name = it },
        buttonLabel =
            if (songCount > 0) {
                pluralStringResource(Res.plurals.new_playlist_create_with_songs, songCount, songCount)
            } else {
                stringResource(Res.string.create)
            },
        buttonEnabled = trimmed.isNotEmpty(),
        onDismiss = onDismiss,
        onConfirm = { onCreate(trimmed, source) },
        cover = { LetterCover(name = trimmed) },
    ) {
        Row(
            modifier =
                Modifier
                    .padding(top = 8.dp)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = SheetSidePadding),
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
                ChoiceChip(
                    label = idea,
                    onClick = { name = TextFieldValue(idea, selection = TextRange(idea.length)) },
                )
            }
        }
        val choices =
            buildList {
                add(Choice(NewPlaylistSource.Empty, stringResource(Res.string.new_playlist_source_empty)))
                if (sources.queueCount > 0) add(Choice(NewPlaylistSource.Queue, stringResource(Res.string.queue)))
                if (sources.likedCount > 0) {
                    add(Choice(NewPlaylistSource.LikedSongs, stringResource(Res.string.new_playlist_source_liked)))
                }
            }
        if (choices.size > 1) {
            SheetSectionLabel(stringResource(Res.string.new_playlist_start_with))
            SwitchBar(
                choices = choices,
                selected = source,
                onSelect = { chosenSource = it },
                modifier = Modifier.padding(horizontal = SheetSidePadding),
            )
        }
    }
}

private enum class QueuePart {
    Whole,
    UpNext,
}

/**
 * The same sheet, saving the queue as a playlist. [wholeQueue] and [upNext] are the songs each
 * choice saves, already without repeats, so the count on the button is the count that is written.
 *
 * [onSave] and [onAddToExisting] run once the sheet has closed.
 *
 * @param onAddToExisting opens the playlist picker for the chosen songs; null leaves the link out.
 */
@Composable
fun SaveQueueSheet(
    suggestedName: String,
    wholeQueue: List<Track>,
    upNext: List<Track>,
    onDismiss: () -> Unit,
    onSave: (name: String, tracks: List<Track>) -> Unit,
    onAddToExisting: ((tracks: List<Track>) -> Unit)? = null,
) {
    // The whole name starts selected, so typing replaces the suggestion.
    var name by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(suggestedName, selection = TextRange(0, suggestedName.length)))
    }
    var chosenPart by remember { mutableStateOf(QueuePart.Whole) }
    val part = if (upNext.isEmpty()) QueuePart.Whole else chosenPart
    val tracks = if (part == QueuePart.UpNext) upNext else wholeQueue
    val covers =
        remember(tracks) {
            tracks
                .asSequence()
                .mapNotNull { track -> track.thumbnails?.lastOrNull()?.url?.takeIf { it.isNotBlank() } }
                .distinct()
                .take(COLLAGE_COVERS)
                .toList()
        }
    val trimmed = name.text.trim()

    PlaylistSheetShell(
        title = stringResource(Res.string.save_queue_title),
        nameLabel = stringResource(Res.string.playlist_name),
        name = name,
        onNameChange = { name = it },
        buttonLabel = pluralStringResource(Res.plurals.save_queue_save_songs, tracks.size, tracks.size),
        buttonEnabled = trimmed.isNotEmpty() && tracks.isNotEmpty(),
        onDismiss = onDismiss,
        onConfirm = { onSave(trimmed, tracks) },
        cover = {
            if (covers.isEmpty()) {
                LetterCover(name = trimmed)
            } else {
                PlaylistCollageArtwork(customCover = null, covers = covers, modifier = Modifier.fillMaxSize())
            }
        },
        secondaryLabel = if (onAddToExisting != null) stringResource(Res.string.save_queue_add_to_existing) else null,
        secondaryEnabled = tracks.isNotEmpty(),
        onSecondary = { onAddToExisting?.invoke(tracks) },
    ) {
        if (upNext.isNotEmpty()) {
            SheetSectionLabel(stringResource(Res.string.save_queue_songs_to_save))
            SwitchBar(
                choices =
                    listOf(
                        Choice(QueuePart.Whole, stringResource(Res.string.save_queue_whole)),
                        Choice(QueuePart.UpNext, stringResource(Res.string.save_queue_up_next_only)),
                    ),
                selected = part,
                onSelect = { chosenPart = it },
                modifier = Modifier.padding(horizontal = SheetSidePadding),
            )
        }
    }
}

/**
 * What both playlist sheets share: handle, title, cover beside the name field, and one solid
 * button. The keyboard comes up with the sheet. Back and a swipe down cancel.
 *
 * The content scrolls, so the button stays reachable above the keyboard at the largest font sizes.
 *
 * @param onConfirm runs once the sheet has closed, and so does [onSecondary].
 * @param secondaryLabel a text button under the main one; null leaves it out.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaylistSheetShell(
    title: String,
    nameLabel: String,
    name: TextFieldValue,
    onNameChange: (TextFieldValue) -> Unit,
    buttonLabel: String,
    buttonEnabled: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    cover: @Composable () -> Unit,
    secondaryLabel: String? = null,
    secondaryEnabled: Boolean = true,
    onSecondary: () -> Unit = {},
    options: @Composable ColumnScope.() -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var closing by remember { mutableStateOf(false) }

    val close: (then: () -> Unit) -> Unit = { then ->
        if (!closing) {
            closing = true
            keyboard?.hide()
            coroutineScope.launch {
                try {
                    sheetState.hide()
                } finally {
                    onDismiss()
                    then()
                }
            }
        }
    }
    val confirm: () -> Unit = {
        if (buttonEnabled) close(onConfirm)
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
            Column(
                modifier =
                    Modifier
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState()),
            ) {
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
                    text = title,
                    style = typo().titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier =
                        Modifier.padding(
                            start = SheetSidePadding,
                            end = SheetSidePadding,
                            top = 16.dp,
                            bottom = 16.dp,
                        ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = SheetSidePadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(76.dp)
                                .clip(SonoraShapes.Container),
                    ) {
                        cover()
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nameLabel,
                            style = typo().bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BasicTextField(
                                value = name,
                                onValueChange = onNameChange,
                                singleLine = true,
                                textStyle = typo().titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions =
                                    KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Sentences,
                                        imeAction = ImeAction.Done,
                                    ),
                                keyboardActions = KeyboardActions(onDone = { confirm() }),
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .padding(top = 4.dp, bottom = 6.dp)
                                        .focusRequester(focusRequester),
                            )
                            if (name.text.isNotEmpty()) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(48.dp)
                                            .clip(SonoraShapes.Capsule)
                                            .clickable(
                                                role = Role.Button,
                                                onClickLabel = stringResource(Res.string.clear),
                                            ) {
                                                onNameChange(TextFieldValue(""))
                                                runCatching { focusRequester.requestFocus() }
                                            },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = SonoraIcons.Close,
                                        contentDescription = stringResource(Res.string.clear),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
                options()
                val dark = LocalIsDarkTheme.current
                val fill = if (dark) Color.White else MaterialTheme.colorScheme.primary
                val onFill = if (dark) Color.Black else MaterialTheme.colorScheme.onPrimary
                Box(
                    modifier =
                        Modifier
                            .padding(
                                start = SheetSidePadding,
                                end = SheetSidePadding,
                                top = 20.dp,
                                bottom = if (secondaryLabel == null) 16.dp else 4.dp,
                            ).fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(SonoraShapes.Capsule)
                            .background(fill.copy(alpha = if (buttonEnabled) 1f else 0.38f))
                            .clickable(enabled = buttonEnabled, role = Role.Button, onClick = confirm)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = buttonLabel,
                        style = typo().labelLarge,
                        color = onFill,
                        textAlign = TextAlign.Center,
                    )
                }
                if (secondaryLabel != null) {
                    TextButton(
                        onClick = { close(onSecondary) },
                        enabled = secondaryEnabled,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = SheetSidePadding)
                                .heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = secondaryLabel,
                            style = typo().labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SheetSectionLabel(text: String) {
    Text(
        text = text,
        style = typo().bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            Modifier.padding(
                start = SheetSidePadding,
                end = SheetSidePadding,
                top = 16.dp,
                bottom = 8.dp,
            ),
    )
}

/**
 * A cover for a playlist with no artwork yet: a flat colour taken from the name with its first
 * letter, or a neutral tile before any is typed.
 */
@Composable
private fun LetterCover(name: String) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    if (name.isEmpty()) {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    } else {
                        playlistTitleGradient(name).first()
                    },
                ),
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

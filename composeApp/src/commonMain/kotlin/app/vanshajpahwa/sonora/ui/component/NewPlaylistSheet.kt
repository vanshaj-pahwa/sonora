package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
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
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.NewPlaylistSource
import app.vanshajpahwa.sonora.viewModel.NewPlaylistSources
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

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
                    .padding(horizontal = SheetPadding),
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
            SheetLabel(stringResource(Res.string.new_playlist_start_with))
            SwitchBar(
                choices = choices,
                selected = source,
                onSelect = { chosenSource = it },
                modifier = Modifier.padding(horizontal = SheetPadding),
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
            SheetLabel(stringResource(Res.string.save_queue_songs_to_save))
            SwitchBar(
                choices =
                    listOf(
                        Choice(QueuePart.Whole, stringResource(Res.string.save_queue_whole)),
                        Choice(QueuePart.UpNext, stringResource(Res.string.save_queue_up_next_only)),
                    ),
                selected = part,
                onSelect = { chosenPart = it },
                modifier = Modifier.padding(horizontal = SheetPadding),
            )
        }
    }
}

/**
 * What both playlist sheets share: the cover beside the name field, and the buttons at the foot.
 * The keyboard comes up with the sheet. Back and a swipe down cancel.
 *
 * @param onConfirm runs once the sheet has closed, and so does [onSecondary].
 * @param secondaryLabel a Quiet button under the Main one; null leaves it out.
 */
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
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        // The sheet opens in its own window, and the keyboard only comes up for a window that has
        // focus, so the request waits for the sheet to settle.
        delay(150)
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
    }

    SonoraSheet(
        onDismiss = onDismiss,
        title = title,
        mainButton = SheetButton(text = buttonLabel, enabled = buttonEnabled, onClick = onConfirm),
        quietButton = secondaryLabel?.let { SheetButton(text = it, enabled = secondaryEnabled, onClick = onSecondary) },
    ) { sheet ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = SheetPadding),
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
            val clearLabel = stringResource(Res.string.clear)
            val clearButton: (@Composable () -> Unit)? =
                if (name.text.isNotEmpty()) {
                    {
                        PlainIconButton(
                            onClick = {
                                onNameChange(TextFieldValue(""))
                                runCatching { focusRequester.requestFocus() }
                            },
                            contentDescription = clearLabel,
                        ) {
                            Icon(
                                imageVector = SonoraIcons.Close,
                                contentDescription = null,
                                tint = rememberSurfaceDarkColors().subtitle,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                } else {
                    null
                }
            SonoraTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                label = nameLabel,
                keyboardOptions =
                    KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions =
                    KeyboardActions(
                        onDone = {
                            if (buttonEnabled) {
                                keyboard?.hide()
                                sheet.close(onConfirm)
                            }
                        },
                    ),
                trailing = clearButton,
            )
        }
        options()
    }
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
                color = SonoraColors.OnArtwork,
            )
        }
    }
}

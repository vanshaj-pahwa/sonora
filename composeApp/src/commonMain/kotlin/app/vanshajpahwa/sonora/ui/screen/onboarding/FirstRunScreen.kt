package app.vanshajpahwa.sonora.ui.screen.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.first_run_artist_not_picked
import app.vanshajpahwa.sonora.resources.first_run_artist_picked
import app.vanshajpahwa.sonora.resources.first_run_done
import app.vanshajpahwa.sonora.resources.first_run_language_bengali
import app.vanshajpahwa.sonora.resources.first_run_language_english
import app.vanshajpahwa.sonora.resources.first_run_language_hindi
import app.vanshajpahwa.sonora.resources.first_run_language_punjabi
import app.vanshajpahwa.sonora.resources.first_run_language_tamil
import app.vanshajpahwa.sonora.resources.first_run_language_telugu
import app.vanshajpahwa.sonora.resources.first_run_language_urdu
import app.vanshajpahwa.sonora.resources.first_run_pick_more
import app.vanshajpahwa.sonora.resources.first_run_picked_count
import app.vanshajpahwa.sonora.resources.first_run_search_artists
import app.vanshajpahwa.sonora.resources.first_run_skip
import app.vanshajpahwa.sonora.resources.first_run_subtitle
import app.vanshajpahwa.sonora.resources.first_run_title
import app.vanshajpahwa.sonora.resources.popular
import app.vanshajpahwa.sonora.ui.component.ArtworkGlow
import app.vanshajpahwa.sonora.ui.component.ArtworkGlowBackground
import app.vanshajpahwa.sonora.ui.component.Chip
import app.vanshajpahwa.sonora.ui.component.ErrorState
import app.vanshajpahwa.sonora.ui.component.IconButton
import app.vanshajpahwa.sonora.ui.component.NoResultsState
import app.vanshajpahwa.sonora.ui.component.SkeletonArtist
import app.vanshajpahwa.sonora.ui.component.TextButton
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.glassSearchFieldBackground
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.FIRST_RUN_MIN_PICKS
import app.vanshajpahwa.sonora.viewModel.FirstRunArtist
import app.vanshajpahwa.sonora.viewModel.FirstRunGate
import app.vanshajpahwa.sonora.viewModel.FirstRunGrid
import app.vanshajpahwa.sonora.viewModel.FirstRunLanguage
import app.vanshajpahwa.sonora.viewModel.FirstRunStage
import app.vanshajpahwa.sonora.viewModel.FirstRunViewModel
import app.vanshajpahwa.sonora.viewModel.isSameArtist
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private val PageGutter = 16.dp
private const val GRID_COLUMNS = 3
private const val SKELETON_CELLS = 12

/**
 * The app in [content], with the first run picker over all of it while the picker is due.
 *
 * The picker is drawn over the app instead of being a destination in it, so the bottom bar and the
 * mini player are covered too and the app underneath keeps its place for when the picker closes.
 * Until it is known whether the picker is due the app is covered by the bare page, so a new user
 * never sees Home before the picker.
 */
@Composable
fun FirstRunFrame(
    gate: FirstRunGate = koinInject(),
    content: @Composable () -> Unit,
) {
    val stage by gate.stage.collectAsStateWithLifecycle()
    LaunchedEffect(gate) { gate.resolve() }
    val pickerShown = stage == FirstRunStage.Picker || stage == FirstRunStage.Preview
    Box(Modifier.fillMaxSize()) {
        // The covered app stays composed, so it is taken out of what a screen reader can reach.
        Box(Modifier.fillMaxSize().then(if (pickerShown) Modifier.clearAndSetSemantics { } else Modifier)) {
            content()
        }
        // Kept under the picker as well, so the app does not show through while the picker fades
        // in. A preview opens over a running app and has no cover.
        if (stage == FirstRunStage.Checking || stage == FirstRunStage.Picker) {
            // An empty pointer input still takes the touches, so none reach the app underneath.
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .pointerInput(Unit) {},
            )
        }
        AnimatedVisibility(visible = pickerShown, enter = fadeIn(), exit = fadeOut()) {
            FirstRunScreen()
        }
    }
}

@Composable
private fun FirstRunScreen(viewModel: FirstRunViewModel = koinViewModel()) {
    val languages by viewModel.languages.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val grid by viewModel.grid.collectAsStateWithLifecycle()
    val picked by viewModel.picked.collectAsStateWithLifecycle()

    val glass = rememberGlassTheme()
    val page = MaterialTheme.colorScheme.background
    // The glow alone is the backdrop source, and the search field beside it is the one glass part.
    val backdrop = rememberBackdrop(page)
    val focusManager = LocalFocusManager.current

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                // Takes every touch, so nothing reaches the app underneath, and a tap on empty
                // space puts the keyboard away.
                .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
    ) {
        if (glass) {
            ArtworkGlowBackground(ArtworkGlow.color, Modifier.matchParentSize().layerBackdrop(backdrop))
        } else {
            Box(Modifier.matchParentSize().background(page))
        }
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = { viewModel.skip() }) {
                    Text(
                        text = stringResource(Res.string.first_run_skip),
                        style = typo().labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = stringResource(Res.string.first_run_title),
                style = typo().titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = PageGutter),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.first_run_subtitle),
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = PageGutter),
            )
            Spacer(Modifier.height(16.dp))
            FirstRunSearchField(
                query = query,
                onQueryChange = { viewModel.setQuery(it) },
                onSearch = { focusManager.clearFocus() },
                backdrop = backdrop.takeIf { glass },
                modifier = Modifier.padding(horizontal = PageGutter),
            )
            // One chip would be a filter with nothing to switch to, so Popular alone is not drawn.
            if (languages.isNotEmpty()) {
                Row(
                    modifier =
                        Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = PageGutter)
                            .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Chip(
                        isSelected = language == null,
                        text = stringResource(Res.string.popular),
                    ) { viewModel.selectLanguage(null) }
                    languages.forEach { item ->
                        Chip(
                            isSelected = language == item,
                            text = stringResource(item.label()),
                        ) { viewModel.selectLanguage(item) }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
                val cellWidth = (maxWidth - PageGutter * 2) / GRID_COLUMNS
                val circle = (cellWidth - 24.dp).coerceIn(56.dp, 120.dp)
                when (val shown = grid) {
                    FirstRunGrid.Loading -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(GRID_COLUMNS),
                            contentPadding = PaddingValues(horizontal = PageGutter),
                            userScrollEnabled = false,
                        ) {
                            items(SKELETON_CELLS) {
                                SkeletonArtist(size = circle, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp))
                            }
                        }
                    }

                    FirstRunGrid.Failed -> {
                        ErrorState(onRetry = { viewModel.retry() }, modifier = Modifier.align(Alignment.Center))
                    }

                    is FirstRunGrid.Loaded -> {
                        if (shown.artists.isEmpty()) {
                            NoResultsState(query = query.trim(), modifier = Modifier.align(Alignment.TopCenter))
                        } else {
                            // A new list starts at its top.
                            val gridState = remember(shown.artists) { LazyGridState() }
                            LaunchedEffect(gridState) {
                                snapshotFlow { gridState.isScrollInProgress }.collect { scrolling ->
                                    if (scrolling) focusManager.clearFocus()
                                }
                            }
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(GRID_COLUMNS),
                                state = gridState,
                                contentPadding = PaddingValues(start = PageGutter, end = PageGutter, bottom = 8.dp),
                            ) {
                                items(shown.artists, key = { it.id }) { artist ->
                                    FirstRunArtistCell(
                                        artist = artist,
                                        picked = picked.any { it.isSameArtist(artist) },
                                        circle = circle,
                                        onToggle = { viewModel.toggle(artist) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            FirstRunBottomBar(
                pickedCount = picked.size,
                glass = glass,
                onDone = { viewModel.done() },
                modifier =
                    Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = PageGutter, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun FirstRunSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    backdrop: PlatformBackdrop?,
    modifier: Modifier = Modifier,
) {
    val textStyle = typo().labelLarge.copy(color = MaterialTheme.colorScheme.onBackground)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(48.dp)
                .then(
                    if (backdrop != null) {
                        Modifier.glassSearchFieldBackground(backdrop = backdrop, fallbackColor = glassPageCardFill())
                    } else {
                        Modifier
                            .clip(SonoraShapes.Capsule)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    },
                ).padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = SonoraIcons.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(Res.string.first_run_search_artists),
                    style = textStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = textStyle,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    imageVector = SonoraIcons.Close,
                    contentDescription = stringResource(Res.string.clear),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * One artist of the grid. The whole cell is the touch target. A picked artist draws its portrait
 * inside an accent ring with a tick on it, and its name in a heavier weight.
 */
@Composable
private fun FirstRunArtistCell(
    artist: FirstRunArtist,
    picked: Boolean,
    circle: Dp,
    onToggle: () -> Unit,
) {
    val description =
        stringResource(
            if (picked) Res.string.first_run_artist_picked else Res.string.first_run_artist_not_picked,
            artist.name,
        )
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(SonoraShapes.Container)
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.size(circle)) {
            AsyncImage(
                model = artist.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                error = rememberHolderPainter(),
                modifier =
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (picked) {
                                Modifier
                                    .border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    .padding(6.dp)
                            } else {
                                Modifier
                            },
                        ).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            )
            if (picked) {
                // The page coloured rim keeps the tick apart from the ring it sits on.
                Icon(
                    imageVector = SonoraIcons.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                            .background(MaterialTheme.colorScheme.background, CircleShape)
                            .padding(2.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .padding(4.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = artist.name,
            style = typo().bodyMedium.copy(fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .semantics { contentDescription = description },
        )
    }
}

/**
 * Below [FIRST_RUN_MIN_PICKS] picks, one capsule that says how many are needed and does nothing.
 * From there on, the count and the Done button.
 */
@Composable
private fun FirstRunBottomBar(
    pickedCount: Int,
    glass: Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (pickedCount < FIRST_RUN_MIN_PICKS) {
        Text(
            text = stringResource(Res.string.first_run_pick_more),
            style = typo().labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier =
                modifier
                    .fillMaxWidth()
                    .clip(SonoraShapes.Capsule)
                    .background(if (glass) glassPageCardFill() else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(vertical = 15.dp),
        )
    } else {
        Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.first_run_picked_count, pickedCount),
                style = typo().labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            // typo() styles carry the on-background colour, so the label on the accent states its own.
            Text(
                text = stringResource(Res.string.first_run_done),
                style = typo().labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1,
                modifier =
                    Modifier
                        .clip(SonoraShapes.Capsule)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(role = Role.Button, onClick = onDone)
                        .padding(horizontal = 44.dp, vertical = 15.dp),
            )
        }
    }
}

private fun FirstRunLanguage.label(): StringResource =
    when (this) {
        FirstRunLanguage.Punjabi -> Res.string.first_run_language_punjabi
        FirstRunLanguage.Hindi -> Res.string.first_run_language_hindi
        FirstRunLanguage.English -> Res.string.first_run_language_english
        FirstRunLanguage.Tamil -> Res.string.first_run_language_tamil
        FirstRunLanguage.Telugu -> Res.string.first_run_language_telugu
        FirstRunLanguage.Urdu -> Res.string.first_run_language_urdu
        FirstRunLanguage.Bengali -> Res.string.first_run_language_bengali
    }

package app.vanshajpahwa.sonora.ui.screen.spotify

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.spotify.ImportStatus
import app.vanshajpahwa.domain.spotify.SourceSong
import app.vanshajpahwa.domain.spotify.SpotifyLink
import app.vanshajpahwa.domain.spotify.SpotifyLogin
import app.vanshajpahwa.sonora.expect.textFromClipboard
import app.vanshajpahwa.sonora.expect.ui.TabBackHandler
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.spotify_import
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.ui.component.rememberCoverColors
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.LocalPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.login.SpotifyLoginDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.screen.other.largerArtwork
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.viewModel.SearchViewModel
import app.vanshajpahwa.sonora.viewModel.SpotifyImportViewModel
import com.mohamedrejeb.calf.core.LocalPlatformContext
import com.mohamedrejeb.calf.picker.FilePickerFileType
import com.mohamedrejeb.calf.picker.FilePickerSelectionMode
import com.mohamedrejeb.calf.picker.rememberFilePickerLauncher
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/** Opens a Spotify link or data file, shows what is in it, and then how far its import is. */
@Composable
fun SpotifyImportScreen(
    navController: NavController,
    link: String?,
    viewModel: SpotifyImportViewModel = koinViewModel(),
    searchViewModel: SearchViewModel = koinInject(),
) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val pick by viewModel.pick.collectAsStateWithLifecycle()
    val login by viewModel.login.collectAsStateWithLifecycle()
    // What the page showed when it was left, so it does not turn into the first page on its way out.
    var left by remember { mutableStateOf<ImportStatus?>(null) }
    var text by rememberSaveable { mutableStateOf(link.orEmpty().let { shared -> WEB_ADDRESS.find(shared)?.value ?: shared }) }
    var isLinkOpened by rememberSaveable { mutableStateOf(link == null) }
    var showsFileSteps by rememberSaveable { mutableStateOf(false) }
    val glass = rememberGlassTheme()
    val background = MaterialTheme.colorScheme.background
    val backdrop = rememberBackdrop(background)
    val context = LocalPlatformContext.current
    val filePicker =
        rememberFilePickerLauncher(type = FilePickerFileType.All, selectionMode = FilePickerSelectionMode.Single) { files ->
            files.firstOrNull()?.let { viewModel.open(it, context) }
        }

    // A shared link opens by itself, after the login too when one was needed first.
    LaunchedEffect(login, status?.phase) {
        if (isLinkOpened || login == null || status?.phase == ImportStatus.Phase.Running) return@LaunchedEffect
        if (status?.phase == ImportStatus.Phase.Finished) viewModel.finish()
        if (login == SpotifyLogin.Active) {
            isLinkOpened = true
            viewModel.open(text)
        }
    }

    val shown = left ?: status
    val isPreview = shown == null && pick.found.isNotEmpty()
    TabBackHandler(enabled = isPreview) { viewModel.clearPick() }

    // On glass the page takes the colour of what it is about: the list at first, then each song as it is found.
    val cover = if (shown != null) shown.latest.lastOrNull()?.cover ?: shown.cover else pick.found.singleOrNull()?.cover
    val colors = rememberCoverColors(if (glass) largerArtwork(cover) else null)
    val glow = colors?.glow?.takeIf { cover != null } ?: SonoraColors.PageGlow

    if (showsFileSteps) {
        SpotifyFileSheet(
            onChoose = {
                showsFileSteps = false
                filePicker.launch()
            },
            onDismiss = { showsFileSteps = false },
        )
    }
    Box(Modifier.fillMaxSize()) {
        GlassPageBody(glassTheme = glass, backdrop = backdrop, modifier = Modifier.fillMaxSize(), glowColor = glow) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.End))) {
                SonoraTopBar(
                    title = stringResource(Res.string.spotify_import),
                    onBack = { if (isPreview) viewModel.clearPick() else navController.navigateUp() },
                )
                when {
                    shown != null ->
                        ImportStatusBody(
                            status = shown,
                            glass = glass,
                            onPause = viewModel::pause,
                            onContinue = viewModel::resume,
                            onOpenPlaylist = { navController.navigate(LocalPlaylistDestination(it)) },
                            onOpenAlbum = { navController.navigate(AlbumDestination(it)) },
                            onSearch = { song ->
                                searchViewModel.openWith(song.searchWords())
                                navController.navigate(SearchDestination) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                }
                            },
                            onDone = {
                                left = status
                                navController.navigateUp()
                                viewModel.finish()
                            },
                        )

                    isPreview -> ImportPreviewBody(pick = pick, glass = glass, onToggle = viewModel::toggle, onImport = viewModel::start)

                    else ->
                        ImportPickBody(
                            pick = pick,
                            login = login,
                            glass = glass,
                            text = text,
                            onText = { new ->
                                // A whole link at once was pasted from the keyboard, not typed.
                                val pasted = new.length - text.length >= PASTED_LENGTH && SpotifyLink.find(new) != null
                                text = new
                                if (pasted) viewModel.open(new)
                            },
                            onPaste = {
                                val copied = textFromClipboard().orEmpty().trim()
                                text = WEB_ADDRESS.find(copied)?.value ?: copied
                                viewModel.open(copied)
                            },
                            onOpenLink = { viewModel.open(text) },
                            onOpenLiked = viewModel::openLikedSongs,
                            onOpenFile = { showsFileSteps = true },
                            onLogIn = { navController.navigate(SpotifyLoginDestination) { launchSingleTop = true } },
                        )
                }
            }
        }
    }
}

private fun SourceSong.searchWords() = listOfNotNull(title, artists.firstOrNull()).joinToString(" ")

private const val PASTED_LENGTH = 12

private val WEB_ADDRESS = Regex("""https?://\S+""")

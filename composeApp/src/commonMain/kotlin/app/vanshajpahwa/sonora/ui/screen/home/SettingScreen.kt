package app.vanshajpahwa.sonora.ui.screen.home

import app.vanshajpahwa.sonora.ui.navigation.destination.login.SpotifyLoginDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.SpotifyImportDestination
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.vanshajpahwa.sonora.ui.navigation.destination.library.FlightDestination
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.pinnedBarBackground
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.ImportProgress
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.ui.component.rememberAlexaMode
import app.vanshajpahwa.sonora.ui.component.rememberHiddenAlexaMode
import app.vanshajpahwa.sonora.expect.ui.UpdateInstallState
import app.vanshajpahwa.sonora.expect.ui.fileSaverResult
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.expect.ui.openEqResult
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.add_an_account
import app.vanshajpahwa.sonora.resources.app_name
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.custom_color
import app.vanshajpahwa.sonora.resources.guest
import app.vanshajpahwa.sonora.resources.import_data
import app.vanshajpahwa.sonora.resources.import_failed
import app.vanshajpahwa.sonora.resources.import_progress_songs
import app.vanshajpahwa.sonora.resources.import_reading_file
import app.vanshajpahwa.sonora.resources.import_result
import app.vanshajpahwa.sonora.resources.import_result_skipped
import app.vanshajpahwa.sonora.resources.log_out
import app.vanshajpahwa.sonora.resources.log_out_warning
import app.vanshajpahwa.sonora.resources.no_account
import app.vanshajpahwa.sonora.resources.search_settings
import app.vanshajpahwa.sonora.resources.settings
import app.vanshajpahwa.sonora.resources.signed_in
import app.vanshajpahwa.sonora.resources.third_party_libraries
import app.vanshajpahwa.sonora.resources.update_banner_version
import app.vanshajpahwa.sonora.resources.update_strip_title_latest
import app.vanshajpahwa.sonora.resources.warning
import app.vanshajpahwa.sonora.resources.youtube_account
import app.vanshajpahwa.sonora.ui.component.ActionButton
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.ui.component.LocalUpdateInstaller
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.ui.component.UpdateNotesSheet
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.GlassPinnedBar
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.startUpdate
import app.vanshajpahwa.sonora.ui.component.YouTubeAccountSheet
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.PeopleAlt
import app.vanshajpahwa.sonora.ui.icon.PlaylistAdd
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsCategoryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.component.SignInIntro
import app.vanshajpahwa.sonora.ui.screen.library.LibraryDynamicPlaylistType
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.parseThemeColorHex
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.ImportViewModel
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.eygraber.uri.toKmpUri
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.ChipColors
import com.mikepenz.aboutlibraries.ui.compose.LibraryDefaults
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.m3.libraryColors
import com.mikepenz.aboutlibraries.ui.compose.produceLibraries
import com.mohamedrejeb.calf.core.ExperimentalCalfApi
import com.mohamedrejeb.calf.io.getPath
import com.mohamedrejeb.calf.picker.FilePickerFileType
import com.mohamedrejeb.calf.picker.FilePickerSelectionMode
import com.mohamedrejeb.calf.picker.rememberFilePickerLauncher
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.ui.component.ConfirmDialog
import app.vanshajpahwa.sonora.ui.component.MultiPickerSheet
import app.vanshajpahwa.sonora.ui.component.PickerOption
import app.vanshajpahwa.sonora.ui.component.PickerSheet
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.ui.component.ProgressDialog
import app.vanshajpahwa.sonora.ui.component.SheetButton
import app.vanshajpahwa.sonora.ui.component.SheetPadding
import app.vanshajpahwa.sonora.ui.component.SheetText
import app.vanshajpahwa.sonora.ui.component.SonoraSheet
import app.vanshajpahwa.sonora.ui.component.SonoraTextField
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.viewModel.SettingAlertState

@OptIn(
    ExperimentalCoilApi::class,
    ExperimentalHazeMaterialsApi::class,
    FormatStringsInDatetimeFormats::class,
    ExperimentalCalfApi::class,
)
@Composable
fun SettingScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: SettingsViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
    category: SettingsCategory? = null,
) {
    val platformContext = LocalPlatformContext.current
    val pl = com.mohamedrejeb.calf.core.LocalPlatformContext.current
    val coroutineScope = rememberCoroutineScope()

    // Backup and restore
    val formatter =
        LocalDateTime.Format {
            byUnicodePattern("yyyyMMddHHmmss")
        }
    val appName = stringResource(Res.string.app_name)

    val backupLauncher =
        fileSaverResult(
            "${appName}_${
                now().format(
                    formatter,
                )
            }.backup",
            "application/octet-stream",
        ) { uri ->
            uri?.let {
                viewModel.backup(it.toKmpUri())
            }
        }

    val restoreLauncher =
        rememberFilePickerLauncher(
            type =
                FilePickerFileType.All,
            selectionMode = FilePickerSelectionMode.Single,
        ) { file ->
            file.firstOrNull()?.getPath(pl)?.toKmpUri()?.let {
                viewModel.restore(it)
            }
        }

    // Import playlists converted on the web. Unlike restore, the file is read through Calf's
    // KmpFile rather than a Uri, so no expect/actual is needed. The type stays All because a
    // converted.json arrives with whatever MIME its source assigned it, and an application/json
    // filter would hide it on some hosts.
    val importViewModel: ImportViewModel = koinViewModel()
    val importState by importViewModel.importState.collectAsStateWithLifecycle()
    val importLauncher =
        rememberFilePickerLauncher(
            type =
                FilePickerFileType.All,
            selectionMode = FilePickerSelectionMode.Single,
        ) { file ->
            file.firstOrNull()?.let {
                importViewModel.import(it, pl)
            }
        }

    // Open equalizer
    val resultLauncher = openEqResult(viewModel.getAudioSessionId())

    val alexaMode = rememberAlexaMode()
    val hiddenAlexaMode = rememberHiddenAlexaMode()
    val enableLiquidGlass by viewModel.enableLiquidGlass.collectAsStateWithLifecycle()
    val availableUpdate by sharedViewModel.availableUpdate.collectAsStateWithLifecycle()
    var showUpdateNotes by rememberSaveable { mutableStateOf(false) }
    val customThemeColorHex by sharedViewModel.getCustomThemeColor().collectAsStateWithLifecycle(DataStoreManager.DEFAULT_THEME_COLOR_HEX)
    var showColorPickerDialog by rememberSaveable { mutableStateOf(false) }

    val hazeState =
        rememberHazeState(
            blurEnabled = true,
        )

    var showYouTubeAccountDialog by rememberSaveable {
        mutableStateOf(false)
    }
    var showThirdPartyLibraries by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(true) {
        viewModel.getAllGoogleAccount()
    }

    var settingsQuery by rememberSaveable { mutableStateOf("") }

    // The first page lists the categories. Typing a query swaps them for every matching setting
    // from every category, so search reaches a setting whichever page it lives on.
    val searching = category == null && settingsQuery.isNotBlank()
    val shows: (SettingsCategory) -> Boolean = { searching || category == it }

    // Settings gets its own backdrop rather than reusing the app level one, for the same reason
    // Library and Home do: the nav graph is already wrapped in a layerBackdrop, so glass drawn
    // inside it would be sampling the layer it is drawing into and take the RuntimeShader down.
    // The source is the page body, and the pinned bar that samples it is a sibling of the body.
    val settingsGlass = enableLiquidGlass && getPlatform() == Platform.Android && isLiquidGlassSupported()
    val settingsBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val listState = rememberLazyListState()
    // The Appearance page holds its player preview above the list when the window has the height.
    val pinPreview = category == SettingsCategory.Appearance && appearancePreviewFits()

    LaunchedEffect(true) {
        viewModel.getData()
        viewModel.getThumbCacheSize(platformContext)
    }

    CompositionLocalProvider(
        LocalSettingsSearchQuery provides settingsQuery,
        LocalSettingsSectionHeaders provides (category?.showSectionHeaders ?: true),
    ) {
    GlassPageBody(settingsGlass, settingsBackdrop, Modifier.fillMaxSize()) {
    WithPinnedAppearancePreview(
        pinPreview,
        innerPadding,
        sharedViewModel,
        settingsGlass,
        listScrolled = { listState.canScrollBackward },
    ) {
    LazyColumn(
        state = listState,
        contentPadding = if (pinPreview) innerPadding.belowPinnedPreview() else innerPadding,
        modifier =
            Modifier
                .padding(horizontal = 16.dp)
                .hazeSource(hazeState),
    ) {
        if (!pinPreview) {
            item {
                Spacer(Modifier.height(64.dp))
            }
        }
        if (category == SettingsCategory.Appearance && !pinPreview) {
            item(key = "appearance_preview") {
                SettingsAppearancePreview(sharedViewModel = sharedViewModel, translucentCards = settingsGlass)
            }
        }
        if (category == null) {
            item(key = "settings_search") {
                SettingsSearchField(
                    query = settingsQuery,
                    onQueryChange = { settingsQuery = if (hiddenAlexaMode?.show(it) == true) "" else it },
                )
            }
            // Stays until the user is on the new version, even after Not now hides it from Home.
            availableUpdate?.let { update ->
                item(key = "update_available") {
                    Column(SettingsSectionModifier(settingsGlass)) {
                        SettingItem(
                            title = stringResource(Res.string.update_strip_title_latest),
                            subtitle = stringResource(Res.string.update_banner_version, update.version),
                            onClick = { showUpdateNotes = true },
                        )
                    }
                    if (showUpdateNotes) {
                        val installer = LocalUpdateInstaller.current
                        UpdateNotesSheet(
                            version = update.version,
                            notes = update.notes,
                            installState = installer?.state ?: UpdateInstallState.Idle,
                            onUpdate = { startUpdate(installer, update.data) },
                            onNotNow = {
                                sharedViewModel.skipUpdate(update.data.tagName)
                                showUpdateNotes = false
                            },
                            onDismiss = { showUpdateNotes = false },
                        )
                    }
                }
            }
            if (!searching) {
                item(key = "categories") {
                    SettingsCategoryList(
                        viewModel = viewModel,
                        translucentCards = settingsGlass,
                        onOpen = { navController.navigate(SettingsCategoryDestination(it.id)) },
                    )
                }
            }
        }
        if (shows(SettingsCategory.Appearance)) {
            item(key = "user_interface") {
                SettingsAppearanceSection(
                    viewModel = viewModel,
                    sharedViewModel = sharedViewModel,
                    translucentCards = settingsGlass,
                    onPickCustomColor = { showColorPickerDialog = true },
                )
            }
        }
        if (shows(SettingsCategory.Account)) {
            item(key = "content") {
                SettingsAccountSection(
                    viewModel = viewModel,
                    sharedViewModel = sharedViewModel,
                    translucentCards = settingsGlass,
                    onShowYouTubeAccounts = { showYouTubeAccountDialog = true },
                )
            }
            item(key = "spotify") {
                SettingsSpotifySection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                    onLogIn = { navController.navigate(SpotifyLoginDestination) { launchSingleTop = true } },
                    onImport = { navController.navigate(SpotifyImportDestination()) { launchSingleTop = true } },
                )
            }
        }
        if (shows(SettingsCategory.Sound)) {
            item(key = "streaming") {
                SettingsStreamingSection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                    onOpenFlight = { navController.navigate(FlightDestination) { launchSingleTop = true } },
                )
            }
        }
        if (shows(SettingsCategory.Privacy)) {
            item(key = "privacy") {
                SettingsPrivacySection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                )
            }
        }
        if (shows(SettingsCategory.Advanced)) {
            item(key = "network") {
                SettingsNetworkSection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                )
            }
        }
        if (shows(SettingsCategory.Advanced)) {
            item(key = "proxy") {
                SettingsProxySection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                )
            }
        }
        if (shows(SettingsCategory.Playback)) {
            item(key = "playback") {
                SettingsPlaybackSection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                    onOpenEqualizer = { coroutineScope.launch { resultLauncher.launch() } },
                )
            }
        }
        if (shows(SettingsCategory.Lyrics)) {
            item(key = "lyrics") {
                SettingsLyricsSection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                )
            }
        }
        if (shows(SettingsCategory.Advanced)) {
            item(key = "AI") {
                SettingsAiSection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                )
            }
        }
        if (shows(SettingsCategory.Advanced)) {
            item(key = "sponsor_block") {
                SettingsSponsorBlockSection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                )
            }
        }
        if (getPlatform() == Platform.Android) {
            if (shows(SettingsCategory.Storage)) {
                item(key = "storage") {
                    SettingsStorageSection(
                        viewModel = viewModel,
                        translucentCards = settingsGlass,
                        onOpenDownloads = {
                            navController.navigate(
                                LibraryDynamicPlaylistDestination(
                                    type = LibraryDynamicPlaylistType.Downloaded.toStringParams(),
                                ),
                            )
                        },
                    )
                }
            }
        }
        if (alexaMode != null && shows(SettingsCategory.Alexa)) {
            item(key = "alexa") {
                SettingsAlexaSection(viewModel = viewModel, translucentCards = settingsGlass, mode = alexaMode)
            }
        }
        if (shows(SettingsCategory.Backup)) {
            item(key = "backup") {
                SettingsBackupSection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
                    onBackup = { coroutineScope.launch { backupLauncher.launch() } },
                    onRestore = { coroutineScope.launch { restoreLauncher.launch() } },
                    onImport = { coroutineScope.launch { importLauncher.launch() } },
                )
            }
        }
        if (shows(SettingsCategory.About)) {
            item(key = "about_us") {
                SettingsAboutSection(
                    viewModel = viewModel,
                    sharedViewModel = sharedViewModel,
                    navController = navController,
                    translucentCards = settingsGlass,
                    onShowThirdPartyLibraries = { showThirdPartyLibraries = true },
                )
            }
        }
        item(key = "end") {
            EndOfPage()
        }
    }
    }
    }
    }
    importState?.let { progress ->
        ImportProgressDialog(
            progress = progress,
            onDismiss = importViewModel::dismiss,
        )
    }
    val basicAlert by viewModel.basicAlertData.collectAsStateWithLifecycle()
    basicAlert?.let { alert ->
        ConfirmDialog(
            title = alert.title,
            text = alert.message,
            confirmText = alert.confirm.first,
            onConfirm = {
                alert.confirm.second.invoke()
                viewModel.setBasicAlertData(null)
            },
            onDismiss = { viewModel.setBasicAlertData(null) },
            danger = alert.danger,
            dismissText = alert.dismiss,
        )
    }
    if (showColorPickerDialog) {
        CustomColorSheet(
            currentHex = customThemeColorHex,
            onPick = { argb ->
                sharedViewModel.setCustomThemeColor(argb)
                sharedViewModel.setThemeColorSource(DataStoreManager.THEME_COLOR_CUSTOM)
            },
            onDismiss = { showColorPickerDialog = false },
        )
    }
    if (showYouTubeAccountDialog) {
        YouTubeAccountSheet(viewModel = viewModel, onDismiss = { showYouTubeAccountDialog = false })
    }
    val alertData by viewModel.alertData.collectAsStateWithLifecycle()
    alertData?.let { alert ->
        SettingAlertSheet(alert = alert, onChange = viewModel::setAlertData)
    }

    if (showThirdPartyLibraries) {
        val libraries by produceLibraries {
            Res.readBytes("files/aboutlibraries.json").decodeToString()
        }
        SonoraSheet(
            onDismiss = { showThirdPartyLibraries = false },
            title = stringResource(Res.string.third_party_libraries),
            scrolls = false,
            fullHeight = true,
        ) {
            // Capture theme colors here: the ChipColors getters below run outside composition.
            val surfaceContainerHighestColor = MaterialTheme.colorScheme.surfaceContainerHighest
            val onSurfaceColor = MaterialTheme.colorScheme.onSurface
            LibrariesContainer(
                libraries?.copy(
                    libraries =
                        libraries
                            ?.libraries
                            ?.distinctBy {
                                it.name
                            }?.toImmutableList() ?: emptyList<Library>().toImmutableList(),
                ),
                Modifier.fillMaxSize(),
                colors =
                    LibraryDefaults.libraryColors(
                        licenseChipColors =
                            object : ChipColors {
                                override val containerColor: Color
                                    get() = surfaceContainerHighestColor
                                override val contentColor: Color
                                    get() = onSurfaceColor
                            },
                    ),
            )
        }
    }

    Box {
        GlassPinnedBar(
            backdrop = settingsBackdrop.takeIf { settingsGlass },
            // With the preview pinned the list starts under it, so nothing scrolls behind the bar.
            visible = { listState.canScrollBackward && !pinPreview },
            modifier = Modifier.matchParentSize(),
        )
        SonoraTopBar(
            title = stringResource(category?.title ?: Res.string.settings),
            onBack = { navController.navigateUp() },
            modifier =
                if (settingsGlass) {
                    Modifier
                } else {
                    Modifier
                        .pinnedBarBackground(null, hazeState)
                },
        )
    }
}

private val PresetThemeColors =
    listOf(
        "FF8ECAE6",
        "FF00A4FF",
        "FF9B72CF",
        "FFEF6C9B",
        "FFEF5350",
        "FFF4A340",
        "FFFFCA28",
        "FF66BB6A",
        "FF26A69A",
        "FFBDBDBD",
    )

/** Ten ready colours and a field for any other. [onPick] gets the colour as eight hex digits. */
@Composable
private fun CustomColorSheet(
    currentHex: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingHex by rememberSaveable { mutableStateOf(currentHex.takeLast(6)) }
    val parsedColor = parseThemeColorHex(pendingHex)
    val presets = remember { PresetThemeColors.mapNotNull { hex -> parseThemeColorHex(hex)?.let { hex to it } } }
    SonoraSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.custom_color),
        mainButton =
            SheetButton(text = stringResource(Res.string.change), enabled = parsedColor != null) {
                onPick("FF${pendingHex.takeLast(6).uppercase()}")
            },
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = SheetPadding)) {
            presets.chunked(5).forEach { rowColors ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    rowColors.forEach { (hex, color) ->
                        val isSelected = pendingHex.equals(hex.takeLast(6), ignoreCase = true)
                        Box(
                            modifier =
                                Modifier
                                    .padding(4.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape,
                                    ).clickable { pendingHex = hex.takeLast(6) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            SonoraTextField(
                value = pendingHex,
                onValueChange = { pendingHex = it.removePrefix("#").take(8).uppercase() },
                label = "HEX",
                prefix = "#",
                isError = parsedColor == null,
            )
        }
    }
}

/**
 * The sheet behind a setting that is typed, picked from a list or ticked from a list. [onChange]
 * keeps what is typed, and gets null when the sheet goes away.
 */
@Composable
internal fun SettingAlertSheet(
    alert: SettingAlertState,
    onChange: (SettingAlertState?) -> Unit,
) {
    val message = alert.message
    val field = alert.textField
    val pickOne = alert.selectOne
    val pickMany = alert.multipleSelect
    when {
        message == null && pickOne != null -> {
            val items = pickOne.listSelect
            PickerSheet(
                title = alert.title,
                options = items.mapIndexed { index, item -> PickerOption(index, item.second) },
                selected = items.indexOfFirst { it.first }.takeIf { it >= 0 },
                onSelect = { picked ->
                    alert.confirm.second(
                        alert.copy(
                            selectOne = pickOne.copy(listSelect = items.mapIndexed { index, item -> (index == picked) to item.second }),
                        ),
                    )
                },
                onDismiss = { onChange(null) },
            )
        }

        message == null && pickMany != null -> {
            val items = pickMany.listSelect
            MultiPickerSheet(
                title = alert.title,
                options = items.mapIndexed { index, item -> PickerOption(index, item.second) },
                selected = items.indices.filter { items[it].first }.toSet(),
                buttonText = alert.confirm.first,
                onConfirm = { picked ->
                    alert.confirm.second(
                        alert.copy(
                            multipleSelect =
                                pickMany.copy(listSelect = items.mapIndexed { index, item -> (index in picked) to item.second }),
                        ),
                    )
                },
                onDismiss = { onChange(null) },
            )
        }

        else -> {
            val verify = field?.verifyCodeBlock?.invoke(field.value) ?: (true to null)
            SonoraSheet(
                onDismiss = { onChange(null) },
                title = alert.title,
                mainButton =
                    SheetButton(text = alert.confirm.first, enabled = verify.first) {
                        alert.confirm.second(alert)
                    },
            ) {
                if (!message.isNullOrBlank()) SheetText(message)
                if (message != null && field != null) {
                    SonoraTextField(
                        value = field.value,
                        onValueChange = { onChange(alert.copy(textField = field.copy(value = it))) },
                        modifier = Modifier.padding(horizontal = SheetPadding, vertical = 6.dp),
                        label = field.label,
                        error = if (verify.first) null else verify.second.orEmpty(),
                        keyboardOptions = if (field.isSecret) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
                    )
                }
            }
        }
    }
}

/**
 * Progress and outcome of a playlist import.
 *
 * Only dismissible once the import has finished: cancelling mid-write would leave the database
 * half-populated with no way to tell the user which half.
 */
@Composable
private fun ImportProgressDialog(
    progress: ImportProgress,
    onDismiss: () -> Unit,
) {
    val finished = progress is ImportProgress.Success || progress is ImportProgress.Error
    val text =
        when (progress) {
            is ImportProgress.Preparing -> stringResource(Res.string.import_reading_file)

            is ImportProgress.Importing ->
                stringResource(Res.string.import_progress_songs, progress.processed, progress.total)

            is ImportProgress.Success -> {
                val made =
                    stringResource(
                        Res.string.import_result,
                        progress.result.playlistsCreated,
                        progress.result.songsImported,
                    )
                if (progress.result.skippedEntries > 0) {
                    made + "\n" + stringResource(Res.string.import_result_skipped, progress.result.skippedEntries)
                } else {
                    made
                }
            }

            is ImportProgress.Error -> progress.message
        }
    val done: (() -> Float)? =
        (progress as? ImportProgress.Importing)?.let { importing ->
            { if (importing.total > 0) importing.processed.toFloat() / importing.total else 0f }
        }
    ProgressDialog(
        title =
            stringResource(
                if (progress is ImportProgress.Error) Res.string.import_failed else Res.string.import_data,
            ),
        text = text,
        progress = done,
        showProgress = !finished,
        closeText = stringResource(Res.string.close),
        onDismiss = if (finished) onDismiss else null,
    )
}

/**
 * Section heading in Settings ("Interface", "Content", "Audio",...).
 *
 * Uppercase and medium weight, where these used to be bold mixed-case. A section heading labels the
 * group beneath it; set bold at 16sp it carried more weight than the setting titles it was
 * introducing, so the page read as a list of headings rather than a list of settings. The letter
 * spacing is what keeps uppercase legible once the weight comes down.
 */
/**
 * A section break has to out-measure a row break, or it does not read as a break at all.
 *
 * SettingItem pads 8.dp top and bottom, so consecutive rows sit 16.dp apart. The header padded 8.dp
 * vertically too, which put exactly 16.dp above it as well: the gap starting a new section was the
 * same size as the gap between two settings inside one, so a header attached itself to whatever was
 * above it.
 *
 * 28.dp top makes that gap 36.dp against the 16.dp between rows, better than twice the rhythm, which
 * is enough for the break to be read rather than measured. The bottom stays at 8.dp; the header
 * already sat close to its own first row and that was never the problem.
 */
// The card now owns the separation between sections, so the header only needs enough room to sit
// off the card's top edge. This was 28dp from when sections were flat on the page with nothing but
// whitespace dividing them, and left a visible gap above every heading once the cards arrived.
private val SECTION_HEADER_TOP_PADDING = 4.dp
private val SECTION_HEADER_BOTTOM_PADDING = 8.dp

/**
 * Search box at the top of settings.
 *
 * Sits in the scrolling list rather than pinned to the app bar. Settings is a screen people scroll
 * through to browse as often as they search it, and a permanently pinned field spends most of its
 * life taking a row away from the content while suggesting the list is too long to read.
 */
@Composable
private fun SettingsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    SonoraTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.padding(vertical = 8.dp),
        placeholder = stringResource(Res.string.search_settings),
        leading = { Icon(SonoraIcons.Search, contentDescription = null) },
        trailing =
            if (query.isNotEmpty()) {
                {
                    PlainIconButton(onClick = { onQueryChange("") }) {
                        Icon(SonoraIcons.Close, contentDescription = stringResource(Res.string.clear))
                    }
                }
            } else {
                null
            },
    )
}

@Composable
internal fun SettingSectionHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    // While a search is running the results are a flat list. Keeping the headers would leave a
    // column of category names with one row under each, or worse, headers with nothing under them
    // at all, since a header cannot know whether its own section matched.
    if (LocalSettingsSearchQuery.current.isNotBlank()) return
    if (!LocalSettingsSectionHeaders.current) return
    Text(
        text = text.uppercase(),
        style =
            typo().labelMedium.copy(
                fontWeight = FontWeight.Medium,
                
                letterSpacing = 1.sp,
            ),
        color = MaterialTheme.colorScheme.onBackground,
        // Padding is applied here rather than as the default value of [modifier]. As a default it
        // vanished the moment any caller passed a modifier of its own, which is a silent way to
        // lose the spacing on exactly one section and not notice.
        modifier =
            modifier
                .semantics { heading() }
                .padding(
                    top = SECTION_HEADER_TOP_PADDING,
                    bottom = SECTION_HEADER_BOTTOM_PADDING,
                ),
    )
}

/**
 * Whether section headings are drawn. A page that holds one section already carries its name in
 * the app bar, so only a page that gathers several unrelated sections keeps them.
 */
internal val LocalSettingsSectionHeaders = compositionLocalOf { true }

/**
 * The card each settings section sits in.
 *
 * Settings was the most default looking screen in the app: flat rows on flat black with nothing
 * grouping them. Giving each section a container surface is what makes the screen belong to the
 * same family as Home's cards and the analytics figures, and it costs no vertical space because the
 * rows were already padded.
 */
@Composable
internal fun SettingsSectionModifier(translucent: Boolean): Modifier {
    // No card while searching.
    //
    // A section cannot know whether any of its rows survived the query: SettingItem filters itself,
    // so a section whose rows all filtered out still drew its background and left an empty card
    // floating in the results. Section headers already hide during a search for the same reason,
    // because results read as one flat list rather than sparse groups, so the card goes with them.
    if (LocalSettingsSearchQuery.current.isNotBlank()) return Modifier.fillMaxWidth()

    return Modifier
        .fillMaxWidth()
        .padding(vertical = 6.dp)
        .clip(SonoraShapes.Container)
        // Never glass: a card is part of the page. With the glow behind the page the fill is a
        // thin veil instead of the solid container, so the glow tints the card.
        .background(if (translucent) glassPageCardFill() else MaterialTheme.colorScheme.surfaceContainer)
        .padding(horizontal = 16.dp, vertical = 8.dp)
}

package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import app.vanshajpahwa.sonora.ui.component.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.ImportProgress
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.UpdateInstallState
import app.vanshajpahwa.sonora.expect.ui.fileSaverResult
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.expect.ui.openEqResult
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.add_an_account
import app.vanshajpahwa.sonora.resources.app_name
import app.vanshajpahwa.sonora.resources.cancel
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
import app.vanshajpahwa.sonora.resources.ok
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
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.ui.component.UpdateNotesSheet
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.GlassPinnedBar
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.startUpdate
import app.vanshajpahwa.sonora.ui.component.titleMarquee
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Error
import app.vanshajpahwa.sonora.ui.icon.PeopleAlt
import app.vanshajpahwa.sonora.ui.icon.PlaylistAdd
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsCategoryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.login.LoginDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibraryDynamicPlaylistType
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.parseThemeColorHex
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.ImportViewModel
import app.vanshajpahwa.sonora.viewModel.SettingBasicAlertState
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
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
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

@OptIn(
    ExperimentalMaterial3Api::class,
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
    WithPinnedAppearancePreview(pinPreview, innerPadding, sharedViewModel, settingsGlass) {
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
                    onQueryChange = { settingsQuery = it },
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
        }
        if (shows(SettingsCategory.Sound)) {
            item(key = "streaming") {
                SettingsStreamingSection(
                    viewModel = viewModel,
                    translucentCards = settingsGlass,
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
    val basisAlertData by viewModel.basicAlertData.collectAsStateWithLifecycle()
    if (basisAlertData != null) {
        val alertBasicState = basisAlertData ?: return
        AlertDialog(
            onDismissRequest = { viewModel.setBasicAlertData(null) },
            title = {
                Text(
                    text = alertBasicState.title,
                    style = typo().titleSmall,
                )
            },
            text = {
                if (alertBasicState.message != null) {
                    Text(text = alertBasicState.message)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        alertBasicState.confirm.second.invoke()
                        viewModel.setBasicAlertData(null)
                    },
                ) {
                    Text(text = alertBasicState.confirm.first)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.setBasicAlertData(null)
                    },
                ) {
                    Text(text = alertBasicState.dismiss)
                }
            },
        )
    }
    if (showColorPickerDialog) {
        val presetColors =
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
        var pendingHex by rememberSaveable { mutableStateOf(customThemeColorHex.takeLast(6)) }
        val parsedColor = parseThemeColorHex(pendingHex)
        AlertDialog(
            onDismissRequest = { showColorPickerDialog = false },
            title = { Text(text = stringResource(Res.string.custom_color), style = typo().titleSmall) },
            text = {
                Column {
                    presetColors.chunked(5).forEach { rowColors ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            rowColors.forEach { hex ->
                                val color = parseThemeColorHex(hex) ?: Color.Gray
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
                    TextField(
                        value = pendingHex,
                        onValueChange = { pendingHex = it.removePrefix("#").take(8).uppercase() },
                        label = { Text("HEX") },
                        prefix = { Text("#") },
                        singleLine = true,
                        isError = parsedColor == null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = parsedColor != null,
                    onClick = {
                        parsedColor?.let {
                            val argb = "FF${pendingHex.takeLast(6).uppercase()}"
                            sharedViewModel.setCustomThemeColor(argb)
                            sharedViewModel.setThemeColorSource(DataStoreManager.THEME_COLOR_CUSTOM)
                        }
                        showColorPickerDialog = false
                    },
                ) { Text(text = stringResource(Res.string.change)) }
            },
            dismissButton = {
                TextButton(onClick = { showColorPickerDialog = false }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            },
        )
    }
    if (showYouTubeAccountDialog) {
        BasicAlertDialog(
            onDismissRequest = { },
            modifier = Modifier.wrapContentSize(),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = AlertDialogDefaults.TonalElevation,
                shadowElevation = 1.dp,
            ) {
                val googleAccounts by viewModel.googleAccounts.collectAsStateWithLifecycle(
                    minActiveState = Lifecycle.State.RESUMED,
                )
                LaunchedEffect(googleAccounts) {
                    Logger.w(
                        "SettingScreen",
                        "LaunchedEffect: ${
                            googleAccounts.data?.map {
                                it.name to it.isUsed
                            }
                        }",
                    )
                }
                LazyColumn(modifier = Modifier.padding(8.dp)) {
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                        ) {
                            IconButton(
                                onClick = { showYouTubeAccountDialog = false },
                                colors =
                                    IconButtonDefaults.iconButtonColors().copy(
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                modifier =
                                    Modifier
                                        .align(Alignment.CenterStart)
                                        .fillMaxHeight(),
                            ) {
                                Icon(SonoraIcons.Close, null, tint = MaterialTheme.colorScheme.onSurface)
                            }
                            Text(
                                stringResource(Res.string.youtube_account),
                                style = typo().titleMedium,
                                modifier =
                                    Modifier
                                        .align(Alignment.Center)
                                        .wrapContentHeight(align = Alignment.CenterVertically)
                                        .wrapContentWidth(),
                            )
                        }
                    }
                    if (googleAccounts is LocalResource.Success) {
                        val data = googleAccounts.data
                        if (data.isNullOrEmpty()) {
                            item {
                                Text(
                                    stringResource(Res.string.no_account),
                                    style = typo().bodyMedium,
                                    textAlign = TextAlign.Center,
                                    modifier =
                                        Modifier
                                            .padding(12.dp)
                                            .fillMaxWidth(),
                                )
                            }
                        } else {
                            items(data) {
                                Row(
                                    modifier =
                                        Modifier
                                            .padding(vertical = 8.dp)
                                            .clickable {
                                                viewModel.setUsedAccount(it)
                                            },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Spacer(Modifier.width(24.dp))
                                    AsyncImage(
                                        model =
                                            ImageRequest
                                                .Builder(LocalPlatformContext.current)
                                                .data(it.thumbnailUrl)
                                                .crossfade(550)
                                                .build(),
                                        placeholder = rememberVectorPainter(SonoraIcons.PeopleAlt),
                                        error = rememberVectorPainter(SonoraIcons.PeopleAlt),
                                        contentDescription = it.name,
                                        modifier =
                                            Modifier
                                                .size(48.dp)
                                                .clip(CircleShape),
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(it.name, style = typo().labelMedium, color = MaterialTheme.colorScheme.onBackground)
                                        Text(it.email, style = typo().bodySmall)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    AnimatedVisibility(it.isUsed) {
                                        Text(
                                            stringResource(Res.string.signed_in),
                                            style = typo().bodySmall,
                                            maxLines = 2,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.widthIn(0.dp, 64.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(24.dp))
                                }
                            }
                        }
                    } else {
                        item {
                            CenterLoadingBox(
                                Modifier
                                    .fillMaxWidth()
                                    .height(80.dp),
                            )
                        }
                    }
                    item {
                        Column {
                            ActionButton(
                                icon = SonoraIcons.PeopleAlt,
                                text = Res.string.guest,
                            ) {
                                viewModel.setUsedAccount(null)
                                showYouTubeAccountDialog = false
                            }
                            ActionButton(
                                icon = SonoraIcons.Close,
                                text = Res.string.log_out,
                            ) {
                                viewModel.setBasicAlertData(
                                    SettingBasicAlertState(
                                        title = runBlocking { getString(Res.string.warning) },
                                        message = runBlocking { getString(Res.string.log_out_warning) },
                                        confirm =
                                            runBlocking { getString(Res.string.log_out) } to {
                                                viewModel.logOutAllYouTube()
                                                showYouTubeAccountDialog = false
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            }
                            ActionButton(
                                icon = SonoraIcons.PlaylistAdd,
                                text = Res.string.add_an_account,
                            ) {
                                showYouTubeAccountDialog = false
                                navController.navigate(LoginDestination)
                            }
                        }
                    }
                }
            }
        }
    }
    val alertData by viewModel.alertData.collectAsStateWithLifecycle()
    if (alertData != null) {
        val alertState = alertData ?: return
        // AlertDialog
        AlertDialog(
            onDismissRequest = { viewModel.setAlertData(null) },
            title = {
                Text(
                    text = alertState.title,
                    style = typo().titleSmall,
                )
            },
            text = {
                if (alertState.message != null) {
                    Column {
                        Text(text = alertState.message)
                        if (alertState.textField != null) {
                            val verify =
                                alertState.textField.verifyCodeBlock?.invoke(
                                    alertState.textField.value,
                                ) ?: (true to null)
                            TextField(
                                value = alertState.textField.value,
                                onValueChange = {
                                    viewModel.setAlertData(
                                        alertState.copy(
                                            textField =
                                                alertState.textField.copy(
                                                    value = it,
                                                ),
                                        ),
                                    )
                                },
                                isError = !verify.first,
                                label = { Text(text = alertState.textField.label) },
                                supportingText = {
                                    if (!verify.first) {
                                        Text(
                                            modifier = Modifier.fillMaxWidth(),
                                            text = verify.second ?: "",
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                },
                                trailingIcon = {
                                    if (!verify.first) {
                                        SonoraIcons.Error
                                    }
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            vertical = 6.dp,
                                        ),
                            )
                        }
                    }
                } else if (alertState.selectOne != null) {
                    LazyColumn(
                        Modifier
                            .padding(vertical = 6.dp)
                            .heightIn(0.dp, 500.dp),
                    ) {
                        items(alertState.selectOne.listSelect) { item ->
                            val onSelect = {
                                viewModel.setAlertData(
                                    alertState.copy(
                                        selectOne =
                                            alertState.selectOne.copy(
                                                listSelect =
                                                    alertState.selectOne.listSelect.toMutableList().map {
                                                        if (it == item) {
                                                            true to it.second
                                                        } else {
                                                            false to it.second
                                                        }
                                                    },
                                            ),
                                    ),
                                )
                            }
                            Row(
                                Modifier
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        onSelect.invoke()
                                    }.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = item.first,
                                    onClick = {
                                        onSelect.invoke()
                                    },
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = item.second,
                                    style = typo().bodyMedium,
                                    maxLines = 1,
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
                        }
                    }
                } else if (alertState.multipleSelect != null) {
                    LazyColumn(
                        Modifier.padding(vertical = 6.dp),
                    ) {
                        items(alertState.multipleSelect.listSelect) { item ->
                            val onCheck = {
                                viewModel.setAlertData(
                                    alertState.copy(
                                        multipleSelect =
                                            alertState.multipleSelect.copy(
                                                listSelect =
                                                    alertState.multipleSelect.listSelect.toMutableList().map {
                                                        if (it == item) {
                                                            !it.first to it.second
                                                        } else {
                                                            it
                                                        }
                                                    },
                                            ),
                                    ),
                                )
                            }
                            Row(
                                Modifier
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        onCheck.invoke()
                                    }.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = item.first,
                                    onCheckedChange = {
                                        onCheck.invoke()
                                    },
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(text = item.second, style = typo().bodyMedium, maxLines = 1)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        alertState.confirm.second.invoke(alertState)
                        viewModel.setAlertData(null)
                    },
                    enabled =
                        if (alertState.textField?.verifyCodeBlock != null) {
                            alertState.textField.verifyCodeBlock
                                .invoke(
                                    alertState.textField.value,
                                ).first
                        } else {
                            true
                        },
                ) {
                    Text(text = alertState.confirm.first)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.setAlertData(null)
                    },
                ) {
                    Text(text = alertState.dismiss)
                }
            },
        )
    }

    if (showThirdPartyLibraries) {
        val libraries by produceLibraries {
            Res.readBytes("files/aboutlibraries.json").decodeToString()
        }
        val lazyListState = rememberLazyListState()
        val canScrollBackward by remember {
            derivedStateOf {
                lazyListState.canScrollBackward
            }
        }
        val sheetState =
            rememberModalBottomSheetState(
                skipPartiallyExpanded = true,
                confirmValueChange = {
                    !canScrollBackward
                },
            )
        val coroutineScope = rememberCoroutineScope()
        ModalBottomSheet(
            modifier =
                Modifier
                    .fillMaxHeight(),
            onDismissRequest = {
                showThirdPartyLibraries = false
            },
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = {},
            scrimColor = Color.Black.copy(alpha = .5f),
            sheetState = sheetState,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            shape = RectangleShape,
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
                lazyListState = lazyListState,
                contentPadding = innerPadding,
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
                header = {
                    item {
                        TopAppBar(
                            windowInsets = WindowInsets(0, 0, 0, 0),
                            title = {
                                Text(
                                    text =
                                        stringResource(
                                            Res.string.third_party_libraries,
                                        ),
                                    style = typo().titleMedium,
                                )
                            },
                            navigationIcon = {
                                Box(Modifier.padding(horizontal = 5.dp)) {
                                    RippleIconButton(
                                        SonoraIcons.ArrowBackIosNew,
                                        Modifier
                                            .size(32.dp),
                                        true,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                    ) {
                                        coroutineScope.launch {
                                            sheetState.hide()
                                            showThirdPartyLibraries = false
                                        }
                                    }
                                }
                            },
                        )
                    }
                },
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
        TopAppBar(
            title = {
                Text(
                    text =
                        stringResource(
                            category?.title ?: Res.string.settings,
                        ),
                    style = typo().titleMedium,
                )
            },
            navigationIcon = {
                Box(Modifier.padding(horizontal = 5.dp)) {
                    RippleIconButton(
                        SonoraIcons.ArrowBackIosNew,
                        Modifier
                            .size(32.dp),
                        true,
                        tint = MaterialTheme.colorScheme.onSurface,
                    ) {
                        navController.navigateUp()
                    }
                }
            },
            modifier =
                if (settingsGlass) {
                    Modifier
                } else {
                    Modifier
                        .hazeEffect(hazeState, style = HazeMaterials.ultraThin()) {
                            blurEnabled = true
                        }
                },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
        )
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
    AlertDialog(
        onDismissRequest = { if (finished) onDismiss() },
        properties =
            DialogProperties(
                dismissOnBackPress = finished,
                dismissOnClickOutside = finished,
            ),
        title = {
            Text(
                text =
                    stringResource(
                        if (progress is ImportProgress.Error) Res.string.import_failed else Res.string.import_data,
                    ),
                style = typo().titleSmall,
            )
        },
        text = {
            Column {
                when (progress) {
                    is ImportProgress.Preparing -> {
                        Text(
                            text = stringResource(Res.string.import_reading_file),
                            style = typo().bodyMedium,
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    is ImportProgress.Importing -> {
                        Text(
                            text = stringResource(Res.string.import_progress_songs, progress.processed, progress.total),
                            style = typo().bodyMedium,
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = {
                                if (progress.total > 0) progress.processed.toFloat() / progress.total else 0f
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    is ImportProgress.Success -> {
                        Text(
                            text =
                                stringResource(
                                    Res.string.import_result,
                                    progress.result.playlistsCreated,
                                    progress.result.songsImported,
                                ),
                            style = typo().bodyMedium,
                        )
                        if (progress.result.skippedEntries > 0) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(Res.string.import_result_skipped, progress.result.skippedEntries),
                                style = typo().bodySmall,
                            )
                        }
                    }

                    is ImportProgress.Error -> {
                        Text(
                            text = progress.message,
                            style = typo().bodyMedium,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (finished) {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(Res.string.ok))
                }
            }
        },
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
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        placeholder = { Text(stringResource(Res.string.search_settings)) },
        leadingIcon = {
            Icon(SonoraIcons.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(SonoraIcons.Close, contentDescription = stringResource(Res.string.clear))
                }
            }
        },
        singleLine = true,
        shape = SonoraShapes.Capsule,
        colors =
            TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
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
            modifier.padding(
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

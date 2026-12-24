package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.common.LIMIT_CACHE_SIZE
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.extension.bytesToMB
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.clear_canvas_cache
import app.vanshajpahwa.sonora.resources.clear_downloaded_cache
import app.vanshajpahwa.sonora.resources.clear_player_cache
import app.vanshajpahwa.sonora.resources.clear_thumbnail_cache
import app.vanshajpahwa.sonora.resources.database
import app.vanshajpahwa.sonora.resources.downloaded_cache
import app.vanshajpahwa.sonora.resources.free_space
import app.vanshajpahwa.sonora.resources.limit_player_cache
import app.vanshajpahwa.sonora.resources.other_app
import app.vanshajpahwa.sonora.resources.player_cache
import app.vanshajpahwa.sonora.resources.spotify_canvas_cache
import app.vanshajpahwa.sonora.resources.storage
import app.vanshajpahwa.sonora.resources.thumbnail_cache
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.md_theme_dark_primary
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingBasicAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.LocalPlatformContext
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalCoilApi::class)
@Composable
internal fun SettingsStorageSection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
) {
    val platformContext = LocalPlatformContext.current
    val localDensity = LocalDensity.current
    var width by rememberSaveable { mutableIntStateOf(0) }
    val spotifyLoggedIn by viewModel.spotifyLogIn.collectAsStateWithLifecycle()
    val playerCache by viewModel.cacheSize.collectAsStateWithLifecycle()
    val downloadedCache by viewModel.downloadedCacheSize.collectAsStateWithLifecycle()
    val thumbnailCache by viewModel.thumbCacheSize.collectAsStateWithLifecycle()
    val canvasCache by viewModel.canvasCacheSize.collectAsStateWithLifecycle()
    val limitPlayerCache by viewModel.playerCacheLimit.collectAsStateWithLifecycle()
    val fraction by viewModel.fraction.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.storage))
        SettingItem(
            title = stringResource(Res.string.player_cache),
            subtitle = "${playerCache.bytesToMB()} MB",
            onClick = {
                viewModel.setBasicAlertData(
                    SettingBasicAlertState(
                        title = runBlocking { getString(Res.string.clear_player_cache) },
                        message = null,
                        confirm =
                            runBlocking { getString(Res.string.clear) } to {
                                viewModel.clearPlayerCache()
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = stringResource(Res.string.downloaded_cache),
            subtitle = "${downloadedCache.bytesToMB()} MB",
            onClick = {
                viewModel.setBasicAlertData(
                    SettingBasicAlertState(
                        title = runBlocking { getString(Res.string.clear_downloaded_cache) },
                        message = null,
                        confirm =
                            runBlocking { getString(Res.string.clear) } to {
                                viewModel.clearDownloadedCache()
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = stringResource(Res.string.thumbnail_cache),
            subtitle = "${thumbnailCache.bytesToMB()} MB",
            onClick = {
                viewModel.setBasicAlertData(
                    SettingBasicAlertState(
                        title = runBlocking { getString(Res.string.clear_thumbnail_cache) },
                        message = null,
                        confirm =
                            runBlocking { getString(Res.string.clear) } to {
                                viewModel.clearThumbnailCache(platformContext)
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        // Only when Spotify is actually connected. Canvas art is genuinely fetched from
        // Spotify, so this is a real cache and not dead weight, but listing it to someone
        // who has never linked an account advertises storage they cannot have used.
        if (spotifyLoggedIn) {
        SettingItem(
            title = stringResource(Res.string.spotify_canvas_cache),
            subtitle = "${canvasCache.bytesToMB()} MB",
            onClick = {
                viewModel.setBasicAlertData(
                    SettingBasicAlertState(
                        title = runBlocking { getString(Res.string.clear_canvas_cache) },
                        message = null,
                        confirm =
                            runBlocking { getString(Res.string.clear) } to {
                                viewModel.clearCanvasCache()
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        }
        SettingItem(
            title = stringResource(Res.string.limit_player_cache),
            subtitle = LIMIT_CACHE_SIZE.getItemFromData(limitPlayerCache).toString(),
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.limit_player_cache) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    LIMIT_CACHE_SIZE.items.map { item ->
                                        (item == LIMIT_CACHE_SIZE.getItemFromData(limitPlayerCache)) to item.toString()
                                    },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                viewModel.setPlayerCacheLimit(
                                    LIMIT_CACHE_SIZE.getDataFromItem(state.selectOne?.getSelected()),
                                )
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        // Not a setting, so it has nothing to match a search against.
        if (LocalSettingsSearchQuery.current.isBlank()) {
            Box(
                Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 16.dp,
                ),
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(SonoraShapes.Container)
                            .onGloballyPositioned { layoutCoordinates ->
                                with(localDensity) {
                                    width =
                                        layoutCoordinates.size.width
                                            .toDp()
                                            .value
                                            .toInt()
                                }
                            },
                ) {
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .width(
                                        (fraction.otherApp * width).dp,
                                    ).background(
                                        md_theme_dark_primary,
                                    ).fillMaxHeight(),
                        )
                    }
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .width(
                                        (fraction.downloadCache * width).dp,
                                    ).background(
                                        Color(0xD540FF17),
                                    ).fillMaxHeight(),
                        )
                    }
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .width(
                                        (fraction.playerCache * width).dp,
                                    ).background(
                                        Color(0xD5FFFF00),
                                    ).fillMaxHeight(),
                        )
                    }
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .width(
                                        (fraction.canvasCache * width).dp,
                                    ).background(
                                        Color.Cyan,
                                    ).fillMaxHeight(),
                        )
                    }
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .width(
                                        (fraction.thumbCache * width).dp,
                                    ).background(
                                        Color.Magenta,
                                    ).fillMaxHeight(),
                        )
                    }
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .width(
                                        (fraction.appDatabase * width).dp,
                                    ).background(
                                        Color.White,
                                    ),
                        )
                    }
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .width(
                                        (fraction.freeSpace * width).dp,
                                    ).background(
                                        Color.DarkGray,
                                    ).fillMaxHeight(),
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            md_theme_dark_primary,
                        ),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.other_app), style = typo().bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            Color.Green,
                        ),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.downloaded_cache), style = typo().bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            Color.Yellow,
                        ),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.player_cache), style = typo().bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            Color.Cyan,
                        ),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.spotify_canvas_cache), style = typo().bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            Color.Magenta,
                        ),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.thumbnail_cache), style = typo().bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            Color.White,
                        ),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.database), style = typo().bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            Color.LightGray,
                        ),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(Res.string.free_space), style = typo().bodySmall)
            }
        }
    }
}

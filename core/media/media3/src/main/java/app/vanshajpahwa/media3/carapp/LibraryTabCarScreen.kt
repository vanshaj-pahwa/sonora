package app.vanshajpahwa.media3.carapp

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridSection
import androidx.car.app.model.Row
import androidx.car.app.model.RowSection
import androidx.car.app.model.SectionedItemTemplate
import androidx.car.app.model.Tab
import androidx.car.app.model.TabContents
import androidx.car.app.model.TabTemplate
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaBrowser
import com.google.common.util.concurrent.ListenableFuture
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.R
import app.vanshajpahwa.media3.service.callback.CarBrowseChanges
import app.vanshajpahwa.media3.service.callback.CarMediaIds
import app.vanshajpahwa.media3.service.callback.CarMediaItems
import app.vanshajpahwa.media3.utils.CoilBitmapLoader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Library root tab bar: Home, Favourites, Playlists, Downloaded.
 *
 * Every tab draws the list the browse tree serves for its id, read through the session's browser,
 * so this surface and the classic one show the same content. Home lays its list out in titled
 * sections, a grid for tiles and rows for songs, taking the title and the style from each item.
 * The other tabs are one untitled section of the same template, with the credit row in a section of
 * its own under it. A browsable item pushes [MediaListCarScreen]; a playable one
 * plays and lands on the playback screen.
 */
@UnstableApi
internal class LibraryTabCarScreen(
    carContext: CarContext,
    private val browserProvider: () -> ListenableFuture<MediaBrowser>,
) : Screen(carContext),
    KoinComponent {
    private val handler: MediaPlayerHandler by inject()
    private val screenScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val bitmapLoader = CoilBitmapLoader(carContext, screenScope)

    private var activeTabId: String = CarMediaIds.HOME

    // Key absent = not requested yet; null value = loading; list = loaded
    private val tabChildren = mutableMapOf<String, List<MediaItem>?>()

    // This screen lives for the whole car session — a transient failure must
    // not leave a tab empty forever, so re-selecting a failed tab retries
    private val failedTabs = mutableSetOf<String>()
    private val artwork = mutableMapOf<String, CarIcon>()
    private var invalidatePending = false

    init {
        lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onDestroy(owner: LifecycleOwner) {
                    screenScope.cancel()
                }
            },
        )
        loadTab(CarMediaIds.HOME)
        screenScope.launch {
            handler.nowPlaying.collect { invalidate() }
        }
        // A list that has changed behind a tab is read again; what is on screen stays until the
        // new list is in, so a refresh never shows a spinner.
        screenScope.launch {
            CarBrowseChanges.parents.collect { parentId ->
                if (tabChildren.containsKey(parentId)) loadTab(parentId, reload = true)
            }
        }
    }

    /**
     * Home can carry dozens of artworks; refreshing per image would flood
     * the host with full-template payloads, so arrivals coalesce into one
     * invalidate per batch window.
     */
    private fun requestInvalidate() {
        if (invalidatePending) return
        invalidatePending = true
        screenScope.launch {
            delay(ARTWORK_INVALIDATE_BATCH_MS)
            invalidatePending = false
            invalidate()
        }
    }

    private fun loadTab(
        tabId: String,
        reload: Boolean = false,
    ) {
        if (!reload && tabChildren.containsKey(tabId)) return
        if (!tabChildren.containsKey(tabId)) tabChildren[tabId] = null
        screenScope.launch {
            val items =
                try {
                    browserProvider()
                        .await()
                        // The library callback returns whole lists and media3 rejects
                        // results larger than the requested pageSize
                        .getChildren(tabId, 0, Int.MAX_VALUE, null)
                        .await()
                        .value
                        ?.toList()
                        ?: emptyList()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Logger.e(TAG, "getChildren($tabId) failed: ${e.message}")
                    // A refresh that fails keeps the list already on screen.
                    if (tabChildren[tabId] != null) return@launch
                    failedTabs.add(tabId)
                    emptyList()
                }
            tabChildren[tabId] = items
            invalidate()
            loadArtworkInto(
                scope = screenScope,
                bitmapLoader = bitmapLoader,
                items = items,
                limit = carContext.listContentLimit(),
                artwork = artwork,
                maxSize = if (tabId == CarMediaIds.HOME) TILE_ARTWORK_PX else ROW_ARTWORK_PX,
            ) {
                requestInvalidate()
            }
        }
    }

    override fun onGetTemplate(): Template {
        val templateBuilder =
            TabTemplate
                .Builder(
                    object : TabTemplate.TabCallback {
                        override fun onTabSelected(tabContentId: String) {
                            if (failedTabs.remove(tabContentId)) {
                                tabChildren.remove(tabContentId)
                            }
                            activeTabId = tabContentId
                            loadTab(tabContentId)
                            invalidate()
                        }
                    },
                ).setHeaderAction(Action.APP_ICON)
        TABS.forEach { tab ->
            templateBuilder.addTab(
                Tab
                    .Builder()
                    .setContentId(tab.contentId)
                    .setTitle(carContext.getString(tab.titleRes))
                    .setIcon(
                        CarIcon
                            .Builder(IconCompat.createWithResource(carContext, tab.iconRes))
                            .build(),
                    ).build(),
            )
        }
        val content =
            if (activeTabId == CarMediaIds.HOME) {
                buildHomeSections()
            } else {
                buildActiveTabRows()
            }
        return templateBuilder
            .setTabContents(TabContents.Builder(content).build())
            .setActiveTabContentId(activeTabId)
            .build()
    }

    /**
     * Home: a run of items that share a title and a style becomes one section. The title is shown
     * on the first section of a group only, so tiles followed by rows under one title read as one
     * block.
     */
    private fun buildHomeSections(): Template {
        val items = tabChildren[CarMediaIds.HOME]
        if (items == null) {
            return SectionedItemTemplate
                .Builder()
                .addAction(searchFab())
                .addAction(nowPlayingFab())
                .setLoading(true)
                .build()
        }
        if (items.isEmpty()) return buildActiveTabRows()
        val builder =
            SectionedItemTemplate
                .Builder()
                .addAction(searchFab())
                .addAction(nowPlayingFab())
        val nowPlayingId = handler.nowPlaying.value?.mediaId
        var titled: String? = null
        var index = 0
        val shown = items.take(contentLimit())
        while (index < shown.size) {
            val group = CarMediaItems.groupOf(shown[index])
            val grid = CarMediaItems.isGrid(shown[index])
            var end = index
            while (end < shown.size && CarMediaItems.groupOf(shown[end]) == group && CarMediaItems.isGrid(shown[end]) == grid) {
                end++
            }
            val run = shown.subList(index, end)
            val title = group?.takeIf { it.isNotBlank() && it != titled }
            titled = group
            if (grid) {
                val section = GridSection.Builder().setItemSize(HOME_TILE_SIZE)
                title?.let { section.setTitle(it) }
                run.take(MAX_GRID_ITEMS_PER_SECTION).forEach { section.addItem(buildGridItem(it)) }
                builder.addSection(section.build())
            } else {
                val section = RowSection.Builder()
                title?.let { section.setTitle(it) }
                run.forEach { section.addItem(buildRow(it, nowPlayingId)) }
                builder.addSection(section.build())
            }
            index = end
        }
        return builder.addSection(creditSection()).build()
    }

    private fun buildGridItem(item: MediaItem): GridItem {
        val metadata = item.mediaMetadata
        val title = metadata.title?.toString().orEmpty().ifBlank { item.mediaId }
        // GridItem requires an image at build time — placeholder until artwork lands
        val image =
            artwork[item.mediaId]
                ?: carContext.resourceArtwork(item, tinted = false)
                ?: CarIcon
                    .Builder(IconCompat.createWithResource(carContext, R.drawable.ic_car_album))
                    .setTint(CarColor.DEFAULT)
                    .build()
        return GridItem
            .Builder()
            .setTitle(title)
            .apply {
                (metadata.subtitle ?: metadata.artist)
                    ?.toString()
                    ?.takeIf { it.isNotBlank() }
                    ?.let { setText(it) }
            }.setImage(image, GridItem.IMAGE_TYPE_LARGE)
            .setOnClickListener { open(item) }
            .build()
    }

    private fun buildRow(
        item: MediaItem,
        nowPlayingId: String?,
    ) = carContext.mediaRow(item, artwork[item.mediaId], isPlaying(item, nowPlayingId)) { open(item) }

    // Browse media ids are paths ("favorite/{videoId}"); nowPlaying uses the bare videoId
    private fun isPlaying(
        item: MediaItem,
        nowPlayingId: String?,
    ) = item.mediaMetadata.isBrowsable != true &&
        !CarMediaIds.isAction(item.mediaId) &&
        CarMediaIds.videoOf(item.mediaId) == nowPlayingId

    private fun open(item: MediaItem) {
        if (item.mediaMetadata.isBrowsable == true) {
            val title = item.mediaMetadata.title?.toString().orEmpty().ifBlank { item.mediaId }
            screenManager.push(MediaListCarScreen(carContext, browserProvider, item.mediaId, title))
        } else {
            playViaBrowser(carContext, browserProvider(), item, TAG)
            // This screen is the stack root, so the playback screen goes on top
            screenManager.push(NowPlayingCarScreen(carContext))
        }
    }

    private fun buildActiveTabRows(): SectionedItemTemplate {
        val builder =
            SectionedItemTemplate
                .Builder()
                .addAction(searchFab())
                .addAction(nowPlayingFab())
        val children = tabChildren[activeTabId] ?: return builder.setLoading(true).build()
        val nowPlayingId = handler.nowPlaying.value?.mediaId
        val section = RowSection.Builder()
        if (children.isEmpty()) {
            section.addItem(emptyTabRow())
        }
        children.take(contentLimit()).forEach { item ->
            section.addItem(buildRow(item, nowPlayingId))
        }
        return builder
            .addSection(section.build())
            .addSection(creditSection())
            .build()
    }

    /** One slot is kept for the credit row, so it adds to the list instead of pushing a song out. */
    private fun contentLimit() = (carContext.listContentLimit() - 1).coerceAtLeast(1)

    private fun creditSection() =
        RowSection
            .Builder()
            .addItem(carContext.creditRow(variant = TABS.indexOfFirst { it.contentId == activeTabId }))
            .build()

    private fun emptyTabRow(): Row =
        when {
            activeTabId == CarMediaIds.FAVORITE && activeTabId !in failedTabs -> {
                carContext.emptyRow(R.drawable.ic_car_favourites, R.string.car_no_favourites, R.string.car_no_favourites_hint)
            }

            activeTabId == CarMediaIds.DOWNLOADED && activeTabId !in failedTabs -> {
                carContext.emptyRow(R.drawable.ic_car_downloaded, R.string.car_no_downloads, R.string.car_no_downloads_hint)
            }

            else -> {
                Row.Builder().setTitle(carContext.getString(R.string.car_nothing_to_show)).build()
            }
        }

    // List templates allow up to 2 floating actions: search on top of the
    // equalizer panel (MFT-1)
    private fun searchFab(): Action =
        Action
            .Builder()
            .setIcon(
                CarIcon
                    .Builder(IconCompat.createWithResource(carContext, R.drawable.ic_car_search))
                    .build(),
            )
            // FAB constraint: custom actions must declare a background color
            .setBackgroundColor(CarColor.PRIMARY)
            .setOnClickListener {
                screenManager.push(SearchCarScreen(carContext, browserProvider))
            }.build()

    // Standard identity so the host draws the equalizer panel; navigating on
    // tap is the app's job via the listener
    private fun nowPlayingFab(): Action =
        Action
            .Builder(Action.MEDIA_PLAYBACK)
            .setOnClickListener {
                screenManager.push(NowPlayingCarScreen(carContext))
            }.build()

    private data class LibraryTab(
        val contentId: String,
        val titleRes: Int,
        val iconRes: Int,
    )

    private companion object {
        private const val TAG = "LibraryTabCarScreen"
        private const val MAX_GRID_ITEMS_PER_SECTION = 12
        private const val ARTWORK_INVALIDATE_BATCH_MS = 300L

        /** Four tiles across on a wide screen. */
        private const val HOME_TILE_SIZE = GridSection.ITEM_SIZE_LARGE
        private val TABS =
            listOf(
                LibraryTab(CarMediaIds.HOME, R.string.home, R.drawable.ic_car_home),
                LibraryTab(CarMediaIds.FAVORITE, R.string.favorites, R.drawable.ic_car_favourites),
                LibraryTab(CarMediaIds.PLAYLIST, R.string.playlists, R.drawable.ic_car_playlists),
                LibraryTab(CarMediaIds.DOWNLOADED, R.string.downloaded, R.drawable.ic_car_downloaded),
            )
    }
}

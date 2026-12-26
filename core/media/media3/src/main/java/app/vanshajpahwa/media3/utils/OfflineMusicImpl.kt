package app.vanshajpahwa.media3.utils

import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
import app.vanshajpahwa.common.MERGING_DATA_TYPE
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.mediaservice.handler.OfflineIds
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.media3.extension.isFullyCached
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
@UnstableApi
internal class OfflineMusicImpl(
    private val playerCache: SimpleCache,
    evictor: SongCacheEvictor,
    downloads: DownloadHandler,
    networkWatcher: NetworkWatcher,
) : OfflineMusic {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override val network: StateFlow<NetworkKind> = networkWatcher.kind

    private val _ids = MutableStateFlow(OfflineIds())
    override val ids: StateFlow<OfflineIds> = _ids

    init {
        scope.launch {
            val downloaded =
                downloads.downloads
                    .map { map -> map.filterValues { it.first?.state == DownloadHandler.STATE_COMPLETED }.keys }
                    .distinctUntilChanged()
            // A song arrives in several pieces, so the check waits until they stop coming.
            val stored = evictor.changes.debounce(SETTLE_MS).onStart { emit(Unit) }.map { fullSongs() }.distinctUntilChanged()
            combine(downloaded, stored) { saved, played -> OfflineIds(saved, played - saved, ready = true) }.collect { _ids.value = it }
        }
    }

    private fun fullSongs(): Set<String> =
        playerCache.keys
            .filter { !it.startsWith(MERGING_DATA_TYPE.VIDEO) && playerCache.isFullyCached(it, 0) }
            .toSet()

    override fun canPlay(videoId: String): Boolean = ids.value.canPlay(videoId) || playerCache.isFullyCached(videoId, 0)

    private companion object {
        const val SETTLE_MS = 1_500L
    }
}

package app.vanshajpahwa.sonora.ui.component

import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.offline_song_not_saved
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.mediaservice.handler.OfflineIds
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** What a song that cannot play right now is dimmed to. */
const val NOT_PLAYABLE_ALPHA = 0.4f

/** The songs that play without a connection, while there is none. Null while there is one. */
val LocalOfflineIds = compositionLocalOf<OfflineIds?> { null }

@Composable
fun rememberOfflineIds(offline: OfflineMusic = koinInject()): OfflineIds? {
    val network by offline.network.collectAsStateWithLifecycle()
    val ids by offline.ids.collectAsStateWithLifecycle()
    return ids.takeIf { network == NetworkKind.None }
}

/** False only for a song that is not on the phone while there is no connection. */
@Composable
fun canPlayNow(videoId: String): Boolean = LocalOfflineIds.current?.canPlay(videoId) ?: true

/** [onPlay], or for a song that cannot play right now a message that says why. */
@Composable
fun playOrExplain(
    playable: Boolean,
    onPlay: () -> Unit,
): () -> Unit {
    if (playable) return onPlay
    val message = stringResource(Res.string.offline_song_not_saved)
    return { AppSnackbar.show(AppSnackbarMessage(message)) }
}

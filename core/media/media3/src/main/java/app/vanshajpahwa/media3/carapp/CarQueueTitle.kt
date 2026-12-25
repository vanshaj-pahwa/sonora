package app.vanshajpahwa.media3.carapp

import android.content.Context
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.mediaservice.handler.titleFor
import app.vanshajpahwa.media3.R

/** The name of the queue as the player shows it, or a plain "Queue" when it has none. */
internal fun Context.carQueueTitle(
    queue: QueueData.Data?,
    playingId: String?,
): String = queue?.titleFor(playingId)?.takeIf { it.isNotBlank() } ?: getString(R.string.car_queue)

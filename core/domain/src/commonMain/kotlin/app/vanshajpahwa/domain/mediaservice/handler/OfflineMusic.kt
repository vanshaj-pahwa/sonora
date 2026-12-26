package app.vanshajpahwa.domain.mediaservice.handler

import kotlinx.coroutines.flow.StateFlow

enum class NetworkKind { None, Metered, Unmetered }

data class OfflineIds(
    /** Songs that were downloaded. */
    val downloaded: Set<String> = emptySet(),
    /** Songs kept in full from playing them, without the ones that were downloaded. */
    val played: Set<String> = emptySet(),
    /** False until the phone has been searched, when nothing can be said to be missing. */
    val ready: Boolean = false,
) {
    /** Files on the phone play as they are, so only a YouTube id can be missing. */
    fun canPlay(videoId: String): Boolean = !ready || "://" in videoId || videoId in downloaded || videoId in played
}

/** What can play without a connection, and whether there is one. */
interface OfflineMusic {
    val network: StateFlow<NetworkKind>

    val ids: StateFlow<OfflineIds>

    /** Whether a song plays without a connection. */
    fun canPlay(videoId: String): Boolean
}

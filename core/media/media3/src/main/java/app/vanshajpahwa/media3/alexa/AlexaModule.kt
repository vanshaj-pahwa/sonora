package app.vanshajpahwa.media3.alexa

import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
import app.vanshajpahwa.common.Config.DOWNLOAD_CACHE
import app.vanshajpahwa.common.Config.PLAYER_CACHE
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaMode
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.binds
import org.koin.dsl.module

internal val ALEXA_HTTP = named("alexaHttp")

@UnstableApi
internal val alexaModule =
    module {
        // Started here too, for the first opening after the app was stopped by force.
        single(createdAtStart = true) { AlexaModeImpl(androidContext()).also { it.startIfOn() } } binds arrayOf(AlexaMode::class)
        single(ALEXA_HTTP) { OkHttpClient() }
        single {
            SongFinder(
                context = androidContext(),
                songs = get(),
                search = get(),
                artists = get(),
                albums = get(),
                playlists = get(),
                ownPlaylists = get(),
                streams = get(),
                offline = get(),
                downloadCache = get<SimpleCache>(named(DOWNLOAD_CACHE)),
                playerCache = get<SimpleCache>(named(PLAYER_CACHE)),
                network = get(),
                http = get(ALEXA_HTTP),
                player = { get() },
            )
        }
    }

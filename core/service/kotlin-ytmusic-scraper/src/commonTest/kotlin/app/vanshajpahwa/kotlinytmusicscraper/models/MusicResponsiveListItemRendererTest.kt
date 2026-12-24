package app.vanshajpahwa.kotlinytmusicscraper.models

import app.vanshajpahwa.kotlinytmusicscraper.models.WatchEndpoint.WatchEndpointMusicSupportedConfigs.WatchEndpointMusicConfig
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MusicResponsiveListItemRendererTest {
    private fun renderer(musicVideoType: String?) =
        MusicResponsiveListItemRenderer(
            badges = null,
            fixedColumns = null,
            flexColumns = emptyList(),
            thumbnail = null,
            menu = null,
            playlistItemData = null,
            overlay = null,
            navigationEndpoint =
                NavigationEndpoint(
                    watchEndpoint =
                        WatchEndpoint(
                            videoId = "id",
                            watchEndpointMusicSupportedConfigs =
                                musicVideoType?.let {
                                    WatchEndpoint.WatchEndpointMusicSupportedConfigs(WatchEndpointMusicConfig(it))
                                },
                        ),
                ),
        )

    @Test
    fun audioTrackIsASongNotAVideo() {
        val item = renderer(WatchEndpointMusicConfig.MUSIC_VIDEO_TYPE_ATV)
        assertFalse(item.isVideo)
        assertTrue(item.isSong)
    }

    @Test
    fun officialAndUserVideosAreVideos() {
        assertTrue(renderer(WatchEndpointMusicConfig.MUSIC_VIDEO_TYPE_OMV).isVideo)
        assertTrue(renderer(WatchEndpointMusicConfig.MUSIC_VIDEO_TYPE_UGC).isVideo)
    }

    @Test
    fun missingTypeIsNotAVideo() {
        assertFalse(renderer(null).isVideo)
    }
}

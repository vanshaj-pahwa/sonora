package app.vanshajpahwa.data.parser

import app.vanshajpahwa.domain.data.model.browse.artist.ResultPlaylist
import app.vanshajpahwa.domain.data.model.home.chart.Artists
import app.vanshajpahwa.domain.data.model.home.chart.Chart
import app.vanshajpahwa.domain.data.model.home.chart.ChartItemPlaylist
import app.vanshajpahwa.domain.data.model.home.chart.ItemArtist
import app.vanshajpahwa.kotlinytmusicscraper.models.MusicCarouselShelfRenderer
import app.vanshajpahwa.kotlinytmusicscraper.models.SectionListRenderer

internal fun parseChart(data: SectionListRenderer?): Chart? {
    val content = data?.contents ?: return null
    val listArtistItem: ArrayList<ItemArtist> = arrayListOf()
    val listItemPlaylist: ArrayList<ChartItemPlaylist> = arrayListOf()
    content.forEach {
        val contents = it.musicCarouselShelfRenderer?.contents ?: return@forEach
        if (contents
                .firstOrNull()
                ?.musicResponsiveListItemRenderer
                ?.navigationEndpoint
                ?.browseEndpoint
                ?.browseEndpointContextSupportedConfigs
                ?.browseEndpointContextMusicConfig
                ?.pageType ==
            "MUSIC_PAGE_TYPE_ARTIST"
        ) {
            parseArtistChart(contents)?.let { listArtistItem.addAll(it) }
        } else {
            // Only shelves of playlist tiles belong here. A shelf of list rows, such as the weekly
            // podcast chart, has no tile to read, and is skipped so the rest of the chart still loads.
            val playlists =
                contents.mapNotNull { contentItem ->
                    val item = contentItem.musicTwoRowItemRenderer ?: return@mapNotNull null
                    val id = item.navigationEndpoint.browseEndpoint?.browseId ?: return@mapNotNull null
                    ResultPlaylist(
                        id = id,
                        thumbnails = item.thumbnailRenderer.musicThumbnailRenderer?.thumbnail?.thumbnails?.toListThumbnail() ?: emptyList(),
                        title = item.title.runs?.firstOrNull()?.text ?: "",
                        author = item.subtitle?.runs?.joinToString(separator = " ") { run -> run.text } ?: "",
                    )
                }
            if (playlists.isEmpty()) return@forEach
            listItemPlaylist.add(
                ChartItemPlaylist(
                    title =
                        it.musicCarouselShelfRenderer
                            ?.header
                            ?.musicCarouselShelfBasicHeaderRenderer
                            ?.title
                            ?.runs
                            ?.firstOrNull()
                            ?.text ?: "",
                    playlists = playlists,
                ),
            )
        }
    }
    return Chart(
        artists = Artists(itemArtists = listArtistItem, playlist = ""),
        countries = null,
        listChartItem = listItemPlaylist,
    )
}

internal fun parseArtistChart(contents: List<MusicCarouselShelfRenderer.Content>?): ArrayList<ItemArtist>? =
    if (contents != null) {
        val artists: ArrayList<ItemArtist> = arrayListOf()
        for (i in contents.indices) {
            val content = contents[i]
            if (content.musicResponsiveListItemRenderer != null) {
                val title =
                    content.musicResponsiveListItemRenderer
                        ?.flexColumns
                        ?.get(0)
                        ?.musicResponsiveListItemFlexColumnRenderer
                        ?.text
                        ?.runs
                        ?.get(
                            0,
                        )?.text
                val subscriber =
                    content.musicResponsiveListItemRenderer
                        ?.flexColumns
                        ?.get(1)
                        ?.musicResponsiveListItemFlexColumnRenderer
                        ?.text
                        ?.runs
                        ?.get(
                            0,
                        )?.text
                val thumbnails =
                    content.musicResponsiveListItemRenderer
                        ?.thumbnail
                        ?.musicThumbnailRenderer
                        ?.thumbnail
                        ?.thumbnails
                val artistId =
                    content.musicResponsiveListItemRenderer
                        ?.navigationEndpoint
                        ?.browseEndpoint
                        ?.browseId
                artists.add(
                    ItemArtist(
                        browseId = artistId ?: "",
                        rank = "${i + 1}",
                        subscribers = subscriber ?: "",
                        thumbnails = thumbnails?.toListThumbnail() ?: listOf(),
                        title = title ?: "",
                        trend = "",
                    ),
                )
            }
        }
        artists
    } else {
        null
    }
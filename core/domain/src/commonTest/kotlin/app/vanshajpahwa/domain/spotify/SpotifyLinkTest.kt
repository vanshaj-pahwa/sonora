package app.vanshajpahwa.domain.spotify

import app.vanshajpahwa.domain.spotify.SpotifyLink.Kind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SpotifyLinkTest {
    private val id = "0123456789abcdefABCDEF"

    @Test
    fun readsEveryKindOfLink() {
        val playlist = SpotifyLink(Kind.PLAYLIST, id)
        assertEquals(playlist, SpotifyLink.find("https://open.spotify.com/playlist/$id?si=abc"))
        assertEquals(playlist, SpotifyLink.find("open.spotify.com/intl-de/playlist/$id"))
        assertEquals(playlist, SpotifyLink.find("https://open.spotify.com/user/someone/playlist/$id"))
        assertEquals(playlist, SpotifyLink.find("spotify:playlist:$id"))
        assertEquals(playlist, SpotifyLink.find("Listen to this! https://open.spotify.com/playlist/$id?si=1 bye"))
        assertEquals(SpotifyLink(Kind.ALBUM, id), SpotifyLink.find("https://open.spotify.com/album/$id"))
        assertEquals(SpotifyLink.LIKED, SpotifyLink.find("https://open.spotify.com/collection/tracks"))
        assertEquals(SpotifyLink(Kind.SHORT, "https://spotify.link/AbC123"), SpotifyLink.find("https://spotify.link/AbC123"))
    }

    @Test
    fun leavesOtherTextAlone() {
        assertNull(SpotifyLink.find("https://music.youtube.com/playlist?list=PL123"))
        assertNull(SpotifyLink.find("https://open.spotify.com/track/$id"))
        assertNull(SpotifyLink.find("https://not-open.spotify.com/playlist/$id"))
        assertNull(SpotifyLink.find("https://open.spotify.com.example.com/playlist/$id"))
        assertNull(SpotifyLink.find("arijit singh"))
    }

    @Test
    fun readsPlaylistsFromTheDataFile() {
        val lists =
            SpotifyDataFile.read(
                """{"playlists":[{"name":"Road","items":[
                {"track":{"trackName":"One","artistName":"A","albumName":"X","trackUri":"spotify:track:t1"},"episode":null},
                {"track":null,"episode":{"episodeName":"Talk"}}]},{"name":"Empty","items":[]}]}""",
                "Liked",
            )
        assertEquals(listOf(SourceList("file:Road", "Road", listOf(SourceSong("t1", "One", listOf("A"))))), lists)
    }

    @Test
    fun readsLikedSongsFromTheDataFile() {
        val lists = SpotifyDataFile.read("""{"tracks":[{"artist":"A","album":"X","track":"One","uri":"spotify:track:t1"}],"albums":[]}""", "Liked")
        assertEquals("Liked", lists.single().title)
        assertEquals("t1", lists.single().songs.single().key)
    }

    @Test
    fun ignoresAnyOtherFile() {
        assertEquals(emptyList(), SpotifyDataFile.read("""{"songs":[{"videoId":"v"}],"playlists":[{"title":"Mine","videoIds":["v"]}]}""", "Liked"))
        assertEquals(emptyList(), SpotifyDataFile.read("""[{"ts":"2026"}]""", "Liked"))
        assertEquals(emptyList(), SpotifyDataFile.read("not json", "Liked"))
    }
}

class SpotifyPagesTest {
    private fun song(
        id: String,
        name: String,
        length: String,
    ) = """{"__typename":"Track","uri":"spotify:track:$id","name":"$name",$length,"artists":{"items":[{"profile":{"name":"A"}},{"profile":{"name":"B"}}]}}"""

    @Test
    fun readsAPlaylistPage() {
        val one = song("t1", "One", "\"trackDuration\":{\"totalMilliseconds\":187400}")
        val page =
            SpotifyPages.playlist(
                """{"data":{"playlistV2":{"__typename":"Playlist","name":"Mix",
                "images":{"items":[{"sources":[{"url":"https://x/1","width":null}]}]},
                "content":{"totalCount":4,"items":[
                {"itemV2":{"__typename":"TrackResponseWrapper","data":$one}},
                {"itemV2":{"data":{"__typename":"Episode","uri":"spotify:episode:e1","name":"Talk"}}},
                {"itemV2":{"data":{"__typename":"LocalTrack","uri":"spotify:local:x","name":"File"}}},
                {"itemV2":null}]}}}}""",
            )
        assertEquals(
            SpotifyPages.Page("Mix", "https://x/1", null, listOf(SourceSong("t1", "One", listOf("A", "B"), 187)), entries = 4, total = 4),
            page,
        )
        assertNull(SpotifyPages.playlist("""{"data":{"playlistV2":{"__typename":"NotFound","message":"no"}}}"""))
    }

    @Test
    fun readsAnAlbumAndTakesItsLargestCover() {
        val one = song("t1", "One", "\"duration\":{\"totalMilliseconds\":60600}")
        val page =
            SpotifyPages.album(
                """{"data":{"albumUnion":{"__typename":"Album","name":"Album","artists":{"items":[{"profile":{"name":"A"}}]},
                "coverArt":{"sources":[{"url":"https://x/small","width":64},{"url":"https://x/large","width":640}]},
                "tracksV2":{"totalCount":1,"items":[{"track":$one}]}}}}""",
            )
        assertEquals("https://x/large", page?.cover)
        assertEquals("A", page?.by)
        assertEquals(61, page?.songs?.single()?.seconds)
    }

    @Test
    fun readsLikedSongs() {
        val page =
            SpotifyPages.likedSongs(
                """{"data":{"me":{"library":{"tracks":{"totalCount":120,"items":[{"track":{"_uri":"spotify:track:t9",
                "data":{"__typename":"Track","name":"Nine","duration":{"totalMilliseconds":1000},"artists":{"items":[]}}}}]}}}}}""",
            )
        assertEquals(listOf("t9"), page.songs.map { it.key })
        assertEquals(120, page.total)
    }

    @Test
    fun readsTheAccountAndTheCanvas() {
        assertEquals("Sam", SpotifyPages.accountName("""{"data":{"me":{"profile":{"name":"Sam","username":"u1"}}}}"""))
        assertEquals("u1", SpotifyPages.accountName("""{"data":{"me":{"profile":{"name":null,"username":"u1"}}}}"""))
        assertEquals("https://x/v.mp4", SpotifyPages.canvas("""{"data":{"trackUnion":{"canvas":{"url":"https://x/v.mp4"}}}}"""))
        assertNull(SpotifyPages.canvas("""{"data":{"trackUnion":{"canvas":null}}}"""))
    }

    @Test
    fun anAnswerThatCannotBeReadIsNotTakenForAMissingList() {
        assertFailsWith<IllegalArgumentException> { SpotifyPages.playlist("""{"errors":[{"message":"PersistedQueryNotFound"}]}""") }
        assertFailsWith<IllegalArgumentException> { SpotifyPages.canvas("""{"data":{}}""") }
    }
}

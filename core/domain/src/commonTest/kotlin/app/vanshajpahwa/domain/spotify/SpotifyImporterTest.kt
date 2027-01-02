package app.vanshajpahwa.domain.spotify

import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.songs.Artist
import app.vanshajpahwa.domain.spotify.ImportStatus.Phase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpotifyImporterTest {
    private class Fake :
        SongLookup,
        ImportLibrary {
        val searched = mutableListOf<String>()
        val playlists = mutableMapOf<Long, MutableList<String>>()
        val kept = mutableSetOf<String>()
        var memory = ImportMemory()
        var failFrom = Int.MAX_VALUE
        var unknown = emptySet<String>()
        var album: String? = null
        var made = 1

        override suspend fun songs(query: String): Result<List<Track>> =
            synchronized(this) {
                searched += query
                if (searched.size > failFrom) return Result.failure(Exception("busy"))
                val title = query.substringBefore(" by")
                return Result.success(if (title in unknown) emptyList() else listOf(track(title)))
            }

        override suspend fun videos(query: String) = Result.success(emptyList<Track>())

        override suspend fun saveAlbum(album: SourceList) = Result.success(this.album)

        override suspend fun keep(track: Track) {
            synchronized(this) { kept += track.videoId }
        }

        override suspend fun stored(videoIds: List<String>) = videoIds.filter { it in kept }.toSet()

        override suspend fun hasPlaylist(id: Long) = id in playlists

        override suspend fun addToPlaylist(
            id: Long?,
            list: SourceList,
            videoIds: List<String>,
        ): Long {
            val at = id ?: (made++).toLong()
            playlists.getOrPut(at) { mutableListOf() } += videoIds
            return at
        }

        override suspend fun load() = memory

        override suspend fun save(memory: ImportMemory) {
            this.memory = memory
        }

        private fun track(title: String) =
            Track(
                album = null,
                artists = listOf(Artist(id = null, name = "by")),
                duration = "",
                durationSeconds = 100,
                isAvailable = true,
                isExplicit = false,
                likeStatus = null,
                thumbnails = null,
                title = title,
                videoId = "v$title",
                videoType = null,
                category = null,
                feedbackTokens = null,
                resultType = null,
            )
    }

    private fun list(
        count: Int,
        isAlbum: Boolean = false,
    ) = SourceList("list", "Road", (1..count).map { SourceSong("k$it", "Song$it", listOf("by"), 100) }, isAlbum = isAlbum)

    private fun Fake.importer() = SpotifyImporter(this, this, CoroutineScope(Dispatchers.Default), pauseMs = 0)

    private fun SpotifyImporter.await(phase: Phase) = runBlocking { withTimeout(5_000) { status.first { it?.phase == phase }!! } }

    @Test
    fun everySongComesInOnceAndInOrder() {
        val fake = Fake().apply { unknown = setOf("Song3") }
        val status = fake.importer().run { start(listOf(list(45))); await(Phase.Finished) }
        assertEquals((1..45).filter { it != 3 }.map { "vSong$it" }, fake.playlists.values.single())
        assertEquals(listOf("Song3"), status.missing.map { it.title })
        assertEquals(44, status.found)
    }

    @Test
    fun stopsWhenSearchesFailAndGoesOnLater() {
        val fake = Fake().apply { failFrom = 10 }
        val importer = fake.importer()
        importer.start(listOf(list(30)))
        val paused = importer.await(Phase.Stopped)
        assertEquals(10, paused.done)
        assertEquals(10, fake.playlists.values.single().size)
        assertTrue(fake.searched.size <= 16)

        // A new importer stands for the app being opened again.
        fake.failFrom = Int.MAX_VALUE
        fake.importer().run { resume(); await(Phase.Finished) }
        assertEquals((1..30).map { "vSong$it" }, fake.playlists.values.single())
    }

    @Test
    fun theSameLinkAgainAddsOnlyWhatIsNew() {
        val fake = Fake()
        fake.importer().run { start(listOf(list(4))); await(Phase.Finished) }
        // One was taken out by hand since, and stays out.
        fake.playlists.values.single().remove("vSong2")
        val searches = fake.searched.size
        fake.importer().run { start(listOf(list(6))); await(Phase.Finished) }
        assertEquals(listOf("vSong1", "vSong3", "vSong4", "vSong5", "vSong6"), fake.playlists.values.single())
        assertEquals(2, fake.searched.size - searches)
    }

    @Test
    fun aDeletedPlaylistIsMadeAgainInFull() {
        val fake = Fake()
        fake.importer().run { start(listOf(list(4))); await(Phase.Finished) }
        fake.playlists.clear()
        fake.importer().run { start(listOf(list(5))); await(Phase.Finished) }
        assertEquals(5, fake.playlists.values.single().size)
        assertEquals(5, fake.searched.size)
    }

    @Test
    fun aFinishedImportIsShownAgainUntilItIsDismissed() {
        val fake = Fake().apply { unknown = setOf("Song2") }
        fake.importer().run { start(listOf(list(4))); await(Phase.Finished) }
        val importer = fake.importer().apply { restore() }
        assertEquals(1, importer.await(Phase.Finished).missing.size)
        importer.dismiss()
        runBlocking { withTimeout(5_000) { while (fake.memory.lists.isNotEmpty()) delay(5) } }
        assertEquals(1, fake.memory.made.size)
    }

    @Test
    fun pausingKeepsWhatWasFound() {
        val fake = Fake()
        val importer = SpotifyImporter(fake, fake, CoroutineScope(Dispatchers.Default), pauseMs = 5)
        importer.start(listOf(list(200)))
        runBlocking { withTimeout(5_000) { importer.status.first { (it?.done ?: 0) >= 10 } } }
        importer.pause()
        val paused = importer.await(Phase.Paused)
        assertTrue(paused.done in 10..199)
        assertEquals(paused.done, fake.playlists.values.single().size)
    }

    @Test
    fun anAlbumIsSavedWholeWhenItIsFound() {
        val fake = Fake().apply { album = "MPREb" }
        val status = fake.importer().run { start(listOf(list(8, isAlbum = true))); await(Phase.Finished) }
        assertEquals("MPREb", status.albumId)
        assertEquals(emptyList(), fake.searched)
        assertEquals(8, status.done)
    }

    @Test
    fun anAlbumThatIsNotFoundBecomesAPlaylist() {
        val fake = Fake()
        fake.importer().run { start(listOf(list(3, isAlbum = true))); await(Phase.Finished) }
        assertEquals(3, fake.playlists.values.single().size)
    }
}

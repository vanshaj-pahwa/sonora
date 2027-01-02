package app.vanshajpahwa.data.repository

import app.vanshajpahwa.data.parser.parseHistory
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.AccountHistoryRepository
import app.vanshajpahwa.kotlinytmusicscraper.YouTube
import app.vanshajpahwa.kotlinytmusicscraper.signedInAnswer
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okio.ByteString.Companion.encodeUtf8
import okio.FileSystem
import okio.Path

private const val TAG = "AccountHistory"
private const val HISTORY_BROWSE_ID = "FEmusic_history"

/** More than Speed dial holds, because songs already on it are left out. */
private const val SAVED_SONGS = 80

@OptIn(ExperimentalCoroutinesApi::class)
internal class AccountHistoryRepositoryImpl(
    dataStoreManager: DataStoreManager,
    private val youTube: YouTube,
    private val files: FileSystem,
    private val file: Path,
) : AccountHistoryRepository {
    /** [account] is a hash, so the sign-in itself is not written down a second time. */
    @Serializable
    private data class Saved(
        val account: String,
        val songs: List<Track>,
    )

    private data class Session(
        val cookie: String,
        val pageId: String,
    ) {
        val account: String by lazy { "$pageId\n$cookie".encodeUtf8().sha256().hex() }
    }

    private val json = Json { ignoreUnknownKeys = true }
    private val lock = Mutex()
    private var isRead = false
    private val saved = MutableStateFlow<Saved?>(null)

    private val session: Flow<Session?> =
        combine(dataStoreManager.loggedIn, dataStoreManager.cookie, dataStoreManager.pageId) { loggedIn, cookie, pageId ->
            if (loggedIn == DataStoreManager.TRUE && cookie.isNotEmpty()) Session(cookie, pageId) else null
        }.distinctUntilChanged()

    override val songs: Flow<List<Track>> =
        session
            .flatMapLatest { session ->
                val account = session?.account
                forgetOthers(account)
                saved.map { kept -> kept?.takeIf { it.account == account }?.songs.orEmpty() }
            }.distinctUntilChanged()
            .flowOn(Dispatchers.IO)

    override suspend fun refresh() =
        withContext(Dispatchers.IO) {
            val asked = session.first() ?: return@withContext
            // The client takes a new sign-in over a moment after it is stored.
            withTimeoutOrNull(CLIENT_WAIT_MS) { while (!isInUse(asked)) delay(100) } ?: return@withContext
            val answer = youTube.customQuery(browseId = HISTORY_BROWSE_ID)
            val signedIn = answer.signedInAnswer()
            val songs = answer.getOrNull()?.let(::parseHistory)
            // An empty list counts only when YouTube says it is this account's.
            if (songs == null || signedIn == false || (songs.isEmpty() && signedIn != true)) {
                Logger.w(TAG, "History not read: ${answer.exceptionOrNull()?.let { it::class.simpleName } ?: "no songs in the answer"}")
                return@withContext
            }
            lock.withLock {
                // The account may have changed while the request was on its way.
                if (isInUse(asked) && session.first() == asked) save(Saved(asked.account, songs.take(SAVED_SONGS)))
            }
        }

    private fun isInUse(session: Session) = youTube.cookie == session.cookie && youTube.pageId.orEmpty() == session.pageId

    private suspend fun forgetOthers(account: String?) =
        lock.withLock {
            if (!isRead) {
                saved.value = runCatching { json.decodeFromString<Saved>(files.read(file) { readUtf8() }) }.getOrNull()
                isRead = true
            }
            if (saved.value?.account != account) {
                saved.value = null
                runCatching { files.delete(file, mustExist = false) }
            }
        }

    private fun save(history: Saved) {
        saved.value = history
        isRead = true
        runCatching {
            // Written beside the old file first, so that being cut off never leaves half a file.
            val next = file.parent!! / "${file.name}.new"
            files.write(next) { writeUtf8(json.encodeToString(history)) }
            files.atomicMove(next, file)
        }.onFailure { Logger.w(TAG, "History not saved: ${it::class.simpleName}") }
    }

    private companion object {
        const val CLIENT_WAIT_MS = 5_000L
    }
}

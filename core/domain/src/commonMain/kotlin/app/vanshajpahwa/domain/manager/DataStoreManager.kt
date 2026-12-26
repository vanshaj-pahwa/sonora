package app.vanshajpahwa.domain.manager

import app.vanshajpahwa.domain.data.model.network.ProxyConfiguration
import kotlinx.coroutines.flow.Flow

interface DataStoreManager {
    val appVersion: Flow<String>

    suspend fun setAppVersion(version: String)

    val openAppTime: Flow<Int>

    suspend fun openApp()

    suspend fun resetOpenAppTime()

    suspend fun doneOpenAppTime()

    val location: Flow<String>

    suspend fun setLocation(location: String)

    val quality: Flow<String>

    suspend fun setQuality(quality: String)

    val downloadQuality: Flow<String>

    suspend fun setDownloadQuality(quality: String)

    val downloadWifiOnly: Flow<Boolean>

    suspend fun setDownloadWifiOnly(wifiOnly: Boolean)

    val videoDownloadQuality: Flow<String>

    suspend fun setVideoDownloadQuality(quality: String)

    val language: Flow<String>

    /**
     * Serialized "Moods & Genres" browse result, so the search and home screens can paint their
     * category grid immediately instead of waiting on the network every time. Null until the
     * first successful fetch.
     */
    /**
     * Last home feed that came back, as JSON.
     *
     * Home is the first thing anyone sees and it was fetched fresh on every launch, so the app
     * opened on a skeleton for as long as YouTube took to answer. Keeping the last good copy lets
     * the real screen paint immediately while the refresh runs behind it.
     */
    val homeFeedCache: Flow<String?>

    suspend fun setHomeFeedCache(json: String)

    val moodAndGenresCache: Flow<String?>

    suspend fun setMoodAndGenresCache(json: String)

    /**
     * Cover art resolved per browse category, keyed by its params. The category list itself
     * carries no artwork, so each cover costs one full category browse — worth remembering on
     * disk rather than paying again every time the search screen opens.
     */
    val moodArtworkCache: Flow<String?>

    suspend fun setMoodArtworkCache(json: String)

    fun getString(key: String): Flow<String?>

    suspend fun putString(
        key: String,
        value: String,
    )

    val loggedIn: Flow<String>
    val cookie: Flow<String>
    val pageId: Flow<String>

    suspend fun setCookie(
        cookie: String,
        pageId: String?,
    )

    suspend fun setLoggedIn(logged: Boolean)

    val normalizeVolume: Flow<String>

    suspend fun setNormalizeVolume(normalize: Boolean)

    val skipSilent: Flow<String>

    suspend fun setSkipSilent(skip: Boolean)

    val saveStateOfPlayback: Flow<String>

    suspend fun setSaveStateOfPlayback(save: Boolean)

    val shuffleKey: Flow<String>
    val repeatKey: Flow<String>

    suspend fun recoverShuffleAndRepeatKey(
        shuffle: Boolean,
        repeat: Int,
    )

    val saveRecentSongAndQueue: Flow<String>

    suspend fun setSaveRecentSongAndQueue(save: Boolean)

    val recentMediaId: Flow<String>
    val recentPosition: Flow<String>

    suspend fun saveRecentSong(
        mediaId: String,
        position: Long,
    )

    val playlistFromSaved: Flow<String>

    suspend fun setPlaylistFromSaved(playlist: String)

    val sendBackToGoogle: Flow<String>

    suspend fun setSendBackToGoogle(send: Boolean)

    val sponsorBlockEnabled: Flow<String>

    suspend fun setSponsorBlockEnabled(enabled: Boolean)

    suspend fun getSponsorBlockCategories(): ArrayList<String>

    suspend fun setSponsorBlockCategories(categories: ArrayList<String>)

    val enableTranslateLyric: Flow<String>

    suspend fun setEnableTranslateLyric(enable: Boolean)

    val lyricsProvider: Flow<String>

    suspend fun setLyricsProvider(provider: String)

    val translationLanguage: Flow<String>

    suspend fun setTranslationLanguage(language: String)

    val maxSongCacheSize: Flow<Int>

    suspend fun setMaxSongCacheSize(size: Int)

    /**
     * Settles, once, the played songs limit of someone who never stored one: 2 GB for a new
     * install, and nothing for anyone else, who stays on no limit. Later calls do nothing. It has
     * to run before the player cache is built, because the cache reads the limit when it is made.
     */
    suspend fun settleSongCacheLimit(newInstall: Boolean)

    /** True while the hint to pick a played songs limit may still be shown. */
    val songCacheLimitHint: Flow<Boolean>

    suspend fun dismissSongCacheLimitHint()

    val watchVideoInsteadOfPlayingAudio: Flow<String>

    suspend fun setWatchVideoInsteadOfPlayingAudio(watch: Boolean)

    val playerVolume: Flow<Float>

    suspend fun setPlayerVolume(volume: Float)

    val videoQuality: Flow<String>

    suspend fun setVideoQuality(quality: String)

    val spdc: Flow<String>

    suspend fun setSpdc(spdc: String)

    val spotifyLyrics: Flow<String>

    suspend fun setSpotifyLyrics(spotifyLyrics: Boolean)

    val spotifyCanvas: Flow<String>

    suspend fun setSpotifyCanvas(spotifyCanvas: Boolean)

    val spotifyClientToken: Flow<String>

    suspend fun setSpotifyClientToken(token: String)

    val spotifyClientTokenExpires: Flow<Long>

    suspend fun setSpotifyClientTokenExpires(expires: Long)

    val tidalClientId: Flow<String>

    suspend fun setTidalClientId(value: String)

    val tidalClientSecret: Flow<String>

    suspend fun setTidalClientSecret(value: String)

    val spotifyPersonalToken: Flow<String>

    suspend fun setSpotifyPersonalToken(token: String)

    val spotifyPersonalTokenExpires: Flow<Long>

    suspend fun setSpotifyPersonalTokenExpires(expires: Long)

    val homeLimit: Flow<Int>

    suspend fun setHomeLimit(limit: Int)

    val chartKey: Flow<String>

    suspend fun setChartKey(key: String)

    val translucentBottomBar: Flow<String>

    suspend fun setTranslucentBottomBar(translucent: Boolean)

    val translucentMiniPlayer: Flow<String>

    suspend fun setTranslucentMiniPlayer(translucent: Boolean)

    val titleScrolling: Flow<String>

    suspend fun setTitleScrolling(enabled: Boolean)

    val spinArtwork: Flow<String>

    suspend fun setSpinArtwork(enabled: Boolean)

    val usingProxy: Flow<String>

    suspend fun setUsingProxy(usingProxy: Boolean)

    val proxyType: Flow<ProxyType>

    suspend fun setProxyType(proxyType: ProxyType)

    val proxyHost: Flow<String>

    suspend fun setProxyHost(proxyHost: String)

    val proxyPort: Flow<Int>

    suspend fun setProxyPort(proxyPort: Int)

    val proxyUsername: Flow<String>

    suspend fun setProxyUsername(proxyUsername: String)

    val proxyPassword: Flow<String>

    suspend fun setProxyPassword(proxyPassword: String)

    fun getJVMProxy(): ProxyConfiguration?

    val endlessQueue: Flow<String>

    suspend fun setEndlessQueue(endlessQueue: Boolean)

    val keepYouTubePlaylistOffline: Flow<String>

    suspend fun setKeepYouTubePlaylistOffline(keep: Boolean)

    val combineLocalAndYouTubeLiked: Flow<String>

    suspend fun setCombineLocalAndYouTubeLiked(combine: Boolean)

    val shouldShowLogInRequiredAlert: Flow<String>

    suspend fun setShouldShowLogInRequiredAlert(shouldShow: Boolean)

    val autoCheckForUpdates: Flow<String>

    suspend fun setAutoCheckForUpdates(autoCheck: Boolean)

    val updateChannel: Flow<String>

    suspend fun setUpdateChannel(channel: String)

    val playbackSpeed: Flow<Float>

    fun setPlaybackSpeed(speed: Float)

    val pitch: Flow<Int>

    fun setPitch(pitch: Int)

    val dataSyncId: Flow<String>

    suspend fun setDataSyncId(dataSyncId: String)

    val visitorData: Flow<String>

    suspend fun setVisitorData(visitorData: String)

    suspend fun setAIProvider(provider: String)

    val aiProvider: Flow<String>

    suspend fun setAIApiKey(apiKey: String)

    val aiApiKey: Flow<String>

    val useAITranslation: Flow<String>

    suspend fun setUseAITranslation(use: Boolean)

    val customModelId: Flow<String>

    suspend fun setCustomModelId(modelId: String)

    val customOpenAIBaseUrl: Flow<String>

    suspend fun setCustomOpenAIBaseUrl(baseUrl: String)

    val customOpenAIHeaders: Flow<String>

    suspend fun setCustomOpenAIHeaders(headers: String)

    val localPlaylistFilter: Flow<String>

    suspend fun setLocalPlaylistFilter(filter: String)

    val killServiceOnExit: Flow<String>

    suspend fun setKillServiceOnExit(kill: Boolean)

    val keepServiceAlive: Flow<String>

    suspend fun setKeepServiceAlive(keep: Boolean)

    val crossfadeEnabled: Flow<String>

    suspend fun setCrossfadeEnabled(enabled: Boolean)

    val crossfadeDuration: Flow<Int>

    suspend fun setCrossfadeDuration(duration: Int)

    val crossfadeDjMode: Flow<String>

    suspend fun setCrossfadeDjMode(enabled: Boolean)

    val youtubeSubtitleLanguage: Flow<String>

    suspend fun setYoutubeSubtitleLanguage(language: String)

    val helpBuildLyricsDatabase: Flow<String>

    suspend fun setHelpBuildLyricsDatabase(help: Boolean)

    val contributorName: Flow<String>
    val contributorEmail: Flow<String>

    suspend fun setContributorLyricsDatabase(contributor: Pair<String, String>?)

    val backupDownloaded: Flow<String>

    suspend fun setBackupDownloaded(backupDownloaded: Boolean)

    val enableLiquidGlass: Flow<String>

    suspend fun setEnableLiquidGlass(enable: Boolean)

    /** One of [GLASS_STRENGTH_CLEAR], [GLASS_STRENGTH_BALANCED], [GLASS_STRENGTH_TINTED]. */
    val glassStrength: Flow<String>

    suspend fun setGlassStrength(strength: String)

    /** One of [THEME_MODE_SYSTEM], [THEME_MODE_DARK], [THEME_MODE_LIGHT]. */
    val themeMode: Flow<String>

    suspend fun setThemeMode(mode: String)

    /** One of [THEME_COLOR_DEFAULT], [THEME_COLOR_WALLPAPER], [THEME_COLOR_CUSTOM]. */
    val themeColorSource: Flow<String>

    suspend fun setThemeColorSource(source: String)

    /** One of [SEEK_BAR_WAVES], [SEEK_BAR_LINE]. */
    val seekBarStyle: Flow<String>

    suspend fun setSeekBarStyle(style: String)

    /** One of [ARTWORK_STYLE_RING], [ARTWORK_STYLE_SQUARE]. Shape of the Now Playing artwork. */
    val playerArtworkStyle: Flow<String>

    suspend fun setPlayerArtworkStyle(style: String)

    /** TRUE when the player backdrop should be the blurred album art instead of a flat gradient. */
    val blurredPlayerBackdrop: Flow<String>

    suspend fun setBlurredPlayerBackdrop(enabled: Boolean)

    /** One of the FONT_ constants below. */
    val fontFamilyChoice: Flow<String>

    suspend fun setFontFamilyChoice(choice: String)

    /** Seed color for the custom theme as an 8-digit ARGB hex string (e.g. "FF8ECAE6"). */
    val customThemeColor: Flow<String>

    suspend fun setCustomThemeColor(argbHex: String)

    val explicitContentEnabled: Flow<String>

    suspend fun setExplicitContentEnabled(enabled: Boolean)

    val discordToken: Flow<String>

    suspend fun setDiscordToken(token: String)

    val richPresenceEnabled: Flow<String>

    suspend fun setRichPresenceEnabled(enabled: Boolean)

    val localTrackingEnabled: Flow<String>

    suspend fun setLocalTrackingEnabled(enabled: Boolean)

    val blogNotificationEnabled: Flow<String>

    suspend fun setBlogNotificationEnabled(enabled: Boolean)

    /**
     * TRUE when the followed-artist check may post a system notification for what it finds. Off
     * until the user turns it on; the check itself runs either way and fills the What's new page.
     */
    val releaseAlertsEnabled: Flow<String>

    suspend fun setReleaseAlertsEnabled(enabled: Boolean)

    /**
     * When the followed-artist check last got an answer from at least one artist, in epoch
     * milliseconds. 0 until that has happened once.
     */
    val releaseCheckLastTime: Flow<Long>

    suspend fun setReleaseCheckLastTime(time: Long)

    /** True once the first run artist picker has been finished or skipped. It is not shown again. */
    val firstRunDone: Flow<Boolean>

    suspend fun setFirstRunDone(done: Boolean)

    /**
     * The artists picked on first run, in the order they were picked: one per line, as the channel
     * id, the name and the image address separated by tabs. Empty when nobody was picked.
     */
    val firstRunPicks: Flow<String>

    suspend fun setFirstRunPicks(picks: String)

    val songStatsLookupEnabled: Flow<String>

    suspend fun setSongStatsLookupEnabled(enabled: Boolean)

    val artistLogoLookupEnabled: Flow<String>

    suspend fun setArtistLogoLookupEnabled(enabled: Boolean)

    // Auto Backup
    val autoBackupEnabled: Flow<String>

    suspend fun setAutoBackupEnabled(enabled: Boolean)

    val autoBackupFrequency: Flow<String>

    suspend fun setAutoBackupFrequency(frequency: String)

    val autoBackupMaxFiles: Flow<Int>

    suspend fun setAutoBackupMaxFiles(max: Int)

    val autoBackupLastTime: Flow<Long>

    suspend fun setAutoBackupLastTime(time: Long)

    /** When a backup started by hand last finished, in epoch milliseconds. 0 when there has been none. */
    val manualBackupLastTime: Flow<Long>

    suspend fun setManualBackupLastTime(time: Long)

    enum class ProxyType {
        PROXY_TYPE_HTTP,
        PROXY_TYPE_SOCKS,
    }

    companion object Values {
        /** The app's own lyrics provider. */
        const val SONORA = "sonora"

        /**
         * What [SONORA] was stored as before the rebrand.
         *
         * The provider choice lives in DataStore, so anyone who picked it already has the old
         * string on disk. Reads map this forward to [SONORA] rather than letting it fall through
         * to the default, which would silently reset their setting. Keep it until enough
         * versions have passed that no installed build can still be holding it.
         */
        const val LEGACY_SONORA = "simpmusic"
        const val YOUTUBE = "youtube"
        const val LRCLIB = "lrclib"
        const val BETTER_LYRICS = "better_lyrics"

        const val FDROID = "fdroid"
        const val GITHUB_FOSS_NIGHTLY = "github_foss_nightly"
        const val GITHUB = "github_release"

        const val REPEAT_MODE_OFF = "REPEAT_MODE_OFF"
        const val REPEAT_ONE = "REPEAT_ONE"
        const val REPEAT_ALL = "REPEAT_ALL"

        const val TRUE = "TRUE"
        const val FALSE = "FALSE"

        const val THEME_MODE_SYSTEM = "SYSTEM"
        const val THEME_MODE_DARK = "DARK"
        const val THEME_MODE_LIGHT = "LIGHT"

        const val THEME_COLOR_DEFAULT = "DEFAULT"
        const val THEME_COLOR_WALLPAPER = "WALLPAPER"
        const val THEME_COLOR_CUSTOM = "CUSTOM"

        const val DEFAULT_THEME_COLOR_HEX = "FF8ECAE6"

        // Bundled typefaces the user can pick between. SYSTEM uses the platform face and costs
        // nothing in APK size; the rest are TTFs shipped in composeResources/font.
        const val SEEK_BAR_WAVES = "WAVES"
        const val SEEK_BAR_LINE = "LINE"

        // Now Playing artwork shape. RING is the circular artwork whose surrounding arc is itself the
        // seek control; SQUARE is the earlier rounded square, which leaves the bar below as the only
        // way to seek.
        const val ARTWORK_STYLE_RING = "RING"
        const val ARTWORK_STYLE_SQUARE = "SQUARE"

        // How dark and opaque liquid glass surfaces are, lightest first.
        const val GLASS_STRENGTH_CLEAR = "CLEAR"
        const val GLASS_STRENGTH_BALANCED = "BALANCED"
        const val GLASS_STRENGTH_TINTED = "TINTED"

        const val FONT_POPPINS = "POPPINS"
        const val FONT_SYSTEM = "SYSTEM"
        const val FONT_BRICOLAGE = "BRICOLAGE"
        const val FONT_FIGTREE = "FIGTREE"
        const val FONT_MANROPE = "MANROPE"
        const val FONT_JAKARTA = "JAKARTA"
        const val FONT_OUTFIT = "OUTFIT"
        const val FONT_SPACE_GROTESK = "SPACE_GROTESK"
        const val FONT_MONTSERRAT = "MONTSERRAT"
        const val FONT_INTER = "INTER"

        const val CROSSFADE_DURATION_AUTO = 0

        const val PROXY_TYPE_HTTP = "http"
        const val PROXY_TYPE_SOCKS = "socks"

        // AI
        const val AI_PROVIDER_GEMINI = "gemini"
        const val AI_PROVIDER_OPENAI = "openai"
        const val AI_PROVIDER_CUSTOM_OPENAI = "custom_openai"

        const val LOCAL_PLAYLIST_FILTER_OLDER_FIRST = "older_first"
        const val LOCAL_PLAYLIST_FILTER_NEWER_FIRST = "newer_first"
        const val LOCAL_PLAYLIST_FILTER_TITLE = "title"
        const val LOCAL_PLAYLIST_FILTER_CUSTOM_ORDER = "custom_order"

        // Auto Backup Frequency
        const val AUTO_BACKUP_FREQUENCY_DAILY = "daily"
        const val AUTO_BACKUP_FREQUENCY_WEEKLY = "weekly"
        const val AUTO_BACKUP_FREQUENCY_MONTHLY = "monthly"
    }
}
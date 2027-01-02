package app.vanshajpahwa.sonora.ui.theme

import androidx.compose.ui.graphics.Color

// ===== Brand =====

/**
 * Brand seed color. The whole Material 3 ColorScheme is generated from this
 * color at runtime — see [AppTheme].
 */
val seed = Color(0xFF00A4FF)

// ===== Semantic colors (not derivable from the color scheme) =====

/** Liked/favorite state (heart buttons, favorite tiles). */
val favoriteColor = Color(0xFFFF4081)

/** Currently playing lyric line. */
val lyricActiveColor = Color(0xFFFFFF00)

val shimmerBackground = Color(0x7E383737)
val shimmerLine = Color(0xFF4D4848)

// Light-theme counterparts of the shimmer tokens.
val shimmerBackgroundLight = Color(0x7EDCD8D8)
val shimmerLineLight = Color(0xFFCFC8C8)

val overlay = Color(0x32242424)
val blackMoreOverlay = Color(0x8f242424)

// ===== Legacy — do not add new usages =====

/**
 * Old M3 primary (lavender). Kept only for the SettingScreen storage bar,
 * which stays untouched by owner's decision.
 */
@Deprecated("Legacy storage bar color only — use MaterialTheme.colorScheme.primary in new code")
val md_theme_dark_primary = Color(0xFFB2C5FF)

// ===== Fixed colours =====

/**
 * Colours that are the same in both themes because of what they sit on: artwork, a scrim or a
 * picture. Anything on a normal page or card takes its colour from the theme instead.
 */
object SonoraColors {
    /** Text and icons over artwork or a dark player. */
    val OnArtwork = Color.White
    val OnArtworkMuted = Color(0xC4FFFFFF)
    val OnArtworkQuiet = Color.LightGray
    val OnArtworkFaint = Color.Gray

    /** A track or placeholder over a dark player. */
    val ArtworkTrack = Color.DarkGray

    /** Shade laid over artwork so that text on it can be read. */
    val Shade = Color.Black

    /** What dims the page behind a sheet or a dialog. */
    val Scrim = Color.Black.copy(alpha = 0.5f)

    /** White light and black shade of the glass surfaces. */
    val GlassLight = Color.White
    val GlassShade = Color.Black

    /** The accent fill of the default accent, and the text on it. See [LocalAccentFill]. */
    val Accent = Color(0xFFA6D0FB)
    val OnAccent = Color(0xFF06263F)
    val Ink = Color(0xFF0B0D10)

    /** The glow of a glass page that has no artwork of its own. */
    val PageGlow = Color(0xFF1476B2)

    val PlayerBackdrop = Color(0xFF121212)
    val PlayerCard = Color(0xFF212121)

    /** The panels of Big controls, and the largest one while nothing sounds. */
    val BigPanel = Color(0xFF1A1D22)
    val BigPanelIdle = Color(0xFF24272D)

    val DarkSheet = Color(0xFF242424)
    val DarkSheetHandle = Color(0xFF474545)
    val DarkSheetSubtitle = Color(0xFFB0B0A0)

    val Liked = Color(0xFFD10000)
    val Link = Color(0xFF00B0FF)
    val AiHint = Color(0xFFD96570)
    val LyricActive = Color.Yellow
    val LyricTranslationDim = Color(0xFF97971A).copy(alpha = 0.3f)
    val VoteUp = Color.Cyan
    val Positive = Color(0xFF1E7B3A)
    val SpotifyGreen = Color(0xFF40D96A)

    /** The bars of the logo where they mark the current song: while it plays, and paused. */
    val Logo = Color(0xFF00A4FF)
    val LogoPaused = Color(0xFFC4CAD1)

    /** Red text of an action that deletes, readable on the dark and the light card. */
    val DangerOnDark = Color(0xFFFFB4AB)
    val DangerOnLight = Color(0xFFB3261E)
}

/** The colours of the strips that offer an update or the glass theme. */
object PromptColors {
    val DarkContainer = Color(0xFF12304A)
    val DarkBorder = Color(0xFF2B5576)
    val DarkContent = Color(0xFFE3EEFA)
    val DarkSupporting = Color(0xFFBCD9F5)
    val DarkBarAccent = Color(0xFF9CCBFB)
    val LightContainer = Color(0xFFDCEBFA)
    val LightUpdateContainer = Color(0xFFD3E8FD)
    val LightBorder = Color(0xFFB4D0EC)
    val LightSupporting = Color(0xFF2E4C68)
    val LightAccent = Color(0xFF1F5A8C)
    val Bar = Color(0xFF3F82B8)
}

/** Picture colours: the browse cards, the library tiles and the sample art of the settings. */
object TileColors {
    val NewReleases = listOf(Color(0xFF1D3557), Color(0xFF2B5282))
    val Charts = listOf(Color(0xFF3A1F5D), Color(0xFF5B2F8F))
    val Moods = listOf(Color(0xFF5A2A1B), Color(0xFF8F4A2F))
    val Favourites = Color(0xFFFF99AE)
    val Followed = Color(0xFFFFEB3B)
    val Cyan = Color(0xFF00BCD4)
    val Green = Color(0xFF4CAF50)
    val Orange = Color(0xFFFF9800)
    val Purple = Color(0xFF9C27B0)
    val SampleArt = listOf(Color(0xFFC0392B), Color(0xFFB9770E), Color(0xFF1F7A8C), Color(0xFF6C4AB6))
    val SampleGlow = listOf(Color(0xFF7A2A1D), Color(0xFF1E3A5F), Color(0xFF6B4A12))
}

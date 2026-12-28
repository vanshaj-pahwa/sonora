package app.vanshajpahwa.sonora.ui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import app.vanshajpahwa.sonora.ui.component.LocalTitleScrollingEnabled
import app.vanshajpahwa.sonora.ui.component.RippleScaleIndication
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.IntState
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.expect.ui.SystemBarAppearanceEffect
import app.vanshajpahwa.sonora.expect.ui.platformDynamicColorScheme

/**
 * Semantic colors that sit outside the Material 3 ColorScheme.
 * Read them via [LocalAppColors] inside composables.
 */
@Immutable
data class AppColors(
    val favorite: Color,
    val lyricActive: Color,
    val shimmerBackground: Color,
    val shimmerLine: Color,
    val overlay: Color,
    val overlayHeavy: Color,
)

private val DarkAppColors =
    AppColors(
        favorite = favoriteColor,
        lyricActive = lyricActiveColor,
        shimmerBackground = shimmerBackground,
        shimmerLine = shimmerLine,
        overlay = overlay,
        overlayHeavy = blackMoreOverlay,
    )

// Overlays stay dark in both themes: they cover artwork, where content is always light.
private val LightAppColors =
    DarkAppColors.copy(
        shimmerBackground = shimmerBackgroundLight,
        shimmerLine = shimmerLineLight,
    )

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

/** True in dark theme. Provided by [AppTheme] so platform glass (blur/tint) can adapt reliably. */
val LocalIsDarkTheme = staticCompositionLocalOf { true }

/**
 * The dark scheme to use for immersive screens while the app itself is on the light theme.
 * Provided by [AppTheme], consumed by [ForceDarkContent]; null only outside of [AppTheme].
 */
val LocalForcedDarkColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

/**
 * How many pages that stay dark are on screen. While there is one, the clock and the system icons
 * over it are light, whatever the theme.
 */
private val LocalDarkPages = staticCompositionLocalOf<MutableIntState?> { null }

/** On its own, so a page coming or going does not recompose the theme. */
@Composable
private fun SystemBarIcons(
    isDark: Boolean,
    darkPages: IntState,
) = SystemBarAppearanceEffect(isDark || darkPages.intValue > 0)

/** Parses "RRGGBB" or "AARRGGBB" (optionally "#"-prefixed) into a [Color]; null if malformed. */
fun parseThemeColorHex(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    val argb =
        when (clean.length) {
            6 -> "FF$clean"
            8 -> clean
            else -> return null
        }
    return argb.toLongOrNull(16)?.let { Color(it) }
}

/**
 * Neutral surfaces for the light theme. Mirrors the dark theme's pure-black AMOLED base: dark pins
 * background/surface to #000000, so light pins them to #FFFFFF, with a pure neutral-grey ramp
 * (R=G=B, no seed tint) for the container tiers. Primary/secondary/tertiary stay seed-derived.
 */
private fun ColorScheme.withNeutralLightSurfaces(): ColorScheme =
    copy(
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF1B1B1B),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1B1B1B),
        surfaceVariant = Color(0xFFE2E2E2),
        onSurfaceVariant = Color(0xFF474747),
        surfaceTint = primary,
        surfaceBright = Color(0xFFFFFFFF),
        surfaceDim = Color(0xFFDADADA),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7F7),
        surfaceContainer = Color(0xFFF1F1F1),
        surfaceContainerHigh = Color(0xFFECECEC),
        surfaceContainerHighest = Color(0xFFE6E6E6),
        outline = Color(0xFF777777),
        outlineVariant = Color(0xFFC7C7C7),
        inverseSurface = Color(0xFF303030),
        inverseOnSurface = Color(0xFFF1F1F1),
    )

/** The fill of a Main button and a selected chip when glass is off, and the text on it. */
@Immutable
data class AccentFill(
    val fill: Color,
    val text: Color,
)

val LocalAccentFill = staticCompositionLocalOf { AccentFill(SonoraColors.Accent, SonoraColors.OnAccent) }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTheme(
    themeMode: String = DataStoreManager.THEME_MODE_DARK,
    themeColorSource: String = DataStoreManager.THEME_COLOR_DEFAULT,
    customThemeColor: Color? = null,
    fontChoice: String = DataStoreManager.FONT_MANROPE,
    titleScrolling: Boolean = true,
    content:
        @Composable()
        () -> Unit,
) {
    val isDark =
        when (themeMode) {
            DataStoreManager.THEME_MODE_LIGHT -> false
            DataStoreManager.THEME_MODE_SYSTEM -> isSystemInDarkTheme()
            else -> true
        }
    val wallpaperScheme =
        if (themeColorSource == DataStoreManager.THEME_COLOR_WALLPAPER) {
            platformDynamicColorScheme(isDark)
        } else {
            null
        }
    val seedColor =
        if (themeColorSource == DataStoreManager.THEME_COLOR_CUSTOM) {
            customThemeColor ?: seed
        } else {
            seed
        }
    // Symmetric base: dark pins background/surface to pure black via isAmoled; light pins them to
    // pure white with a neutral-grey ramp (the seed otherwise tints the light neutrals warm/cream).
    val colorScheme =
        wallpaperScheme
            ?: rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = isDark,
                isAmoled = isDark,
                style = PaletteStyle.TonalSpot,
                modifyColorScheme = { cs -> if (isDark) cs else cs.withNeutralLightSurfaces() },
            )
    // Immersive screens stay dark even at light theme (see [ForceDarkContent]). Resolve their scheme
    // once here instead of letting every such subtree build a palette of its own.
    val forcedDarkScheme =
        if (isDark) {
            colorScheme
        } else {
            rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = true,
                isAmoled = true,
                style = PaletteStyle.TonalSpot,
            )
        }
    // The same light tone in both themes, since the buttons also sit on pages that stay dark.
    val accentFill =
        when {
            wallpaperScheme != null && isDark -> AccentFill(wallpaperScheme.primary, wallpaperScheme.onPrimary)
            wallpaperScheme != null -> AccentFill(wallpaperScheme.primaryContainer, wallpaperScheme.onPrimaryContainer)
            seedColor == seed -> AccentFill(SonoraColors.Accent, SonoraColors.OnAccent)
            else -> AccentFill(forcedDarkScheme.primary, forcedDarkScheme.onPrimary)
        }
    val darkPages = remember { mutableIntStateOf(0) }
    SystemBarIcons(isDark, darkPages)
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        content = {
            CompositionLocalProvider(
                LocalDarkPages provides darkPages,
                LocalContentColor provides colorScheme.onSurfaceVariant,
                LocalAppColors provides if (isDark) DarkAppColors else LightAppColors,
                LocalIsDarkTheme provides isDark,
                LocalForcedDarkColorScheme provides forcedDarkScheme,
                LocalAccentFill provides accentFill,
                LocalFontChoice provides fontChoice,
                LocalTitleScrollingEnabled provides titleScrolling,
                // Inside the Material theme, which provides its plain ripple here and would
                // replace a value set any further out.
                LocalIndication provides RippleScaleIndication,
                content = content,
            )
        },
        typography = typo(colorScheme, fontChoice = fontChoice),
    )
}

/**
 * Wraps immersive screens — artist, album, playlist, local playlist, podcast and the players — which
 * always draw over dark artwork and must therefore render dark even on the light theme.
 *
 * [LocalForceDarkText] alone is not enough: it only recolors text through [typo]. Icons, buttons and
 * every other Material default read [LocalContentColor] and [MaterialTheme.colorScheme], which at
 * light theme resolve to dark-on-light and turn grey and unreadable over the artwork. Providing the
 * dark scheme here fixes the whole subtree in one place.
 *
 * @param underSystemBars false for dark content that does not reach the top of the window, which
 * leaves the system icons to the page beside it.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ForceDarkContent(
    underSystemBars: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkPages = LocalDarkPages.current
    if (underSystemBars && darkPages != null) {
        DisposableEffect(darkPages) {
            darkPages.intValue++
            onDispose { darkPages.intValue-- }
        }
    }
    val darkScheme = LocalForcedDarkColorScheme.current ?: MaterialTheme.colorScheme
    MaterialExpressiveTheme(
        colorScheme = darkScheme,
        content = {
            CompositionLocalProvider(
                LocalForceDarkText provides true,
                LocalIsDarkTheme provides true,
                LocalContentColor provides darkScheme.onSurfaceVariant,
                LocalAppColors provides DarkAppColors,
                LocalIndication provides RippleScaleIndication,
                content = content,
            )
        },
        typography = typo(darkScheme, forceDark = true),
    )
}

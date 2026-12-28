package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.common.SUPPORTED_LANGUAGE
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.about_us
import app.vanshajpahwa.sonora.resources.alexa_mode
import app.vanshajpahwa.sonora.resources.guest
import app.vanshajpahwa.sonora.resources.lyrics
import app.vanshajpahwa.sonora.resources.settings_category_advanced
import app.vanshajpahwa.sonora.resources.settings_category_playback_sound
import app.vanshajpahwa.sonora.resources.settings_category_quality
import app.vanshajpahwa.sonora.resources.settings_section_account_region
import app.vanshajpahwa.sonora.resources.settings_section_backup
import app.vanshajpahwa.sonora.resources.settings_section_privacy_preferences
import app.vanshajpahwa.sonora.resources.settings_summary_about
import app.vanshajpahwa.sonora.resources.settings_summary_advanced
import app.vanshajpahwa.sonora.resources.settings_summary_alexa
import app.vanshajpahwa.sonora.resources.settings_summary_appearance
import app.vanshajpahwa.sonora.resources.settings_summary_backup
import app.vanshajpahwa.sonora.resources.settings_summary_lyrics
import app.vanshajpahwa.sonora.resources.settings_summary_playback
import app.vanshajpahwa.sonora.resources.settings_summary_privacy
import app.vanshajpahwa.sonora.resources.settings_summary_sound
import app.vanshajpahwa.sonora.resources.settings_summary_storage
import app.vanshajpahwa.sonora.resources.storage
import app.vanshajpahwa.sonora.resources.user_interface
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.CloudUpload
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.Info
import app.vanshajpahwa.sonora.ui.icon.Lock
import app.vanshajpahwa.sonora.ui.component.rememberAlexaMode
import app.vanshajpahwa.sonora.ui.icon.Lyrics
import app.vanshajpahwa.sonora.ui.icon.Palette
import app.vanshajpahwa.sonora.ui.icon.Person
import app.vanshajpahwa.sonora.ui.icon.PlayCircleOutlined
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Speaker
import app.vanshajpahwa.sonora.ui.icon.Tune
import app.vanshajpahwa.sonora.ui.icon.VolumeUp
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.utils.VersionManager
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The pages Settings is divided into. [id] is what travels in the navigation route, so it stays
 * stable when a category is renamed or reordered.
 */
enum class SettingsCategory(
    val id: String,
    val title: StringResource,
    // Only a page that gathers unrelated sections needs their headings. On the others the app bar
    // already names the one thing the page holds.
    val showSectionHeaders: Boolean = false,
) {
    Appearance("appearance", Res.string.user_interface),
    Playback("playback", Res.string.settings_category_playback_sound),
    Sound("sound", Res.string.settings_category_quality),
    Storage("storage", Res.string.storage),
    Lyrics("lyrics", Res.string.lyrics),
    Account("account", Res.string.settings_section_account_region),
    Privacy("privacy", Res.string.settings_section_privacy_preferences),
    Alexa("alexa", Res.string.alexa_mode),
    Backup("backup", Res.string.settings_section_backup),
    Advanced("advanced", Res.string.settings_category_advanced, showSectionHeaders = true),
    About("about", Res.string.about_us),
    ;

    companion object {
        fun fromId(id: String): SettingsCategory? = entries.firstOrNull { it.id == id }
    }
}

private val SettingsCategory.icon: ImageVector
    get() =
        when (this) {
            SettingsCategory.Appearance -> SonoraIcons.Palette
            SettingsCategory.Playback -> SonoraIcons.PlayCircleOutlined
            SettingsCategory.Sound -> SonoraIcons.VolumeUp
            SettingsCategory.Storage -> SonoraIcons.Download
            SettingsCategory.Lyrics -> SonoraIcons.Lyrics
            SettingsCategory.Account -> SonoraIcons.Person
            SettingsCategory.Privacy -> SonoraIcons.Lock
            SettingsCategory.Alexa -> SonoraIcons.Speaker
            SettingsCategory.Backup -> SonoraIcons.CloudUpload
            SettingsCategory.Advanced -> SonoraIcons.Tune
            SettingsCategory.About -> SonoraIcons.Info
        }

// One card per inner list, in the order the first page shows them.
private val CATEGORY_GROUPS =
    listOf(
        listOf(
            SettingsCategory.Appearance,
            SettingsCategory.Playback,
            SettingsCategory.Sound,
            SettingsCategory.Storage,
            SettingsCategory.Lyrics,
        ),
        listOf(
            SettingsCategory.Account,
            SettingsCategory.Privacy,
            SettingsCategory.Alexa,
            SettingsCategory.Backup,
        ),
        listOf(
            SettingsCategory.Advanced,
            SettingsCategory.About,
        ),
    )

/**
 * The first page of Settings: every category as a row, with a one line summary of what is inside.
 */
@Composable
internal fun SettingsCategoryList(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
    onOpen: (SettingsCategory) -> Unit,
) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()
    val googleAccounts by viewModel.googleAccounts.collectAsStateWithLifecycle()
    val playerCache by viewModel.cacheSize.collectAsStateWithLifecycle()
    val downloadedCache by viewModel.downloadedCacheSize.collectAsStateWithLifecycle()
    val thumbnailCache by viewModel.thumbCacheSize.collectAsStateWithLifecycle()
    val canvasCache by viewModel.canvasCacheSize.collectAsStateWithLifecycle()

    // Left out until the accounts have loaded, so the row does not claim Guest for a moment on the
    // way to showing a name.
    val accountName =
        if (googleAccounts is LocalResource.Success) {
            googleAccounts.data
                ?.firstOrNull { it.isUsed }
                ?.name
                ?.takeIf { it.isNotBlank() }
                ?: stringResource(Res.string.guest)
        } else {
            null
        }
    val accountSummary =
        listOfNotNull(
            accountName,
            SUPPORTED_LANGUAGE.getLanguageFromCode(language ?: "en-US"),
            location?.takeIf { it.isNotEmpty() }?.let { countryDisplayName(it) }.orNotSet(),
        ).joinToString(", ")
    val cachedBytes = (playerCache ?: 0L) + (downloadedCache ?: 0L) + (thumbnailCache ?: 0L) + (canvasCache ?: 0L)

    val hasAlexaMode = rememberAlexaMode() != null
    Column {
        CATEGORY_GROUPS.forEach { group ->
            Column(SettingsSectionModifier(translucentCards)) {
                // The storage page only exists on Android, so its row does too.
                group
                    .filter { it != SettingsCategory.Storage || getPlatform() == Platform.Android }
                    .filter { it != SettingsCategory.Alexa || hasAlexaMode }
                    .forEach { category ->
                        SettingsCategoryRow(
                            icon = category.icon,
                            title = stringResource(category.title),
                            summary =
                                when (category) {
                                    SettingsCategory.Appearance -> stringResource(Res.string.settings_summary_appearance)
                                    SettingsCategory.Playback -> stringResource(Res.string.settings_summary_playback)
                                    SettingsCategory.Sound -> stringResource(Res.string.settings_summary_sound)
                                    SettingsCategory.Storage ->
                                        stringResource(Res.string.settings_summary_storage, storageSizeText(cachedBytes))
                                    SettingsCategory.Lyrics -> stringResource(Res.string.settings_summary_lyrics)
                                    SettingsCategory.Account -> accountSummary
                                    SettingsCategory.Privacy -> stringResource(Res.string.settings_summary_privacy)
                                    SettingsCategory.Alexa -> stringResource(Res.string.settings_summary_alexa)
                                    SettingsCategory.Backup -> stringResource(Res.string.settings_summary_backup)
                                    SettingsCategory.Advanced -> stringResource(Res.string.settings_summary_advanced)
                                    SettingsCategory.About ->
                                        stringResource(Res.string.settings_summary_about, VersionManager.getVersionName())
                                },
                            onClick = { onOpen(category) },
                        )
                    }
            }
        }
    }
}

@Composable
private fun SettingsCategoryRow(
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typo().labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = summary,
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = SonoraIcons.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.auto_backup
import app.vanshajpahwa.sonora.resources.auto_backup_description
import app.vanshajpahwa.sonora.resources.backup
import app.vanshajpahwa.sonora.resources.backup_automatic
import app.vanshajpahwa.sonora.resources.backup_automatic_place
import app.vanshajpahwa.sonora.resources.backup_downloaded
import app.vanshajpahwa.sonora.resources.backup_downloaded_description
import app.vanshajpahwa.sonora.resources.backup_frequency
import app.vanshajpahwa.sonora.resources.backup_group_backups
import app.vanshajpahwa.sonora.resources.backup_group_more
import app.vanshajpahwa.sonora.resources.backup_how_many
import app.vanshajpahwa.sonora.resources.backup_how_often
import app.vanshajpahwa.sonora.resources.backup_import_from
import app.vanshajpahwa.sonora.resources.backup_include_downloads
import app.vanshajpahwa.sonora.resources.backup_last_on
import app.vanshajpahwa.sonora.resources.backup_none_yet
import app.vanshajpahwa.sonora.resources.backup_now
import app.vanshajpahwa.sonora.resources.backup_restore
import app.vanshajpahwa.sonora.resources.daily
import app.vanshajpahwa.sonora.resources.import_data
import app.vanshajpahwa.sonora.resources.import_playlists_from_other_apps
import app.vanshajpahwa.sonora.resources.keep_backups
import app.vanshajpahwa.sonora.resources.last_backup
import app.vanshajpahwa.sonora.resources.monthly
import app.vanshajpahwa.sonora.resources.restore_your_data
import app.vanshajpahwa.sonora.resources.restore_your_saved_data
import app.vanshajpahwa.sonora.resources.save_all_your_playlist_data
import app.vanshajpahwa.sonora.resources.weekly
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsBackupSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onImport: () -> Unit,
) {
    val backupDownloaded by viewModel.backupDownloaded.collectAsStateWithLifecycle()
    val autoBackupEnabled by viewModel.autoBackupEnabled.collectAsStateWithLifecycle()
    val autoBackupFrequency by viewModel.autoBackupFrequency.collectAsStateWithLifecycle()
    val autoBackupMaxFiles by viewModel.autoBackupMaxFiles.collectAsStateWithLifecycle()
    val autoBackupLastTime by viewModel.autoBackupLastTime.collectAsStateWithLifecycle()
    val manualBackupLastTime by viewModel.manualBackupLastTime.collectAsStateWithLifecycle()

    // Automatic and manual backups record their times separately. The page shows whichever is newer.
    val lastBackupTime = maxOf(autoBackupLastTime, manualBackupLastTime)
    val lastBackup =
        if (lastBackupTime == 0L) {
            stringResource(Res.string.backup_none_yet)
        } else {
            val date =
                remember(lastBackupTime) {
                    DateTimeFormatter
                        .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                        .withZone(ZoneId.systemDefault())
                        .format(Instant.ofEpochMilli(lastBackupTime))
                }
            stringResource(Res.string.backup_last_on, date)
        }

    Column(Modifier.fillMaxWidth()) {
        BackUpNow(
            lastBackup = lastBackup,
            onClick = onBackup,
        )
        SettingsGroup(
            title = stringResource(Res.string.backup_group_backups),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.backup_restore),
                searchTerms =
                    stringResource(Res.string.restore_your_data) + " " + stringResource(Res.string.restore_your_saved_data),
                onClick = onRestore,
            )
            // Automatic backup is scheduled by an Android worker.
            if (getPlatform() == Platform.Android) {
                SettingRow(
                    title = stringResource(Res.string.backup_automatic),
                    description = stringResource(Res.string.backup_automatic_place),
                    searchTerms =
                        stringResource(Res.string.auto_backup) + " " + stringResource(Res.string.auto_backup_description),
                    checked = autoBackupEnabled,
                    onCheckedChange = { viewModel.setAutoBackupEnabled(it) },
                )
                AnimatedVisibility(visible = autoBackupEnabled) {
                    val frequencies =
                        listOf(
                            SettingOption(DataStoreManager.AUTO_BACKUP_FREQUENCY_DAILY, stringResource(Res.string.daily)),
                            SettingOption(DataStoreManager.AUTO_BACKUP_FREQUENCY_WEEKLY, stringResource(Res.string.weekly)),
                            SettingOption(DataStoreManager.AUTO_BACKUP_FREQUENCY_MONTHLY, stringResource(Res.string.monthly)),
                        )
                    SettingSegmentedRow(
                        title = stringResource(Res.string.backup_how_often),
                        options = frequencies,
                        // An unknown stored value runs as daily, so it is shown as daily.
                        selected =
                            autoBackupFrequency.takeIf { stored -> frequencies.any { it.value == stored } }
                                ?: DataStoreManager.AUTO_BACKUP_FREQUENCY_DAILY,
                        onSelect = { viewModel.setAutoBackupFrequency(it) },
                        showTitle = true,
                        searchTerms = stringResource(Res.string.backup_frequency),
                    )
                }
                AnimatedVisibility(visible = autoBackupEnabled) {
                    SettingPickerRow(
                        title = stringResource(Res.string.backup_how_many),
                        options = listOf(3, 5, 10, 15).map { SettingOption(it, it.toString()) },
                        selected = autoBackupMaxFiles,
                        value = autoBackupMaxFiles.toString(),
                        onSelect = { viewModel.setAutoBackupMaxFiles(it) },
                        searchTerms = stringResource(Res.string.keep_backups),
                    )
                }
            }
        }
        SettingsGroup(
            title = stringResource(Res.string.backup_group_more),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.backup_include_downloads),
                searchTerms =
                    stringResource(Res.string.backup_downloaded) + " " +
                        stringResource(Res.string.backup_downloaded_description),
                checked = backupDownloaded,
                onCheckedChange = { viewModel.setBackupDownloaded(it) },
            )
            SettingRow(
                title = stringResource(Res.string.import_data),
                description = stringResource(Res.string.backup_import_from),
                searchTerms = stringResource(Res.string.import_playlists_from_other_apps),
                onClick = onImport,
            )
        }
    }
}

/**
 * The page's main action, with the time of the last backup under it. In a settings search it is an
 * ordinary row, so the results stay one flat list.
 */
@Composable
private fun BackUpNow(
    lastBackup: String,
    onClick: () -> Unit,
) {
    val title = stringResource(Res.string.backup_now)
    val searchTerms =
        listOf(
            stringResource(Res.string.backup),
            stringResource(Res.string.save_all_your_playlist_data),
            stringResource(Res.string.last_backup),
        ).joinToString(" ")
    if (LocalSettingsSearchQuery.current.isNotBlank()) {
        SettingRow(
            title = title,
            description = lastBackup,
            searchTerms = searchTerms,
            onClick = onClick,
        )
        return
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(SonoraShapes.Capsule)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(role = Role.Button, onClick = onClick)
                    .defaultMinSize(minHeight = 52.dp)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = title,
                style = typo().labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = lastBackup,
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

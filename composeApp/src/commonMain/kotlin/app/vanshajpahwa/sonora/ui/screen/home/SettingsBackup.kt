package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.auto_backup
import app.vanshajpahwa.sonora.resources.auto_backup_description
import app.vanshajpahwa.sonora.resources.backup
import app.vanshajpahwa.sonora.resources.backup_downloaded
import app.vanshajpahwa.sonora.resources.backup_downloaded_description
import app.vanshajpahwa.sonora.resources.backup_frequency
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.daily
import app.vanshajpahwa.sonora.resources.import_data
import app.vanshajpahwa.sonora.resources.import_playlists_from_other_apps
import app.vanshajpahwa.sonora.resources.keep_backups
import app.vanshajpahwa.sonora.resources.keep_backups_format
import app.vanshajpahwa.sonora.resources.last_backup
import app.vanshajpahwa.sonora.resources.monthly
import app.vanshajpahwa.sonora.resources.never
import app.vanshajpahwa.sonora.resources.restore_your_data
import app.vanshajpahwa.sonora.resources.restore_your_saved_data
import app.vanshajpahwa.sonora.resources.save_all_your_playlist_data
import app.vanshajpahwa.sonora.resources.settings_section_backup
import app.vanshajpahwa.sonora.resources.weekly
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsBackupSection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onImport: () -> Unit,
) {
    val backupDownloaded by viewModel.backupDownloaded.collectAsStateWithLifecycle()
    val autoBackupEnabled by viewModel.autoBackupEnabled.collectAsStateWithLifecycle()
    val autoBackupFrequency by viewModel.autoBackupFrequency.collectAsStateWithLifecycle()
    val autoBackupMaxFiles by viewModel.autoBackupMaxFiles.collectAsStateWithLifecycle()
    val autoBackupLastTime by viewModel.autoBackupLastTime.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.settings_section_backup))
        SettingItem(
            title = stringResource(Res.string.backup_downloaded),
            subtitle = stringResource(Res.string.backup_downloaded_description),
            switch = (backupDownloaded to { viewModel.setBackupDownloaded(it) }),
        )
        // Auto Backup (Android only)
        if (getPlatform() == Platform.Android) {
            SettingItem(
                title = stringResource(Res.string.auto_backup),
                subtitle = stringResource(Res.string.auto_backup_description),
                switch = (autoBackupEnabled to { viewModel.setAutoBackupEnabled(it) }),
            )
            AnimatedVisibility(visible = autoBackupEnabled) {
                Column {
                    SettingItem(
                        title = stringResource(Res.string.backup_frequency),
                        subtitle =
                            when (autoBackupFrequency) {
                                DataStoreManager.AUTO_BACKUP_FREQUENCY_DAILY -> stringResource(Res.string.daily)
                                DataStoreManager.AUTO_BACKUP_FREQUENCY_WEEKLY -> stringResource(Res.string.weekly)
                                DataStoreManager.AUTO_BACKUP_FREQUENCY_MONTHLY -> stringResource(Res.string.monthly)
                                else -> stringResource(Res.string.daily)
                            },
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.backup_frequency) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                listOf(
                                                    (autoBackupFrequency == DataStoreManager.AUTO_BACKUP_FREQUENCY_DAILY) to
                                                        runBlocking { getString(Res.string.daily) },
                                                    (autoBackupFrequency == DataStoreManager.AUTO_BACKUP_FREQUENCY_WEEKLY) to
                                                        runBlocking { getString(Res.string.weekly) },
                                                    (autoBackupFrequency == DataStoreManager.AUTO_BACKUP_FREQUENCY_MONTHLY) to
                                                        runBlocking { getString(Res.string.monthly) },
                                                ),
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            val frequency =
                                                when (state.selectOne?.getSelected()) {
                                                    runBlocking {
                                                        getString(
                                                            Res.string.daily,
                                                        )
                                                    },
                                                    -> DataStoreManager.AUTO_BACKUP_FREQUENCY_DAILY
                                                    runBlocking {
                                                        getString(
                                                            Res.string.weekly,
                                                        )
                                                    },
                                                    -> DataStoreManager.AUTO_BACKUP_FREQUENCY_WEEKLY
                                                    runBlocking {
                                                        getString(
                                                            Res.string.monthly,
                                                        )
                                                    },
                                                    -> DataStoreManager.AUTO_BACKUP_FREQUENCY_MONTHLY
                                                    else -> DataStoreManager.AUTO_BACKUP_FREQUENCY_DAILY
                                                }
                                            viewModel.setAutoBackupFrequency(frequency)
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.keep_backups),
                        subtitle = stringResource(Res.string.keep_backups_format, "$autoBackupMaxFiles"),
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.keep_backups) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                listOf(
                                                    (autoBackupMaxFiles == 3) to "3",
                                                    (autoBackupMaxFiles == 5) to "5",
                                                    (autoBackupMaxFiles == 10) to "10",
                                                    (autoBackupMaxFiles == 15) to "15",
                                                ),
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            val maxFiles = state.selectOne?.getSelected()?.toIntOrNull() ?: 5
                                            viewModel.setAutoBackupMaxFiles(maxFiles)
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.last_backup),
                        subtitle =
                            if (autoBackupLastTime == 0L) {
                                stringResource(Res.string.never)
                            } else {
                                DateTimeFormatter
                                    .ofPattern("yyyy-MM-dd HH:mm:ss")
                                    .withZone(ZoneId.systemDefault())
                                    .format(Instant.ofEpochMilli(autoBackupLastTime))
                            },
                    )
                }
            }
        }
        SettingItem(
            title = stringResource(Res.string.backup),
            subtitle = stringResource(Res.string.save_all_your_playlist_data),
            onClick = {
                onBackup()
            },
        )
        SettingItem(
            title = stringResource(Res.string.restore_your_data),
            subtitle = stringResource(Res.string.restore_your_saved_data),
            onClick = {
                onRestore()
            },
        )
        SettingItem(
            title = stringResource(Res.string.import_data),
            subtitle = stringResource(Res.string.import_playlists_from_other_apps),
            onClick = {
                onImport()
            },
        )
    }
}

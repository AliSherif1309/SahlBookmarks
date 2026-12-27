package com.sahl.bookmarks.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sahl.bookmarks.AppUpdates
import com.sahl.bookmarks.BuildConfig
import com.sahl.bookmarks.R
import com.sahl.bookmarks.Updater
import com.sahl.bookmarks.data.AppAppearance
import com.sahl.bookmarks.data.AppLanguage
import com.sahl.bookmarks.ui.components.SahlPillToggle
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSecondary
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    currentLanguage: AppLanguage,
    currentAppearance: AppAppearance,
    compactCards: Boolean = false,
    missingMetadataCount: Int = 0,
    gentleRemembranceEnabled: Boolean = true,
    adhanGentleRemembranceEnabled: Boolean = true,
    appUpdates: AppUpdates,
    onToggleCompactCards: (Boolean) -> Unit = {},
    onToggleGentleRemembrance: (Boolean) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectAppearance: (AppAppearance) -> Unit,
    onOpenBackup: () -> Unit,
    onOpenTagManager: () -> Unit,
    onRefreshMissingMetadata: () -> Unit = {},
    onOpenRepo: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EmeraldSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = TextSecondary
                    )
                }
            }

            // Language section
            SettingsCard(
                icon = Icons.Rounded.Language,
                title = stringResource(R.string.settings_language_section)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val languages = listOf(
                        AppLanguage.SYSTEM to R.string.language_system,
                        AppLanguage.ENGLISH to R.string.language_en,
                        AppLanguage.ARABIC to R.string.language_ar
                    )
                    languages.forEach { (lang, labelRes) ->
                        val selected = currentLanguage == lang
                        FilterChip(
                            selected = selected,
                            onClick = { if (!selected) onSelectLanguage(lang) },
                            label = { Text(stringResource(labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = EmeraldChip,
                                labelColor = TextSecondary,
                                selectedContainerColor = EmeraldSecondary,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = EmeraldOutline,
                                selectedBorderColor = EmeraldSecondary
                            )
                        )
                    }
                }
                HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.compact_cards_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.compact_cards_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    SahlPillToggle(
                        checked = compactCards,
                        onCheckedChange = onToggleCompactCards
                    )
                }
            }

            // Appearance section (locked Sahl emerald/gold palette)
            SettingsCard(
                icon = Icons.Rounded.Palette,
                title = stringResource(R.string.settings_appearance_section)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val appearances = listOf(
                        AppAppearance.EMERALD to R.string.appearance_emerald,
                        AppAppearance.DEEP_EMERALD to R.string.appearance_deep_emerald
                    )
                    appearances.forEach { (appearance, labelRes) ->
                        val selected = currentAppearance == appearance
                        FilterChip(
                            selected = selected,
                            onClick = { if (!selected) onSelectAppearance(appearance) },
                            label = { Text(stringResource(labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = EmeraldChip,
                                labelColor = TextSecondary,
                                selectedContainerColor = EmeraldSecondary,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = EmeraldOutline,
                                selectedBorderColor = EmeraldSecondary
                            )
                        )
                    }
                }
                HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.compact_cards_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.compact_cards_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    SahlPillToggle(
                        checked = compactCards,
                        onCheckedChange = onToggleCompactCards
                    )
                }
            }

            // Gentle Remembrance (Sahl Union)
            SettingsCard(
                icon = Icons.Rounded.AutoAwesome,
                title = stringResource(R.string.gentle_remembrance_title)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.gentle_remembrance_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(
                                when {
                                    !gentleRemembranceEnabled -> R.string.gentle_remembrance_off_subtitle
                                    !adhanGentleRemembranceEnabled -> R.string.gentle_remembrance_paused_by_adhan
                                    else -> R.string.gentle_remembrance_on_subtitle
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    SahlPillToggle(
                        checked = gentleRemembranceEnabled,
                        onCheckedChange = onToggleGentleRemembrance
                    )
                }
            }

            // Data & Organization shortcuts
            SettingsCard(
                icon = Icons.Rounded.ImportExport,
                title = stringResource(R.string.settings_data_section)
            ) {
                SettingsActionRow(
                    icon = Icons.Rounded.ImportExport,
                    title = stringResource(R.string.backup_and_restore),
                    subtitle = stringResource(R.string.settings_backup_subtitle),
                    onClick = {
                        onDismiss()
                        onOpenBackup()
                    }
                )
                HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.5f))
                SettingsActionRow(
                    icon = Icons.AutoMirrored.Rounded.Label,
                    title = stringResource(R.string.manage_tags),
                    subtitle = stringResource(R.string.settings_tags_subtitle),
                    onClick = {
                        onDismiss()
                        onOpenTagManager()
                    }
                )
                if (missingMetadataCount > 0) {
                    HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.5f))
                    SettingsActionRow(
                        icon = Icons.Rounded.Refresh,
                        title = stringResource(R.string.fetch_missing_metadata),
                        subtitle = stringResource(R.string.fetch_missing_metadata_subtitle, missingMetadataCount),
                        onClick = {
                            onDismiss()
                            onRefreshMissingMetadata()
                        }
                    )
                }
            }

            // In-App Updater section (ported from SahlTasks)
            SettingsCard(
                icon = Icons.Rounded.SystemUpdate,
                title = stringResource(R.string.update_section)
            ) {
                Text(
                    text = stringResource(R.string.update_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = appUpdates.statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { appUpdates.check(manual = true) },
                    enabled = !appUpdates.isChecking,
                    border = BorderStroke(1.dp, EmeraldSecondary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (appUpdates.isChecking) {
                        CircularProgressIndicator(
                            color = EmeraldSecondary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = stringResource(R.string.update_check),
                        color = EmeraldSecondary
                    )
                }
                HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.update_auto),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(
                                if (appUpdates.automaticEnabled) R.string.update_on else R.string.update_off
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    SahlPillToggle(
                        checked = appUpdates.automaticEnabled,
                        onCheckedChange = { appUpdates.setAutomatic(it) }
                    )
                }
            }

            // About section
            SettingsCard(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.settings_about_section)
            ) {
                Text(
                    text = "${stringResource(R.string.app_name)} · v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(R.string.settings_about_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenRepo)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_repo_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                        Text(
                            text = Updater.REPO,
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = EmeraldSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldSurfaceElevated,
        border = BorderStroke(1.dp, EmeraldOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmeraldSecondary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun AppUpdateDialogs(appUpdates: AppUpdates) {
    val offer = appUpdates.offerDialogRelease
    if (offer != null) {
        AlertDialog(
            onDismissRequest = { appUpdates.dismissOffer() },
            containerColor = EmeraldSurfaceElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextPrimary,
            title = { Text(stringResource(R.string.update_available, offer.tag)) },
            text = {
                if (offer.notes.isNotBlank()) {
                    Text(text = offer.notes, color = TextSecondary)
                }
            },
            dismissButton = {
                TextButton(onClick = { appUpdates.dismissOffer() }) {
                    Text(stringResource(R.string.update_later), color = TextSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = { appUpdates.startDownload(offer) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSecondary,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.update_now))
                }
            }
        )
    }

    val downloading = appUpdates.downloadingRelease
    if (downloading != null) {
        val pct = appUpdates.downloadProgress
        AlertDialog(
            onDismissRequest = {},
            containerColor = EmeraldSurfaceElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextPrimary,
            title = { Text(stringResource(R.string.update_now)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (pct >= 0) {
                            stringResource(R.string.update_progress, pct)
                        } else {
                            stringResource(R.string.update_downloading)
                        },
                        color = TextPrimary
                    )
                    if (pct >= 0) {
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            color = EmeraldSecondary,
                            trackColor = EmeraldChip,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LinearProgressIndicator(
                            color = EmeraldSecondary,
                            trackColor = EmeraldChip,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }

    val failed = appUpdates.failedDownloadRelease
    if (failed != null) {
        AlertDialog(
            onDismissRequest = { appUpdates.dismissFailedDialog() },
            containerColor = EmeraldSurfaceElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextPrimary,
            title = { Text(stringResource(R.string.update_error)) },
            text = { Text(stringResource(R.string.update_open_browser), color = TextSecondary) },
            dismissButton = {
                TextButton(onClick = { appUpdates.dismissFailedDialog() }) {
                    Text(stringResource(R.string.update_later), color = TextSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = { appUpdates.openReleasePage(failed) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSecondary,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.update_browser))
                }
            }
        )
    }
}

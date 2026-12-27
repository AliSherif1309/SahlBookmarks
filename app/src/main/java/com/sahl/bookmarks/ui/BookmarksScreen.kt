package com.sahl.bookmarks.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LabelOff
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahl.bookmarks.AppUpdates
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.AppAppearance
import com.sahl.bookmarks.data.AppLanguage
import com.sahl.bookmarks.data.BookmarkCounts
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.SmartFilter
import com.sahl.bookmarks.data.SortOrder
import com.sahl.bookmarks.ui.components.BookmarkCard
import com.sahl.bookmarks.ui.components.copyTextToClipboard
import com.sahl.bookmarks.ui.components.openUrlInBrowser
import com.sahl.bookmarks.ui.components.readClipboardText
import com.sahl.bookmarks.ui.components.sahlTextFieldColors
import com.sahl.bookmarks.ui.sheets.AppUpdateDialogs
import com.sahl.bookmarks.ui.sheets.BackupSheet
import com.sahl.bookmarks.ui.sheets.BulkTagSheet
import com.sahl.bookmarks.ui.sheets.DomainsSheet
import com.sahl.bookmarks.ui.sheets.FilterSortSheet
import com.sahl.bookmarks.ui.sheets.ItemDetailSheet
import com.sahl.bookmarks.ui.sheets.ManualAddSheet
import com.sahl.bookmarks.ui.sheets.ReaderSheet
import com.sahl.bookmarks.ui.sheets.SettingsSheet
import com.sahl.bookmarks.ui.sheets.TagManagerSheet
import com.sahl.bookmarks.ui.theme.CardEmerald
import com.sahl.bookmarks.ui.theme.DangerRed
import com.sahl.bookmarks.ui.theme.EmeraldBackground
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSecondary
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.LinkAccent
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary
import com.sahl.bookmarks.ui.theme.TopBarEmerald
import com.sahl.bookmarks.ui.theme.YouTubeAccent
import com.sahl.bookmarks.util.ParsedCapture
import com.sahl.bookmarks.util.ShareFormatter
import com.sahl.bookmarks.util.UrlCleaner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BookmarksScreen(
    viewModel: BookmarksViewModel,
    appUpdates: AppUpdates,
    currentLanguage: AppLanguage,
    currentAppearance: AppAppearance,
    compactCards: Boolean = false,
    focusPulse: Int = 0,
    gentleRemembranceEnabled: Boolean = true,
    adhanGentleRemembranceEnabled: Boolean = true,
    onToggleCompactCards: (Boolean) -> Unit = {},
    onToggleGentleRemembrance: (Boolean) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectAppearance: (AppAppearance) -> Unit,
    onOpenRepo: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val filter by viewModel.filterState.collectAsStateWithLifecycle()
    val counts by viewModel.counts.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val allTags by viewModel.allTags.collectAsStateWithLifecycle()
    val tagsWithCount by viewModel.tagsWithCount.collectAsStateWithLifecycle()
    val domainsWithCount by viewModel.domainsWithCount.collectAsStateWithLifecycle()
    val batchProgress by viewModel.batchRefreshProgress.collectAsStateWithLifecycle()

    var showManualAdd by remember { mutableStateOf(false) }
    var manualAddInitialInput by remember { mutableStateOf("") }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var showTagManagerSheet by remember { mutableStateOf(false) }
    var showDomainsSheet by remember { mutableStateOf(false) }
    var showBulkTagSheet by remember { mutableStateOf(false) }
    var showFilterSortSheet by remember { mutableStateOf(false) }
    var editingItemId by remember { mutableStateOf<Long?>(null) }
    var readingItemId by remember { mutableStateOf<Long?>(null) }

    // Smart Clipboard URL detection state
    var clipboardCandidate by remember { mutableStateOf<ParsedCapture?>(null) }
    var dismissedClipboardUrls by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(focusPulse) {
        val rawClip = readClipboardText(context) ?: run {
            clipboardCandidate = null
            return@LaunchedEffect
        }
        val parsed = UrlCleaner.parseSharedInput(rawClip)
        val cleanUrl = parsed.cleanUrl
        if (parsed.type == ItemType.SNIPPET || cleanUrl.isNullOrBlank() || cleanUrl in dismissedClipboardUrls) {
            clipboardCandidate = null
            return@LaunchedEffect
        }
        val dup = viewModel.findDuplicate(cleanUrl, null)
        clipboardCandidate = if (dup == null) parsed else null
    }

    // Selection mode state
    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }

    val visibleIds = remember(items) { items.map { it.item.id }.toSet() }
    val activeSelectedIds = remember(selectedIds, visibleIds) {
        selectedIds.intersect(visibleIds)
    }

    fun exitSelectionMode() {
        isSelectionMode = false
        selectedIds = emptySet()
    }

    fun toggleSelect(id: Long) {
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
        if (selectedIds.isEmpty()) {
            isSelectionMode = false
        }
    }

    BackHandler(enabled = drawerState.isOpen || isSelectionMode) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            exitSelectionMode()
        }
    }

    val editingEntry = remember(editingItemId, items) {
        editingItemId?.let { id -> items.firstOrNull { it.item.id == id } }
    }
    val readingEntry = remember(readingItemId, items) {
        readingItemId?.let { id -> items.firstOrNull { it.item.id == id } }
    }

    val undoLabel = stringResource(R.string.undo)
    val archivedMsg = stringResource(R.string.archived_snackbar)
    val unarchivedMsg = stringResource(R.string.unarchived_snackbar)
    val deletedMsg = stringResource(R.string.deleted_snackbar)
    val savedMsg = stringResource(R.string.saved_toast)
    val mergedMsg = stringResource(R.string.merged_duplicate_toast)
    val updatedMsg = stringResource(R.string.updated_toast)
    val titleRefreshedMsg = stringResource(R.string.title_refreshed_toast)
    val titleRefreshFailedMsg = stringResource(R.string.title_refresh_failed_toast)
    val offlineSavedMsg = stringResource(R.string.offline_saved_toast)
    val offlineSaveFailedMsg = stringResource(R.string.offline_save_failed_toast)
    val offlineRemovedMsg = stringResource(R.string.offline_removed_toast)
    val backupErrorMsg = stringResource(R.string.backup_error_snackbar)
    val tagRenamedMsg = stringResource(R.string.tag_renamed_snackbar)
    val tagMergedMsg = stringResource(R.string.tag_merged_snackbar)
    val tagDeletedMsg = stringResource(R.string.tag_deleted_snackbar)

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    fun shareText(subject: String, text: String) {
        if (text.isBlank()) return
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.share_item)))
        }
    }

    fun startBatchMetadataRefresh() {
        viewModel.refreshAllMissingMetadata { updatedCount ->
            showMessage(context.getString(R.string.batch_metadata_done, updatedCount))
        }
    }

    // SAF launchers for JSON, Netscape HTML & Markdown
    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.exportJson { result ->
            result.onSuccess { (count, json) ->
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(json.toByteArray(Charsets.UTF_8))
                            } ?: error("Cannot open output stream")
                        }.isSuccess
                    }
                    showMessage(
                        if (ok) context.getString(R.string.export_success_snackbar, count) else backupErrorMsg
                    )
                }
            }.onFailure { showMessage(backupErrorMsg) }
        }
    }

    val exportMarkdownLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.exportMarkdown { result ->
            result.onSuccess { (count, md) ->
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(md.toByteArray(Charsets.UTF_8))
                            } ?: error("Cannot open output stream")
                        }.isSuccess
                    }
                    showMessage(
                        if (ok) context.getString(R.string.export_success_snackbar, count) else backupErrorMsg
                    )
                }
            }.onFailure { showMessage(backupErrorMsg) }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    }
                }.getOrNull()
            }
            if (content == null) {
                showMessage(backupErrorMsg)
                return@launch
            }
            viewModel.importJson(content) { result ->
                result.onSuccess { res ->
                    showMessage(
                        context.getString(
                            R.string.import_success_snackbar,
                            res.importedCount,
                            res.skippedDuplicates
                        )
                    )
                }.onFailure { showMessage(backupErrorMsg) }
            }
        }
    }

    val exportHtmlLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.exportNetscapeHtml { result ->
            result.onSuccess { (count, html) ->
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(html.toByteArray(Charsets.UTF_8))
                            } ?: error("Cannot open output stream")
                        }.isSuccess
                    }
                    showMessage(
                        if (ok) context.getString(R.string.export_success_snackbar, count) else backupErrorMsg
                    )
                }
            }.onFailure { showMessage(backupErrorMsg) }
        }
    }

    val importHtmlLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    }
                }.getOrNull()
            }
            if (content == null) {
                showMessage(backupErrorMsg)
                return@launch
            }
            viewModel.importNetscapeHtml(content) { result ->
                result.onSuccess { res ->
                    showMessage(
                        context.getString(
                            R.string.import_success_snackbar,
                            res.importedCount,
                            res.skippedDuplicates
                        )
                    )
                }.onFailure { showMessage(backupErrorMsg) }
            }
        }
    }

    fun archiveWithUndo(entry: SavedItemWithTags) {
        val targetArchived = !entry.item.isArchived
        viewModel.setArchived(entry.item.id, targetArchived)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = if (targetArchived) archivedMsg else unarchivedMsg,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.setArchived(entry.item.id, !targetArchived)
            }
        }
    }

    val selectedEntries = remember(items, activeSelectedIds) {
        items.filter { it.item.id in activeSelectedIds }
    }
    val allSelectedStarred = selectedEntries.isNotEmpty() && selectedEntries.all { it.item.isStarred }
    val allSelectedRead = selectedEntries.isNotEmpty() && selectedEntries.all { it.item.isRead }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Black.copy(alpha = 0.55f),
        drawerContent = {
            SahlBookmarksDrawerContent(
                filter = filter,
                counts = counts,
                tagsCount = allTags.size,
                domainsCount = domainsWithCount.size,
                onClose = { scope.launch { drawerState.close() } },
                onSelectInbox = {
                    viewModel.applyDrawerFilter(isArchived = false)
                    scope.launch { drawerState.close() }
                },
                onSelectArchive = {
                    viewModel.applyDrawerFilter(isArchived = true)
                    scope.launch { drawerState.close() }
                },
                onSelectStarred = {
                    viewModel.applyDrawerFilter(isArchived = false, starredOnly = true)
                    scope.launch { drawerState.close() }
                },
                onSelectSmartFilter = { smart ->
                    viewModel.applyDrawerFilter(isArchived = false, smartFilter = smart)
                    scope.launch { drawerState.close() }
                },
                onSelectType = { type ->
                    viewModel.applyDrawerFilter(isArchived = false, type = type)
                    scope.launch { drawerState.close() }
                },
                onBrowseDomains = {
                    scope.launch { drawerState.close() }
                    showDomainsSheet = true
                },
                onManageTags = {
                    scope.launch { drawerState.close() }
                    showTagManagerSheet = true
                },
                onRefreshMissingMetadata = {
                    scope.launch { drawerState.close() }
                    startBatchMetadataRefresh()
                },
                onBackupRestore = {
                    scope.launch { drawerState.close() }
                    showBackupSheet = true
                },
                onSettings = {
                    scope.launch { drawerState.close() }
                    showSettingsSheet = true
                },
                onCheckUpdates = {
                    scope.launch { drawerState.close() }
                    appUpdates.check(manual = true)
                }
            )
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Surface(
                    color = TopBarEmerald,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .statusBarsPadding()
                            .displayCutoutPadding()
                    ) {
                        if (isSelectionMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(onClick = { exitSelectionMode() }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.close),
                                            tint = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.selected_count, activeSelectedIds.size),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                }

                                val allSelected = visibleIds.isNotEmpty() && activeSelectedIds.size == visibleIds.size
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CardEmerald,
                                    border = BorderStroke(1.dp, EmeraldOutline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            selectedIds = if (allSelected) emptySet() else visibleIds
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SelectAll,
                                            contentDescription = null,
                                            tint = EmeraldSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = stringResource(
                                                if (allSelected) R.string.deselect_all else R.string.select_all
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = stringResource(R.string.menu),
                                        tint = TextPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                Text(
                                    text = stringResource(R.string.topbar_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                if (domainsWithCount.isNotEmpty()) {
                                    IconButton(
                                        onClick = { showDomainsSheet = true }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Public,
                                            contentDescription = stringResource(R.string.browse_by_domain),
                                            tint = if (!filter.domainFilter.isNullOrBlank()) EmeraldSecondary else TextSecondary
                                        )
                                    }
                                }

                                if (items.isNotEmpty()) {
                                    IconButton(
                                        onClick = { isSelectionMode = true }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Checklist,
                                            contentDescription = stringResource(R.string.select_items),
                                            tint = TextSecondary
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { showSettingsSheet = true }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = stringResource(R.string.settings_title),
                                        tint = TextSecondary
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(EmeraldOutline.copy(alpha = 0.45f))
                        )
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = EmeraldSurfaceElevated,
                        contentColor = TextPrimary,
                        actionColor = EmeraldSecondary
                    )
                }
            },
            floatingActionButton = {
                if (!isSelectionMode) {
                    FloatingActionButton(
                        onClick = {
                            manualAddInitialInput = ""
                            showManualAdd = true
                        },
                        containerColor = EmeraldSecondary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.add_bookmark),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (isSelectionMode && activeSelectedIds.isNotEmpty()) {
                    BulkSelectionBottomBar(
                        isArchivedView = filter.isArchived,
                        allStarred = allSelectedStarred,
                        allRead = allSelectedRead,
                        onToggleStar = {
                            val ids = activeSelectedIds.toList()
                            val targetStarred = !allSelectedStarred
                            viewModel.bulkSetStarred(ids, targetStarred) {
                                exitSelectionMode()
                                val msg = context.getString(
                                    if (targetStarred) R.string.bulk_starred_snackbar else R.string.bulk_unstarred_snackbar,
                                    ids.size
                                )
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val res = snackbarHostState.showSnackbar(
                                        message = msg,
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        viewModel.bulkSetStarred(ids, !targetStarred)
                                    }
                                }
                            }
                        },
                        onToggleRead = {
                            val ids = activeSelectedIds.toList()
                            val targetRead = !allSelectedRead
                            viewModel.bulkSetRead(ids, targetRead) {
                                exitSelectionMode()
                                showMessage(
                                    context.getString(
                                        if (targetRead) R.string.bulk_read_snackbar else R.string.bulk_unread_snackbar,
                                        ids.size
                                    )
                                )
                            }
                        },
                        onToggleArchive = {
                            val ids = activeSelectedIds.toList()
                            val targetArchived = !filter.isArchived
                            viewModel.bulkSetArchived(ids, targetArchived) {
                                exitSelectionMode()
                                val msg = context.getString(
                                    if (targetArchived) R.string.bulk_archived_snackbar else R.string.bulk_unarchived_snackbar,
                                    ids.size
                                )
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val res = snackbarHostState.showSnackbar(
                                        message = msg,
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        viewModel.bulkSetArchived(ids, !targetArchived)
                                    }
                                }
                            }
                        },
                        onManageTags = { showBulkTagSheet = true },
                        onShareSelected = {
                            val formatted = ShareFormatter.formatMultiple(selectedEntries)
                            exitSelectionMode()
                            shareText(context.getString(R.string.app_name), formatted)
                        },
                        onDelete = {
                            val ids = activeSelectedIds.toList()
                            viewModel.bulkDeleteWithUndo(ids) { snapshot ->
                                exitSelectionMode()
                                val msg = context.getString(R.string.bulk_deleted_snackbar, snapshot.size)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val res = snackbarHostState.showSnackbar(
                                        message = msg,
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Long
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        viewModel.restoreDeletedItems(snapshot)
                                    }
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Smart Clipboard Auto-Detect Banner
                AnimatedVisibility(
                    visible = clipboardCandidate != null && !isSelectionMode,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    clipboardCandidate?.let { candidate ->
                        ClipboardSuggestionBanner(
                            parsed = candidate,
                            onQuickSave = {
                                val raw = candidate.rawUrl ?: candidate.cleanUrl.orEmpty()
                                candidate.cleanUrl?.let { dismissedClipboardUrls = dismissedClipboardUrls + it }
                                clipboardCandidate = null
                                manualAddInitialInput = raw
                                showManualAdd = true
                            },
                            onDismiss = {
                                candidate.cleanUrl?.let { dismissedClipboardUrls = dismissedClipboardUrls + it }
                                clipboardCandidate = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                        )
                    }
                }

                // Batch Metadata Refresh progress indicator
                AnimatedVisibility(
                    visible = batchProgress != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    batchProgress?.let { prog ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldChip,
                            border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.batch_metadata_progress, prog.done, prog.total),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSecondary
                                )
                                LinearProgressIndicator(
                                    progress = { if (prog.total > 0) prog.done.toFloat() / prog.total else 0f },
                                    color = EmeraldSecondary,
                                    trackColor = EmeraldSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // 1) Search input + Filter & Sort button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = filter.query,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_hint),
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        },
                        trailingIcon = {
                            if (filter.query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.clear_search),
                                        tint = TextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = sahlTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )

                    Box {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (filter.hasActiveFilterOrSort) EmeraldSecondary else EmeraldOutline
                            ),
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showFilterSortSheet = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = stringResource(R.string.filter_and_sort),
                                    tint = if (filter.hasActiveFilterOrSort) EmeraldSecondary else TextSecondary
                                )
                            }
                        }
                        if (filter.hasActiveFilterOrSort) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-7).dp, y = 7.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2) Segmented Inbox / Archive pill switch with live counts
                InboxArchiveToggle(
                    isArchived = filter.isArchived,
                    inboxCount = counts.inboxCount,
                    archiveCount = counts.archiveCount,
                    onSelect = { viewModel.setArchivedView(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3) Underline category tabs (All / YouTube / Links / Snippets)
                val tabs = listOf(
                    null to stringResource(R.string.filter_all),
                    ItemType.YOUTUBE to stringResource(R.string.filter_youtube),
                    ItemType.LINK to stringResource(R.string.filter_links),
                    ItemType.SNIPPET to stringResource(R.string.filter_snippets)
                )
                val selectedTabIndex = tabs.indexOfFirst { it.first == filter.type }.coerceAtLeast(0)

                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = EmeraldSecondary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = EmeraldSecondary,
                            height = 2.5.dp
                        )
                    },
                    divider = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(EmeraldOutline.copy(alpha = 0.6f))
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, (type, label) ->
                        val selected = index == selectedTabIndex
                        Tab(
                            selected = selected,
                            onClick = { viewModel.setTypeFilter(type) },
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) EmeraldSecondary else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }

                // 4) Multi-tag horizontal strip + Manage tags
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        val allSelected = filter.selectedTagIds.isEmpty()
                        FilterChip(
                            selected = allSelected,
                            onClick = { if (!allSelected) viewModel.clearTagFilters() },
                            label = { Text(stringResource(R.string.all_tags)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = EmeraldChip,
                                labelColor = TextSecondary,
                                selectedContainerColor = EmeraldSecondary,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = allSelected,
                                borderColor = EmeraldOutline,
                                selectedBorderColor = EmeraldSecondary
                            )
                        )
                    }

                    items(allTags, key = { it.id }) { tag ->
                        val selected = tag.id in filter.selectedTagIds
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.toggleTagFilter(tag.id) },
                            label = { Text("#${tag.name}") },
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

                    item {
                        DashedManageTagsChip(
                            label = stringResource(R.string.manage_tags),
                            onClick = { showTagManagerSheet = true }
                        )
                    }
                }

                // 5) Active Smart / Domain / Starred / Sort summary strip
                val hasSummaryChips = filter.smartFilter != SmartFilter.NONE ||
                    !filter.domainFilter.isNullOrBlank() ||
                    filter.starredOnly ||
                    filter.sortOrder != SortOrder.NEWEST

                if (hasSummaryChips) {
                    LazyRow(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (filter.starredOnly) {
                            item {
                                ActiveFilterPill(
                                    label = "★ ${stringResource(R.string.starred_view)}",
                                    tint = GoldAccent,
                                    onClear = { viewModel.setStarredOnly(false) }
                                )
                            }
                        }
                        if (filter.smartFilter != SmartFilter.NONE) {
                            item {
                                val smartLabel = when (filter.smartFilter) {
                                    SmartFilter.UNREAD -> stringResource(R.string.smart_filter_unread)
                                    SmartFilter.OFFLINE_SAVED -> stringResource(R.string.smart_filter_offline)
                                    SmartFilter.HAS_NOTES -> stringResource(R.string.smart_filter_notes)
                                    SmartFilter.UNTAGGED -> stringResource(R.string.smart_filter_untagged)
                                    SmartFilter.NONE -> ""
                                }
                                ActiveFilterPill(
                                    label = smartLabel,
                                    tint = EmeraldSecondary,
                                    onClear = { viewModel.setSmartFilter(filter.smartFilter) }
                                )
                            }
                        }
                        if (!filter.domainFilter.isNullOrBlank()) {
                            item {
                                ActiveFilterPill(
                                    label = filter.domainFilter!!,
                                    tint = LinkAccent,
                                    onClear = { viewModel.setDomainFilter(null) }
                                )
                            }
                        }
                        if (filter.sortOrder != SortOrder.NEWEST) {
                            item {
                                val sortLabel = when (filter.sortOrder) {
                                    SortOrder.OLDEST -> stringResource(R.string.sort_oldest)
                                    SortOrder.TITLE -> stringResource(R.string.sort_title)
                                    SortOrder.DOMAIN -> stringResource(R.string.sort_domain)
                                    SortOrder.MOST_OPENED -> stringResource(R.string.sort_most_opened)
                                    SortOrder.RECENTLY_OPENED -> stringResource(R.string.sort_recently_opened)
                                    SortOrder.NEWEST -> ""
                                }
                                ActiveFilterPill(
                                    label = "${stringResource(R.string.sort_label)}: $sortLabel",
                                    tint = TextSecondary,
                                    onClear = { viewModel.setSortOrder(SortOrder.NEWEST) }
                                )
                            }
                        }
                    }
                }

                // 6) Items list or empty state
                if (items.isEmpty()) {
                    val hasActiveFilter = filter.query.isNotBlank() ||
                        filter.type != null ||
                        filter.selectedTagIds.isNotEmpty() ||
                        filter.starredOnly ||
                        filter.smartFilter != SmartFilter.NONE ||
                        !filter.domainFilter.isNullOrBlank()
                    EmptyBookmarksState(
                        isArchived = filter.isArchived,
                        hasActiveFilter = hasActiveFilter,
                        showGentleRemembrance = gentleRemembranceEnabled && adhanGentleRemembranceEnabled,
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(horizontal = 32.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(if (compactCards) 8.dp else 10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                    ) {
                        items(items, key = { it.item.id }) { entry ->
                            val copyText = entry.item.cleanUrl ?: entry.item.url ?: entry.item.snippetText.orEmpty()
                            val itemSelected = entry.item.id in activeSelectedIds
                            val canOpenReader = entry.item.type == ItemType.SNIPPET ||
                                !entry.item.offlineContent.isNullOrBlank()

                            val cardContent: @Composable () -> Unit = {
                                BookmarkCard(
                                    entry = entry,
                                    compact = compactCards,
                                    searchQuery = filter.query,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = itemSelected,
                                    onClick = {
                                        if (isSelectionMode) {
                                            toggleSelect(entry.item.id)
                                        } else if (entry.item.type == ItemType.SNIPPET) {
                                            readingItemId = entry.item.id
                                            viewModel.recordOpen(entry.item.id)
                                        } else {
                                            editingItemId = entry.item.id
                                        }
                                    },
                                    onLongClick = {
                                        if (!isSelectionMode) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            isSelectionMode = true
                                            selectedIds = setOf(entry.item.id)
                                        } else {
                                            toggleSelect(entry.item.id)
                                        }
                                    },
                                    onToggleStar = { viewModel.toggleStar(entry.item) },
                                    onToggleRead = { viewModel.setRead(entry.item.id, !entry.item.isRead) },
                                    onOpenUrl = if (entry.item.type != ItemType.SNIPPET) {
                                        { url ->
                                            viewModel.recordOpen(entry.item.id)
                                            openUrlInBrowser(context, url)
                                        }
                                    } else null,
                                    onOpenReader = if (canOpenReader) {
                                        {
                                            readingItemId = entry.item.id
                                            viewModel.recordOpen(entry.item.id)
                                        }
                                    } else null,
                                    onTagClick = { tagId -> viewModel.toggleTagFilter(tagId) },
                                    onShare = { shareText(entry.item.title, ShareFormatter.format(entry)) },
                                    onCopy = {
                                        if (copyText.isNotBlank()) {
                                            copyTextToClipboard(context, entry.item.title, copyText)
                                        }
                                    },
                                    onToggleArchive = { archiveWithUndo(entry) }
                                )
                            }

                            if (isSelectionMode) {
                                Box(modifier = Modifier.animateItemPlacement()) {
                                    cardContent()
                                }
                            } else {
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        when (value) {
                                            SwipeToDismissBoxValue.StartToEnd -> {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.toggleStar(entry.item)
                                                false
                                            }
                                            SwipeToDismissBoxValue.EndToStart -> {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                archiveWithUndo(entry)
                                                false
                                            }
                                            SwipeToDismissBoxValue.Settled -> false
                                        }
                                    }
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    modifier = Modifier.animateItemPlacement(),
                                    backgroundContent = {
                                        val dir = dismissState.dismissDirection
                                        val bgColor = when (dir) {
                                            SwipeToDismissBoxValue.StartToEnd -> GoldAccent.copy(alpha = 0.2f)
                                            SwipeToDismissBoxValue.EndToStart -> EmeraldSecondary.copy(alpha = 0.22f)
                                            else -> Color.Transparent
                                        }
                                        val align = when (dir) {
                                            SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                                            else -> Alignment.CenterEnd
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(bgColor)
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = align
                                        ) {
                                            if (dir == SwipeToDismissBoxValue.StartToEnd) {
                                                Icon(
                                                    imageVector = if (entry.item.isStarred) Icons.Rounded.StarBorder else Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            } else if (dir == SwipeToDismissBoxValue.EndToStart) {
                                                Icon(
                                                    imageVector = if (entry.item.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                                    contentDescription = null,
                                                    tint = EmeraldSecondary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                    },
                                    content = { cardContent() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManualAdd) {
        ManualAddSheet(
            availableTags = allTags,
            initialInput = manualAddInitialInput,
            onFindDuplicate = { cleanUrl, snippet -> viewModel.findDuplicate(cleanUrl, snippet) },
            onMergeDuplicate = { existingId, note, tagNames, isStarred ->
                viewModel.mergeIntoExisting(existingId, note, tagNames, isStarred) {
                    showManualAdd = false
                    manualAddInitialInput = ""
                    Toast.makeText(context, mergedMsg, Toast.LENGTH_SHORT).show()
                }
            },
            onSaveMultipleUrls = { urls, tagNames, note, isStarred ->
                viewModel.saveMultipleUrls(urls, tagNames, note, isStarred) { res ->
                    showManualAdd = false
                    manualAddInitialInput = ""
                    showMessage(
                        context.getString(
                            R.string.import_success_snackbar,
                            res.importedCount,
                            res.skippedDuplicates
                        )
                    )
                }
            },
            onDismiss = {
                showManualAdd = false
                manualAddInitialInput = ""
            },
            onSave = { type, title, url, cleanUrl, domain, snippetText, note, tagNames, isTitleUserEdited, isStarred, desc, author, saveOffline ->
                viewModel.saveNewItem(
                    type = type,
                    title = title,
                    url = url,
                    cleanUrl = cleanUrl,
                    domain = domain,
                    snippetText = snippetText,
                    note = note,
                    tagNames = tagNames,
                    isTitleUserEdited = isTitleUserEdited,
                    isStarred = isStarred,
                    description = desc,
                    authorName = author,
                    saveOfflineCopy = saveOffline
                ) {
                    showManualAdd = false
                    manualAddInitialInput = ""
                    Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showFilterSortSheet) {
        FilterSortSheet(
            filter = filter,
            compactCards = compactCards,
            onSelectSortOrder = { viewModel.setSortOrder(it) },
            onSelectType = { viewModel.setTypeFilter(it) },
            onSelectSmartFilter = { viewModel.setSmartFilter(it) },
            onToggleStarredOnly = { viewModel.setStarredOnly(it) },
            onToggleCompactCards = onToggleCompactCards,
            onResetFilters = { viewModel.resetFilters() },
            onDismiss = { showFilterSortSheet = false }
        )
    }

    if (showDomainsSheet) {
        DomainsSheet(
            domains = domainsWithCount,
            activeDomain = filter.domainFilter,
            onSelectDomain = { domain -> viewModel.setDomainFilter(domain) },
            onDismiss = { showDomainsSheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            currentLanguage = currentLanguage,
            currentAppearance = currentAppearance,
            compactCards = compactCards,
            missingMetadataCount = counts.missingMetadataCount,
            gentleRemembranceEnabled = gentleRemembranceEnabled,
            adhanGentleRemembranceEnabled = adhanGentleRemembranceEnabled,
            appUpdates = appUpdates,
            onToggleCompactCards = onToggleCompactCards,
            onToggleGentleRemembrance = onToggleGentleRemembrance,
            onSelectLanguage = onSelectLanguage,
            onSelectAppearance = onSelectAppearance,
            onOpenBackup = { showBackupSheet = true },
            onOpenTagManager = { showTagManagerSheet = true },
            onRefreshMissingMetadata = { startBatchMetadataRefresh() },
            onOpenRepo = onOpenRepo,
            onDismiss = { showSettingsSheet = false }
        )
    }

    AppUpdateDialogs(appUpdates = appUpdates)

    if (showBackupSheet) {
        val dateStamp = remember {
            SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        }
        BackupSheet(
            onDismiss = { showBackupSheet = false },
            onExportJson = { exportJsonLauncher.launch("sahl-bookmarks-$dateStamp.json") },
            onImportJson = { importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
            onExportHtml = { exportHtmlLauncher.launch("sahl-bookmarks-$dateStamp.html") },
            onImportHtml = { importHtmlLauncher.launch(arrayOf("text/html", "application/xhtml+xml", "*/*")) },
            onExportMarkdown = { exportMarkdownLauncher.launch("sahl-bookmarks-$dateStamp.md") }
        )
    }

    if (showTagManagerSheet) {
        TagManagerSheet(
            tagsWithCount = tagsWithCount,
            onDismiss = { showTagManagerSheet = false },
            onCreateTag = { name -> viewModel.createTag(name) },
            onRenameTag = { id, newName ->
                viewModel.renameTag(id, newName) { ok ->
                    if (ok) showMessage(tagRenamedMsg)
                }
            },
            onMergeTags = { sourceId, targetId ->
                viewModel.mergeTags(sourceId, targetId) { ok ->
                    if (ok) showMessage(tagMergedMsg)
                }
            },
            onDeleteTag = { id ->
                viewModel.deleteTag(id) {
                    showMessage(tagDeletedMsg)
                }
            }
        )
    }

    if (showBulkTagSheet && activeSelectedIds.isNotEmpty()) {
        val ids = activeSelectedIds.toList()
        BulkTagSheet(
            selectedCount = ids.size,
            availableTags = allTags,
            onDismiss = { showBulkTagSheet = false },
            onAddTags = { names ->
                viewModel.bulkAddTags(ids, names) {
                    exitSelectionMode()
                    showMessage(context.getString(R.string.bulk_tags_updated_snackbar, ids.size))
                }
            },
            onRemoveTags = { tagIds ->
                viewModel.bulkRemoveTags(ids, tagIds) {
                    exitSelectionMode()
                    showMessage(context.getString(R.string.bulk_tags_updated_snackbar, ids.size))
                }
            }
        )
    }

    if (readingEntry != null) {
        ReaderSheet(
            entry = readingEntry,
            onDismiss = { readingItemId = null },
            onEdit = {
                val targetId = readingEntry.item.id
                readingItemId = null
                editingItemId = targetId
            },
            onToggleStar = { viewModel.toggleStar(readingEntry.item) },
            onToggleRead = { viewModel.setRead(readingEntry.item.id, !readingEntry.item.isRead) },
            onOpenUrl = { url ->
                viewModel.recordOpen(readingEntry.item.id)
                openUrlInBrowser(context, url)
            },
            onCopy = { text -> copyTextToClipboard(context, readingEntry.item.title, text) },
            onShare = { text -> shareText(readingEntry.item.title, text) },
            onFetchOfflineCopy = { onDone ->
                viewModel.saveOfflineCopy(readingEntry.item.id) { ok ->
                    onDone(ok)
                    Toast.makeText(
                        context,
                        if (ok) offlineSavedMsg else offlineSaveFailedMsg,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    if (editingEntry != null) {
        ItemDetailSheet(
            entry = editingEntry,
            availableTags = allTags,
            onDismiss = { editingItemId = null },
            onSave = { newTitle, newNote, tagNames ->
                viewModel.updateItemDetails(
                    existing = editingEntry.item,
                    newTitle = newTitle,
                    newNote = newNote,
                    tagNames = tagNames
                ) {
                    editingItemId = null
                    Toast.makeText(context, updatedMsg, Toast.LENGTH_SHORT).show()
                }
            },
            onRefreshTitle = { onResult ->
                viewModel.refreshMetadata(editingEntry.item.id) { fetched ->
                    onResult(fetched)
                    Toast.makeText(
                        context,
                        if (!fetched.isNullOrBlank()) titleRefreshedMsg else titleRefreshFailedMsg,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onOpenUrl = { url ->
                viewModel.recordOpen(editingEntry.item.id)
                openUrlInBrowser(context, url)
            },
            onOpenReader = {
                readingItemId = editingEntry.item.id
                viewModel.recordOpen(editingEntry.item.id)
            },
            onSaveOfflineCopy = { onDone ->
                viewModel.saveOfflineCopy(editingEntry.item.id) { ok ->
                    onDone(ok)
                    Toast.makeText(
                        context,
                        if (ok) offlineSavedMsg else offlineSaveFailedMsg,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onClearOfflineCopy = {
                viewModel.clearOfflineCopy(editingEntry.item.id) {
                    Toast.makeText(context, offlineRemovedMsg, Toast.LENGTH_SHORT).show()
                }
            },
            onFilterDomain = { domain -> viewModel.setDomainFilter(domain) },
            onCopy = { text -> copyTextToClipboard(context, editingEntry.item.title, text) },
            onShare = { text -> shareText(editingEntry.item.title, text) },
            onToggleStar = { viewModel.toggleStar(editingEntry.item) },
            onToggleRead = { viewModel.setRead(editingEntry.item.id, !editingEntry.item.isRead) },
            onToggleArchive = { archiveWithUndo(editingEntry) },
            onDelete = {
                viewModel.deleteItem(editingEntry.item.id)
                showMessage(deletedMsg)
            }
        )
    }
}

@Composable
private fun ClipboardSuggestionBanner(
    parsed: ParsedCapture,
    onQuickSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldChip,
        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentPaste,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.clipboard_banner_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent
                )
                Text(
                    text = parsed.domain ?: parsed.cleanUrl.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = EmeraldSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(onClick = onQuickSave)
            ) {
                Text(
                    text = stringResource(R.string.save),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.close),
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ActiveFilterPill(
    label: String,
    tint: Color,
    onClear: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClear)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.close),
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
private fun SahlBookmarksDrawerContent(
    filter: FilterState,
    counts: BookmarkCounts,
    tagsCount: Int,
    domainsCount: Int,
    onClose: () -> Unit,
    onSelectInbox: () -> Unit,
    onSelectArchive: () -> Unit,
    onSelectStarred: () -> Unit,
    onSelectSmartFilter: (SmartFilter) -> Unit,
    onSelectType: (ItemType) -> Unit,
    onBrowseDomains: () -> Unit,
    onManageTags: () -> Unit,
    onRefreshMissingMetadata: () -> Unit,
    onBackupRestore: () -> Unit,
    onSettings: () -> Unit,
    onCheckUpdates: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = EmeraldBackground,
        drawerContentColor = TextPrimary,
        modifier = Modifier
            .width(304.dp)
            .fillMaxHeight()
    ) {
        Surface(
            color = TopBarEmerald,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.drawer_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = TextSecondary
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.drawer_section_views),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )

            DrawerNavRow(
                icon = Icons.Rounded.Inbox,
                label = stringResource(R.string.inbox),
                count = counts.inboxCount,
                selected = !filter.isArchived && !filter.starredOnly && filter.type == null && filter.smartFilter == SmartFilter.NONE && filter.domainFilter == null,
                onClick = onSelectInbox
            )
            DrawerNavRow(
                icon = Icons.Rounded.MarkEmailUnread,
                label = stringResource(R.string.smart_filter_unread),
                count = counts.unreadCount,
                iconTint = EmeraldSecondary,
                selected = filter.smartFilter == SmartFilter.UNREAD,
                onClick = { onSelectSmartFilter(SmartFilter.UNREAD) }
            )
            DrawerNavRow(
                icon = Icons.Rounded.Star,
                label = stringResource(R.string.starred_view),
                count = counts.starredCount,
                iconTint = GoldAccent,
                selected = filter.starredOnly,
                onClick = onSelectStarred
            )
            DrawerNavRow(
                icon = Icons.Rounded.BookmarkAdded,
                label = stringResource(R.string.smart_filter_offline),
                count = counts.offlineCount,
                iconTint = LinkAccent,
                selected = filter.smartFilter == SmartFilter.OFFLINE_SAVED,
                onClick = { onSelectSmartFilter(SmartFilter.OFFLINE_SAVED) }
            )
            DrawerNavRow(
                icon = Icons.Rounded.EditNote,
                label = stringResource(R.string.smart_filter_notes),
                count = counts.withNotesCount,
                iconTint = GoldAccent,
                selected = filter.smartFilter == SmartFilter.HAS_NOTES,
                onClick = { onSelectSmartFilter(SmartFilter.HAS_NOTES) }
            )
            DrawerNavRow(
                icon = Icons.Rounded.LabelOff,
                label = stringResource(R.string.smart_filter_untagged),
                count = counts.untaggedCount,
                iconTint = TextSecondary,
                selected = filter.smartFilter == SmartFilter.UNTAGGED,
                onClick = { onSelectSmartFilter(SmartFilter.UNTAGGED) }
            )
            DrawerNavRow(
                icon = Icons.Rounded.Archive,
                label = stringResource(R.string.archive),
                count = counts.archiveCount,
                selected = filter.isArchived && !filter.starredOnly && filter.type == null && filter.smartFilter == SmartFilter.NONE,
                onClick = onSelectArchive
            )

            HorizontalDivider(
                color = EmeraldOutline.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            )

            DrawerNavRow(
                icon = Icons.Rounded.PlayCircle,
                label = stringResource(R.string.filter_youtube),
                count = counts.youtubeCount,
                iconTint = YouTubeAccent,
                selected = !filter.isArchived && !filter.starredOnly && filter.type == ItemType.YOUTUBE,
                onClick = { onSelectType(ItemType.YOUTUBE) }
            )
            DrawerNavRow(
                icon = Icons.Rounded.Link,
                label = stringResource(R.string.filter_links),
                count = counts.linksCount,
                iconTint = LinkAccent,
                selected = !filter.isArchived && !filter.starredOnly && filter.type == ItemType.LINK,
                onClick = { onSelectType(ItemType.LINK) }
            )
            DrawerNavRow(
                icon = Icons.AutoMirrored.Rounded.Notes,
                label = stringResource(R.string.filter_snippets),
                count = counts.snippetsCount,
                iconTint = GoldAccent,
                selected = !filter.isArchived && !filter.starredOnly && filter.type == ItemType.SNIPPET,
                onClick = { onSelectType(ItemType.SNIPPET) }
            )

            HorizontalDivider(
                color = EmeraldOutline.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
            )

            Text(
                text = stringResource(R.string.drawer_section_tools),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )

            DrawerNavRow(
                icon = Icons.Rounded.Public,
                label = stringResource(R.string.browse_by_domain),
                count = domainsCount,
                selected = !filter.domainFilter.isNullOrBlank(),
                onClick = onBrowseDomains
            )
            DrawerNavRow(
                icon = Icons.AutoMirrored.Rounded.Label,
                label = stringResource(R.string.manage_tags),
                count = tagsCount,
                selected = false,
                onClick = onManageTags
            )
            if (counts.missingMetadataCount > 0) {
                DrawerNavRow(
                    icon = Icons.Rounded.Refresh,
                    label = stringResource(R.string.fetch_missing_metadata),
                    count = counts.missingMetadataCount,
                    iconTint = GoldAccent,
                    selected = false,
                    onClick = onRefreshMissingMetadata
                )
            }
            DrawerNavRow(
                icon = Icons.Rounded.ImportExport,
                label = stringResource(R.string.backup_and_restore),
                selected = false,
                onClick = onBackupRestore
            )
            DrawerNavRow(
                icon = Icons.Rounded.Settings,
                label = stringResource(R.string.settings_title),
                selected = false,
                onClick = onSettings
            )
            DrawerNavRow(
                icon = Icons.Rounded.SystemUpdate,
                label = stringResource(R.string.update_check),
                iconTint = EmeraldSecondary,
                selected = false,
                onClick = onCheckUpdates
            )
        }
    }
}

@Composable
private fun DrawerNavRow(
    icon: ImageVector,
    label: String,
    count: Int? = null,
    iconTint: Color = TextSecondary,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) EmeraldChip else Color.Transparent
    val border = if (selected) BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)) else null
    val resolvedIconTint = if (selected) EmeraldSecondary else iconTint
    val resolvedTextColor = if (selected) EmeraldSecondary else TextPrimary

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = resolvedIconTint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = resolvedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (count != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) EmeraldSecondary.copy(alpha = 0.18f) else EmeraldChip
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) EmeraldSecondary else TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DashedManageTagsChip(
    label: String,
    onClick: () -> Unit
) {
    val strokeColor = EmeraldSecondary.copy(alpha = 0.65f)
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(EmeraldSurface.copy(alpha = 0.65f))
            .drawBehind {
                drawRoundRect(
                    color = strokeColor,
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = EmeraldSecondary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldSecondary
            )
        }
    }
}

@Composable
private fun BulkSelectionBottomBar(
    isArchivedView: Boolean,
    allStarred: Boolean,
    allRead: Boolean,
    onToggleStar: () -> Unit,
    onToggleRead: () -> Unit,
    onToggleArchive: () -> Unit,
    onManageTags: () -> Unit,
    onShareSelected: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = TopBarEmerald,
        border = BorderStroke(1.dp, EmeraldOutline),
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BulkBarAction(
                icon = if (isArchivedView) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                label = stringResource(
                    if (isArchivedView) R.string.unarchive_action else R.string.archive_action
                ),
                tint = TextPrimary,
                onClick = onToggleArchive
            )
            BulkBarAction(
                icon = if (allRead) Icons.Rounded.MarkEmailUnread else Icons.Rounded.CheckCircle,
                label = stringResource(if (allRead) R.string.mark_unread else R.string.mark_read),
                tint = LinkAccent,
                onClick = onToggleRead
            )
            BulkBarAction(
                icon = if (allStarred) Icons.Rounded.StarBorder else Icons.Rounded.Star,
                label = stringResource(if (allStarred) R.string.unstar else R.string.star),
                tint = GoldAccent,
                onClick = onToggleStar
            )
            BulkBarAction(
                icon = Icons.AutoMirrored.Rounded.Label,
                label = stringResource(R.string.bulk_tags),
                tint = EmeraldSecondary,
                onClick = onManageTags
            )
            BulkBarAction(
                icon = Icons.Rounded.Share,
                label = stringResource(R.string.share_item),
                tint = TextPrimary,
                onClick = onShareSelected
            )
            BulkBarAction(
                icon = Icons.Rounded.DeleteOutline,
                label = stringResource(R.string.delete),
                tint = DangerRed,
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun BulkBarAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InboxArchiveToggle(
    isArchived: Boolean,
    inboxCount: Int,
    archiveCount: Int,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardEmerald,
        border = BorderStroke(1.dp, EmeraldOutline),
        modifier = modifier
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(3.dp)) {
            ToggleSegment(
                selected = !isArchived,
                icon = Icons.Rounded.Inbox,
                label = stringResource(R.string.inbox),
                count = inboxCount,
                onClick = { onSelect(false) },
                modifier = Modifier.weight(1f)
            )
            ToggleSegment(
                selected = isArchived,
                icon = Icons.Rounded.Archive,
                label = stringResource(R.string.archive),
                count = archiveCount,
                onClick = { onSelect(true) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ToggleSegment(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = if (selected) EmeraldSecondary else Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = CircleShape,
                color = if (selected) Color.White.copy(alpha = 0.2f) else EmeraldChip
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Color.White else TextSecondary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyBookmarksState(
    isArchived: Boolean,
    hasActiveFilter: Boolean,
    showGentleRemembrance: Boolean,
    modifier: Modifier = Modifier
) {
    val (title, subtitle) = when {
        hasActiveFilter -> stringResource(R.string.empty_search_title) to
            stringResource(R.string.empty_search_subtitle)
        isArchived -> stringResource(R.string.empty_archive_title) to
            stringResource(R.string.empty_archive_subtitle)
        else -> stringResource(R.string.empty_inbox_title) to
            stringResource(R.string.empty_inbox_subtitle)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.BookmarkBorder,
            contentDescription = null,
            tint = EmeraldSecondary.copy(alpha = 0.7f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        if (showGentleRemembrance) {
            Spacer(modifier = Modifier.height(22.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldSurfaceElevated.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.2f))
            ) {
                Text(
                    text = stringResource(R.string.gentle_remembrance_dua),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldAccent.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }
        }
    }
}

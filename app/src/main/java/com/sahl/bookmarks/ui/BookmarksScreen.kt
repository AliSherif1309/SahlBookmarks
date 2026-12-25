package com.sahl.bookmarks.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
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
import com.sahl.bookmarks.data.SortOrder
import com.sahl.bookmarks.ui.components.BookmarkCard
import com.sahl.bookmarks.ui.components.copyTextToClipboard
import com.sahl.bookmarks.ui.components.openUrlInBrowser
import com.sahl.bookmarks.ui.components.sahlTextFieldColors
import com.sahl.bookmarks.ui.sheets.AppUpdateDialogs
import com.sahl.bookmarks.ui.sheets.BackupSheet
import com.sahl.bookmarks.ui.sheets.BulkTagSheet
import com.sahl.bookmarks.ui.sheets.FilterSortSheet
import com.sahl.bookmarks.ui.sheets.ItemDetailSheet
import com.sahl.bookmarks.ui.sheets.ManualAddSheet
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookmarksScreen(
    viewModel: BookmarksViewModel,
    appUpdates: AppUpdates,
    currentLanguage: AppLanguage,
    currentAppearance: AppAppearance,
    gentleRemembranceEnabled: Boolean = true,
    adhanGentleRemembranceEnabled: Boolean = true,
    onToggleGentleRemembrance: (Boolean) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectAppearance: (AppAppearance) -> Unit,
    onOpenRepo: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val filter by viewModel.filterState.collectAsStateWithLifecycle()
    val counts by viewModel.counts.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val allTags by viewModel.allTags.collectAsStateWithLifecycle()
    val tagsWithCount by viewModel.tagsWithCount.collectAsStateWithLifecycle()

    var showManualAdd by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var showTagManagerSheet by remember { mutableStateOf(false) }
    var showBulkTagSheet by remember { mutableStateOf(false) }
    var showFilterSortSheet by remember { mutableStateOf(false) }
    var editingItemId by remember { mutableStateOf<Long?>(null) }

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

    val hasActiveFilterOrSort = filter.sortOrder != SortOrder.NEWEST ||
        filter.starredOnly ||
        filter.type != null ||
        filter.tagId != null

    val undoLabel = stringResource(R.string.undo)
    val archivedMsg = stringResource(R.string.archived_snackbar)
    val unarchivedMsg = stringResource(R.string.unarchived_snackbar)
    val deletedMsg = stringResource(R.string.deleted_snackbar)
    val savedMsg = stringResource(R.string.saved_toast)
    val updatedMsg = stringResource(R.string.updated_toast)
    val titleRefreshedMsg = stringResource(R.string.title_refreshed_toast)
    val titleRefreshFailedMsg = stringResource(R.string.title_refresh_failed_toast)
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

    // SAF launchers for JSON & Netscape HTML export/import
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
                    if (ok) {
                        showMessage(context.getString(R.string.export_success_snackbar, count))
                    } else {
                        showMessage(backupErrorMsg)
                    }
                }
            }.onFailure {
                showMessage(backupErrorMsg)
            }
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
                }.onFailure {
                    showMessage(backupErrorMsg)
                }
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
                    if (ok) {
                        showMessage(context.getString(R.string.export_success_snackbar, count))
                    } else {
                        showMessage(backupErrorMsg)
                    }
                }
            }.onFailure {
                showMessage(backupErrorMsg)
            }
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
                }.onFailure {
                    showMessage(backupErrorMsg)
                }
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

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Black.copy(alpha = 0.55f),
        drawerContent = {
            SahlBookmarksDrawerContent(
                filter = filter,
                counts = counts,
                tagsCount = allTags.size,
                onClose = { scope.launch { drawerState.close() } },
                onSelectInbox = {
                    viewModel.applyDrawerFilter(isArchived = false, type = null, starredOnly = false)
                    scope.launch { drawerState.close() }
                },
                onSelectArchive = {
                    viewModel.applyDrawerFilter(isArchived = true, type = null, starredOnly = false)
                    scope.launch { drawerState.close() }
                },
                onSelectStarred = {
                    viewModel.applyDrawerFilter(isArchived = false, type = null, starredOnly = true)
                    scope.launch { drawerState.close() }
                },
                onSelectType = { type ->
                    viewModel.applyDrawerFilter(isArchived = false, type = type, starredOnly = false)
                    scope.launch { drawerState.close() }
                },
                onManageTags = {
                    scope.launch { drawerState.close() }
                    showTagManagerSheet = true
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
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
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
                        onClick = { showManualAdd = true },
                        containerColor = EmeraldSecondary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp)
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
                // Top App Bar with classic Sahl surface
                Surface(
                    color = TopBarEmerald,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.statusBarsPadding()) {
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

                Spacer(modifier = Modifier.height(12.dp))

                // 1) Search input + single Filter & Sort bottom-sheet button (gold indicator dot when active)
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
                                if (hasActiveFilterOrSort) EmeraldSecondary else EmeraldOutline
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
                                    tint = if (hasActiveFilterOrSort) EmeraldSecondary else TextSecondary
                                )
                            }
                        }
                        if (hasActiveFilterOrSort) {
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

                // 3) Underline category tabs (All / YouTube / Links / Snippets) with emerald bottom indicator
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

                // 4) Single horizontal tag strip: All tags -> dynamic #tags -> dashed + Manage tags at the end
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        val allSelected = filter.tagId == null
                        FilterChip(
                            selected = allSelected,
                            onClick = { if (!allSelected) viewModel.setTagFilter(filter.tagId) },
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
                        val selected = filter.tagId == tag.id
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setTagFilter(tag.id) },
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

                // Items list or empty state
                if (items.isEmpty()) {
                    val hasActiveFilter = filter.query.isNotBlank() ||
                        filter.type != null ||
                        filter.tagId != null ||
                        filter.starredOnly
                    EmptyBookmarksState(
                        isArchived = filter.isArchived,
                        hasActiveFilter = hasActiveFilter,
                        showGentleRemembrance = gentleRemembranceEnabled && adhanGentleRemembranceEnabled,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(items, key = { it.item.id }) { entry ->
                            val copyText = entry.item.cleanUrl ?: entry.item.url ?: entry.item.snippetText.orEmpty()
                            val itemSelected = entry.item.id in activeSelectedIds
                            BookmarkCard(
                                entry = entry,
                                isSelectionMode = isSelectionMode,
                                isSelected = itemSelected,
                                onClick = {
                                    if (isSelectionMode) {
                                        toggleSelect(entry.item.id)
                                    } else {
                                        editingItemId = entry.item.id
                                    }
                                },
                                onLongClick = {
                                    if (!isSelectionMode) {
                                        isSelectionMode = true
                                        selectedIds = setOf(entry.item.id)
                                    } else {
                                        toggleSelect(entry.item.id)
                                    }
                                },
                                onToggleStar = { viewModel.toggleStar(entry.item) },
                                onOpenUrl = if (entry.item.type != ItemType.SNIPPET) {
                                    { url -> openUrlInBrowser(context, url) }
                                } else null,
                                onCopy = {
                                    if (copyText.isNotBlank()) {
                                        copyTextToClipboard(context, entry.item.title, copyText)
                                    }
                                },
                                onToggleArchive = { archiveWithUndo(entry) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showManualAdd) {
        ManualAddSheet(
            availableTags = allTags,
            onFindDuplicate = { cleanUrl, snippet -> viewModel.findDuplicate(cleanUrl, snippet) },
            onDismiss = { showManualAdd = false },
            onSave = { type, title, url, cleanUrl, domain, snippetText, note, tagNames, isTitleUserEdited ->
                viewModel.saveNewItem(
                    type = type,
                    title = title,
                    url = url,
                    cleanUrl = cleanUrl,
                    domain = domain,
                    snippetText = snippetText,
                    note = note,
                    tagNames = tagNames,
                    isTitleUserEdited = isTitleUserEdited
                ) {
                    showManualAdd = false
                    Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showFilterSortSheet) {
        FilterSortSheet(
            filter = filter,
            onSelectSortOrder = { viewModel.setSortOrder(it) },
            onSelectType = { viewModel.setTypeFilter(it) },
            onToggleStarredOnly = { viewModel.setStarredOnly(it) },
            onResetFilters = { viewModel.resetFilters() },
            onDismiss = { showFilterSortSheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            currentLanguage = currentLanguage,
            currentAppearance = currentAppearance,
            gentleRemembranceEnabled = gentleRemembranceEnabled,
            adhanGentleRemembranceEnabled = adhanGentleRemembranceEnabled,
            appUpdates = appUpdates,
            onToggleGentleRemembrance = onToggleGentleRemembrance,
            onSelectLanguage = onSelectLanguage,
            onSelectAppearance = onSelectAppearance,
            onOpenBackup = { showBackupSheet = true },
            onOpenTagManager = { showTagManagerSheet = true },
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
            onImportHtml = { importHtmlLauncher.launch(arrayOf("text/html", "application/xhtml+xml", "*/*")) }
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
            onOpenUrl = { url -> openUrlInBrowser(context, url) },
            onCopy = { text -> copyTextToClipboard(context, editingEntry.item.title, text) },
            onShare = { text ->
                if (text.isNotBlank()) {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, editingEntry.item.title)
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.share_item)))
                    }
                }
            },
            onToggleStar = { viewModel.toggleStar(editingEntry.item) },
            onToggleArchive = { archiveWithUndo(editingEntry) },
            onDelete = {
                viewModel.deleteItem(editingEntry.item.id)
                showMessage(deletedMsg)
            }
        )
    }
}

@Composable
private fun SahlBookmarksDrawerContent(
    filter: FilterState,
    counts: BookmarkCounts,
    tagsCount: Int,
    onClose: () -> Unit,
    onSelectInbox: () -> Unit,
    onSelectArchive: () -> Unit,
    onSelectStarred: () -> Unit,
    onSelectType: (ItemType) -> Unit,
    onManageTags: () -> Unit,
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
        // Sahl Tasks-style emerald header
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
                selected = !filter.isArchived && !filter.starredOnly && filter.type == null,
                onClick = onSelectInbox
            )
            DrawerNavRow(
                icon = Icons.Rounded.Archive,
                label = stringResource(R.string.archive),
                count = counts.archiveCount,
                selected = filter.isArchived && !filter.starredOnly && filter.type == null,
                onClick = onSelectArchive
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
                icon = Icons.AutoMirrored.Rounded.Label,
                label = stringResource(R.string.manage_tags),
                count = tagsCount,
                selected = false,
                onClick = onManageTags
            )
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
                .padding(horizontal = 14.dp, vertical = 11.dp),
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
    onToggleStar: () -> Unit,
    onToggleArchive: () -> Unit,
    onManageTags: () -> Unit,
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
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
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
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

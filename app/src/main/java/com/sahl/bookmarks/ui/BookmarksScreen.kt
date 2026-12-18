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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahl.bookmarks.AppUpdates
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.AppAppearance
import com.sahl.bookmarks.data.AppLanguage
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
import com.sahl.bookmarks.ui.sheets.ItemDetailSheet
import com.sahl.bookmarks.ui.sheets.ManualAddSheet
import com.sahl.bookmarks.ui.sheets.SettingsSheet
import com.sahl.bookmarks.ui.sheets.TagManagerSheet
import com.sahl.bookmarks.ui.theme.DangerRed
import com.sahl.bookmarks.ui.theme.EmeraldBackground
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary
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
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectAppearance: (AppAppearance) -> Unit,
    onOpenRepo: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val filter by viewModel.filterState.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val allTags by viewModel.allTags.collectAsStateWithLifecycle()
    val tagsWithCount by viewModel.tagsWithCount.collectAsStateWithLifecycle()

    var showManualAdd by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var showTagManagerSheet by remember { mutableStateOf(false) }
    var showBulkTagSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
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

    BackHandler(enabled = isSelectionMode) {
        exitSelectionMode()
    }

    val editingEntry = remember(editingItemId, items) {
        editingItemId?.let { id -> items.firstOrNull { it.item.id == id } }
    }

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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = EmeraldSurfaceElevated,
                    contentColor = TextPrimary,
                    actionColor = GoldAccent
                )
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
                .statusBarsPadding()
        ) {
            if (isSelectionMode) {
                // Contextual selection top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { exitSelectionMode() }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = GoldAccent
                            )
                        }
                        Text(
                            text = stringResource(R.string.selected_count, activeSelectedIds.size),
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldAccent
                        )
                    }

                    val allSelected = visibleIds.isNotEmpty() && activeSelectedIds.size == visibleIds.size
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldSurface,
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
                                tint = GoldAccent,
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
                // Clean Sahl family top bar: concise unclipped title + Select + Settings + Add
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.topbar_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (items.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldSurface,
                            border = BorderStroke(1.dp, EmeraldOutline),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { isSelectionMode = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Checklist,
                                    contentDescription = stringResource(R.string.select_items),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldSurface,
                        border = BorderStroke(1.dp, EmeraldOutline),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showSettingsSheet = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.settings_title),
                                tint = GoldAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldAccent,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showManualAdd = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.add_bookmark),
                                tint = EmeraldBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Dedicated Inbox / Archive segmented switcher row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InboxArchiveToggle(
                        isArchived = filter.isArchived,
                        onSelect = { viewModel.setArchivedView(it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Instant search bar + Sort menu button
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
                            tint = GoldAccent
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
                            if (filter.sortOrder != SortOrder.NEWEST) GoldAccent else EmeraldOutline
                        ),
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showSortMenu = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = stringResource(R.string.sort_label),
                                tint = GoldAccent
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        modifier = Modifier.background(EmeraldSurfaceElevated)
                    ) {
                        val sortOptions = listOf(
                            SortOrder.NEWEST to R.string.sort_newest,
                            SortOrder.OLDEST to R.string.sort_oldest,
                            SortOrder.TITLE to R.string.sort_title,
                            SortOrder.DOMAIN to R.string.sort_domain
                        )
                        sortOptions.forEach { (order, labelRes) ->
                            val selected = filter.sortOrder == order
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(labelRes),
                                        color = if (selected) GoldAccent else TextPrimary
                                    )
                                },
                                trailingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                onClick = {
                                    viewModel.setSortOrder(order)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Type filter tabs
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
                contentColor = GoldAccent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = GoldAccent,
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
                                color = if (selected) GoldAccent else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            // Horizontal tag filter chips + Manage Tags button
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AssistChip(
                        onClick = { showTagManagerSheet = true },
                        label = { Text(stringResource(R.string.manage_tags)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Label,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = EmeraldSurface,
                            labelColor = GoldAccent
                        ),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                    )
                }

                if (allTags.isNotEmpty()) {
                    item {
                        val allSelected = filter.tagId == null
                        FilterChip(
                            selected = allSelected,
                            onClick = { if (!allSelected) viewModel.setTagFilter(filter.tagId) },
                            label = { Text(stringResource(R.string.all_tags)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = EmeraldChip,
                                labelColor = TextSecondary,
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor = EmeraldBackground
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = allSelected,
                                borderColor = EmeraldOutline,
                                selectedBorderColor = GoldAccent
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
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor = EmeraldBackground
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = EmeraldOutline,
                                selectedBorderColor = GoldAccent
                            )
                        )
                    }
                }
            }

            // Items list or empty state
            if (items.isEmpty()) {
                val hasActiveFilter = filter.query.isNotBlank() ||
                    filter.type != null ||
                    filter.tagId != null
                EmptyBookmarksState(
                    isArchived = filter.isArchived,
                    hasActiveFilter = hasActiveFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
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

    if (showSettingsSheet) {
        SettingsSheet(
            currentLanguage = currentLanguage,
            currentAppearance = currentAppearance,
            appUpdates = appUpdates,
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
private fun BulkSelectionBottomBar(
    isArchivedView: Boolean,
    allStarred: Boolean,
    onToggleStar: () -> Unit,
    onToggleArchive: () -> Unit,
    onManageTags: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = EmeraldSurface,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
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
                icon = if (allStarred) Icons.Rounded.StarBorder else Icons.Rounded.Star,
                label = stringResource(if (allStarred) R.string.unstar else R.string.star),
                tint = GoldAccent,
                onClick = onToggleStar
            )
            BulkBarAction(
                icon = if (isArchivedView) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                label = stringResource(
                    if (isArchivedView) R.string.unarchive_action else R.string.archive_action
                ),
                tint = TextPrimary,
                onClick = onToggleArchive
            )
            BulkBarAction(
                icon = Icons.AutoMirrored.Rounded.Label,
                label = stringResource(R.string.bulk_tags),
                tint = GoldAccent,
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
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = EmeraldSurface,
        border = BorderStroke(1.dp, EmeraldOutline),
        modifier = modifier
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(3.dp)) {
            ToggleSegment(
                selected = !isArchived,
                icon = Icons.Rounded.Inbox,
                label = stringResource(R.string.inbox),
                onClick = { onSelect(false) },
                modifier = Modifier.weight(1f)
            )
            ToggleSegment(
                selected = isArchived,
                icon = Icons.Rounded.Archive,
                label = stringResource(R.string.archive),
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) GoldAccent else Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) EmeraldBackground else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) EmeraldBackground else TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyBookmarksState(
    isArchived: Boolean,
    hasActiveFilter: Boolean,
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
            tint = GoldAccent.copy(alpha = 0.65f),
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
    }
}

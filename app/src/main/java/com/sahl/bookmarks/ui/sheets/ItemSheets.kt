package com.sahl.bookmarks.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.Tag
import com.sahl.bookmarks.ui.components.TagPickerSection
import com.sahl.bookmarks.ui.components.TypeBadge
import com.sahl.bookmarks.ui.components.readClipboardText
import com.sahl.bookmarks.ui.components.sahlTextFieldColors
import com.sahl.bookmarks.ui.theme.DangerRed
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSecondary
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary
import com.sahl.bookmarks.util.MetadataFetcher
import com.sahl.bookmarks.util.ParsedCapture
import com.sahl.bookmarks.util.ShareFormatter
import com.sahl.bookmarks.util.TagSuggester
import com.sahl.bookmarks.util.TimeFormatter
import com.sahl.bookmarks.util.UrlCleaner

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ManualAddSheet(
    availableTags: List<Tag>,
    initialInput: String = "",
    onFindDuplicate: suspend (cleanUrl: String?, snippetText: String?) -> SavedItem? = { _, _ -> null },
    onMergeDuplicate: ((existingId: Long, note: String, tagNames: List<String>, isStarred: Boolean) -> Unit)? = null,
    onSaveMultipleUrls: ((urls: List<String>, tagNames: List<String>, note: String, isStarred: Boolean) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (
        type: ItemType,
        title: String,
        url: String?,
        cleanUrl: String?,
        domain: String?,
        snippetText: String?,
        note: String,
        tagNames: List<String>,
        isTitleUserEdited: Boolean,
        isStarred: Boolean,
        description: String,
        authorName: String,
        saveOfflineCopy: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val starterTag = stringResource(R.string.starter_category_benefits)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rawInput by remember { mutableStateOf(initialInput) }
    var titleOverride by remember { mutableStateOf("") }
    var userEditedTitle by remember { mutableStateOf(false) }
    var fetchedDescription by remember { mutableStateOf("") }
    var fetchedAuthor by remember { mutableStateOf("") }
    var isFetchingPreview by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }
    var isStarred by remember { mutableStateOf(false) }
    var saveOfflineCopy by remember { mutableStateOf(false) }
    var showEmptyError by remember { mutableStateOf(false) }
    var duplicateItem by remember { mutableStateOf<SavedItem?>(null) }

    val multipleUrls = remember(rawInput) {
        if (rawInput.isBlank()) emptyList() else UrlCleaner.extractMultipleUrls(rawInput)
    }
    val isMultiUrlPaste = multipleUrls.size >= 2

    val parsed: ParsedCapture? = remember(rawInput) {
        if (rawInput.isBlank()) null else UrlCleaner.parseSharedInput(rawInput)
    }

    LaunchedEffect(parsed?.cleanUrl, parsed?.snippetText, isMultiUrlPaste) {
        if (parsed == null || isMultiUrlPaste) {
            duplicateItem = null
        } else {
            duplicateItem = onFindDuplicate(parsed.cleanUrl, parsed.snippetText)
        }
    }

    // Live metadata preview fetch when a single URL is entered
    LaunchedEffect(parsed?.cleanUrl, isMultiUrlPaste) {
        fetchedDescription = ""
        fetchedAuthor = ""
        val targetUrl = parsed?.cleanUrl
        if (parsed == null || isMultiUrlPaste || parsed.type == ItemType.SNIPPET || targetUrl.isNullOrBlank()) {
            isFetchingPreview = false
            return@LaunchedEffect
        }
        isFetchingPreview = true
        val meta = runCatching { MetadataFetcher.fetchMetadata(parsed.type, targetUrl) }.getOrNull()
        isFetchingPreview = false
        if (meta != null) {
            if (!userEditedTitle && !meta.title.isNullOrBlank()) {
                titleOverride = meta.title
            }
            fetchedDescription = meta.description.orEmpty()
            fetchedAuthor = meta.authorName.orEmpty()
        }
    }

    val displayedTitle = when {
        userEditedTitle -> titleOverride
        titleOverride.isNotBlank() -> titleOverride
        else -> parsed?.title.orEmpty()
    }

    val suggestedTags = remember(parsed, availableTags, selectedTags, starterTag) {
        if (parsed == null) emptyList()
        else TagSuggester.suggest(
            parsed = parsed,
            availableTags = availableTags,
            alreadySelected = selectedTags,
            starterBenefitsTag = starterTag
        )
    }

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
                .imePadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.new_item_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    if (parsed != null && !isMultiUrlPaste) {
                        TypeBadge(type = parsed.type)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = TextSecondary
                    )
                }
            }

            OutlinedTextField(
                value = rawInput,
                onValueChange = {
                    rawInput = it
                    showEmptyError = false
                    if (!userEditedTitle) {
                        titleOverride = UrlCleaner.parseSharedInput(it).title
                    }
                },
                label = { Text(stringResource(R.string.url_or_snippet_label)) },
                placeholder = {
                    Text(
                        text = stringResource(R.string.url_or_snippet_placeholder),
                        color = TextMuted
                    )
                },
                isError = showEmptyError,
                supportingText = if (showEmptyError) {
                    { Text(stringResource(R.string.empty_input_error), color = DangerRed) }
                } else null,
                minLines = 2,
                maxLines = 5,
                colors = sahlTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = {
                    val clip = readClipboardText(context)
                    if (clip.isNullOrBlank()) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.clipboard_empty_toast),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        rawInput = clip
                        showEmptyError = false
                        if (!userEditedTitle) {
                            titleOverride = UrlCleaner.parseSharedInput(clip).title
                        }
                    }
                },
                border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = null,
                    tint = EmeraldSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.paste_from_clipboard),
                    color = EmeraldSecondary
                )
            }

            // Multi-URL Bulk Import banner
            if (isMultiUrlPaste && onSaveMultipleUrls != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldChip,
                    border = BorderStroke(1.dp, EmeraldSecondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = EmeraldSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.multi_url_detected, multipleUrls.size),
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = stringResource(R.string.multi_url_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            if (!isMultiUrlPaste && parsed?.cleanUrl != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldSurfaceElevated,
                    border = BorderStroke(1.dp, EmeraldOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = stringResource(R.string.cleaned_url_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = parsed.cleanUrl,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (fetchedAuthor.isNotBlank() || fetchedDescription.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = listOfNotNull(
                                    fetchedAuthor.takeIf { it.isNotBlank() },
                                    fetchedDescription.takeIf { it.isNotBlank() }
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            duplicateItem?.let { existing ->
                DuplicateWarningBanner(
                    existing = existing,
                    onMerge = if (onMergeDuplicate != null) {
                        {
                            onMergeDuplicate(
                                existing.id,
                                note.trim(),
                                selectedTags.toList(),
                                isStarred
                            )
                        }
                    } else null
                )
            }

            if (!isMultiUrlPaste) {
                OutlinedTextField(
                    value = displayedTitle,
                    onValueChange = {
                        userEditedTitle = true
                        titleOverride = it
                    },
                    label = { Text(stringResource(R.string.title_label)) },
                    placeholder = { Text(stringResource(R.string.title_placeholder), color = TextMuted) },
                    trailingIcon = if (isFetchingPreview) {
                        {
                            CircularProgressIndicator(
                                color = EmeraldSecondary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    singleLine = true,
                    colors = sahlTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            TagPickerSection(
                availableTags = availableTags,
                selectedTagNames = selectedTags,
                onToggleTag = { name ->
                    selectedTags = toggleTagName(selectedTags, name)
                },
                onAddNewTag = { newName ->
                    selectedTags = addTagName(selectedTags, newName)
                }
            )

            if (suggestedTags.isNotEmpty()) {
                SuggestedTagsRow(
                    suggestions = suggestedTags,
                    onSelectSuggestion = { name ->
                        selectedTags = addTagName(selectedTags, name)
                    }
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.note_label)) },
                placeholder = { Text(stringResource(R.string.note_placeholder), color = TextMuted) },
                minLines = 2,
                maxLines = 4,
                colors = sahlTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Quick options row: Star & Save Offline Copy
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = isStarred,
                    onClick = { isStarred = !isStarred },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = if (isStarred) GoldAccent else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(stringResource(R.string.star)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = EmeraldSurfaceElevated,
                        labelColor = TextSecondary,
                        selectedContainerColor = GoldAccent.copy(alpha = 0.18f),
                        selectedLabelColor = GoldAccent
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isStarred,
                        borderColor = EmeraldOutline,
                        selectedBorderColor = GoldAccent
                    )
                )

                if (!isMultiUrlPaste && parsed?.type == ItemType.LINK) {
                    FilterChip(
                        selected = saveOfflineCopy,
                        onClick = { saveOfflineCopy = !saveOfflineCopy },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                tint = if (saveOfflineCopy) Color.White else EmeraldSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(stringResource(R.string.save_offline_copy)) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = EmeraldSurfaceElevated,
                            labelColor = TextSecondary,
                            selectedContainerColor = EmeraldSecondary,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = saveOfflineCopy,
                            borderColor = EmeraldOutline,
                            selectedBorderColor = EmeraldSecondary
                        )
                    )
                }
            }

            Button(
                onClick = {
                    if (isMultiUrlPaste && onSaveMultipleUrls != null) {
                        onSaveMultipleUrls(multipleUrls, selectedTags.toList(), note.trim(), isStarred)
                        return@Button
                    }
                    val result = parsed
                    if (result == null) {
                        showEmptyError = true
                        return@Button
                    }
                    val finalTitle = displayedTitle.trim().ifEmpty { result.title }
                    onSave(
                        result.type,
                        finalTitle,
                        result.rawUrl,
                        result.cleanUrl,
                        result.domain,
                        result.snippetText,
                        note.trim(),
                        selectedTags.toList(),
                        userEditedTitle,
                        isStarred,
                        fetchedDescription,
                        fetchedAuthor,
                        saveOfflineCopy
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSecondary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (isMultiUrlPaste && onSaveMultipleUrls != null) {
                        stringResource(R.string.save_all_links, multipleUrls.size)
                    } else {
                        stringResource(R.string.save)
                    },
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailSheet(
    entry: SavedItemWithTags,
    availableTags: List<Tag>,
    onDismiss: () -> Unit,
    onSave: (newTitle: String, newNote: String, tagNames: List<String>) -> Unit,
    onRefreshTitle: (onResult: (String?) -> Unit) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenReader: () -> Unit,
    onSaveOfflineCopy: (onDone: (Boolean) -> Unit) -> Unit,
    onClearOfflineCopy: () -> Unit,
    onFilterDomain: (String) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onToggleStar: () -> Unit,
    onToggleRead: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val item = entry.item
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(item.id) { mutableStateOf(item.title) }
    var note by remember(item.id) { mutableStateOf(item.note) }
    var selectedTags by remember(item.id, entry.tags) {
        mutableStateOf(entry.tags.map { it.name }.toSet())
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isSavingOffline by remember { mutableStateOf(false) }

    val primaryPayload = item.cleanUrl ?: item.url ?: item.snippetText.orEmpty()
    val canRefreshMetadata = item.type != ItemType.SNIPPET &&
        !(item.cleanUrl ?: item.url).isNullOrBlank()
    val hasOfflineCopy = !item.offlineContent.isNullOrBlank()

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
                .imePadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.edit_item_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    TypeBadge(type = item.type)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleRead) {
                        Icon(
                            imageVector = if (item.isRead) Icons.Rounded.CheckCircle else Icons.Rounded.MarkEmailUnread,
                            contentDescription = stringResource(if (item.isRead) R.string.mark_unread else R.string.mark_read),
                            tint = if (item.isRead) EmeraldSecondary else TextSecondary
                        )
                    }
                    IconButton(onClick = { onShare(ShareFormatter.format(entry)) }) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.share_item),
                            tint = TextSecondary
                        )
                    }
                    IconButton(onClick = onToggleStar) {
                        Icon(
                            imageVector = if (item.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = stringResource(
                                if (item.isStarred) R.string.unstar else R.string.star
                            ),
                            tint = if (item.isStarred) GoldAccent else TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = TextSecondary
                        )
                    }
                }
            }

            // Rich Metadata & Activity Info Box
            val infoParts = buildList {
                if (item.authorName.isNotBlank()) add(item.authorName)
                val createdRel = TimeFormatter.formatRelative(item.createdAt)
                if (createdRel.isNotEmpty()) add(createdRel)
                if (item.openCount > 0) add(stringResource(R.string.opened_count_label, item.openCount))
                if (item.readingTimeMinutes > 0) add(stringResource(R.string.reading_time_min, item.readingTimeMinutes))
            }
            if (infoParts.isNotEmpty() || !item.domain.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (infoParts.isNotEmpty()) {
                        Text(
                            text = infoParts.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (!item.domain.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldChip,
                            border = BorderStroke(1.dp, EmeraldOutline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onFilterDomain(item.domain)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = EmeraldSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = item.domain,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (primaryPayload.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSurfaceElevated,
                    border = BorderStroke(1.dp, EmeraldOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = stringResource(
                                if (item.type == ItemType.SNIPPET) R.string.snippet_label
                                else R.string.cleaned_url_label
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = primaryPayload,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = if (item.type == ItemType.SNIPPET) 5 else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val urlToOpen = item.cleanUrl ?: item.url
                if (!urlToOpen.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { onOpenUrl(urlToOpen) },
                        border = BorderStroke(1.dp, EmeraldSecondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = EmeraldSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.open_link), color = EmeraldSecondary)
                    }
                }

                OutlinedButton(
                    onClick = { if (primaryPayload.isNotBlank()) onCopy(primaryPayload) },
                    border = BorderStroke(1.dp, EmeraldOutline),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (item.type == ItemType.SNIPPET) R.string.copy_snippet
                            else R.string.copy_clean_url
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Offline Reader / Save Offline Copy row
            if (item.type == ItemType.SNIPPET || item.type == ItemType.LINK) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (item.type == ItemType.SNIPPET || hasOfflineCopy) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenReader()
                            },
                            border = BorderStroke(1.dp, EmeraldSecondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = EmeraldSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (item.type == ItemType.SNIPPET) R.string.open_reader
                                    else R.string.read_offline
                                ),
                                color = EmeraldSecondary
                            )
                        }
                        if (hasOfflineCopy) {
                            OutlinedButton(
                                onClick = onClearOfflineCopy,
                                border = BorderStroke(1.dp, EmeraldOutline),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.remove_offline_copy),
                                    color = TextSecondary
                                )
                            }
                        }
                    } else if (item.type == ItemType.LINK) {
                        OutlinedButton(
                            enabled = !isSavingOffline,
                            onClick = {
                                isSavingOffline = true
                                onSaveOfflineCopy { isSavingOffline = false }
                            },
                            border = BorderStroke(1.dp, EmeraldOutline),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isSavingOffline) {
                                CircularProgressIndicator(
                                    color = EmeraldSecondary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.saving_offline_copy), color = EmeraldSecondary)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = null,
                                    tint = EmeraldSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.save_offline_copy), color = EmeraldSecondary)
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.title_label)) },
                singleLine = true,
                trailingIcon = if (canRefreshMetadata) {
                    {
                        IconButton(
                            enabled = !isRefreshing,
                            onClick = {
                                isRefreshing = true
                                onRefreshTitle { fetched ->
                                    isRefreshing = false
                                    if (!fetched.isNullOrBlank()) {
                                        title = fetched
                                    }
                                }
                            }
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    color = EmeraldSecondary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.refresh_title),
                                    tint = EmeraldSecondary
                                )
                            }
                        }
                    }
                } else null,
                colors = sahlTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            TagPickerSection(
                availableTags = availableTags,
                selectedTagNames = selectedTags,
                onToggleTag = { name ->
                    selectedTags = toggleTagName(selectedTags, name)
                },
                onAddNewTag = { newName ->
                    selectedTags = addTagName(selectedTags, newName)
                }
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.note_label)) },
                placeholder = { Text(stringResource(R.string.note_placeholder), color = TextMuted) },
                minLines = 2,
                maxLines = 5,
                colors = sahlTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onToggleArchive()
                        onDismiss()
                    },
                    border = BorderStroke(1.dp, EmeraldOutline),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (item.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (item.isArchived) R.string.unarchive_action else R.string.archive_action
                        ),
                        color = TextSecondary
                    )
                }

                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.delete), color = DangerRed)
                }
            }

            Button(
                onClick = {
                    onSave(
                        title.trim().ifEmpty { item.title },
                        note.trim(),
                        selectedTags.toList()
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSecondary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = stringResource(R.string.save),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = EmeraldSurfaceElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.delete_confirm_message,
                        item.title.ifBlank { primaryPayload.take(40) }
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                        onDismiss()
                    }
                ) {
                    Text(stringResource(R.string.delete), color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuggestedTagsRow(
    suggestions: List<String>,
    onSelectSuggestion: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.suggested_tags_label),
                style = MaterialTheme.typography.labelSmall,
                color = GoldAccent
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            suggestions.forEach { tagName ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectSuggestion(tagName) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "#$tagName",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DuplicateWarningBanner(
    existing: SavedItem,
    onMerge: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GoldAccent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(
                        if (existing.isArchived) R.string.duplicate_in_archive else R.string.duplicate_in_inbox,
                        existing.title.ifBlank { existing.domain.orEmpty() }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldAccent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onMerge != null) {
                OutlinedButton(
                    onClick = onMerge,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.merge_into_existing),
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldAccent
                    )
                }
            }
        }
    }
}

fun toggleTagName(current: Set<String>, target: String): Set<String> {
    val existing = current.firstOrNull { it.equals(target, ignoreCase = true) }
    return if (existing != null) current - existing else current + target.trim()
}

fun addTagName(current: Set<String>, newName: String): Set<String> {
    val cleaned = newName.trim()
    if (cleaned.isEmpty()) return current
    return if (current.any { it.equals(cleaned, ignoreCase = true) }) current else current + cleaned
}

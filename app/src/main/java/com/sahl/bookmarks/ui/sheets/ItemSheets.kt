package com.sahl.bookmarks.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.Tag
import com.sahl.bookmarks.util.ShareFormatter
import com.sahl.bookmarks.ui.components.TagPickerSection
import com.sahl.bookmarks.ui.components.TypeBadge
import com.sahl.bookmarks.ui.components.sahlTextFieldColors
import com.sahl.bookmarks.ui.theme.DangerRed
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSecondary
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary
import com.sahl.bookmarks.util.ParsedCapture
import com.sahl.bookmarks.util.UrlCleaner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualAddSheet(
    availableTags: List<Tag>,
    onFindDuplicate: suspend (cleanUrl: String?, snippetText: String?) -> SavedItem? = { _, _ -> null },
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
        isTitleUserEdited: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rawInput by remember { mutableStateOf("") }
    var titleOverride by remember { mutableStateOf("") }
    var userEditedTitle by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }
    var showEmptyError by remember { mutableStateOf(false) }
    var duplicateItem by remember { mutableStateOf<SavedItem?>(null) }

    val parsed: ParsedCapture? = remember(rawInput) {
        if (rawInput.isBlank()) null else UrlCleaner.parseSharedInput(rawInput)
    }

    LaunchedEffect(parsed?.cleanUrl, parsed?.snippetText) {
        duplicateItem = if (parsed == null) {
            null
        } else {
            onFindDuplicate(parsed.cleanUrl, parsed.snippetText)
        }
    }

    val displayedTitle = if (userEditedTitle) titleOverride else parsed?.title.orEmpty()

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
                    if (parsed != null) {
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

            val context = androidx.compose.ui.platform.LocalContext.current
            OutlinedButton(
                onClick = {
                    val clip = com.sahl.bookmarks.ui.components.readClipboardText(context)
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
                    imageVector = androidx.compose.material.icons.Icons.Rounded.ContentCopy,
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

            if (parsed?.cleanUrl != null) {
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
                    }
                }
            }

            duplicateItem?.let { existing ->
                DuplicateWarningBanner(existing = existing)
            }

            OutlinedTextField(
                value = displayedTitle,
                onValueChange = {
                    userEditedTitle = true
                    titleOverride = it
                },
                label = { Text(stringResource(R.string.title_label)) },
                placeholder = { Text(stringResource(R.string.title_placeholder), color = TextMuted) },
                singleLine = true,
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
                maxLines = 4,
                colors = sahlTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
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
                        userEditedTitle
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
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onToggleStar: () -> Unit,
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

    val primaryPayload = item.cleanUrl ?: item.url ?: item.snippetText.orEmpty()
    val canRefreshMetadata = item.type != ItemType.SNIPPET &&
        !(item.cleanUrl ?: item.url).isNullOrBlank()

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

@Composable
fun DuplicateWarningBanner(existing: SavedItem) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = GoldAccent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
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

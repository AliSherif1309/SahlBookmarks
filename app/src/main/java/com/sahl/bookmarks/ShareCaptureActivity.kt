package com.sahl.bookmarks

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahl.bookmarks.data.AppAppearance
import com.sahl.bookmarks.data.AppPrefs
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.Tag
import com.sahl.bookmarks.ui.components.TagPickerSection
import com.sahl.bookmarks.ui.components.TypeBadge
import com.sahl.bookmarks.ui.components.readClipboardText
import com.sahl.bookmarks.ui.components.sahlTextFieldColors
import com.sahl.bookmarks.ui.sheets.DuplicateWarningBanner
import com.sahl.bookmarks.ui.sheets.SuggestedTagsRow
import com.sahl.bookmarks.ui.sheets.addTagName
import com.sahl.bookmarks.ui.sheets.toggleTagName
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSecondary
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.SahlBookmarksTheme
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary
import com.sahl.bookmarks.util.MetadataFetcher
import com.sahl.bookmarks.util.ParsedCapture
import com.sahl.bookmarks.util.TagSuggester
import com.sahl.bookmarks.util.UrlCleaner
import kotlinx.coroutines.launch

class ShareCaptureActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppPrefs.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val extracted = extractShareIntentInput(intent)
        if (extracted == null) {
            finishSilently()
            return
        }

        val initialParsed = UrlCleaner.parseSharedInput(extracted.rawText, extracted.subject)
        val repository = (application as SahlBookmarksApp).repository
        val deepEmerald = AppPrefs.getAppearance(this) == AppAppearance.DEEP_EMERALD

        setContent {
            SahlBookmarksTheme(deepEmerald = deepEmerald) {
                val allTags by repository.observeAllTags().collectAsStateWithLifecycle(initialValue = emptyList())
                val scope = rememberCoroutineScope()

                ShareCaptureSheet(
                    initialParsed = initialParsed,
                    availableTags = allTags,
                    onFindDuplicate = { cleanUrl, snippet -> repository.findDuplicate(cleanUrl, snippet) },
                    onDismiss = { finishSilently() },
                    onMergeDuplicate = { existingId, note, tagNames, isStarred ->
                        scope.launch {
                            repository.mergeIntoExisting(
                                existingId = existingId,
                                additionalNote = note,
                                additionalTags = tagNames,
                                starIfRequested = isStarred,
                                restoreToInbox = true
                            )
                            Toast.makeText(
                                this@ShareCaptureActivity,
                                getString(R.string.merged_duplicate_toast),
                                Toast.LENGTH_SHORT
                            ).show()
                            finishSilently()
                        }
                    },
                    onSave = { currentParsed, title, note, tagNames, isTitleUserEdited, isStarred, desc, author, saveOffline ->
                        scope.launch {
                            repository.saveNewItem(
                                type = currentParsed.type,
                                title = title.ifBlank { currentParsed.title },
                                url = currentParsed.rawUrl,
                                cleanUrl = currentParsed.cleanUrl,
                                domain = currentParsed.domain,
                                snippetText = currentParsed.snippetText,
                                note = note,
                                tagNames = tagNames,
                                isTitleUserEdited = isTitleUserEdited,
                                isStarred = isStarred,
                                description = desc,
                                authorName = author,
                                saveOfflineCopy = saveOffline
                            )
                            Toast.makeText(
                                this@ShareCaptureActivity,
                                getString(R.string.saved_toast),
                                Toast.LENGTH_SHORT
                            ).show()
                            finishSilently()
                        }
                    }
                )
            }
        }
    }

    private fun finishSilently() {
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }
}

internal data class ShareIntentInput(
    val rawText: String,
    val subject: String?
)

internal fun extractShareIntentInput(intent: Intent?): ShareIntentInput? {
    if (intent == null) return null
    val extraText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.trim().orEmpty()
    val processText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()?.trim().orEmpty()
    val subject = intent.getCharSequenceExtra(Intent.EXTRA_SUBJECT)?.toString()?.trim()?.takeIf { it.isNotEmpty() }

    val primaryText = if (intent.action == Intent.ACTION_PROCESS_TEXT) {
        processText.ifEmpty { extraText }
    } else {
        extraText.ifEmpty { processText }
    }

    return when {
        primaryText.isNotEmpty() -> ShareIntentInput(rawText = primaryText, subject = subject)
        subject != null -> ShareIntentInput(rawText = subject, subject = null)
        else -> null
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ShareCaptureSheet(
    initialParsed: ParsedCapture,
    availableTags: List<Tag>,
    onFindDuplicate: suspend (cleanUrl: String?, snippetText: String?) -> SavedItem?,
    onDismiss: () -> Unit,
    onMergeDuplicate: (existingId: Long, note: String, tagNames: List<String>, isStarred: Boolean) -> Unit,
    onSave: (
        ParsedCapture,
        title: String,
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
    var parsed by remember { mutableStateOf(initialParsed) }
    var title by remember { mutableStateOf(initialParsed.title) }
    var userEditedTitle by remember { mutableStateOf(false) }
    var fetchedDescription by remember { mutableStateOf("") }
    var fetchedAuthor by remember { mutableStateOf("") }
    var isFetchingPreview by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }
    var isStarred by remember { mutableStateOf(false) }
    var saveOfflineCopy by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var duplicateItem by remember { mutableStateOf<SavedItem?>(null) }

    LaunchedEffect(parsed.cleanUrl, parsed.snippetText) {
        duplicateItem = onFindDuplicate(parsed.cleanUrl, parsed.snippetText)
    }

    LaunchedEffect(parsed.cleanUrl) {
        fetchedDescription = ""
        fetchedAuthor = ""
        val targetUrl = parsed.cleanUrl
        if (parsed.type == ItemType.SNIPPET || targetUrl.isNullOrBlank()) {
            isFetchingPreview = false
            return@LaunchedEffect
        }
        isFetchingPreview = true
        val meta = runCatching { MetadataFetcher.fetchMetadata(parsed.type, targetUrl) }.getOrNull()
        isFetchingPreview = false
        if (meta != null) {
            if (!userEditedTitle && !meta.title.isNullOrBlank()) {
                title = meta.title
            }
            fetchedDescription = meta.description.orEmpty()
            fetchedAuthor = meta.authorName.orEmpty()
        }
    }

    val suggestedTags = remember(parsed, availableTags, selectedTags, starterTag) {
        TagSuggester.suggest(
            parsed = parsed,
            availableTags = availableTags,
            alreadySelected = selectedTags,
            starterBenefitsTag = starterTag
        )
    }

    val previewText = parsed.cleanUrl ?: parsed.snippetText.orEmpty()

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
                        text = stringResource(R.string.quick_save_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    TypeBadge(type = parsed.type)
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = TextSecondary
                    )
                }
            }

            if (previewText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSurfaceElevated,
                    border = BorderStroke(1.dp, EmeraldOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = stringResource(
                                if (parsed.type == ItemType.SNIPPET) R.string.snippet_label
                                else R.string.cleaned_url_label
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 3,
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
                    onMerge = {
                        if (!isSaving) {
                            isSaving = true
                            onMergeDuplicate(existing.id, note.trim(), selectedTags.toList(), isStarred)
                        }
                    }
                )
            }

            OutlinedButton(
                onClick = {
                    val clip = readClipboardText(context)
                    if (clip.isNullOrBlank()) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.clipboard_empty_toast),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val reparsed = UrlCleaner.parseSharedInput(clip)
                        parsed = reparsed
                        if (!userEditedTitle) {
                            title = reparsed.title
                        }
                    }
                },
                border = BorderStroke(1.dp, EmeraldOutline),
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

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    userEditedTitle = it.trim() != parsed.title.trim()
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

                if (parsed.type == ItemType.LINK) {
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
                    if (!isSaving) {
                        isSaving = true
                        onSave(
                            parsed,
                            title.trim(),
                            note.trim(),
                            selectedTags.toList(),
                            userEditedTitle,
                            isStarred,
                            fetchedDescription,
                            fetchedAuthor,
                            saveOfflineCopy
                        )
                    }
                },
                enabled = !isSaving,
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

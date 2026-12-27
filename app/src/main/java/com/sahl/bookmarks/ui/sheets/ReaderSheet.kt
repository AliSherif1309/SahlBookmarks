package com.sahl.bookmarks.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.AppPrefs
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.ui.components.TypeBadge
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSecondary
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary
import com.sahl.bookmarks.util.ShareFormatter
import com.sahl.bookmarks.util.TimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReaderSheet(
    entry: SavedItemWithTags,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onToggleStar: () -> Unit,
    onToggleRead: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onFetchOfflineCopy: (onDone: (Boolean) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val item = entry.item
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fontSizeSp by remember { mutableIntStateOf(AppPrefs.getReaderFontSizeSp(context)) }
    var isFetchingOffline by remember { mutableStateOf(false) }

    val bodyText = when (item.type) {
        ItemType.SNIPPET -> item.snippetText.orEmpty()
        ItemType.LINK, ItemType.YOUTUBE -> item.offlineContent.orEmpty()
    }
    val wordCount = remember(bodyText) {
        if (bodyText.isBlank()) 0 else bodyText.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
    }
    val urlToOpen = item.cleanUrl ?: item.url

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EmeraldSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            // Top controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TypeBadge(type = item.type)
                    if (!item.offlineContent.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldSecondary.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdded,
                                    contentDescription = null,
                                    tint = EmeraldSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = stringResource(R.string.offline_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSecondary
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val next = (fontSizeSp - 2).coerceAtLeast(13)
                            fontSizeSp = next
                            AppPrefs.setReaderFontSizeSp(context, next)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextDecrease,
                            contentDescription = stringResource(R.string.reader_font_smaller),
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = (fontSizeSp + 2).coerceAtMost(26)
                            fontSizeSp = next
                            AppPrefs.setReaderFontSizeSp(context, next)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextIncrease,
                            contentDescription = stringResource(R.string.reader_font_larger),
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onToggleStar) {
                        Icon(
                            imageVector = if (item.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = stringResource(if (item.isStarred) R.string.unstar else R.string.star),
                            tint = if (item.isStarred) GoldAccent else TextSecondary
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.edit_item_title),
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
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

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable reading body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = item.title.ifBlank { item.domain ?: urlToOpen.orEmpty() },
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )

                val metaParts = buildList {
                    if (item.authorName.isNotBlank()) add(item.authorName)
                    if (!item.domain.isNullOrBlank()) add(item.domain)
                    if (item.readingTimeMinutes > 0) {
                        add(stringResource(R.string.reading_time_min, item.readingTimeMinutes))
                    }
                    if (wordCount > 0) {
                        add(stringResource(R.string.word_count_label, wordCount))
                    }
                    val rel = TimeFormatter.formatRelative(item.createdAt)
                    if (rel.isNotEmpty()) add(rel)
                }
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                if (entry.tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entry.tags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldChip,
                                border = BorderStroke(1.dp, EmeraldOutline)
                            ) {
                                Text(
                                    text = "#${tag.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                if (item.note.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldAccent.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = stringResource(R.string.note_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            SelectionContainer {
                                Text(
                                    text = item.note,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.55f))

                if (bodyText.isNotBlank()) {
                    SelectionContainer {
                        Text(
                            text = bodyText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.6f).sp
                            ),
                            color = TextPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    if (item.description.isNotBlank()) {
                        SelectionContainer {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.5f).sp
                                ),
                                color = TextSecondary
                            )
                        }
                    }
                    if (item.type == ItemType.LINK && !urlToOpen.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldSurfaceElevated,
                            border = BorderStroke(1.dp, EmeraldOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.offline_reader_empty_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Button(
                                    enabled = !isFetchingOffline,
                                    onClick = {
                                        isFetchingOffline = true
                                        onFetchOfflineCopy { isFetchingOffline = false }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldSecondary,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (isFetchingOffline) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(stringResource(R.string.saving_offline_copy))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDownload,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(stringResource(R.string.save_offline_copy))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(10.dp))

            // Footer action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleRead,
                    border = BorderStroke(
                        1.dp,
                        if (item.isRead) EmeraldOutline else EmeraldSecondary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (item.isRead) Icons.Rounded.MarkEmailUnread else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (item.isRead) TextSecondary else EmeraldSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(if (item.isRead) R.string.mark_unread else R.string.mark_read),
                        color = if (item.isRead) TextSecondary else EmeraldSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.type == ItemType.LINK && !item.offlineContent.isNullOrBlank()) {
                    OutlinedButton(
                        enabled = !isFetchingOffline,
                        onClick = {
                            isFetchingOffline = true
                            onFetchOfflineCopy { isFetchingOffline = false }
                        },
                        border = BorderStroke(1.dp, EmeraldOutline),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isFetchingOffline) {
                            CircularProgressIndicator(
                                color = EmeraldSecondary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.refresh_offline_copy),
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val copyPayload = bodyText.ifBlank { urlToOpen.orEmpty() }
                        if (copyPayload.isNotBlank()) onCopy(copyPayload)
                    },
                    border = BorderStroke(1.dp, EmeraldOutline),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.copy),
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedButton(
                    onClick = { onShare(ShareFormatter.format(entry)) },
                    border = BorderStroke(1.dp, EmeraldOutline),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.share_item),
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (!urlToOpen.isNullOrBlank()) {
                    Button(
                        onClick = { onOpenUrl(urlToOpen) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.open_link),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

package com.sahl.bookmarks.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.Tag
import com.sahl.bookmarks.ui.theme.CardEmerald
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSecondary
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.GoldAccentDim
import com.sahl.bookmarks.ui.theme.LinkAccent
import com.sahl.bookmarks.ui.theme.OffSwitchTrack
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary
import com.sahl.bookmarks.ui.theme.YouTubeAccent
import com.sahl.bookmarks.util.TimeFormatter
import com.sahl.bookmarks.util.UrlCleaner
import kotlin.math.abs

private val DOMAIN_PALETTE = listOf(
    LinkAccent,
    GoldAccent,
    Color(0xFF56B4D3),
    Color(0xFF7FD1AE),
    Color(0xFFE59F6B),
    Color(0xFFA799E8),
    Color(0xFF6BC5B8)
)

fun domainAccentColor(domain: String?): Color {
    if (domain.isNullOrBlank()) return LinkAccent
    val idx = abs(domain.lowercase().hashCode()) % DOMAIN_PALETTE.size
    return DOMAIN_PALETTE[idx]
}

fun buildHighlightedText(text: String, query: String): AnnotatedString {
    val q = query.trim()
    if (q.isEmpty() || text.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        var startIndex = 0
        while (startIndex < text.length) {
            val found = text.indexOf(q, startIndex = startIndex, ignoreCase = true)
            if (found < 0) break
            addStyle(
                style = SpanStyle(
                    color = GoldAccent,
                    background = GoldAccentDim,
                    fontWeight = FontWeight.SemiBold
                ),
                start = found,
                end = found + q.length
            )
            startIndex = found + q.length
        }
    }
}

fun itemTypeIcon(type: ItemType): ImageVector = when (type) {
    ItemType.YOUTUBE -> Icons.Rounded.PlayCircle
    ItemType.LINK -> Icons.Rounded.Link
    ItemType.SNIPPET -> Icons.AutoMirrored.Rounded.Notes
}

fun itemTypeColor(type: ItemType): Color = when (type) {
    ItemType.YOUTUBE -> YouTubeAccent
    ItemType.LINK -> LinkAccent
    ItemType.SNIPPET -> GoldAccent
}

@Composable
fun itemTypeLabel(type: ItemType): String = when (type) {
    ItemType.YOUTUBE -> stringResource(R.string.type_youtube)
    ItemType.LINK -> stringResource(R.string.type_link)
    ItemType.SNIPPET -> stringResource(R.string.type_snippet)
}

@Composable
fun TypeBadge(
    type: ItemType,
    modifier: Modifier = Modifier
) {
    val accent = itemTypeColor(type)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = itemTypeIcon(type),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = itemTypeLabel(type),
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagPickerSection(
    availableTags: List<Tag>,
    selectedTagNames: Set<String>,
    onToggleTag: (String) -> Unit,
    onAddNewTag: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newTagText by remember { mutableStateOf("") }

    fun submitNewTag() {
        val cleaned = newTagText.trim()
        if (cleaned.isNotEmpty()) {
            onAddNewTag(cleaned)
            newTagText = ""
        }
    }

    val mergedTagNames = remember(availableTags, selectedTagNames) {
        val map = LinkedHashMap<String, String>()
        availableTags.forEach { map[it.name.lowercase()] = it.name }
        selectedTagNames.forEach { map.putIfAbsent(it.lowercase(), it) }
        map.values.toList()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.tags_label),
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (mergedTagNames.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                mergedTagNames.forEach { tagName ->
                    val isSelected = selectedTagNames.any { it.equals(tagName, ignoreCase = true) }
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggleTag(tagName) },
                        label = {
                            Text(
                                text = "#$tagName",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = EmeraldChip,
                            labelColor = TextSecondary,
                            selectedContainerColor = EmeraldSecondary,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = EmeraldOutline,
                            selectedBorderColor = EmeraldSecondary
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newTagText,
                onValueChange = { newTagText = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.new_tag_placeholder),
                        color = TextMuted
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitNewTag() }),
                colors = sahlTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (newTagText.isNotBlank()) EmeraldSecondary else EmeraldChip,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = newTagText.isNotBlank()) { submitNewTag() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.add_tag),
                        tint = if (newTagText.isNotBlank()) Color.White else TextMuted
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun BookmarkCard(
    entry: SavedItemWithTags,
    compact: Boolean = false,
    searchQuery: String = "",
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onToggleStar: () -> Unit,
    onToggleRead: () -> Unit = {},
    onOpenUrl: ((String) -> Unit)?,
    onOpenReader: (() -> Unit)? = null,
    onTagClick: ((Long) -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onCopy: () -> Unit,
    onToggleArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = entry.item
    val accent = when (item.type) {
        ItemType.LINK -> domainAccentColor(item.domain)
        else -> itemTypeColor(item.type)
    }
    val hasOfflineCopy = !item.offlineContent.isNullOrBlank()
    val ytTimestamp = remember(item.cleanUrl, item.url) {
        if (item.type == ItemType.YOUTUBE) UrlCleaner.extractYouTubeTimestamp(item.cleanUrl ?: item.url) else null
    }
    val relativeTime = remember(item.createdAt) {
        TimeFormatter.formatRelative(item.createdAt)
    }

    val borderColor = when {
        isSelected -> EmeraldSecondary
        item.isStarred -> GoldAccent.copy(alpha = 0.55f)
        else -> EmeraldOutline.copy(alpha = 0.72f)
    }
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val cardColor = if (isSelected) EmeraldSurfaceElevated else CardEmerald
    val pad = if (compact) 11.dp else 14.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = cardColor,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(modifier = Modifier.padding(pad)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Avatar with Unread dot
                Box(modifier = Modifier.size(if (compact) 34.dp else 38.dp)) {
                    val boxSize = if (compact) 34.dp else 38.dp
                    if (isSelectionMode) {
                        Box(
                            modifier = Modifier
                                .size(boxSize)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) EmeraldSecondary.copy(alpha = 0.2f) else EmeraldChip
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) EmeraldSecondary else TextMuted,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(boxSize)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.type == ItemType.LINK && !item.domain.isNullOrBlank()) {
                                Text(
                                    text = item.domain.first().uppercaseChar().toString(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                            } else {
                                Icon(
                                    imageVector = itemTypeIcon(item.type),
                                    contentDescription = itemTypeLabel(item.type),
                                    tint = accent,
                                    modifier = Modifier.size(if (compact) 19.dp else 22.dp)
                                )
                            }
                        }
                        if (!item.isRead && !item.isArchived) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = (-2).dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldSecondary)
                                    .border(1.5.dp, cardColor, CircleShape)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    val rawTitle = item.title.ifBlank {
                        item.domain ?: item.cleanUrl ?: item.snippetText.orEmpty()
                    }
                    Text(
                        text = buildHighlightedText(rawTitle, searchQuery),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (item.isRead && !item.isArchived) TextPrimary.copy(alpha = 0.82f) else TextPrimary,
                        maxLines = if (compact) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Rich metadata subtitle row
                    val metaParts = buildList {
                        if (item.authorName.isNotBlank()) add(item.authorName)
                        when (item.type) {
                            ItemType.SNIPPET -> {
                                if (item.readingTimeMinutes > 0) {
                                    add(stringResource(R.string.reading_time_min, item.readingTimeMinutes))
                                }
                            }
                            ItemType.YOUTUBE, ItemType.LINK -> {
                                val dom = item.domain ?: item.cleanUrl.orEmpty()
                                if (dom.isNotBlank()) add(dom)
                                if (ytTimestamp != null) add("▶ $ytTimestamp")
                                if (item.readingTimeMinutes > 0) {
                                    add(stringResource(R.string.reading_time_min, item.readingTimeMinutes))
                                }
                            }
                        }
                        if (relativeTime.isNotEmpty()) add(relativeTime)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (metaParts.isNotEmpty()) {
                            Text(
                                text = buildHighlightedText(metaParts.joinToString(" · "), searchQuery),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        if (hasOfflineCopy) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldSecondary.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BookmarkAdded,
                                        contentDescription = null,
                                        tint = EmeraldSecondary,
                                        modifier = Modifier.size(11.dp)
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
                }

                if (!isSelectionMode) {
                    IconButton(
                        onClick = onToggleStar,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = stringResource(
                                if (item.isStarred) R.string.unstar else R.string.star
                            ),
                            tint = if (item.isStarred) GoldAccent else TextMuted
                        )
                    }
                }
            }

            // Snippet preview, Personal Note, or Fetched Description (hidden in compact mode unless search active)
            val showBodyPreview = !compact || searchQuery.isNotBlank()
            if (showBodyPreview) {
                if (item.type == ItemType.SNIPPET && !item.snippetText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = buildHighlightedText(item.snippetText, searchQuery),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(7.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(2.dp))
                                .background(GoldAccent.copy(alpha = 0.65f))
                        )
                        Text(
                            text = buildHighlightedText(item.note, searchQuery),
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else if (item.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = buildHighlightedText(item.description, searchQuery),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (entry.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(if (compact) 7.dp else 9.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    entry.tags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldChip,
                            border = BorderStroke(1.dp, EmeraldOutline),
                            modifier = if (!isSelectionMode && onTagClick != null) {
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onTagClick(tag.id) }
                            } else {
                                Modifier
                            }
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

            if (!isSelectionMode && !compact) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Subtle icon controls on start: Read toggle, Share, Archive
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = onToggleRead,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isRead) Icons.Rounded.CheckCircle else Icons.Rounded.MarkEmailUnread,
                                contentDescription = stringResource(if (item.isRead) R.string.mark_unread else R.string.mark_read),
                                tint = if (item.isRead) EmeraldSecondary else TextMuted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        if (onShare != null) {
                            IconButton(
                                onClick = onShare,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.share_item),
                                    tint = TextMuted,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleArchive,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                contentDescription = stringResource(
                                    if (item.isArchived) R.string.unarchive_action else R.string.archive_action
                                ),
                                tint = TextMuted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    // Primary actions on end: Read / Open + Copy
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onOpenReader != null && (item.type == ItemType.SNIPPET || hasOfflineCopy)) {
                            CompactActionPill(
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                label = stringResource(R.string.read_action),
                                tint = EmeraldSecondary,
                                onClick = onOpenReader
                            )
                        }

                        CompactActionPill(
                            icon = Icons.Rounded.ContentCopy,
                            label = stringResource(R.string.copy),
                            tint = TextSecondary,
                            onClick = onCopy
                        )

                        val targetUrl = item.cleanUrl ?: item.url
                        if (!targetUrl.isNullOrBlank() && onOpenUrl != null) {
                            PrimaryActionPill(
                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                label = stringResource(R.string.open_link),
                                onClick = { onOpenUrl(targetUrl) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = EmeraldSecondary,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }
    }
}

@Composable
private fun CompactActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = EmeraldSurfaceElevated,
        border = BorderStroke(1.dp, EmeraldOutline.copy(alpha = 0.6f)),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}

@Composable
fun SahlPillToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) EmeraldSecondary else OffSwitchTrack,
        label = "sahl_toggle_track"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) GoldAccent else Color.Transparent,
        label = "sahl_toggle_border"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        label = "sahl_toggle_offset"
    )

    Box(
        modifier = modifier
            .width(48.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.5.dp, borderColor, CircleShape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun sahlTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = EmeraldSecondary,
    unfocusedBorderColor = EmeraldOutline,
    focusedLabelColor = EmeraldSecondary,
    unfocusedLabelColor = TextSecondary,
    cursorColor = EmeraldSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = EmeraldSurfaceElevated,
    unfocusedContainerColor = EmeraldSurfaceElevated
)

fun openUrlInBrowser(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, context.getString(R.string.cannot_open_link), Toast.LENGTH_SHORT).show()
    }
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, context.getString(R.string.copied_toast), Toast.LENGTH_SHORT).show()
}

fun readClipboardText(context: Context): String? {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = clipboard.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    return clip.getItemAt(0)?.coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
}

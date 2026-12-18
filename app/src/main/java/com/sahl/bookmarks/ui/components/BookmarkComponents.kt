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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.Tag
import com.sahl.bookmarks.ui.theme.CardEmerald
import com.sahl.bookmarks.ui.theme.EmeraldBackground
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.LinkAccent
import com.sahl.bookmarks.ui.theme.TextMuted
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary
import com.sahl.bookmarks.ui.theme.YouTubeAccent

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
                            selectedContainerColor = GoldAccent,
                            selectedLabelColor = EmeraldBackground
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = EmeraldOutline,
                            selectedBorderColor = GoldAccent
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
                color = if (newTagText.isNotBlank()) GoldAccent else EmeraldChip,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = newTagText.isNotBlank()) { submitNewTag() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.add_tag),
                        tint = if (newTagText.isNotBlank()) EmeraldBackground else TextMuted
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
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onToggleStar: () -> Unit,
    onOpenUrl: ((String) -> Unit)?,
    onCopy: () -> Unit,
    onToggleArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = entry.item
    val accent = itemTypeColor(item.type)
    val borderColor = when {
        isSelected -> GoldAccent
        item.isStarred -> GoldAccent.copy(alpha = 0.55f)
        else -> EmeraldOutline.copy(alpha = 0.72f)
    }
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val cardColor = if (isSelected) EmeraldSurfaceElevated else CardEmerald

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
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isSelectionMode) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) GoldAccent.copy(alpha = 0.18f) else EmeraldChip
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) GoldAccent else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = itemTypeIcon(item.type),
                            contentDescription = itemTypeLabel(item.type),
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title.ifBlank {
                            item.domain ?: item.cleanUrl ?: item.snippetText.orEmpty()
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    val subtitle = when (item.type) {
                        ItemType.SNIPPET -> item.snippetText.orEmpty()
                        ItemType.YOUTUBE, ItemType.LINK -> item.domain ?: item.cleanUrl.orEmpty()
                    }
                    if (subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = if (item.type == ItemType.SNIPPET) 2 else 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!isSelectionMode) {
                    IconButton(
                        onClick = onToggleStar,
                        modifier = Modifier.size(36.dp)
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

            if (item.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.note,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (entry.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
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
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (!isSelectionMode) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val targetUrl = item.cleanUrl ?: item.url
                    if (!targetUrl.isNullOrBlank() && onOpenUrl != null) {
                        PrimaryActionPill(
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            label = stringResource(R.string.open_link),
                            onClick = { onOpenUrl(targetUrl) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    CompactActionPill(
                        icon = Icons.Rounded.ContentCopy,
                        label = stringResource(R.string.copy),
                        tint = TextSecondary,
                        onClick = onCopy
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    CompactActionPill(
                        icon = if (item.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                        label = stringResource(
                            if (item.isArchived) R.string.unarchive_action else R.string.archive_action
                        ),
                        tint = TextSecondary,
                        onClick = onToggleArchive
                    )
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
        color = GoldAccent,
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
                tint = EmeraldBackground,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldBackground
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
        targetValue = if (checked) GoldAccent else EmeraldChip,
        label = "sahl_toggle_track"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) EmeraldBackground else TextSecondary,
        label = "sahl_toggle_thumb"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) GoldAccent else EmeraldOutline,
        label = "sahl_toggle_border"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        label = "sahl_toggle_offset"
    )

    Box(
        modifier = modifier
            .width(48.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Composable
fun sahlTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldAccent,
    unfocusedBorderColor = EmeraldOutline,
    focusedLabelColor = GoldAccent,
    unfocusedLabelColor = TextSecondary,
    cursorColor = GoldAccent,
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

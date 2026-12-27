package com.sahl.bookmarks.util

import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItemWithTags

/** Formats a saved bookmark or snippet cleanly for Android share intents. */
object ShareFormatter {

    fun format(entry: SavedItemWithTags): String {
        val item = entry.item
        val parts = mutableListOf<String>()
        val title = item.title.trim()
        val payload = when (item.type) {
            ItemType.SNIPPET -> item.snippetText?.trim().orEmpty()
            ItemType.YOUTUBE, ItemType.LINK -> (item.cleanUrl ?: item.url)?.trim().orEmpty()
        }

        if (title.isNotEmpty() && !title.equals(payload, ignoreCase = true)) {
            parts.add(title)
        }
        if (payload.isNotEmpty()) {
            parts.add(payload)
        }
        val note = item.note.trim()
        if (note.isNotEmpty()) {
            parts.add(note)
        }
        if (entry.tags.isNotEmpty()) {
            val tagLine = entry.tags
                .map { it.name.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .joinToString(" ") { "#$it" }
            if (tagLine.isNotEmpty()) {
                parts.add(tagLine)
            }
        }
        return parts.joinToString("\n\n")
    }

    fun formatMultiple(entries: List<SavedItemWithTags>): String {
        return entries
            .map { format(it) }
            .filter { it.isNotBlank() }
            .joinToString("\n\n---\n\n")
    }
}

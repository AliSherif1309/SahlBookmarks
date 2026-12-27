package com.sahl.bookmarks.data

import java.util.Locale

enum class SmartFilter {
    NONE,
    UNREAD,
    UNTAGGED,
    HAS_NOTES,
    OFFLINE_SAVED
}

enum class SortOrder {
    NEWEST,
    OLDEST,
    TITLE,
    DOMAIN,
    MOST_OPENED,
    RECENTLY_OPENED;

    fun sortEntries(entries: List<SavedItemWithTags>): List<SavedItemWithTags> {
        return when (this) {
            NEWEST -> entries.sortedWith(
                compareByDescending<SavedItemWithTags> { it.item.isStarred }
                    .thenByDescending { it.item.createdAt }
            )
            OLDEST -> entries.sortedWith(
                compareByDescending<SavedItemWithTags> { it.item.isStarred }
                    .thenBy { it.item.createdAt }
            )
            TITLE -> entries.sortedWith(
                compareByDescending<SavedItemWithTags> { it.item.isStarred }
                    .thenBy { it.item.title.lowercase(Locale.ROOT) }
                    .thenByDescending { it.item.createdAt }
            )
            DOMAIN -> entries.sortedWith(
                compareByDescending<SavedItemWithTags> { it.item.isStarred }
                    .thenBy { if (it.item.domain.isNullOrBlank()) 1 else 0 }
                    .thenBy { it.item.domain.orEmpty().lowercase(Locale.ROOT) }
                    .thenBy { it.item.title.lowercase(Locale.ROOT) }
            )
            MOST_OPENED -> entries.sortedWith(
                compareByDescending<SavedItemWithTags> { it.item.isStarred }
                    .thenByDescending { it.item.openCount }
                    .thenByDescending { it.item.lastOpenedAt }
                    .thenByDescending { it.item.createdAt }
            )
            RECENTLY_OPENED -> entries.sortedWith(
                compareByDescending<SavedItemWithTags> { it.item.isStarred }
                    .thenByDescending { it.item.lastOpenedAt }
                    .thenByDescending { it.item.createdAt }
            )
        }
    }
}

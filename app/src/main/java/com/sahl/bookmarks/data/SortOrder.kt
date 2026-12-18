package com.sahl.bookmarks.data

import java.util.Locale

enum class SortOrder {
    NEWEST,
    OLDEST,
    TITLE,
    DOMAIN;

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
        }
    }
}

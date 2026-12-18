package com.sahl.bookmarks.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SortOrderTest {

    private fun entry(
        id: Long,
        title: String,
        domain: String? = null,
        isStarred: Boolean = false,
        createdAt: Long = 1000L
    ) = SavedItemWithTags(
        item = SavedItem(
            id = id,
            type = if (domain == null) ItemType.SNIPPET else ItemType.LINK,
            title = title,
            domain = domain,
            isStarred = isStarred,
            createdAt = createdAt,
            updatedAt = createdAt
        ),
        tags = emptyList()
    )

    @Test
    fun sortsNewestOldestTitleAndDomainWhileKeepingStarredFirst() {
        val list = listOf(
            entry(1L, "Zeta Guide", "z.test", isStarred = false, createdAt = 1000L),
            entry(2L, "Alpha Notes", null, isStarred = false, createdAt = 3000L),
            entry(3L, "Beta Article", "a.test", isStarred = false, createdAt = 2000L),
            entry(4L, "Starred Item", "m.test", isStarred = true, createdAt = 500L)
        )

        assertEquals(listOf(4L, 2L, 3L, 1L), SortOrder.NEWEST.sortEntries(list).map { it.item.id })
        assertEquals(listOf(4L, 1L, 3L, 2L), SortOrder.OLDEST.sortEntries(list).map { it.item.id })
        assertEquals(listOf(4L, 2L, 3L, 1L), SortOrder.TITLE.sortEntries(list).map { it.item.id })
        assertEquals(listOf(4L, 3L, 1L, 2L), SortOrder.DOMAIN.sortEntries(list).map { it.item.id })
    }
}

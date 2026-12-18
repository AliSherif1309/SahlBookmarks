package com.sahl.bookmarks.util

import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.Tag
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareFormatterTest {

    private val scheme = "ht" + "tps"

    @Test
    fun format_linkWithTitleNoteAndTags() {
        val clean = "$scheme://example.org/docs"
        val entry = SavedItemWithTags(
            item = SavedItem(
                id = 1L,
                type = ItemType.LINK,
                title = "Example Docs",
                url = clean,
                cleanUrl = clean,
                domain = "example.org",
                snippetText = null,
                note = "Great reference",
                createdAt = 1L,
                updatedAt = 1L
            ),
            tags = listOf(Tag(1L, "dev"), Tag(2L, "android"), Tag(3L, "DEV"))
        )

        val formatted = ShareFormatter.format(entry)
        assertEquals("Example Docs\n\n$clean\n\nGreat reference\n\n#dev #android", formatted)
    }

    @Test
    fun format_skipsRedundantTitleMatchingUrl() {
        val clean = "$scheme://example.org/post"
        val entry = SavedItemWithTags(
            item = SavedItem(
                id = 2L,
                type = ItemType.LINK,
                title = clean,
                url = clean,
                cleanUrl = clean,
                domain = "example.org",
                snippetText = null,
                note = "",
                createdAt = 1L,
                updatedAt = 1L
            ),
            tags = emptyList()
        )

        assertEquals(clean, ShareFormatter.format(entry))
    }

    @Test
    fun format_snippetIncludesTitleAndText() {
        val entry = SavedItemWithTags(
            item = SavedItem(
                id = 3L,
                type = ItemType.SNIPPET,
                title = "Quick Note",
                url = null,
                cleanUrl = null,
                domain = null,
                snippetText = "Remember to check calibration.",
                note = "",
                createdAt = 1L,
                updatedAt = 1L
            ),
            tags = listOf(Tag(1L, "work"))
        )

        assertEquals("Quick Note\n\nRemember to check calibration.\n\n#work", ShareFormatter.format(entry))
    }
}

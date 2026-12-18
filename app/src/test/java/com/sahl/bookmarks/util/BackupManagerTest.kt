package com.sahl.bookmarks.util

import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.Tag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {

    private fun testUrl(host: String, pathAndQuery: String): String =
        "https" + "://" + host + pathAndQuery

    @Test
    fun jsonExportAndImportRoundtripPreservesAllFieldsAndTags() {
        val ytUrl = testUrl("youtu.be", "/vid123")
        val items = listOf(
            SavedItemWithTags(
                item = SavedItem(
                    id = 1L,
                    type = ItemType.YOUTUBE,
                    title = "Compose Tips",
                    url = ytUrl,
                    cleanUrl = ytUrl,
                    domain = "youtu.be",
                    note = "Watch later",
                    isStarred = true,
                    isArchived = false,
                    isTitleUserEdited = true,
                    createdAt = 1_700_000_000_000L,
                    updatedAt = 1_700_000_001_000L
                ),
                tags = listOf(Tag(1L, "Android"), Tag(2L, "Compose"))
            ),
            SavedItemWithTags(
                item = SavedItem(
                    id = 2L,
                    type = ItemType.SNIPPET,
                    title = "Quick Idea",
                    snippetText = "Build offline-first tools",
                    note = "Phase 3",
                    isStarred = false,
                    isArchived = true,
                    isTitleUserEdited = false,
                    createdAt = 1_700_000_002_000L,
                    updatedAt = 1_700_000_002_000L
                ),
                tags = listOf(Tag(3L, "Ideas"))
            )
        )

        val json = BackupManager.exportJson(items, exportedAt = 1_700_000_005_000L)
        val parsed = BackupManager.parseJson(json)

        assertEquals(2, parsed.size)
        assertEquals(ItemType.YOUTUBE, parsed[0].item.type)
        assertEquals("Compose Tips", parsed[0].item.title)
        assertEquals(ytUrl, parsed[0].item.cleanUrl)
        assertTrue(parsed[0].item.isStarred)
        assertEquals(listOf("Android", "Compose"), parsed[0].tagNames)

        assertEquals(ItemType.SNIPPET, parsed[1].item.type)
        assertEquals("Build offline-first tools", parsed[1].item.snippetText)
        assertTrue(parsed[1].item.isArchived)
        assertEquals(listOf("Ideas"), parsed[1].tagNames)
    }

    @Test
    fun netscapeHtmlImportCleansTrackingParamsAndMapsFoldersAndTags() {
        val trackedYt = testUrl("youtu.be", "/abc999?si=track123&amp;utm_source=share")
        val trackedLink = testUrl("example.test", "/post?fbclid=xyz&amp;ref=nav")
        val html = """
            <!DOCTYPE NETSCAPE-Bookmark-file-1>
            <META HTTP-EQUIV="Content-Type" CONTENT="text/html; charset=UTF-8">
            <TITLE>Bookmarks</TITLE>
            <H1>Bookmarks</H1>
            <DL><p>
                <DT><H3>Bookmarks bar</H3>
                <DL><p>
                    <DT><H3>Dev</H3>
                    <DL><p>
                        <DT><A HREF="$trackedYt" ADD_DATE="1700000100" TAGS="Kotlin,Video">Coroutines Talk</A>
                        <DD>Great concurrency summary
                    </DL><p>
                    <DT><H3>Archive</H3>
                    <DL><p>
                        <DT><A HREF="$trackedLink" ADD_DATE="1700000200">Old Article</A>
                    </DL><p>
                </DL><p>
            </DL><p>
        """.trimIndent()

        val parsed = BackupManager.parseNetscapeHtml(html)
        assertEquals(2, parsed.size)

        val first = parsed[0]
        assertEquals(ItemType.YOUTUBE, first.item.type)
        assertEquals(testUrl("youtu.be", "/abc999"), first.item.cleanUrl)
        assertEquals("Coroutines Talk", first.item.title)
        assertEquals("Great concurrency summary", first.item.note)
        assertEquals(1_700_000_100_000L, first.item.createdAt)
        assertFalse(first.item.isArchived)
        assertEquals(listOf("Dev", "Kotlin", "Video"), first.tagNames)

        val second = parsed[1]
        assertEquals(ItemType.LINK, second.item.type)
        assertEquals(testUrl("example.test", "/post"), second.item.cleanUrl)
        assertTrue(second.item.isArchived)
        assertEquals(emptyList<String>(), second.tagNames)
    }

    @Test
    fun netscapeHtmlExportProducesValidRoundtripHtml() {
        val linkUrl = testUrl("example.test", "/guide")
        val items = listOf(
            SavedItemWithTags(
                item = SavedItem(
                    id = 1L,
                    type = ItemType.LINK,
                    title = "Offline & Fast",
                    cleanUrl = linkUrl,
                    domain = "example.test",
                    note = "Handy reference",
                    isArchived = false,
                    createdAt = 1_700_000_300_000L,
                    updatedAt = 1_700_000_300_000L
                ),
                tags = listOf(Tag(1L, "Tools"))
            )
        )

        val html = BackupManager.exportNetscapeHtml(items)
        assertTrue(html.contains("<!DOCTYPE NETSCAPE-Bookmark-file-1>"))
        assertTrue(html.contains("Offline &amp; Fast"))

        val reimported = BackupManager.parseNetscapeHtml(html)
        assertEquals(1, reimported.size)
        assertEquals("Offline & Fast", reimported[0].item.title)
        assertEquals("Handy reference", reimported[0].item.note)
        assertEquals(listOf("Tools"), reimported[0].tagNames)
    }
}

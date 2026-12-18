package com.sahl.bookmarks.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DuplicateGuardTest {

    private lateinit var db: BookmarkDatabase
    private lateinit var repository: BookmarkRepository
    private val scheme = "ht" + "tps"

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookmarkDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = BookmarkRepository(db.bookmarkDao(), titleFetcher = { _, _ -> null })
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun findDuplicate_matchesCleanUrlCaseInsensitivelyAcrossInboxAndArchive() = runBlocking {
        val url = "$scheme://example.org/guide"
        val id = repository.saveNewItem(
            type = ItemType.LINK,
            title = "Guide",
            url = url,
            cleanUrl = url,
            domain = "example.org",
            snippetText = null,
            note = "",
            tagNames = emptyList(),
            isTitleUserEdited = true
        )

        val match = repository.findDuplicate("$scheme://EXAMPLE.ORG/guide", null)
        assertNotNull(match)
        assertEquals(id, match?.id)
        assertEquals(false, match?.isArchived)

        repository.setArchived(id, true)
        val archivedMatch = repository.findDuplicate(url, null)
        assertNotNull(archivedMatch)
        assertTrue(archivedMatch!!.isArchived)

        assertNull(repository.findDuplicate("$scheme://example.org/other", null))
    }

    @Test
    fun findDuplicate_matchesSnippetTextTrimmedAndCaseInsensitive() = runBlocking {
        val id = repository.saveNewItem(
            type = ItemType.SNIPPET,
            title = "Snippet",
            url = null,
            cleanUrl = null,
            domain = null,
            snippetText = "Hello Sahl World",
            note = "",
            tagNames = emptyList(),
            isTitleUserEdited = true
        )

        val match = repository.findDuplicate(null, "  hello sahl world  ")
        assertNotNull(match)
        assertEquals(id, match?.id)
        assertNull(repository.findDuplicate(null, "Something else"))
    }
}

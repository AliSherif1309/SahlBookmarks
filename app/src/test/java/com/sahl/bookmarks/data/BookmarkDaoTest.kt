package com.sahl.bookmarks.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sahl.bookmarks.util.BackupManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BookmarkDaoTest {

    private lateinit var database: BookmarkDatabase
    private lateinit var dao: BookmarkDao

    private fun testUrl(hostAndPath: String): String = "https" + "://" + hostAndPath

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, BookmarkDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.bookmarkDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveSearchByTitleDomainNoteSnippetAndTagName() = runTest {
        dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.YOUTUBE,
                title = "Jetpack Compose Animations",
                url = testUrl("youtu.be/anim1?si=123"),
                cleanUrl = testUrl("youtu.be/anim1"),
                domain = "youtu.be",
                note = "Great spring physics explanation",
                createdAt = 1000L,
                updatedAt = 1000L
            ),
            tagNames = listOf("Android", "UI")
        )

        dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.LINK,
                title = "Room Offline Guide",
                url = testUrl("docs.android.test/room"),
                cleanUrl = testUrl("docs.android.test/room"),
                domain = "docs.android.test",
                note = "SQLite best practices",
                createdAt = 2000L,
                updatedAt = 2000L
            ),
            tagNames = listOf("Database", "Android")
        )

        dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.SNIPPET,
                title = "Arabic Quote",
                snippetText = "العلم نور والجهل ظلام",
                note = "For presentation intro",
                createdAt = 3000L,
                updatedAt = 3000L
            ),
            tagNames = listOf("Quotes")
        )

        val byTitle = dao.searchItemsOnce(isArchived = false, query = "Animations")
        assertEquals(1, byTitle.size)
        assertEquals(ItemType.YOUTUBE, byTitle.first().item.type)

        val byDomain = dao.searchItemsOnce(isArchived = false, query = "docs.android.test")
        assertEquals(1, byDomain.size)
        assertEquals("Room Offline Guide", byDomain.first().item.title)

        val byNote = dao.searchItemsOnce(isArchived = false, query = "spring physics")
        assertEquals(1, byNote.size)

        val bySnippet = dao.searchItemsOnce(isArchived = false, query = "العلم نور")
        assertEquals(1, bySnippet.size)
        assertEquals(ItemType.SNIPPET, bySnippet.first().item.type)

        val byTag = dao.searchItemsOnce(isArchived = false, query = "Database")
        assertEquals(1, byTag.size)
        assertEquals("Room Offline Guide", byTag.first().item.title)

        val androidTag = dao.findTagByName("android")
        assertNotNull(androidTag)
        val taggedAndroid = dao.searchItemsOnce(isArchived = false, tagId = androidTag!!.id)
        assertEquals(2, taggedAndroid.size)

        val onlyYoutube = dao.searchItemsOnce(isArchived = false, type = ItemType.YOUTUBE)
        assertEquals(1, onlyYoutube.size)
    }

    @Test
    fun starArchiveUnarchiveAndDeleteOperationsWork() = runTest {
        val firstId = dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.LINK,
                title = "First Item",
                cleanUrl = testUrl("example.test/1"),
                domain = "example.test",
                createdAt = 1000L,
                updatedAt = 1000L
            ),
            tagNames = listOf("ReadLater")
        )
        val secondId = dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.LINK,
                title = "Second Item",
                cleanUrl = testUrl("example.test/2"),
                domain = "example.test",
                createdAt = 2000L,
                updatedAt = 2000L
            ),
            tagNames = emptyList()
        )

        dao.setStarred(firstId, true, 3000L)
        val inboxOrdered = dao.searchItemsOnce(isArchived = false)
        assertEquals(listOf(firstId, secondId), inboxOrdered.map { it.item.id })
        assertTrue(inboxOrdered.first().item.isStarred)

        dao.setArchived(firstId, true, 4000L)
        val inboxAfterArchive = dao.searchItemsOnce(isArchived = false)
        assertEquals(listOf(secondId), inboxAfterArchive.map { it.item.id })

        val archiveItems = dao.searchItemsOnce(isArchived = true)
        assertEquals(listOf(firstId), archiveItems.map { it.item.id })
        assertTrue(archiveItems.first().item.isArchived)

        dao.setArchived(firstId, false, 5000L)
        assertFalse(dao.getItemWithTags(firstId)!!.item.isArchived)
        assertEquals(2, dao.searchItemsOnce(isArchived = false).size)

        dao.deleteItemById(firstId)
        assertNull(dao.getItemWithTags(firstId))
        assertEquals(1, dao.searchItemsOnce(isArchived = false).size)
    }

    @Test
    fun metadataFetchRespectsUserEditedTitleUnlessForced() = runTest {
        val repository = BookmarkRepository(
            dao = dao,
            backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
            titleFetcher = { _, _ -> "Fetched Page Title" }
        )

        val autoId = dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.LINK,
                title = "example.test",
                cleanUrl = testUrl("example.test/auto"),
                domain = "example.test",
                isTitleUserEdited = false,
                createdAt = 1000L,
                updatedAt = 1000L
            ),
            tagNames = emptyList()
        )

        val editedId = dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.LINK,
                title = "My Custom Title",
                cleanUrl = testUrl("example.test/custom"),
                domain = "example.test",
                isTitleUserEdited = true,
                createdAt = 2000L,
                updatedAt = 2000L
            ),
            tagNames = emptyList()
        )

        // Auto-titled item gets updated
        assertEquals("Fetched Page Title", repository.fetchAndApplyMetadata(autoId, forceRefresh = false))
        assertEquals("Fetched Page Title", dao.getItemWithTags(autoId)!!.item.title)

        // User-edited item is NOT overwritten on automatic fetch
        assertNull(repository.fetchAndApplyMetadata(editedId, forceRefresh = false))
        assertEquals("My Custom Title", dao.getItemWithTags(editedId)!!.item.title)

        // Manual refresh (forceRefresh = true) updates user-edited item on demand
        assertEquals("Fetched Page Title", repository.fetchAndApplyMetadata(editedId, forceRefresh = true))
        assertEquals("Fetched Page Title", dao.getItemWithTags(editedId)!!.item.title)
    }

    @Test
    fun jsonImportDeduplicatesByCleanUrlOrSnippetAndCreatedAt() = runTest {
        val repository = BookmarkRepository(
            dao = dao,
            backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
            titleFetcher = { _, _ -> null }
        )

        val existingUrl = testUrl("example.test/same")
        dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.LINK,
                title = "Existing Link",
                cleanUrl = existingUrl,
                domain = "example.test",
                createdAt = 5000L,
                updatedAt = 5000L
            ),
            tagNames = listOf("Existing")
        )
        dao.saveItemWithTags(
            item = SavedItem(
                type = ItemType.SNIPPET,
                title = "Existing Snippet",
                snippetText = "Keep offline",
                createdAt = 6000L,
                updatedAt = 6000L
            ),
            tagNames = emptyList()
        )

        val payload = BackupManager.exportJson(
            listOf(
                SavedItemWithTags(
                    item = SavedItem(
                        type = ItemType.LINK,
                        title = "Existing Link",
                        cleanUrl = existingUrl,
                        domain = "example.test",
                        createdAt = 5000L,
                        updatedAt = 5000L
                    ),
                    tags = listOf(Tag(1L, "Existing"))
                ),
                SavedItemWithTags(
                    item = SavedItem(
                        type = ItemType.SNIPPET,
                        title = "Existing Snippet",
                        snippetText = "Keep offline",
                        createdAt = 6000L,
                        updatedAt = 6000L
                    ),
                    tags = emptyList()
                ),
                SavedItemWithTags(
                    item = SavedItem(
                        type = ItemType.LINK,
                        title = "Brand New Link",
                        cleanUrl = testUrl("example.test/new"),
                        domain = "example.test",
                        createdAt = 7000L,
                        updatedAt = 7000L
                    ),
                    tags = listOf(Tag(2L, "Imported"))
                )
            )
        )

        val result = repository.importJson(payload)
        assertEquals(1, result.importedCount)
        assertEquals(2, result.skippedDuplicates)
        assertEquals(3, dao.getAllItemsWithTagsOnce().size)
    }
}

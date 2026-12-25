package com.sahl.bookmarks.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StarterCategorySeedingTest {

    private lateinit var db: BookmarkDatabase
    private lateinit var repo: BookmarkRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BookmarkDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = BookmarkRepository(db.bookmarkDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seedStarterCategoryIfNeeded_seedsOnceAndRespectsFlag() = runTest {
        var seeded = false

        val firstRun = repo.seedStarterCategoryIfNeeded(
            tagName = "Benefits & Lessons",
            alreadySeeded = seeded,
            markSeeded = { seeded = true }
        )
        assertTrue(firstRun)
        assertTrue(seeded)
        assertEquals(listOf("Benefits & Lessons"), repo.getAllTags().map { it.name })

        // User deletes the starter category.
        val tagId = repo.getAllTags().single().id
        repo.deleteTag(tagId)
        assertTrue(repo.getAllTags().isEmpty())

        // Subsequent launch must NOT recreate it.
        val secondRun = repo.seedStarterCategoryIfNeeded(
            tagName = "Benefits & Lessons",
            alreadySeeded = seeded,
            markSeeded = { seeded = true }
        )
        assertFalse(secondRun)
        assertTrue(repo.getAllTags().isEmpty())
    }

    @Test
    fun seedStarterCategoryIfNeeded_doesNotDuplicateExistingArabicTag() = runTest {
        repo.createTag("فوائد ودروس")
        var seeded = false

        val ran = repo.seedStarterCategoryIfNeeded(
            tagName = "فوائد ودروس",
            alreadySeeded = seeded,
            markSeeded = { seeded = true }
        )
        assertTrue(ran)
        assertTrue(seeded)
        assertEquals(listOf("فوائد ودروس"), repo.getAllTags().map { it.name })
    }
}

package com.sahl.bookmarks

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sahl.bookmarks.data.BookmarkDatabase
import com.sahl.bookmarks.data.BookmarkRepository
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.SmartFilter
import com.sahl.bookmarks.data.SortOrder
import com.sahl.bookmarks.data.Tag
import com.sahl.bookmarks.util.BackupManager
import com.sahl.bookmarks.util.FetchedMetadata
import com.sahl.bookmarks.util.MetadataFetcher
import com.sahl.bookmarks.util.ParsedCapture
import com.sahl.bookmarks.util.ShareFormatter
import com.sahl.bookmarks.util.TagSuggester
import com.sahl.bookmarks.util.TimeFormatter
import com.sahl.bookmarks.util.UrlCleaner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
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
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SahlBookmarksUpgradeTest {

    private lateinit var database: BookmarkDatabase
    private lateinit var repository: BookmarkRepository

    private fun testUrl(hostAndPath: String): String = "https" + "://" + hostAndPath

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, BookmarkDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = BookmarkRepository(
            dao = database.bookmarkDao(),
            backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
            metadataFetcher = { type, url ->
                when (type) {
                    ItemType.YOUTUBE -> FetchedMetadata(
                        title = "Fetched YT Title",
                        description = null,
                        authorName = "Channel Alpha"
                    )
                    else -> FetchedMetadata(
                        title = "Fetched Article Title",
                        description = "Concise summary of the offline article.",
                        authorName = "Example Author"
                    )
                }
            },
            articleFetcher = {
                "First paragraph of the saved offline article with enough words to estimate reading time properly. " +
                    "Second paragraph discussing offline-first design and zero cloud dependencies in detail."
            }
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun urlCleanerExtractsYoutubeTimestampAndMultipleUrls() {
        val yt1 = testUrl("www.youtube.com/watch?v=abc123&t=125&ab_channel=Dev&gclid=999")
        val cleaned = UrlCleaner.cleanUrl(yt1)
        assertEquals(testUrl("www.youtube.com/watch?v=abc123&t=125"), cleaned)
        assertEquals("2:05", UrlCleaner.extractYouTubeTimestamp(cleaned))

        val yt2 = testUrl("youtu.be/xyz987?t=1h2m3s")
        assertEquals("1:02:03", UrlCleaner.extractYouTubeTimestamp(yt2))
        assertNull(UrlCleaner.extractYouTubeTimestamp(testUrl("example.test/post?t=90")))

        val block = """
            Check these links:
            ${testUrl("example.test/one?utm_source=x")}
            ${testUrl("example.test/one?fbclid=dup")}
            ${testUrl("github.com/user/repo")}
        """.trimIndent()
        val multi = UrlCleaner.extractMultipleUrls(block)
        assertEquals(2, multi.size)
    }

    @Test
    fun metadataFetcherExtractsDescriptionAuthorAndReadableArticle() {
        val html = """
            <html>
              <head>
                <title>Offline Craft &amp; Speed</title>
                <meta property="og:description" content="A deep dive into fast local-first apps." />
                <meta name="author" content="Sahl Engineering" />
              </head>
              <body>
                <nav>Home | About | Login</nav>
                <script>console.log('ignore me');</script>
                <article>
                  <h1>Offline Craft</h1>
                  <p>Building offline-first mobile tools gives users full control over their data and instant speed everywhere.</p>
                  <p>Zero logins, zero trackers, and clean reading experiences make bookmarks genuinely useful again.</p>
                </article>
                <footer>Copyright 2026</footer>
              </body>
            </html>
        """.trimIndent()

        val meta = MetadataFetcher.extractMetadataFromHtml(html)
        assertEquals("Offline Craft & Speed", meta.title)
        assertEquals("A deep dive into fast local-first apps.", meta.description)
        assertEquals("Sahl Engineering", meta.authorName)

        val readable = MetadataFetcher.extractReadableTextFromHtml(html)
        assertNotNull(readable)
        assertTrue(readable!!.contains("Building offline-first mobile tools"))
        assertFalse(readable.contains("console.log"))
        assertFalse(readable.contains("Home | About"))
        assertTrue(MetadataFetcher.estimateReadingTimeMinutes(readable) >= 1)

        val ytMeta = MetadataFetcher.parseYouTubeOEmbed("""{"title":"Coroutines","author_name":"Kotlin"}""")
        assertEquals("Coroutines", ytMeta?.title)
        assertEquals("Kotlin", ytMeta?.authorName)
    }

    @Test
    fun tagSuggesterMatchesExistingTagsAndDomainsOffline() {
        val parsed = ParsedCapture(
            type = ItemType.LINK,
            title = "Jetpack Compose Guide",
            rawUrl = testUrl("github.com/android/compose"),
            cleanUrl = testUrl("github.com/android/compose"),
            domain = "github.com",
            snippetText = null
        )
        val suggestions = TagSuggester.suggest(
            parsed = parsed,
            availableTags = listOf(Tag(1L, "Compose"), Tag(2L, "Cooking")),
            alreadySelected = emptySet(),
            starterBenefitsTag = "Benefits & Lessons"
        )
        assertTrue("Compose" in suggestions)
        assertTrue("Dev" in suggestions)
        assertFalse("Cooking" in suggestions)

        val islamicParsed = ParsedCapture(
            type = ItemType.LINK,
            title = "Beneficial Knowledge",
            rawUrl = testUrl("islamqa.info/en/answers/1"),
            cleanUrl = testUrl("islamqa.info/en/answers/1"),
            domain = "islamqa.info",
            snippetText = null
        )
        val islamicSuggestions = TagSuggester.suggest(
            parsed = islamicParsed,
            availableTags = emptyList(),
            alreadySelected = emptySet(),
            starterBenefitsTag = "فوائد ودروس"
        )
        assertTrue("فوائد ودروس" in islamicSuggestions)
    }

    @Test
    fun backupManagerV2RoundtripAndMarkdownExportWork() {
        val url = testUrl("example.test/offline")
        val entry = SavedItemWithTags(
            item = SavedItem(
                id = 1L,
                type = ItemType.LINK,
                title = "Local-First Manifesto",
                url = url,
                cleanUrl = url,
                domain = "example.test",
                note = "Must re-read",
                isStarred = true,
                isArchived = false,
                createdAt = 1_700_000_000_000L,
                updatedAt = 1_700_000_000_000L,
                description = "Why local software wins.",
                authorName = "Ink & Switch",
                isRead = true,
                openCount = 4,
                lastOpenedAt = 1_700_000_500_000L,
                offlineContent = "Full offline article text stored locally.",
                readingTimeMinutes = 5
            ),
            tags = listOf(Tag(1L, "Architecture"))
        )

        val json = BackupManager.exportJson(listOf(entry))
        val parsed = BackupManager.parseJson(json)
        assertEquals(1, parsed.size)
        val restored = parsed.first().item
        assertEquals("Why local software wins.", restored.description)
        assertEquals("Ink & Switch", restored.authorName)
        assertTrue(restored.isRead)
        assertEquals(4, restored.openCount)
        assertEquals(1_700_000_500_000L, restored.lastOpenedAt)
        assertEquals("Full offline article text stored locally.", restored.offlineContent)
        assertEquals(5, restored.readingTimeMinutes)

        val md = BackupManager.exportMarkdown(listOf(entry))
        assertTrue(md.contains("# Sahl Bookmarks"))
        assertTrue(md.contains("[Local-First Manifesto]($url)"))
        assertTrue(md.contains("**Note:** Must re-read"))
        assertTrue(md.contains("#Architecture"))

        val multiShare = ShareFormatter.formatMultiple(listOf(entry, entry))
        assertTrue(multiShare.contains("\n\n---\n\n"))
    }

    @Test
    fun sortOrderMostOpenedAndRecentlyOpenedWork() {
        val a = SavedItemWithTags(
            item = SavedItem(id = 1L, type = ItemType.LINK, title = "A", openCount = 1, lastOpenedAt = 5000L, createdAt = 1000L),
            tags = emptyList()
        )
        val b = SavedItemWithTags(
            item = SavedItem(id = 2L, type = ItemType.LINK, title = "B", openCount = 10, lastOpenedAt = 2000L, createdAt = 1000L),
            tags = emptyList()
        )
        assertEquals(listOf(2L, 1L), SortOrder.MOST_OPENED.sortEntries(listOf(a, b)).map { it.item.id })
        assertEquals(listOf(1L, 2L), SortOrder.RECENTLY_OPENED.sortEntries(listOf(a, b)).map { it.item.id })
    }

    @Test
    fun timeFormatterSupportsEnglishAndArabic() {
        val now = 1_700_000_000_000L
        assertEquals("Just now", TimeFormatter.formatRelative(now - 10_000L, now, Locale.ENGLISH))
        assertEquals("الآن", TimeFormatter.formatRelative(now - 10_000L, now, Locale("ar")))
        assertEquals("2h ago", TimeFormatter.formatRelative(now - 7_200_000L, now, Locale.ENGLISH))
        assertEquals("منذ 2 س", TimeFormatter.formatRelative(now - 7_200_000L, now, Locale("ar")))
    }

    @Test
    fun repositorySmartFiltersMultiTagDomainsOfflineCopyMergeAndBatchWork() = runTest {
        val id1 = repository.saveNewItem(
            type = ItemType.LINK,
            title = "Alpha",
            url = testUrl("github.com/a"),
            cleanUrl = testUrl("github.com/a"),
            domain = "github.com",
            snippetText = null,
            note = "Key repo",
            tagNames = listOf("Dev", "Kotlin"),
            isTitleUserEdited = true
        )
        val id2 = repository.saveNewItem(
            type = ItemType.LINK,
            title = "Beta",
            url = testUrl("docs.example.test/b"),
            cleanUrl = testUrl("docs.example.test/b"),
            domain = "docs.example.test",
            snippetText = null,
            note = "",
            tagNames = emptyList(),
            isTitleUserEdited = true
        )

        // Save offline copy & record open on id1
        assertTrue(repository.fetchAndSaveOfflineContent(id1))
        repository.recordOpen(id1)
        val item1 = repository.getItemWithTags(id1)!!.item
        assertTrue(item1.isRead)
        assertEquals(1, item1.openCount)
        assertNotNull(item1.offlineContent)
        assertTrue(item1.readingTimeMinutes >= 1)

        // Smart filters
        val unread = repository.observeItems(isArchived = false, type = null, smartFilter = SmartFilter.UNREAD).first()
        assertEquals(listOf(id2), unread.map { it.item.id })

        val offline = repository.observeItems(isArchived = false, type = null, smartFilter = SmartFilter.OFFLINE_SAVED).first()
        assertEquals(listOf(id1), offline.map { it.item.id })

        val untagged = repository.observeItems(isArchived = false, type = null, smartFilter = SmartFilter.UNTAGGED).first()
        assertEquals(listOf(id2), untagged.map { it.item.id })

        val withNotes = repository.observeItems(isArchived = false, type = null, smartFilter = SmartFilter.HAS_NOTES).first()
        assertEquals(listOf(id1), withNotes.map { it.item.id })

        // Multi-tag AND filter
        val devTag = database.bookmarkDao().findTagByName("Dev")!!
        val kotlinTag = database.bookmarkDao().findTagByName("Kotlin")!!
        val bothTags = repository.observeItems(
            isArchived = false,
            type = null,
            selectedTagIds = setOf(devTag.id, kotlinTag.id)
        ).first()
        assertEquals(listOf(id1), bothTags.map { it.item.id })

        // Domain filter & domain counts
        val domains = repository.observeDomainsWithCount().first()
        assertEquals(2, domains.size)
        val githubOnly = repository.observeItems(isArchived = false, type = null, domainFilter = "github.com").first()
        assertEquals(listOf(id1), githubOnly.map { it.item.id })

        // Merge duplicate
        assertTrue(repository.mergeIntoExisting(id1, "Second thought", listOf("Android"), starIfRequested = true))
        val merged = repository.getItemWithTags(id1)!!
        assertTrue(merged.item.isStarred)
        assertTrue(merged.item.note.contains("Key repo"))
        assertTrue(merged.item.note.contains("Second thought"))
        assertTrue(merged.tags.any { it.name == "Android" })

        // Bulk multi-URL import (1 duplicate + 2 new)
        val bulkRes = repository.saveMultipleUrls(
            rawUrls = listOf(
                testUrl("github.com/a"),
                testUrl("github.com/new1"),
                testUrl("github.com/new2")
            ),
            tagNames = listOf("Batch")
        )
        assertEquals(2, bulkRes.importedCount)
        assertEquals(1, bulkRes.skippedDuplicates)

        // Clear offline copy
        repository.clearOfflineContent(id1)
        assertNull(repository.getItemWithTags(id1)!!.item.offlineContent)
    }
}

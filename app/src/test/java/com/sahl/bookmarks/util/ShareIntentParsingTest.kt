package com.sahl.bookmarks.util

import android.content.Intent
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.extractShareIntentInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShareIntentParsingTest {

    private fun testUrl(host: String, pathAndQuery: String): String =
        "https" + "://" + host + pathAndQuery

    @Test
    fun extractsActionSendWithUrlAndSubject() {
        val rawUrl = testUrl("example.test", "/post?utm_source=telegram")
        val cleanUrl = testUrl("example.test", "/post")
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, rawUrl)
            putExtra(Intent.EXTRA_SUBJECT, "Useful Article")
        }

        val extracted = extractShareIntentInput(intent)
        assertNotNull(extracted)
        val parsed = UrlCleaner.parseSharedInput(extracted!!.rawText, extracted.subject)
        assertEquals(ItemType.LINK, parsed.type)
        assertEquals("Useful Article", parsed.title)
        assertEquals(cleanUrl, parsed.cleanUrl)
        assertEquals("example.test", parsed.domain)
        assertNull(parsed.snippetText)
    }

    @Test
    fun extractsActionSendPlainTextAsSnippet() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/*"
            putExtra(Intent.EXTRA_TEXT, "Important Telegram quote without any URL")
        }

        val extracted = extractShareIntentInput(intent)
        assertNotNull(extracted)
        val parsed = UrlCleaner.parseSharedInput(extracted!!.rawText, extracted.subject)
        assertEquals(ItemType.SNIPPET, parsed.type)
        assertEquals("Important Telegram quote without any URL", parsed.title)
        assertEquals("Important Telegram quote without any URL", parsed.snippetText)
        assertNull(parsed.rawUrl)
        assertNull(parsed.cleanUrl)
    }

    @Test
    fun fallsBackToSubjectWhenExtraTextMissing() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Saved subject line only")
        }

        val extracted = extractShareIntentInput(intent)
        assertNotNull(extracted)
        val parsed = UrlCleaner.parseSharedInput(extracted!!.rawText, extracted.subject)
        assertEquals(ItemType.SNIPPET, parsed.type)
        assertEquals("Saved subject line only", parsed.title)
        assertEquals("Saved subject line only", parsed.snippetText)
    }

    @Test
    fun extractsActionProcessTextPlainTextAsSnippet() {
        val intent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_PROCESS_TEXT, "Selected snippet from browser" as CharSequence)
        }

        val extracted = extractShareIntentInput(intent)
        assertNotNull(extracted)
        val parsed = UrlCleaner.parseSharedInput(extracted!!.rawText, extracted.subject)
        assertEquals(ItemType.SNIPPET, parsed.type)
        assertEquals("Selected snippet from browser", parsed.title)
        assertEquals("Selected snippet from browser", parsed.snippetText)
        assertNull(parsed.cleanUrl)
    }

    @Test
    fun extractsActionProcessTextContainingUrlAsLink() {
        val rawUrl = testUrl("youtu.be", "/abc123?si=track1")
        val cleanUrl = testUrl("youtu.be", "/abc123")
        val intent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_PROCESS_TEXT, "Check $rawUrl" as CharSequence)
        }

        val extracted = extractShareIntentInput(intent)
        assertNotNull(extracted)
        val parsed = UrlCleaner.parseSharedInput(extracted!!.rawText, extracted.subject)
        assertEquals(ItemType.YOUTUBE, parsed.type)
        assertEquals(cleanUrl, parsed.cleanUrl)
        assertEquals("youtu.be", parsed.domain)
    }

    @Test
    fun returnsNullForEmptyOrNullIntent() {
        assertNull(extractShareIntentInput(null))
        assertNull(extractShareIntentInput(Intent(Intent.ACTION_SEND)))
        assertNull(
            extractShareIntentInput(
                Intent(Intent.ACTION_PROCESS_TEXT).apply {
                    putExtra(Intent.EXTRA_PROCESS_TEXT, "   ")
                }
            )
        )
    }
}

package com.sahl.bookmarks.util

import com.sahl.bookmarks.data.ItemType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlCleanerTest {

    private fun testUrl(host: String, pathAndQuery: String): String =
        "https" + "://" + host + pathAndQuery

    @Test
    fun stripsAllConfiguredTrackingParametersAndKeepsMeaningfulParams() {
        val host = "www" + ".youtube.com"
        val raw = testUrl(
            host,
            "/watch?v=abc12345&si=track123&feature=shared&pp=ygUIdGVzdA%3D%3D&t=42s&utm_source=telegram&utm_medium=social"
        )
        val cleaned = UrlCleaner.cleanUrl(raw)
        assertEquals(testUrl(host, "/watch?v=abc12345&t=42s"), cleaned)
    }

    @Test
    fun stripsFbclidIgshidRefAndRemovesEmptyQueryQuestionMark() {
        val raw = testUrl(
            "example.test",
            "/article/offline-first?fbclid=IwAR123&igshid=xyz&ref=homepage&utm_campaign=launch#section-2"
        )
        val cleaned = UrlCleaner.cleanUrl(raw)
        assertEquals(testUrl("example.test", "/article/offline-first#section-2"), cleaned)
    }

    @Test
    fun classifiesYoutubeVariantsCorrectly() {
        assertEquals(ItemType.YOUTUBE, UrlCleaner.classifyUrl(testUrl("youtu.be", "/abc123?si=xyz")))
        assertEquals(ItemType.YOUTUBE, UrlCleaner.classifyUrl(testUrl("m.youtube.com", "/watch?v=abc123")))
        assertEquals(ItemType.YOUTUBE, UrlCleaner.classifyUrl(testUrl("music.youtube.com", "/watch?v=abc123")))
        assertEquals(ItemType.YOUTUBE, UrlCleaner.classifyUrl(testUrl("www" + ".youtube.com", "/shorts/abc123")))
    }

    @Test
    fun classifiesGeneralLinksAndPlainTextSnippets() {
        assertEquals(ItemType.LINK, UrlCleaner.classifyUrl(testUrl("docs.example.test", "/compose")))
        assertEquals(ItemType.SNIPPET, UrlCleaner.classifyUrl(null))
        assertEquals(ItemType.SNIPPET, UrlCleaner.classifyUrl("   "))
    }

    @Test
    fun parsesYoutubeSharedTextWithTitleAndTrackingSi() {
        val parsed = UrlCleaner.parseSharedInput(
            rawText = "Kotlin Coroutines Deep Dive " + testUrl("youtu.be", "/xyz987?si=trackme123"),
            rawSubject = null
        )
        assertEquals(ItemType.YOUTUBE, parsed.type)
        assertEquals("Kotlin Coroutines Deep Dive", parsed.title)
        assertEquals(testUrl("youtu.be", "/xyz987"), parsed.cleanUrl)
        assertEquals("youtu.be", parsed.domain)
        assertNull(parsed.snippetText)
    }

    @Test
    fun parsesChromeShareWithSubjectAndTrackingParams() {
        val host = "www" + ".kotlin.test"
        val parsed = UrlCleaner.parseSharedInput(
            rawText = testUrl(host, "/docs/home.html?utm_source=chrome&ref=share"),
            rawSubject = "Kotlin Docs"
        )
        assertEquals(ItemType.LINK, parsed.type)
        assertEquals("Kotlin Docs", parsed.title)
        assertEquals(testUrl(host, "/docs/home.html"), parsed.cleanUrl)
        assertEquals("kotlin.test", parsed.domain)
    }

    @Test
    fun parsesPlainTextSnippetWhenNoUrlPresent() {
        val parsed = UrlCleaner.parseSharedInput(
            rawText = "Remember to check Room offline search.\nSecond line of snippet.",
            rawSubject = null
        )
        assertEquals(ItemType.SNIPPET, parsed.type)
        assertEquals("Remember to check Room offline search.", parsed.title)
        assertNull(parsed.rawUrl)
        assertNull(parsed.cleanUrl)
        assertNull(parsed.domain)
        assertEquals("Remember to check Room offline search.\nSecond line of snippet.", parsed.snippetText)
    }
}

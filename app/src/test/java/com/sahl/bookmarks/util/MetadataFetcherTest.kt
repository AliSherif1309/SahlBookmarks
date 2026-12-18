package com.sahl.bookmarks.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MetadataFetcherTest {

    @Test
    fun extractsTitleTagAndDecodesHtmlEntities() {
        val html = """
            <!doctype html>
            <html>
              <head>
                <title>  Kotlin &amp; Compose &#39;Offline-First&#39; Guide  </title>
              </head>
              <body></body>
            </html>
        """.trimIndent()

        assertEquals(
            "Kotlin & Compose 'Offline-First' Guide",
            MetadataFetcher.extractTitleFromHtml(html)
        )
    }

    @Test
    fun fallsBackToOgTitleWhenTitleTagMissing() {
        val html = """
            <html>
              <head>
                <meta property="og:title" content="دليل حفظ الروابط &#x2014; سهل" />
              </head>
            </html>
        """.trimIndent()

        assertEquals(
            "دليل حفظ الروابط — سهل",
            MetadataFetcher.extractTitleFromHtml(html)
        )
    }

    @Test
    fun parsesYouTubeOEmbedJsonTitle() {
        val json = """{"title":"Room Database Deep Dive","author_name":"Android Developers"}"""
        assertEquals("Room Database Deep Dive", MetadataFetcher.parseYouTubeOEmbedTitle(json))
        assertNull(MetadataFetcher.parseYouTubeOEmbedTitle("not json"))
    }

    @Test
    fun stripsTrailingYouTubeSuffix() {
        assertEquals("Jetpack Compose Basics", MetadataFetcher.stripYouTubeSuffix("Jetpack Compose Basics - YouTube"))
        assertEquals("No Suffix Title", MetadataFetcher.stripYouTubeSuffix("No Suffix Title"))
    }
}

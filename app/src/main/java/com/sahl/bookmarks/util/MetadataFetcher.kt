package com.sahl.bookmarks.util

import com.sahl.bookmarks.data.ItemType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.Charset

data class FetchedMetadata(
    val title: String? = null,
    val description: String? = null,
    val authorName: String? = null
)

object MetadataFetcher {

    private const val CONNECT_TIMEOUT_MS = 3_500
    private const val READ_TIMEOUT_MS = 4_000
    private const val MAX_HEAD_BYTES = 65_536
    private const val MAX_ARTICLE_BYTES = 262_144
    private const val MAX_REDIRECTS = 3
    private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) SahlBookmarks/1.0"

    private val TITLE_TAG_REGEX = Regex(
        """<title\b[^>]*>(.*?)</title>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val OG_TITLE_REGEX_1 = Regex(
        """<meta\b[^>]*\b(?:property|name)\s*=\s*["'](?:og:title|twitter:title)["'][^>]*\bcontent\s*=\s*["']([^"']+)["']""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val OG_TITLE_REGEX_2 = Regex(
        """<meta\b[^>]*\bcontent\s*=\s*["']([^"']+)["'][^>]*\b(?:property|name)\s*=\s*["'](?:og:title|twitter:title)["']""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val DESC_REGEX_1 = Regex(
        """<meta\b[^>]*\b(?:property|name)\s*=\s*["'](?:og:description|twitter:description|description)["'][^>]*\bcontent\s*=\s*["']([^"']+)["']""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val DESC_REGEX_2 = Regex(
        """<meta\b[^>]*\bcontent\s*=\s*["']([^"']+)["'][^>]*\b(?:property|name)\s*=\s*["'](?:og:description|twitter:description|description)["']""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val AUTHOR_REGEX_1 = Regex(
        """<meta\b[^>]*\b(?:property|name)\s*=\s*["'](?:author|article:author|og:site_name)["'][^>]*\bcontent\s*=\s*["']([^"']+)["']""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val AUTHOR_REGEX_2 = Regex(
        """<meta\b[^>]*\bcontent\s*=\s*["']([^"']+)["'][^>]*\b(?:property|name)\s*=\s*["'](?:author|article:author|og:site_name)["']""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val NUMERIC_ENTITY_REGEX = Regex("""&#(\d+);""")
    private val HEX_ENTITY_REGEX = Regex("""&#x([0-9a-fA-F]+);""")
    private val WHITESPACE_REGEX = Regex("""\s+""")

    // Offline readable article extraction regexes
    private val STRIP_BLOCK_ELEMENTS = Regex(
        """<(script|style|noscript|svg|nav|footer|header|aside|form|iframe|template)\b[^>]*>.*?</\1>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val HTML_COMMENT_REGEX = Regex("""<!--.*?-->""", setOf(RegexOption.DOT_MATCHES_ALL))
    private val ARTICLE_TAG_REGEX = Regex("""<article\b[^>]*>(.*?)</article>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val MAIN_TAG_REGEX = Regex("""<main\b[^>]*>(.*?)</main>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val BODY_TAG_REGEX = Regex("""<body\b[^>]*>(.*?)</body>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val BLOCK_BREAK_REGEX = Regex("""</?(?:p|div|h[1-6]|li|blockquote|tr|section|hr|br)\b[^>]*>""", RegexOption.IGNORE_CASE)
    private val ANY_TAG_REGEX = Regex("""<[^>]+>""")
    private val MULTI_NEWLINE_REGEX = Regex("""\n{3,}""")
    private val INLINE_SPACE_REGEX = Regex("""[ \t\r]+""")

    suspend fun fetchTitle(type: ItemType, url: String): String? =
        fetchMetadata(type, url)?.title

    suspend fun fetchMetadata(type: ItemType, url: String): FetchedMetadata? = withContext(Dispatchers.IO) {
        if (type == ItemType.SNIPPET) return@withContext null
        val trimmed = url.trim()
        if (!isAllowedHttpUrl(trimmed)) return@withContext null

        if (type == ItemType.YOUTUBE) {
            val oEmbed = fetchYouTubeOEmbed(trimmed)
            if (oEmbed != null && !oEmbed.title.isNullOrBlank()) {
                return@withContext oEmbed
            }
        }

        val html = fetchLimitedText(trimmed, maxBytes = MAX_HEAD_BYTES, stopAtClosingHead = true)
            ?: return@withContext null
        val meta = extractMetadataFromHtml(html)
        if (meta.title == null && meta.description == null && meta.authorName == null) {
            return@withContext null
        }
        val cleanedTitle = meta.title?.let { if (type == ItemType.YOUTUBE) stripYouTubeSuffix(it) else it }
        meta.copy(title = cleanedTitle)
    }

    suspend fun fetchOfflineArticle(url: String): String? = withContext(Dispatchers.IO) {
        val trimmed = url.trim()
        if (!isAllowedHttpUrl(trimmed)) return@withContext null
        val html = fetchLimitedText(trimmed, maxBytes = MAX_ARTICLE_BYTES, stopAtClosingHead = false)
            ?: return@withContext null
        extractReadableTextFromHtml(html)
    }

    fun estimateReadingTimeMinutes(text: String?): Int {
        if (text.isNullOrBlank()) return 0
        val words = text.trim().split(WHITESPACE_REGEX).count { it.isNotEmpty() }
        if (words < 20) return 0
        return ((words + 199) / 200).coerceAtLeast(1)
    }

    private fun fetchYouTubeOEmbed(videoUrl: String): FetchedMetadata? {
        return try {
            val encoded = URLEncoder.encode(videoUrl, "UTF-8")
            val host = listOf("www", "youtube", "com").joinToString(".")
            val endpoint = "https" + "://" + host + "/oembed?url=$encoded&format=json"
            val body = fetchLimitedText(endpoint, maxBytes = MAX_HEAD_BYTES, stopAtClosingHead = false)
                ?: return null
            parseYouTubeOEmbed(body)
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseYouTubeOEmbed(jsonText: String): FetchedMetadata? {
        return try {
            val obj = JSONObject(jsonText)
            val title = normalizeText(obj.optString("title", ""), maxLen = 160)
            val author = normalizeText(obj.optString("author_name", ""), maxLen = 80)
            if (title == null && author == null) null else FetchedMetadata(
                title = title,
                description = null,
                authorName = author
            )
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseYouTubeOEmbedTitle(jsonText: String): String? =
        parseYouTubeOEmbed(jsonText)?.title

    internal fun extractTitleFromHtml(html: String): String? {
        val titleMatch = TITLE_TAG_REGEX.find(html)?.groupValues?.getOrNull(1)
        val decodedTitle = titleMatch?.let { normalizeText(decodeHtmlEntities(it), maxLen = 160) }
        if (!decodedTitle.isNullOrBlank()) return decodedTitle

        val ogMatch = OG_TITLE_REGEX_1.find(html)?.groupValues?.getOrNull(1)
            ?: OG_TITLE_REGEX_2.find(html)?.groupValues?.getOrNull(1)
        return ogMatch?.let { normalizeText(decodeHtmlEntities(it), maxLen = 160) }
    }

    internal fun extractMetadataFromHtml(html: String): FetchedMetadata {
        val title = extractTitleFromHtml(html)
        val rawDesc = DESC_REGEX_1.find(html)?.groupValues?.getOrNull(1)
            ?: DESC_REGEX_2.find(html)?.groupValues?.getOrNull(1)
        val description = rawDesc?.let { normalizeText(decodeHtmlEntities(it), maxLen = 280) }

        val rawAuthor = AUTHOR_REGEX_1.find(html)?.groupValues?.getOrNull(1)
            ?: AUTHOR_REGEX_2.find(html)?.groupValues?.getOrNull(1)
        val authorName = rawAuthor?.let { normalizeText(decodeHtmlEntities(it), maxLen = 80) }

        return FetchedMetadata(
            title = title,
            description = description,
            authorName = authorName
        )
    }

    internal fun extractReadableTextFromHtml(html: String): String? {
        val noComments = HTML_COMMENT_REGEX.replace(html, " ")
        val cleanedHtml = STRIP_BLOCK_ELEMENTS.replace(noComments, " ")

        val articleCandidate = ARTICLE_TAG_REGEX.find(cleanedHtml)?.groupValues?.getOrNull(1)
        val mainCandidate = MAIN_TAG_REGEX.find(cleanedHtml)?.groupValues?.getOrNull(1)
        val bodyCandidate = BODY_TAG_REGEX.find(cleanedHtml)?.groupValues?.getOrNull(1)

        val chosen = listOfNotNull(articleCandidate, mainCandidate, bodyCandidate, cleanedHtml)
            .firstOrNull { candidate ->
                ANY_TAG_REGEX.replace(candidate, " ").trim().length >= 160
            } ?: bodyCandidate ?: cleanedHtml

        val withBreaks = BLOCK_BREAK_REGEX.replace(chosen, "\n")
        val stripped = ANY_TAG_REGEX.replace(withBreaks, " ")
        val decoded = decodeHtmlEntities(stripped)

        val lines = decoded.lineSequence()
            .map { INLINE_SPACE_REGEX.replace(it, " ").trim() }
            .filter { it.isNotEmpty() }
            .toList()

        if (lines.isEmpty()) return null
        val joined = lines.joinToString("\n\n")
        val compact = MULTI_NEWLINE_REGEX.replace(joined, "\n\n").trim()
        return compact.takeIf { it.length >= 40 }?.take(60_000)
    }

    internal fun stripYouTubeSuffix(title: String): String {
        val cleaned = title.trim()
        return if (cleaned.endsWith(" - YouTube", ignoreCase = true)) {
            cleaned.dropLast(" - YouTube".length).trim().ifEmpty { cleaned }
        } else {
            cleaned
        }
    }

    internal fun decodeHtmlEntities(input: String): String {
        var result = input
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&hellip;", "…")

        result = NUMERIC_ENTITY_REGEX.replace(result) { match ->
            val code = match.groupValues[1].toIntOrNull()
            if (code != null && Character.isValidCodePoint(code)) {
                String(Character.toChars(code))
            } else {
                match.value
            }
        }

        result = HEX_ENTITY_REGEX.replace(result) { match ->
            val code = match.groupValues[1].toIntOrNull(16)
            if (code != null && Character.isValidCodePoint(code)) {
                String(Character.toChars(code))
            } else {
                match.value
            }
        }
        return result
    }

    private fun normalizeText(raw: String, maxLen: Int): String? {
        val collapsed = WHITESPACE_REGEX.replace(raw, " ").trim()
        return collapsed.takeIf { it.isNotEmpty() }?.take(maxLen)
    }

    private fun isAllowedHttpUrl(url: String): Boolean {
        return try {
            val scheme = URI(url).scheme?.lowercase()
            scheme == "http" || scheme == "https"
        } catch (_: Exception) {
            false
        }
    }

    private fun fetchLimitedText(
        startUrl: String,
        maxBytes: Int,
        stopAtClosingHead: Boolean
    ): String? {
        var currentUrl = startUrl
        repeat(MAX_REDIRECTS + 1) {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(currentUrl).openConnection() as? HttpURLConnection) ?: return null
                connection.instanceFollowRedirects = false
                connection.requestMethod = "GET"
                connection.connectTimeout = CONNECT_TIMEOUT_MS
                connection.readTimeout = READ_TIMEOUT_MS
                connection.setRequestProperty("User-Agent", USER_AGENT)
                connection.setRequestProperty("Accept", "text/html,application/json;q=0.9,*/*;q=0.5")

                val code = connection.responseCode
                if (code in 300..399) {
                    val location = connection.getHeaderField("Location") ?: return null
                    val resolved = URI(currentUrl).resolve(location).toString()
                    if (!isAllowedHttpUrl(resolved)) return null
                    currentUrl = resolved
                    return@repeat
                }

                if (code !in 200..299) return null

                val charset = parseCharset(connection.contentType)
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                var totalRead = 0

                connection.inputStream.use { stream ->
                    while (totalRead < maxBytes) {
                        val toRead = minOf(buffer.size, maxBytes - totalRead)
                        val read = stream.read(buffer, 0, toRead)
                        if (read <= 0) break
                        out.write(buffer, 0, read)
                        totalRead += read

                        if (stopAtClosingHead && totalRead >= 512) {
                            val partial = out.toString(charset.name())
                            if (partial.contains("</head>", ignoreCase = true)) {
                                return partial
                            }
                        }
                    }
                }
                return out.toString(charset.name())
            } catch (_: Exception) {
                return null
            } finally {
                connection?.disconnect()
            }
        }
        return null
    }

    private fun parseCharset(contentType: String?): Charset {
        if (contentType.isNullOrBlank()) return Charsets.UTF_8
        val match = Regex("""charset\s*=\s*["']?([^;"'\s]+)""", RegexOption.IGNORE_CASE)
            .find(contentType)
            ?.groupValues
            ?.getOrNull(1)
        return try {
            if (!match.isNullOrBlank()) Charset.forName(match) else Charsets.UTF_8
        } catch (_: Exception) {
            Charsets.UTF_8
        }
    }
}

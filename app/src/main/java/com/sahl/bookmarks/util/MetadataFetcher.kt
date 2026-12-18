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

object MetadataFetcher {

    private const val CONNECT_TIMEOUT_MS = 3_500
    private const val READ_TIMEOUT_MS = 4_000
    private const val MAX_BYTES = 65_536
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

    private val NUMERIC_ENTITY_REGEX = Regex("""&#(\d+);""")
    private val HEX_ENTITY_REGEX = Regex("""&#x([0-9a-fA-F]+);""")
    private val WHITESPACE_REGEX = Regex("""\s+""")

    suspend fun fetchTitle(type: ItemType, url: String): String? = withContext(Dispatchers.IO) {
        if (type == ItemType.SNIPPET) return@withContext null
        val trimmed = url.trim()
        if (!isAllowedHttpUrl(trimmed)) return@withContext null

        if (type == ItemType.YOUTUBE) {
            val oEmbedTitle = fetchYouTubeOEmbedTitle(trimmed)
            if (!oEmbedTitle.isNullOrBlank()) return@withContext oEmbedTitle
        }

        val html = fetchLimitedText(trimmed, stopAtClosingTitle = true) ?: return@withContext null
        val extracted = extractTitleFromHtml(html) ?: return@withContext null
        if (type == ItemType.YOUTUBE) {
            stripYouTubeSuffix(extracted)
        } else {
            extracted
        }
    }

    private fun fetchYouTubeOEmbedTitle(videoUrl: String): String? {
        return try {
            val encoded = URLEncoder.encode(videoUrl, "UTF-8")
            val host = listOf("www", "youtube", "com").joinToString(".")
            val endpoint = "https" + "://" + host + "/oembed?url=$encoded&format=json"
            val body = fetchLimitedText(endpoint, stopAtClosingTitle = false) ?: return null
            parseYouTubeOEmbedTitle(body)
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseYouTubeOEmbedTitle(jsonText: String): String? {
        return try {
            val title = JSONObject(jsonText).optString("title", "").trim()
            normalizeTitle(title)
        } catch (_: Exception) {
            null
        }
    }

    internal fun extractTitleFromHtml(html: String): String? {
        val titleMatch = TITLE_TAG_REGEX.find(html)?.groupValues?.getOrNull(1)
        val decodedTitle = titleMatch?.let { normalizeTitle(decodeHtmlEntities(it)) }
        if (!decodedTitle.isNullOrBlank()) return decodedTitle

        val ogMatch = OG_TITLE_REGEX_1.find(html)?.groupValues?.getOrNull(1)
            ?: OG_TITLE_REGEX_2.find(html)?.groupValues?.getOrNull(1)
        return ogMatch?.let { normalizeTitle(decodeHtmlEntities(it)) }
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

    private fun normalizeTitle(raw: String): String? {
        val collapsed = WHITESPACE_REGEX.replace(raw, " ").trim()
        return collapsed.takeIf { it.isNotEmpty() }?.take(160)
    }

    private fun isAllowedHttpUrl(url: String): Boolean {
        return try {
            val scheme = URI(url).scheme?.lowercase()
            scheme == "http" || scheme == "https"
        } catch (_: Exception) {
            false
        }
    }

    private fun fetchLimitedText(startUrl: String, stopAtClosingTitle: Boolean): String? {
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
                    while (totalRead < MAX_BYTES) {
                        val toRead = minOf(buffer.size, MAX_BYTES - totalRead)
                        val read = stream.read(buffer, 0, toRead)
                        if (read <= 0) break
                        out.write(buffer, 0, read)
                        totalRead += read

                        if (stopAtClosingTitle && totalRead >= 256) {
                            val partial = out.toString(charset.name())
                            if (partial.contains("</title>", ignoreCase = true) ||
                                partial.contains("</head>", ignoreCase = true)
                            ) {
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

package com.sahl.bookmarks.util

import com.sahl.bookmarks.data.ItemType
import java.net.URI
import java.util.Locale

data class ParsedCapture(
    val type: ItemType,
    val title: String,
    val rawUrl: String?,
    val cleanUrl: String?,
    val domain: String?,
    val snippetText: String?
)

object UrlCleaner {

    private val TRACKING_EXACT_KEYS = setOf(
        "si",
        "fbclid",
        "igshid",
        "ref",
        "feature",
        "pp",
        "gclid",
        "dclid",
        "yclid",
        "msclkid",
        "mc_cid",
        "mc_eid",
        "ref_src",
        "ref_url",
        "spm",
        "ved",
        "usg",
        "mkt_tok",
        "_hsenc",
        "_hsmi",
        "guccounter",
        "guce_referrer",
        "guce_referrer_sig",
        "ab_channel",
        "share_id",
        "scid"
    )

    private val URL_REGEX = Regex(
        """(?i)\b((?:https?://|www\.)[^\s<>()\[\]{}"']+)"""
    )

    private val YOUTUBE_HOSTS = setOf(
        "youtube.com",
        "m.youtube.com",
        "music.youtube.com",
        "youtu.be",
        "youtube-nocookie.com"
    )

    fun parseSharedInput(rawText: String, rawSubject: String? = null): ParsedCapture {
        val trimmedText = rawText.trim()
        val trimmedSubject = rawSubject?.trim()?.takeIf { it.isNotEmpty() }

        val match = URL_REGEX.find(trimmedText)
        if (match != null) {
            val rawCandidate = trimTrailingPunctuation(match.value)
            val normalizedRaw = if (rawCandidate.startsWith("www.", ignoreCase = true)) {
                "https://$rawCandidate"
            } else {
                rawCandidate
            }

            val cleaned = cleanUrl(normalizedRaw)
            val domain = extractDomain(cleaned)
            val type = classifyUrl(cleaned)

            val surroundingText = trimmedText
                .replace(match.value, "")
                .trim()
                .trim('-', ':', '|', '—', '–', '\n', '\r')
                .trim()

            val subjectLooksLikeUrl = trimmedSubject != null &&
                (trimmedSubject.equals(rawCandidate, ignoreCase = true) ||
                    trimmedSubject.equals(normalizedRaw, ignoreCase = true) ||
                    trimmedSubject.equals(cleaned, ignoreCase = true))

            val title = when {
                trimmedSubject != null && !subjectLooksLikeUrl -> trimmedSubject
                surroundingText.isNotEmpty() -> surroundingText.lineSequence().first().trim().take(120)
                !domain.isNullOrBlank() -> domain
                else -> cleaned.take(120)
            }

            return ParsedCapture(
                type = type,
                title = title,
                rawUrl = normalizedRaw,
                cleanUrl = cleaned,
                domain = domain,
                snippetText = null
            )
        }

        val firstLine = trimmedText
            .lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
            .orEmpty()
            .take(80)

        return ParsedCapture(
            type = ItemType.SNIPPET,
            title = trimmedSubject ?: firstLine,
            rawUrl = null,
            cleanUrl = null,
            domain = null,
            snippetText = trimmedText
        )
    }

    fun cleanUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return trimmed

        val normalized = if (trimmed.startsWith("www.", ignoreCase = true)) {
            "https://$trimmed"
        } else {
            trimmed
        }

        val uri = try {
            URI(normalized)
        } catch (_: Exception) {
            return normalized
        }

        val scheme = uri.scheme ?: return normalized
        val rawQuery = uri.rawQuery

        if (rawQuery.isNullOrEmpty()) {
            return stripEmptyQueryMark(normalized)
        }

        val keptPairs = rawQuery
            .split('&')
            .filter { pair ->
                if (pair.isEmpty()) return@filter false
                val eqIndex = pair.indexOf('=')
                val key = (if (eqIndex >= 0) pair.substring(0, eqIndex) else pair)
                    .lowercase(Locale.ROOT)
                !isTrackingParam(key)
            }

        val rebuiltQuery = keptPairs.takeIf { it.isNotEmpty() }?.joinToString("&")
        val authority = uri.rawAuthority
        val path = uri.rawPath.orEmpty()
        val fragment = uri.rawFragment

        return buildString {
            append(scheme.lowercase(Locale.ROOT))
            append("://")
            if (!authority.isNullOrEmpty()) {
                append(authority)
            }
            append(path)
            if (!rebuiltQuery.isNullOrEmpty()) {
                append('?')
                append(rebuiltQuery)
            }
            if (!fragment.isNullOrEmpty()) {
                append('#')
                append(fragment)
            }
        }
    }

    fun classifyUrl(url: String?): ItemType {
        if (url.isNullOrBlank()) return ItemType.SNIPPET
        val domain = extractDomain(url) ?: return ItemType.LINK
        val lower = domain.lowercase(Locale.ROOT)
        return if (lower in YOUTUBE_HOSTS || lower.endsWith(".youtube.com")) {
            ItemType.YOUTUBE
        } else {
            ItemType.LINK
        }
    }

    fun extractDomain(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return try {
            val normalized = if (url.startsWith("www.", ignoreCase = true)) "https://$url" else url
            val host = URI(normalized).host?.lowercase(Locale.ROOT) ?: return null
            host.removePrefix("www.")
        } catch (_: Exception) {
            null
        }
    }

    fun isTrackingParam(paramNameLower: String): Boolean {
        return paramNameLower.startsWith("utm_") || paramNameLower in TRACKING_EXACT_KEYS
    }

    /** Extracts all distinct URLs from a multi-line or pasted text block. */
    fun extractMultipleUrls(rawText: String): List<String> {
        val seenClean = LinkedHashSet<String>()
        val results = mutableListOf<String>()
        for (match in URL_REGEX.findAll(rawText)) {
            val candidate = trimTrailingPunctuation(match.value)
            val normalized = if (candidate.startsWith("www.", ignoreCase = true)) {
                "https://$candidate"
            } else {
                candidate
            }
            val cleaned = cleanUrl(normalized)
            if (seenClean.add(cleaned.lowercase(Locale.ROOT))) {
                results.add(normalized)
            }
        }
        return results
    }

    /** Parses YouTube timestamp query params (?t=125, ?t=2m5s, ?start=90) into a display badge like "2:05". */
    fun extractYouTubeTimestamp(url: String?): String? {
        if (url.isNullOrBlank() || classifyUrl(url) != ItemType.YOUTUBE) return null
        val query = try {
            URI(url).rawQuery
        } catch (_: Exception) {
            null
        } ?: return null

        val rawValue = query.split('&')
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) null else pair.substring(0, idx).lowercase(Locale.ROOT) to pair.substring(idx + 1)
            }
            .firstOrNull { (k, _) -> k == "t" || k == "start" }
            ?.second
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: return null

        val totalSeconds = parseDurationSeconds(rawValue) ?: return null
        if (totalSeconds <= 0) return null
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    private fun parseDurationSeconds(raw: String): Int? {
        val lower = raw.lowercase(Locale.ROOT)
        lower.removeSuffix("s").toIntOrNull()?.let { return it }
        val h = Regex("""(\d+)h""").find(lower)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        val m = Regex("""(\d+)m""").find(lower)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        val s = Regex("""(\d+)s""").find(lower)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        val total = h * 3600 + m * 60 + s
        return total.takeIf { it > 0 }
    }

    private fun trimTrailingPunctuation(candidate: String): String {
        var result = candidate
        while (result.isNotEmpty() && result.last() in setOf('.', ',', '!', '?', ';', ':', ')', ']', '}', '>', '"', '\'')) {
            // Keep balanced closing parenthesis if URL contains '(' (e.g., Wikipedia links)
            if (result.last() == ')' && result.count { it == '(' } >= result.count { it == ')' }) {
                break
            }
            result = result.dropLast(1)
        }
        return result
    }

    private fun stripEmptyQueryMark(url: String): String {
        val qIdx = url.indexOf('?')
        if (qIdx == -1) return url
        val hashIdx = url.indexOf('#', startIndex = qIdx)
        return if (hashIdx == -1) {
            if (qIdx == url.lastIndex) url.substring(0, qIdx) else url
        } else {
            if (hashIdx == qIdx + 1) url.substring(0, qIdx) + url.substring(hashIdx) else url
        }
    }
}

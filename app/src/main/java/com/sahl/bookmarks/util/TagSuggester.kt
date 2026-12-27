package com.sahl.bookmarks.util

import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.Tag
import java.util.Locale

/** 100% offline deterministic smart tag suggestions based on existing tags, domain, and content. */
object TagSuggester {

    private val DOMAIN_SUGGESTIONS: List<Pair<Set<String>, String>> = listOf(
        setOf("github.com", "gitlab.com", "stackoverflow.com", "developer.android.com", "kotlinlang.org", "dev.to") to "Dev",
        setOf("arxiv.org", "scholar.google.com", "wikipedia.org", "en.wikipedia.org", "ar.wikipedia.org") to "Research",
        setOf("medium.com", "substack.com", "hbr.org", "theverge.com") to "Reading",
        setOf("reddit.com", "news.ycombinator.com", "x.com", "twitter.com") to "Threads",
        setOf("youtube.com", "youtu.be", "m.youtube.com", "music.youtube.com") to "Video"
    )

    private val ISLAMIC_DOMAINS = setOf(
        "islamqa.info",
        "sunnah.com",
        "quran.com",
        "dorar.net",
        "binbaz.org.sa",
        "islamweb.net",
        "shamela.ws",
        "alukah.net"
    )

    fun suggest(
        parsed: ParsedCapture,
        availableTags: List<Tag>,
        alreadySelected: Set<String>,
        starterBenefitsTag: String? = null,
        maxSuggestions: Int = 5
    ): List<String> {
        val selectedLower = alreadySelected.map { it.lowercase(Locale.ROOT) }.toSet()
        val suggestions = LinkedHashMap<String, String>()

        fun addCandidate(name: String?) {
            val cleaned = name?.trim().orEmpty()
            if (cleaned.isEmpty()) return
            val lower = cleaned.lowercase(Locale.ROOT)
            if (lower !in selectedLower && !suggestions.containsKey(lower)) {
                suggestions[lower] = cleaned
            }
        }

        val haystack = buildString {
            append(parsed.title)
            append(' ')
            append(parsed.domain.orEmpty())
            append(' ')
            append(parsed.cleanUrl.orEmpty())
            append(' ')
            append(parsed.snippetText.orEmpty().take(300))
        }.lowercase(Locale.ROOT)

        // 1. Prioritize existing user tags whose name matches the content or domain
        for (tag in availableTags) {
            val name = tag.name.trim()
            if (name.length < 2) continue
            val lower = name.lowercase(Locale.ROOT)
            if (haystack.contains(lower)) {
                addCandidate(name)
            }
        }

        // 2. Domain-based smart suggestions
        val domainLower = parsed.domain?.lowercase(Locale.ROOT).orEmpty()
        if (domainLower.isNotEmpty()) {
            if (domainLower in ISLAMIC_DOMAINS || ISLAMIC_DOMAINS.any { domainLower.endsWith(".$it") }) {
                addCandidate(starterBenefitsTag ?: "Benefits")
            }
            for ((hosts, tagName) in DOMAIN_SUGGESTIONS) {
                if (domainLower in hosts || hosts.any { domainLower.endsWith(".$it") }) {
                    // Reuse existing user tag casing if present
                    val existingMatch = availableTags.firstOrNull { it.name.equals(tagName, ignoreCase = true) }
                    addCandidate(existingMatch?.name ?: tagName)
                }
            }
            if (domainLower.startsWith("docs.")) {
                val existingMatch = availableTags.firstOrNull { it.name.equals("Docs", ignoreCase = true) }
                addCandidate(existingMatch?.name ?: "Docs")
            }
        }

        // 3. Fallback for snippets
        if (parsed.type == ItemType.SNIPPET && suggestions.isEmpty() && !starterBenefitsTag.isNullOrBlank()) {
            addCandidate(starterBenefitsTag)
        }

        return suggestions.values.take(maxSuggestions)
    }
}

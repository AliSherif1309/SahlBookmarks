package com.sahl.bookmarks.util

import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.SavedItemWithTags
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class ImportedBookmarkRecord(
    val item: SavedItem,
    val tagNames: List<String>
)

data class ImportResult(
    val importedCount: Int,
    val skippedDuplicates: Int
)

object BackupManager {

    private const val SCHEMA_VERSION = 2

    private val IGNORED_HTML_FOLDERS = setOf(
        "bookmarks",
        "bookmarks bar",
        "bookmarks menu",
        "bookmarks toolbar",
        "other bookmarks",
        "mobile bookmarks",
        "favorites",
        "favorites bar",
        "sahl bookmarks",
        "سهل للروابط"
    )

    private val ARCHIVE_FOLDER_NAMES = setOf("archive", "الأرشيف")

    private val HTML_TOKEN_REGEX = Regex(
        """<H3\b[^>]*>(.*?)</H3>|<A\b([^>]*)>(.*?)</A>|<DD\b[^>]*>(.*?)(?=<DT|<DL|</DL|<p\b|\z)|</DL>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val ATTR_REGEX = Regex(
        """([A-Za-z0-9_-]+)\s*=\s*(?:"([^"]*)"|'([^']*)')"""
    )

    fun dedupKey(cleanUrl: String?, snippetText: String?, createdAt: Long): String {
        val normalizedUrl = cleanUrl?.trim()?.lowercase(Locale.ROOT)
        return if (!normalizedUrl.isNullOrEmpty()) {
            "URL|$normalizedUrl|$createdAt"
        } else {
            "SNIPPET|${snippetText.orEmpty().trim()}|$createdAt"
        }
    }

    fun exportJson(items: List<SavedItemWithTags>, exportedAt: Long = System.currentTimeMillis()): String {
        val root = JSONObject()
        root.put("app", "SahlBookmarks")
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("exportedAt", exportedAt)

        val arr = JSONArray()
        for (entry in items) {
            val item = entry.item
            val obj = JSONObject()
            obj.put("type", item.type.name)
            obj.put("title", item.title)
            obj.put("url", item.url ?: JSONObject.NULL)
            obj.put("cleanUrl", item.cleanUrl ?: JSONObject.NULL)
            obj.put("domain", item.domain ?: JSONObject.NULL)
            obj.put("snippetText", item.snippetText ?: JSONObject.NULL)
            obj.put("note", item.note)
            obj.put("isStarred", item.isStarred)
            obj.put("isArchived", item.isArchived)
            obj.put("isTitleUserEdited", item.isTitleUserEdited)
            obj.put("createdAt", item.createdAt)
            obj.put("updatedAt", item.updatedAt)
            obj.put("description", item.description)
            obj.put("authorName", item.authorName)
            obj.put("isRead", item.isRead)
            obj.put("openCount", item.openCount)
            obj.put("lastOpenedAt", item.lastOpenedAt)
            obj.put("offlineContent", item.offlineContent ?: JSONObject.NULL)
            obj.put("readingTimeMinutes", item.readingTimeMinutes)

            val tagsArr = JSONArray()
            entry.tags.forEach { tagsArr.put(it.name) }
            obj.put("tags", tagsArr)
            arr.put(obj)
        }
        root.put("items", arr)
        return root.toString(2)
    }

    fun parseJson(jsonText: String): List<ImportedBookmarkRecord> {
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("items") ?: return emptyList()
        val now = System.currentTimeMillis()
        val records = ArrayList<ImportedBookmarkRecord>(arr.length())

        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val rawUrl = obj.optNullableString("url")
            val rawCleanUrl = obj.optNullableString("cleanUrl")
            val effectiveCleanUrl = when {
                !rawCleanUrl.isNullOrBlank() -> UrlCleaner.cleanUrl(rawCleanUrl)
                !rawUrl.isNullOrBlank() -> UrlCleaner.cleanUrl(rawUrl)
                else -> null
            }
            val snippetText = obj.optNullableString("snippetText")
            val typeStr = obj.optString("type", "")
            val type = runCatching { ItemType.valueOf(typeStr) }.getOrElse {
                if (effectiveCleanUrl != null) UrlCleaner.classifyUrl(effectiveCleanUrl) else ItemType.SNIPPET
            }
            val domain = obj.optNullableString("domain") ?: UrlCleaner.extractDomain(effectiveCleanUrl)
            val title = obj.optString("title", "").trim().ifEmpty {
                domain ?: effectiveCleanUrl ?: snippetText?.lineSequence()?.firstOrNull().orEmpty().take(80)
            }
            val note = obj.optString("note", "")
            val isStarred = obj.optBoolean("isStarred", false)
            val isArchived = obj.optBoolean("isArchived", false)
            val isTitleUserEdited = obj.optBoolean("isTitleUserEdited", true)
            val createdAt = obj.optLong("createdAt", now)
            val updatedAt = obj.optLong("updatedAt", createdAt)
            val description = obj.optString("description", "")
            val authorName = obj.optString("authorName", "")
            val isRead = obj.optBoolean("isRead", false)
            val openCount = obj.optInt("openCount", 0).coerceAtLeast(0)
            val lastOpenedAt = obj.optLong("lastOpenedAt", 0L).coerceAtLeast(0L)
            val offlineContent = obj.optNullableString("offlineContent")
            val readingTimeMinutes = obj.optInt(
                "readingTimeMinutes",
                MetadataFetcher.estimateReadingTimeMinutes(offlineContent ?: snippetText)
            ).coerceAtLeast(0)

            val tagsArr = obj.optJSONArray("tags")
            val tagNames = buildList {
                if (tagsArr != null) {
                    for (t in 0 until tagsArr.length()) {
                        val name = tagsArr.optString(t, "").trim()
                        if (name.isNotEmpty()) add(name)
                    }
                }
            }

            if (effectiveCleanUrl == null && snippetText.isNullOrBlank() && title.isBlank()) {
                continue
            }

            records.add(
                ImportedBookmarkRecord(
                    item = SavedItem(
                        type = type,
                        title = title,
                        url = rawUrl ?: effectiveCleanUrl,
                        cleanUrl = effectiveCleanUrl,
                        domain = domain,
                        snippetText = snippetText,
                        note = note,
                        isStarred = isStarred,
                        isArchived = isArchived,
                        isTitleUserEdited = isTitleUserEdited,
                        createdAt = createdAt,
                        updatedAt = updatedAt,
                        description = description,
                        authorName = authorName,
                        isRead = isRead,
                        openCount = openCount,
                        lastOpenedAt = lastOpenedAt,
                        offlineContent = offlineContent,
                        readingTimeMinutes = readingTimeMinutes
                    ),
                    tagNames = tagNames
                )
            )
        }
        return records
    }

    fun exportMarkdown(items: List<SavedItemWithTags>): String {
        val inbox = items.filter { !it.item.isArchived }
        val archived = items.filter { it.item.isArchived }

        fun StringBuilder.appendEntry(entry: SavedItemWithTags) {
            val item = entry.item
            val starPrefix = if (item.isStarred) "★ " else ""
            val title = item.title.ifBlank { item.domain ?: item.cleanUrl ?: "Untitled" }
            val url = item.cleanUrl ?: item.url

            if (!url.isNullOrBlank()) {
                appendLine("- $starPrefix[$title]($url)")
            } else {
                appendLine("- $starPrefix**$title**")
            }

            if (item.authorName.isNotBlank()) {
                appendLine("  - _${item.authorName}_")
            }
            if (item.type == ItemType.SNIPPET && !item.snippetText.isNullOrBlank()) {
                item.snippetText.lines().forEach { line ->
                    appendLine("  > $line")
                }
            }
            if (item.description.isNotBlank()) {
                appendLine("  - ${item.description}")
            }
            if (item.note.isNotBlank()) {
                appendLine("  - **Note:** ${item.note}")
            }
            if (entry.tags.isNotEmpty()) {
                val tagStr = entry.tags.joinToString(" ") { "#${it.name}" }
                appendLine("  - $tagStr")
            }
        }

        return buildString {
            appendLine("# Sahl Bookmarks")
            appendLine()
            if (inbox.isNotEmpty()) {
                appendLine("## Inbox")
                appendLine()
                inbox.forEach { appendEntry(it) }
                appendLine()
            }
            if (archived.isNotEmpty()) {
                appendLine("## Archive")
                appendLine()
                archived.forEach { appendEntry(it) }
                appendLine()
            }
        }.trimEnd() + "\n"
    }

    fun exportNetscapeHtml(items: List<SavedItemWithTags>): String {
        val urlItems = items.filter { !it.item.cleanUrl.isNullOrBlank() || !it.item.url.isNullOrBlank() }
        val inboxItems = urlItems.filter { !it.item.isArchived }
        val archivedItems = urlItems.filter { it.item.isArchived }

        return buildString {
            appendLine("<!DOCTYPE NETSCAPE-Bookmark-file-1>")
            appendLine("<!-- This is an automatically generated file by SahlBookmarks. -->")
            appendLine("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">")
            appendLine("<TITLE>Sahl Bookmarks</TITLE>")
            appendLine("<H1>Sahl Bookmarks</H1>")
            appendLine("<DL><p>")

            for (entry in inboxItems) {
                appendBookmarkHtmlLine(entry, indent = "    ")
            }

            if (archivedItems.isNotEmpty()) {
                appendLine("    <DT><H3>Archive</H3>")
                appendLine("    <DL><p>")
                for (entry in archivedItems) {
                    appendBookmarkHtmlLine(entry, indent = "        ")
                }
                appendLine("    </DL><p>")
            }

            appendLine("</DL><p>")
        }
    }

    private fun StringBuilder.appendBookmarkHtmlLine(entry: SavedItemWithTags, indent: String) {
        val item = entry.item
        val href = item.cleanUrl ?: item.url ?: return
        val addDateSeconds = (item.createdAt / 1000L).coerceAtLeast(0L)
        val tagsAttr = entry.tags.joinToString(",") { it.name }
        append(indent)
        append("<DT><A HREF=\"")
        append(escapeHtml(href))
        append("\" ADD_DATE=\"")
        append(addDateSeconds)
        append("\"")
        if (tagsAttr.isNotEmpty()) {
            append(" TAGS=\"")
            append(escapeHtml(tagsAttr))
            append("\"")
        }
        append(">")
        append(escapeHtml(item.title.ifBlank { item.domain ?: href }))
        appendLine("</A>")
        if (item.note.isNotBlank()) {
            append(indent)
            append("<DD>")
            appendLine(escapeHtml(item.note))
        }
    }

    fun parseNetscapeHtml(html: String): List<ImportedBookmarkRecord> {
        val records = mutableListOf<ImportedBookmarkRecord>()
        val folderStack = ArrayDeque<String>()
        val now = System.currentTimeMillis()

        for (match in HTML_TOKEN_REGEX.findAll(html)) {
            val token = match.value
            when {
                token.startsWith("</DL", ignoreCase = true) -> {
                    if (folderStack.isNotEmpty()) {
                        folderStack.removeLast()
                    }
                }

                token.startsWith("<H3", ignoreCase = true) -> {
                    val folderName = MetadataFetcher.decodeHtmlEntities(match.groupValues[1])
                        .replace(Regex("""<[^>]+>"""), "")
                        .trim()
                    folderStack.addLast(folderName)
                }

                token.startsWith("<A", ignoreCase = true) -> {
                    val attrsRaw = match.groupValues[2]
                    val titleRaw = match.groupValues[3]
                    val attrs = parseAttributes(attrsRaw)

                    val rawHref = attrs["href"]?.let { MetadataFetcher.decodeHtmlEntities(it) }?.trim()
                    if (rawHref.isNullOrBlank()) continue
                    if (!rawHref.startsWith("http://", ignoreCase = true) &&
                        !rawHref.startsWith("https://", ignoreCase = true)
                    ) {
                        continue
                    }

                    val cleanUrl = UrlCleaner.cleanUrl(rawHref)
                    val domain = UrlCleaner.extractDomain(cleanUrl)
                    val type = UrlCleaner.classifyUrl(cleanUrl)
                    val decodedTitle = MetadataFetcher.decodeHtmlEntities(titleRaw)
                        .replace(Regex("""<[^>]+>"""), "")
                        .trim()
                        .ifEmpty { domain ?: cleanUrl }

                    val addDateSeconds = attrs["add_date"]?.toLongOrNull()
                    val createdAt = if (addDateSeconds != null && addDateSeconds > 0L) {
                        addDateSeconds * 1000L
                    } else {
                        now
                    }

                    val isArchived = folderStack.any { it.lowercase(Locale.ROOT) in ARCHIVE_FOLDER_NAMES }
                    val folderTags = folderStack.filter { folder ->
                        val lower = folder.lowercase(Locale.ROOT)
                        folder.isNotBlank() &&
                            lower !in IGNORED_HTML_FOLDERS &&
                            lower !in ARCHIVE_FOLDER_NAMES
                    }
                    val attrTags = attrs["tags"]
                        ?.let { MetadataFetcher.decodeHtmlEntities(it) }
                        ?.split(',')
                        ?.map { it.trim() }
                        ?.filter { it.isNotEmpty() }
                        .orEmpty()

                    val combinedTags = (folderTags + attrTags)
                        .distinctBy { it.lowercase(Locale.ROOT) }

                    records.add(
                        ImportedBookmarkRecord(
                            item = SavedItem(
                                type = type,
                                title = decodedTitle,
                                url = rawHref,
                                cleanUrl = cleanUrl,
                                domain = domain,
                                snippetText = null,
                                note = "",
                                isStarred = false,
                                isArchived = isArchived,
                                isTitleUserEdited = decodedTitle != domain && decodedTitle != cleanUrl,
                                createdAt = createdAt,
                                updatedAt = createdAt
                            ),
                            tagNames = combinedTags
                        )
                    )
                }

                token.startsWith("<DD", ignoreCase = true) -> {
                    val noteText = MetadataFetcher.decodeHtmlEntities(match.groupValues[4])
                        .replace(Regex("""<[^>]+>"""), "")
                        .trim()
                    if (noteText.isNotEmpty() && records.isNotEmpty()) {
                        val last = records.last()
                        if (last.item.note.isBlank()) {
                            records[records.lastIndex] = last.copy(
                                item = last.item.copy(note = noteText)
                            )
                        }
                    }
                }
            }
        }

        return records
    }

    private fun parseAttributes(raw: String): Map<String, String> {
        val map = HashMap<String, String>()
        for (match in ATTR_REGEX.findAll(raw)) {
            val key = match.groupValues[1].lowercase(Locale.ROOT)
            val value = match.groupValues[2].ifEmpty { match.groupValues[3] }
            map[key] = value
        }
        return map
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key, "").takeIf { it.isNotBlank() }
    }
}

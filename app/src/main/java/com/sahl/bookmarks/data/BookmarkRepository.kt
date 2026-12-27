package com.sahl.bookmarks.data

import com.sahl.bookmarks.util.BackupManager
import com.sahl.bookmarks.util.FetchedMetadata
import com.sahl.bookmarks.util.ImportResult
import com.sahl.bookmarks.util.ImportedBookmarkRecord
import com.sahl.bookmarks.util.MetadataFetcher
import com.sahl.bookmarks.util.UrlCleaner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class BookmarkRepository(
    private val dao: BookmarkDao,
    private val backgroundScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val titleFetcher: (suspend (ItemType, String) -> String?)? = null,
    private val metadataFetcher: suspend (ItemType, String) -> FetchedMetadata? = MetadataFetcher::fetchMetadata,
    private val articleFetcher: suspend (String) -> String? = MetadataFetcher::fetchOfflineArticle
) {

    fun observeCounts(): Flow<BookmarkCounts> = dao.observeCounts()

    fun observeDomainsWithCount(): Flow<List<DomainWithCount>> = dao.observeDomainsWithCount()

    fun observeItems(
        isArchived: Boolean,
        type: ItemType?,
        tagId: Long? = null,
        selectedTagIds: Set<Long> = emptySet(),
        query: String = "",
        sortOrder: SortOrder = SortOrder.NEWEST,
        starredOnly: Boolean = false,
        smartFilter: SmartFilter = SmartFilter.NONE,
        domainFilter: String? = null
    ): Flow<List<SavedItemWithTags>> {
        val effectiveTagIds = if (tagId != null) selectedTagIds + tagId else selectedTagIds
        val singleSqlTagId = if (effectiveTagIds.size == 1) effectiveTagIds.first() else null
        return dao.observeItems(
            isArchived = isArchived,
            type = type,
            tagId = singleSqlTagId,
            query = query.trim(),
            starredOnly = starredOnly,
            domainFilter = domainFilter?.trim()?.takeIf { it.isNotEmpty() }
        ).map { entries ->
            val filtered = entries.filter { entry ->
                val matchesTags = if (effectiveTagIds.size <= 1) {
                    true
                } else {
                    val itemTagIds = entry.tags.map { it.id }.toSet()
                    effectiveTagIds.all { it in itemTagIds }
                }
                val matchesSmart = when (smartFilter) {
                    SmartFilter.NONE -> true
                    SmartFilter.UNREAD -> !entry.item.isRead
                    SmartFilter.UNTAGGED -> entry.tags.isEmpty()
                    SmartFilter.HAS_NOTES -> entry.item.note.isNotBlank()
                    SmartFilter.OFFLINE_SAVED -> !entry.item.offlineContent.isNullOrBlank()
                }
                matchesTags && matchesSmart
            }
            sortOrder.sortEntries(filtered)
        }
    }

    fun observeAllTags(): Flow<List<Tag>> = dao.observeAllTags()

    fun observeTagsWithCount(): Flow<List<TagWithCount>> = dao.observeTagsWithCount()

    suspend fun getAllTags(): List<Tag> = dao.getAllTags()

    suspend fun getItemWithTags(id: Long): SavedItemWithTags? = dao.getItemWithTags(id)

    suspend fun createTag(name: String): Tag? {
        val id = dao.getOrCreateTagId(name) ?: return null
        return dao.findTagByName(name.trim()) ?: Tag(id = id, name = name.trim())
    }

    suspend fun seedStarterCategoryIfNeeded(
        tagName: String,
        alreadySeeded: Boolean,
        markSeeded: () -> Unit
    ): Boolean {
        if (alreadySeeded) return false
        val cleaned = tagName.trim()
        if (cleaned.isEmpty()) return false
        val existing = dao.findTagByName(cleaned)
        if (existing == null) {
            dao.getOrCreateTagId(cleaned)
        }
        markSeeded()
        return true
    }

    suspend fun renameTag(tagId: Long, newName: String): Boolean =
        dao.renameTag(tagId, newName)

    suspend fun mergeTags(sourceTagId: Long, targetTagId: Long): Boolean =
        dao.mergeTags(sourceTagId, targetTagId)

    suspend fun deleteTag(tagId: Long) {
        dao.deleteTagById(tagId)
    }

    suspend fun findDuplicate(cleanUrl: String?, snippetText: String?): SavedItem? {
        val normalizedUrl = cleanUrl?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedUrl != null) {
            return dao.findByCleanUrl(normalizedUrl)
        }
        val normalizedSnippet = snippetText?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedSnippet != null) {
            return dao.findBySnippet(normalizedSnippet)
        }
        return null
    }

    suspend fun saveNewItem(
        type: ItemType,
        title: String,
        url: String?,
        cleanUrl: String?,
        domain: String?,
        snippetText: String?,
        note: String,
        tagNames: List<String>,
        isTitleUserEdited: Boolean = false,
        isStarred: Boolean = false,
        description: String = "",
        authorName: String = "",
        saveOfflineCopy: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        val effectiveCleanUrl = cleanUrl?.trim()?.takeIf { it.isNotEmpty() }
        val effectiveSnippet = snippetText?.trim()?.takeIf { it.isNotEmpty() }
        val readingMinutes = if (type == ItemType.SNIPPET) {
            MetadataFetcher.estimateReadingTimeMinutes(effectiveSnippet)
        } else {
            0
        }
        val item = SavedItem(
            type = type,
            title = title.trim(),
            url = url?.trim()?.takeIf { it.isNotEmpty() },
            cleanUrl = effectiveCleanUrl,
            domain = domain?.trim()?.takeIf { it.isNotEmpty() },
            snippetText = effectiveSnippet,
            note = note.trim(),
            isStarred = isStarred,
            isArchived = false,
            isTitleUserEdited = isTitleUserEdited,
            createdAt = now,
            updatedAt = now,
            description = description.trim(),
            authorName = authorName.trim(),
            isRead = false,
            readingTimeMinutes = readingMinutes
        )
        val itemId = dao.saveItemWithTags(item, tagNames)

        val needsMetadata = type != ItemType.SNIPPET &&
            effectiveCleanUrl != null &&
            ((!isTitleUserEdited) || (description.isBlank() && authorName.isBlank()))

        if (needsMetadata || (saveOfflineCopy && type == ItemType.LINK && effectiveCleanUrl != null)) {
            backgroundScope.launch {
                if (needsMetadata) {
                    runCatching { fetchAndApplyMetadata(itemId, forceRefresh = false) }
                }
                if (saveOfflineCopy && type == ItemType.LINK) {
                    runCatching { fetchAndSaveOfflineContent(itemId) }
                }
            }
        }
        return itemId
    }

    /** Merges a newly pasted/shared note & tags into an existing duplicate item instead of creating a duplicate. */
    suspend fun mergeIntoExisting(
        existingId: Long,
        additionalNote: String,
        additionalTags: List<String>,
        starIfRequested: Boolean = false,
        restoreToInbox: Boolean = true
    ): Boolean {
        val existingEntry = dao.getItemWithTags(existingId) ?: return false
        val item = existingEntry.item
        val trimmedNewNote = additionalNote.trim()
        val mergedNote = when {
            trimmedNewNote.isEmpty() -> item.note
            item.note.isBlank() -> trimmedNewNote
            item.note.contains(trimmedNewNote, ignoreCase = true) -> item.note
            else -> "${item.note}\n\n$trimmedNewNote"
        }
        val mergedTags = (existingEntry.tags.map { it.name } + additionalTags)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

        val updated = item.copy(
            note = mergedNote,
            isStarred = item.isStarred || starIfRequested,
            isArchived = if (restoreToInbox) false else item.isArchived,
            updatedAt = System.currentTimeMillis()
        )
        dao.saveItemWithTags(updated, mergedTags)
        return true
    }

    /** Bulk-imports a list of pasted URLs, skipping duplicates cleanly. */
    suspend fun saveMultipleUrls(
        rawUrls: List<String>,
        tagNames: List<String>,
        note: String = "",
        isStarred: Boolean = false
    ): ImportResult {
        var imported = 0
        var skipped = 0
        for (rawUrl in rawUrls) {
            val parsed = UrlCleaner.parseSharedInput(rawUrl)
            val clean = parsed.cleanUrl ?: continue
            val dup = dao.findByCleanUrl(clean)
            if (dup != null) {
                skipped++
                continue
            }
            saveNewItem(
                type = parsed.type,
                title = parsed.title,
                url = parsed.rawUrl,
                cleanUrl = clean,
                domain = parsed.domain,
                snippetText = null,
                note = note,
                tagNames = tagNames,
                isTitleUserEdited = false,
                isStarred = isStarred
            )
            imported++
        }
        return ImportResult(importedCount = imported, skippedDuplicates = skipped)
    }

    private suspend fun resolveMetadata(type: ItemType, url: String): FetchedMetadata? {
        val customTitleFetcher = titleFetcher
        return if (customTitleFetcher != null) {
            customTitleFetcher(type, url)?.trim()?.takeIf { it.isNotEmpty() }?.let {
                FetchedMetadata(title = it)
            }
        } else {
            metadataFetcher(type, url)
        }
    }

    suspend fun fetchAndApplyMetadata(itemId: Long, forceRefresh: Boolean = false): String? {
        val existing = dao.getItemWithTags(itemId)?.item ?: return null
        if (existing.type == ItemType.SNIPPET) return null

        val targetUrl = existing.cleanUrl ?: existing.url ?: return null
        val fetched = resolveMetadata(existing.type, targetUrl) ?: return null

        val fetchedTitle = fetched.title?.trim()?.takeIf { it.isNotEmpty() }
        val fetchedDesc = fetched.description?.trim().orEmpty()
        val fetchedAuthor = fetched.authorName?.trim().orEmpty()

        val canUpdateTitle = fetchedTitle != null && (forceRefresh || !existing.isTitleUserEdited)
        val canUpdateDesc = fetchedDesc.isNotEmpty() && (forceRefresh || existing.description.isBlank())
        val canUpdateAuthor = fetchedAuthor.isNotEmpty() && (forceRefresh || existing.authorName.isBlank())

        if (!canUpdateTitle && !canUpdateDesc && !canUpdateAuthor) return null

        dao.updateRichMetadata(
            id = itemId,
            title = if (canUpdateTitle) fetchedTitle else null,
            description = if (canUpdateDesc) fetchedDesc else "",
            authorName = if (canUpdateAuthor) fetchedAuthor else "",
            force = forceRefresh,
            updatedAt = System.currentTimeMillis()
        )
        return if (canUpdateTitle) fetchedTitle else existing.title
    }

    suspend fun refreshAllMissingMetadata(
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Int {
        val candidates = dao.getItemsNeedingMetadata(limit = 60)
        if (candidates.isEmpty()) return 0
        var updatedCount = 0
        candidates.forEachIndexed { index, item ->
            val result = runCatching { fetchAndApplyMetadata(item.id, forceRefresh = false) }.getOrNull()
            if (result != null) updatedCount++
            onProgress(index + 1, candidates.size)
        }
        return updatedCount
    }

    suspend fun fetchAndSaveOfflineContent(itemId: Long): Boolean {
        val existing = dao.getItemWithTags(itemId)?.item ?: return false
        if (existing.type == ItemType.SNIPPET) return false
        val targetUrl = existing.cleanUrl ?: existing.url ?: return false
        val text = articleFetcher(targetUrl)?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        val mins = MetadataFetcher.estimateReadingTimeMinutes(text)
        dao.saveOfflineContent(itemId, text, mins, System.currentTimeMillis())
        return true
    }

    suspend fun clearOfflineContent(itemId: Long) {
        dao.saveOfflineContent(itemId, null, 0, System.currentTimeMillis())
    }

    suspend fun updateItemDetails(
        existing: SavedItem,
        newTitle: String,
        newNote: String,
        tagNames: List<String>
    ) {
        val trimmedTitle = newTitle.trim()
        val edited = existing.isTitleUserEdited || (trimmedTitle != existing.title.trim())
        val updated = existing.copy(
            title = trimmedTitle,
            note = newNote.trim(),
            isTitleUserEdited = edited,
            updatedAt = System.currentTimeMillis()
        )
        dao.saveItemWithTags(updated, tagNames)
    }

    suspend fun toggleStar(item: SavedItem) {
        dao.setStarred(item.id, !item.isStarred, System.currentTimeMillis())
    }

    suspend fun setRead(itemId: Long, isRead: Boolean) {
        dao.setRead(itemId, isRead, System.currentTimeMillis())
    }

    suspend fun recordOpen(itemId: Long) {
        dao.recordOpen(itemId, System.currentTimeMillis())
    }

    suspend fun setArchived(itemId: Long, archived: Boolean) {
        dao.setArchived(itemId, archived, System.currentTimeMillis())
    }

    suspend fun deleteItem(itemId: Long) {
        dao.deleteItemById(itemId)
    }

    suspend fun bulkSetStarred(ids: List<Long>, starred: Boolean) {
        if (ids.isEmpty()) return
        dao.setStarredBulk(ids, starred, System.currentTimeMillis())
    }

    suspend fun bulkSetRead(ids: List<Long>, isRead: Boolean) {
        if (ids.isEmpty()) return
        dao.setReadBulk(ids, isRead, System.currentTimeMillis())
    }

    suspend fun bulkSetArchived(ids: List<Long>, archived: Boolean) {
        if (ids.isEmpty()) return
        dao.setArchivedBulk(ids, archived, System.currentTimeMillis())
    }

    suspend fun bulkAddTags(itemIds: List<Long>, tagNames: List<String>) {
        if (itemIds.isEmpty() || tagNames.isEmpty()) return
        dao.addTagsToItems(itemIds, tagNames)
    }

    suspend fun bulkRemoveTags(itemIds: List<Long>, tagIds: List<Long>) {
        if (itemIds.isEmpty() || tagIds.isEmpty()) return
        dao.deleteTagsForItems(itemIds, tagIds)
    }

    suspend fun bulkDeleteItemsWithSnapshot(ids: List<Long>): List<SavedItemWithTags> {
        if (ids.isEmpty()) return emptyList()
        val snapshot = dao.getItemsWithTagsByIds(ids)
        dao.deleteItemsByIds(ids)
        return snapshot
    }

    suspend fun restoreItemsWithTags(entries: List<SavedItemWithTags>) {
        if (entries.isEmpty()) return
        dao.restoreItemsWithTags(entries)
    }

    suspend fun exportJson(): Pair<Int, String> {
        val all = dao.getAllItemsWithTagsOnce()
        return all.size to BackupManager.exportJson(all)
    }

    suspend fun exportMarkdown(): Pair<Int, String> {
        val all = dao.getAllItemsWithTagsOnce()
        return all.size to BackupManager.exportMarkdown(all)
    }

    suspend fun exportNetscapeHtml(): Pair<Int, String> {
        val all = dao.getAllItemsWithTagsOnce()
        val urlCount = all.count { !it.item.cleanUrl.isNullOrBlank() || !it.item.url.isNullOrBlank() }
        return urlCount to BackupManager.exportNetscapeHtml(all)
    }

    suspend fun importJson(jsonText: String): ImportResult {
        val records = BackupManager.parseJson(jsonText)
        return mergeImportedRecords(records)
    }

    suspend fun importNetscapeHtml(htmlText: String): ImportResult {
        val records = BackupManager.parseNetscapeHtml(htmlText)
        return mergeImportedRecords(records)
    }

    private suspend fun mergeImportedRecords(records: List<ImportedBookmarkRecord>): ImportResult {
        val existing = dao.getAllItemsWithTagsOnce()
        val seenKeys = HashSet<String>(existing.size + records.size)
        for (entry in existing) {
            seenKeys.add(
                BackupManager.dedupKey(
                    entry.item.cleanUrl,
                    entry.item.snippetText,
                    entry.item.createdAt
                )
            )
        }

        var imported = 0
        var skipped = 0
        for (record in records) {
            val key = BackupManager.dedupKey(
                record.item.cleanUrl,
                record.item.snippetText,
                record.item.createdAt
            )
            if (!seenKeys.add(key)) {
                skipped++
                continue
            }
            dao.saveItemWithTags(record.item.copy(id = 0L), record.tagNames)
            imported++
        }
        return ImportResult(importedCount = imported, skippedDuplicates = skipped)
    }
}

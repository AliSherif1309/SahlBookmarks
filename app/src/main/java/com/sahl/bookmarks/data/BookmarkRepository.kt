package com.sahl.bookmarks.data

import com.sahl.bookmarks.util.BackupManager
import com.sahl.bookmarks.util.ImportResult
import com.sahl.bookmarks.util.ImportedBookmarkRecord
import com.sahl.bookmarks.util.MetadataFetcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class BookmarkRepository(
    private val dao: BookmarkDao,
    private val backgroundScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val titleFetcher: suspend (ItemType, String) -> String? = MetadataFetcher::fetchTitle
) {

    fun observeCounts(): Flow<BookmarkCounts> = dao.observeCounts()

    fun observeItems(
        isArchived: Boolean,
        type: ItemType?,
        tagId: Long?,
        query: String,
        sortOrder: SortOrder = SortOrder.NEWEST,
        starredOnly: Boolean = false
    ): Flow<List<SavedItemWithTags>> = dao.observeItems(
        isArchived = isArchived,
        type = type,
        tagId = tagId,
        query = query.trim(),
        starredOnly = starredOnly
    ).map { entries -> sortOrder.sortEntries(entries) }

    fun observeAllTags(): Flow<List<Tag>> = dao.observeAllTags()

    fun observeTagsWithCount(): Flow<List<TagWithCount>> = dao.observeTagsWithCount()

    suspend fun getAllTags(): List<Tag> = dao.getAllTags()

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
        isTitleUserEdited: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        val effectiveCleanUrl = cleanUrl?.trim()?.takeIf { it.isNotEmpty() }
        val item = SavedItem(
            type = type,
            title = title.trim(),
            url = url?.trim()?.takeIf { it.isNotEmpty() },
            cleanUrl = effectiveCleanUrl,
            domain = domain?.trim()?.takeIf { it.isNotEmpty() },
            snippetText = snippetText?.trim()?.takeIf { it.isNotEmpty() },
            note = note.trim(),
            isStarred = false,
            isArchived = false,
            isTitleUserEdited = isTitleUserEdited,
            createdAt = now,
            updatedAt = now
        )
        val itemId = dao.saveItemWithTags(item, tagNames)

        if (type != ItemType.SNIPPET && !isTitleUserEdited && effectiveCleanUrl != null) {
            backgroundScope.launch {
                runCatching {
                    fetchAndApplyMetadata(itemId, forceRefresh = false)
                }
            }
        }
        return itemId
    }

    suspend fun fetchAndApplyMetadata(itemId: Long, forceRefresh: Boolean = false): String? {
        val existing = dao.getItemWithTags(itemId)?.item ?: return null
        if (existing.type == ItemType.SNIPPET) return null
        if (!forceRefresh && existing.isTitleUserEdited) return null

        val targetUrl = existing.cleanUrl ?: existing.url ?: return null
        val fetchedTitle = titleFetcher(existing.type, targetUrl)?.trim()
        if (fetchedTitle.isNullOrEmpty()) return null

        val updatedRows = dao.updateTitleFromMetadata(
            id = itemId,
            title = fetchedTitle,
            force = forceRefresh,
            updatedAt = System.currentTimeMillis()
        )
        return if (updatedRows > 0) fetchedTitle else null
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

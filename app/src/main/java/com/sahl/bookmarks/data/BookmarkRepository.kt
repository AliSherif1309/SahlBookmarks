package com.sahl.bookmarks.data

import com.sahl.bookmarks.util.BackupManager
import com.sahl.bookmarks.util.ImportResult
import com.sahl.bookmarks.util.ImportedBookmarkRecord
import com.sahl.bookmarks.util.MetadataFetcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class BookmarkRepository(
    private val dao: BookmarkDao,
    private val backgroundScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val titleFetcher: suspend (ItemType, String) -> String? = MetadataFetcher::fetchTitle
) {

    fun observeItems(
        isArchived: Boolean,
        type: ItemType?,
        tagId: Long?,
        query: String
    ): Flow<List<SavedItemWithTags>> = dao.observeItems(
        isArchived = isArchived,
        type = type,
        tagId = tagId,
        query = query.trim()
    )

    fun observeAllTags(): Flow<List<Tag>> = dao.observeAllTags()

    suspend fun getAllTags(): List<Tag> = dao.getAllTags()

    suspend fun createTag(name: String): Tag? {
        val id = dao.getOrCreateTagId(name) ?: return null
        return dao.findTagByName(name.trim()) ?: Tag(id = id, name = name.trim())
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

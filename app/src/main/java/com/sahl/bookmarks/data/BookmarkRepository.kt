package com.sahl.bookmarks.data

import kotlinx.coroutines.flow.Flow

class BookmarkRepository(private val dao: BookmarkDao) {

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
        tagNames: List<String>
    ): Long {
        val now = System.currentTimeMillis()
        val item = SavedItem(
            type = type,
            title = title.trim(),
            url = url?.trim()?.takeIf { it.isNotEmpty() },
            cleanUrl = cleanUrl?.trim()?.takeIf { it.isNotEmpty() },
            domain = domain?.trim()?.takeIf { it.isNotEmpty() },
            snippetText = snippetText?.trim()?.takeIf { it.isNotEmpty() },
            note = note.trim(),
            isStarred = false,
            isArchived = false,
            createdAt = now,
            updatedAt = now
        )
        return dao.saveItemWithTags(item, tagNames)
    }

    suspend fun updateItemDetails(
        existing: SavedItem,
        newTitle: String,
        newNote: String,
        tagNames: List<String>
    ) {
        val updated = existing.copy(
            title = newTitle.trim(),
            note = newNote.trim(),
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
}

package com.sahl.bookmarks.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class BookmarkCounts(
    val inboxCount: Int = 0,
    val archiveCount: Int = 0,
    val starredCount: Int = 0,
    val youtubeCount: Int = 0,
    val linksCount: Int = 0,
    val snippetsCount: Int = 0
)

@Dao
interface BookmarkDao {

    @Query(
        """
        SELECT
            COALESCE(SUM(CASE WHEN isArchived = 0 THEN 1 ELSE 0 END), 0) AS inboxCount,
            COALESCE(SUM(CASE WHEN isArchived = 1 THEN 1 ELSE 0 END), 0) AS archiveCount,
            COALESCE(SUM(CASE WHEN isStarred = 1 THEN 1 ELSE 0 END), 0) AS starredCount,
            COALESCE(SUM(CASE WHEN type = 'YOUTUBE' AND isArchived = 0 THEN 1 ELSE 0 END), 0) AS youtubeCount,
            COALESCE(SUM(CASE WHEN type = 'LINK' AND isArchived = 0 THEN 1 ELSE 0 END), 0) AS linksCount,
            COALESCE(SUM(CASE WHEN type = 'SNIPPET' AND isArchived = 0 THEN 1 ELSE 0 END), 0) AS snippetsCount
        FROM saved_items
        """
    )
    fun observeCounts(): Flow<BookmarkCounts>

    @Transaction
    @Query(
        """
        SELECT * FROM saved_items
        WHERE isArchived = :isArchived
          AND (:starredOnly = 0 OR isStarred = 1)
          AND (:type IS NULL OR type = :type)
          AND (
            :tagId IS NULL OR EXISTS (
              SELECT 1 FROM item_tag_cross_ref ref
              WHERE ref.itemId = saved_items.id AND ref.tagId = :tagId
            )
          )
          AND (
            :query = '' OR
            title LIKE '%' || :query || '%' COLLATE NOCASE OR
            COALESCE(domain, '') LIKE '%' || :query || '%' COLLATE NOCASE OR
            COALESCE(url, '') LIKE '%' || :query || '%' COLLATE NOCASE OR
            COALESCE(cleanUrl, '') LIKE '%' || :query || '%' COLLATE NOCASE OR
            COALESCE(snippetText, '') LIKE '%' || :query || '%' COLLATE NOCASE OR
            note LIKE '%' || :query || '%' COLLATE NOCASE OR
            EXISTS (
              SELECT 1 FROM item_tag_cross_ref ref
              INNER JOIN tags t ON t.id = ref.tagId
              WHERE ref.itemId = saved_items.id
                AND t.name LIKE '%' || :query || '%' COLLATE NOCASE
            )
          )
        ORDER BY isStarred DESC, createdAt DESC
        """
    )
    fun observeItems(
        isArchived: Boolean,
        type: ItemType?,
        tagId: Long?,
        query: String,
        starredOnly: Boolean = false
    ): Flow<List<SavedItemWithTags>>

    @Transaction
    @Query(
        """
        SELECT * FROM saved_items
        WHERE isArchived = :isArchived
          AND (:type IS NULL OR type = :type)
          AND (
            :tagId IS NULL OR EXISTS (
              SELECT 1 FROM item_tag_cross_ref ref
              WHERE ref.itemId = saved_items.id AND ref.tagId = :tagId
            )
          )
          AND (
            :query = '' OR
            title LIKE '%' || :query || '%' COLLATE NOCASE OR
            COALESCE(domain, '') LIKE '%' || :query || '%' COLLATE NOCASE OR
            COALESCE(url, '') LIKE '%' || :query || '%' COLLATE NOCASE OR
            COALESCE(cleanUrl, '') LIKE '%' || :query || '%' COLLATE NOCASE OR
            COALESCE(snippetText, '') LIKE '%' || :query || '%' COLLATE NOCASE OR
            note LIKE '%' || :query || '%' COLLATE NOCASE OR
            EXISTS (
              SELECT 1 FROM item_tag_cross_ref ref
              INNER JOIN tags t ON t.id = ref.tagId
              WHERE ref.itemId = saved_items.id
                AND t.name LIKE '%' || :query || '%' COLLATE NOCASE
            )
          )
        ORDER BY isStarred DESC, createdAt DESC
        """
    )
    suspend fun searchItemsOnce(
        isArchived: Boolean,
        type: ItemType? = null,
        tagId: Long? = null,
        query: String = ""
    ): List<SavedItemWithTags>

    @Transaction
    @Query("SELECT * FROM saved_items ORDER BY createdAt DESC")
    suspend fun getAllItemsWithTagsOnce(): List<SavedItemWithTags>

    @Transaction
    @Query("SELECT * FROM saved_items WHERE id IN (:ids)")
    suspend fun getItemsWithTagsByIds(ids: List<Long>): List<SavedItemWithTags>

    @Transaction
    @Query("SELECT * FROM saved_items WHERE id = :id")
    suspend fun getItemWithTags(id: Long): SavedItemWithTags?

    @Query("SELECT * FROM saved_items WHERE cleanUrl IS NOT NULL AND LOWER(cleanUrl) = LOWER(:cleanUrl) LIMIT 1")
    suspend fun findByCleanUrl(cleanUrl: String): SavedItem?

    @Query("SELECT * FROM saved_items WHERE type = 'SNIPPET' AND snippetText IS NOT NULL AND LOWER(TRIM(snippetText)) = LOWER(TRIM(:snippetText)) LIMIT 1")
    suspend fun findBySnippet(snippetText: String): SavedItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: SavedItem): Long

    @Update
    suspend fun updateItem(item: SavedItem)

    @Query("UPDATE saved_items SET title = :title, updatedAt = :updatedAt WHERE id = :id AND (:force = 1 OR isTitleUserEdited = 0)")
    suspend fun updateTitleFromMetadata(
        id: Long,
        title: String,
        force: Boolean,
        updatedAt: Long = System.currentTimeMillis()
    ): Int

    @Query("DELETE FROM saved_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    @Query("DELETE FROM saved_items WHERE id IN (:ids)")
    suspend fun deleteItemsByIds(ids: List<Long>)

    @Query("UPDATE saved_items SET isStarred = :starred, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setStarred(id: Long, starred: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE saved_items SET isStarred = :starred, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun setStarredBulk(ids: List<Long>, starred: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE saved_items SET isArchived = :archived, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE saved_items SET isArchived = :archived, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun setArchivedBulk(ids: List<Long>, archived: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM tags ORDER BY name COLLATE NOCASE ASC")
    fun observeAllTags(): Flow<List<Tag>>

    @Query(
        """
        SELECT t.*, COUNT(ref.itemId) AS itemCount
        FROM tags t
        LEFT JOIN item_tag_cross_ref ref ON t.id = ref.tagId
        GROUP BY t.id
        ORDER BY t.name COLLATE NOCASE ASC
        """
    )
    fun observeTagsWithCount(): Flow<List<TagWithCount>>

    @Query(
        """
        SELECT t.*, COUNT(ref.itemId) AS itemCount
        FROM tags t
        LEFT JOIN item_tag_cross_ref ref ON t.id = ref.tagId
        GROUP BY t.id
        ORDER BY t.name COLLATE NOCASE ASC
        """
    )
    suspend fun getTagsWithCountOnce(): List<TagWithCount>

    @Query("SELECT * FROM tags ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllTags(): List<Tag>

    @Query("SELECT * FROM tags WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findTagByName(name: String): Tag?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: Tag): Long

    @Query("UPDATE tags SET name = :newName WHERE id = :tagId")
    suspend fun updateTagName(tagId: Long, newName: String)

    @Delete
    suspend fun deleteTag(tag: Tag)

    @Query("DELETE FROM tags WHERE id = :tagId")
    suspend fun deleteTagById(tagId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItemTagCrossRef(crossRef: ItemTagCrossRef)

    @Query("DELETE FROM item_tag_cross_ref WHERE itemId = :itemId")
    suspend fun deleteTagsForItem(itemId: Long)

    @Query("DELETE FROM item_tag_cross_ref WHERE itemId IN (:itemIds) AND tagId IN (:tagIds)")
    suspend fun deleteTagsForItems(itemIds: List<Long>, tagIds: List<Long>)

    @Query(
        """
        INSERT OR IGNORE INTO item_tag_cross_ref(itemId, tagId)
        SELECT itemId, :targetTagId FROM item_tag_cross_ref WHERE tagId = :sourceTagId
        """
    )
    suspend fun copyTagLinks(sourceTagId: Long, targetTagId: Long)

    @Transaction
    suspend fun getOrCreateTagId(rawName: String): Long? {
        val cleaned = rawName.trim()
        if (cleaned.isEmpty()) return null
        val existing = findTagByName(cleaned)
        if (existing != null) return existing.id
        val insertedId = insertTag(Tag(name = cleaned))
        return if (insertedId != -1L) insertedId else findTagByName(cleaned)?.id
    }

    @Transaction
    suspend fun replaceTagsForItem(itemId: Long, tagNames: List<String>) {
        deleteTagsForItem(itemId)
        val distinctNames = tagNames
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
        for (name in distinctNames) {
            val tagId = getOrCreateTagId(name) ?: continue
            insertItemTagCrossRef(ItemTagCrossRef(itemId = itemId, tagId = tagId))
        }
    }

    @Transaction
    suspend fun saveItemWithTags(item: SavedItem, tagNames: List<String>): Long {
        val itemId = if (item.id == 0L) {
            insertItem(item)
        } else {
            updateItem(item)
            item.id
        }
        replaceTagsForItem(itemId, tagNames)
        return itemId
    }

    @Transaction
    suspend fun restoreItemsWithTags(entries: List<SavedItemWithTags>) {
        for (entry in entries) {
            val insertedId = insertItem(entry.item)
            replaceTagsForItem(insertedId, entry.tags.map { it.name })
        }
    }

    @Transaction
    suspend fun addTagsToItems(itemIds: List<Long>, tagNames: List<String>) {
        if (itemIds.isEmpty()) return
        val distinctNames = tagNames
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
        for (name in distinctNames) {
            val tagId = getOrCreateTagId(name) ?: continue
            for (itemId in itemIds) {
                insertItemTagCrossRef(ItemTagCrossRef(itemId = itemId, tagId = tagId))
            }
        }
    }

    @Transaction
    suspend fun renameTag(tagId: Long, rawNewName: String): Boolean {
        val cleaned = rawNewName.trim()
        if (cleaned.isEmpty()) return false
        val existing = findTagByName(cleaned)
        return if (existing != null && existing.id != tagId) {
            mergeTags(sourceTagId = tagId, targetTagId = existing.id)
        } else {
            updateTagName(tagId, cleaned)
            true
        }
    }

    @Transaction
    suspend fun mergeTags(sourceTagId: Long, targetTagId: Long): Boolean {
        if (sourceTagId == targetTagId) return false
        copyTagLinks(sourceTagId = sourceTagId, targetTagId = targetTagId)
        deleteTagById(sourceTagId)
        return true
    }
}

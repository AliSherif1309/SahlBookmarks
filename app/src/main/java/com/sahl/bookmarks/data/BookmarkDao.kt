package com.sahl.bookmarks.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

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
    fun observeItems(
        isArchived: Boolean,
        type: ItemType?,
        tagId: Long?,
        query: String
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
    @Query("SELECT * FROM saved_items WHERE id = :id")
    suspend fun getItemWithTags(id: Long): SavedItemWithTags?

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

    @Query("UPDATE saved_items SET isStarred = :starred, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setStarred(id: Long, starred: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE saved_items SET isArchived = :archived, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM tags ORDER BY name COLLATE NOCASE ASC")
    fun observeAllTags(): Flow<List<Tag>>

    @Query("SELECT * FROM tags ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllTags(): List<Tag>

    @Query("SELECT * FROM tags WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findTagByName(name: String): Tag?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: Tag): Long

    @Delete
    suspend fun deleteTag(tag: Tag)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItemTagCrossRef(crossRef: ItemTagCrossRef)

    @Query("DELETE FROM item_tag_cross_ref WHERE itemId = :itemId")
    suspend fun deleteTagsForItem(itemId: Long)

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
}

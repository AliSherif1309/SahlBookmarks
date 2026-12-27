package com.sahl.bookmarks.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "saved_items")
data class SavedItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: ItemType,
    val title: String,
    val url: String? = null,
    val cleanUrl: String? = null,
    val domain: String? = null,
    val snippetText: String? = null,
    val note: String = "",
    val isStarred: Boolean = false,
    val isArchived: Boolean = false,
    val isTitleUserEdited: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val description: String = "",
    val authorName: String = "",
    val isRead: Boolean = false,
    val openCount: Int = 0,
    val lastOpenedAt: Long = 0L,
    val offlineContent: String? = null,
    val readingTimeMinutes: Int = 0
)

@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)]
)
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String
)

@Entity(
    tableName = "item_tag_cross_ref",
    primaryKeys = ["itemId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = SavedItem::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tag::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tagId"])]
)
data class ItemTagCrossRef(
    val itemId: Long,
    val tagId: Long
)

data class SavedItemWithTags(
    @Embedded val item: SavedItem,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ItemTagCrossRef::class,
            parentColumn = "itemId",
            entityColumn = "tagId"
        )
    )
    val tags: List<Tag>
)

data class TagWithCount(
    @Embedded val tag: Tag,
    val itemCount: Int
)

data class DomainWithCount(
    val domain: String,
    val itemCount: Int
)

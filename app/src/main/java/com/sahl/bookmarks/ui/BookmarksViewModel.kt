package com.sahl.bookmarks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahl.bookmarks.data.BookmarkCounts
import com.sahl.bookmarks.data.BookmarkRepository
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.SortOrder
import com.sahl.bookmarks.data.Tag
import com.sahl.bookmarks.data.TagWithCount
import com.sahl.bookmarks.util.ImportResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class FilterState(
    val isArchived: Boolean = false,
    val type: ItemType? = null,
    val tagId: Long? = null,
    val query: String = "",
    val sortOrder: SortOrder = SortOrder.NEWEST,
    val starredOnly: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class BookmarksViewModel(
    private val repository: BookmarkRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    val counts: StateFlow<BookmarkCounts> = repository.observeCounts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BookmarkCounts()
        )

    val items: StateFlow<List<SavedItemWithTags>> = _filterState
        .flatMapLatest { filter ->
            repository.observeItems(
                isArchived = filter.isArchived,
                type = filter.type,
                tagId = filter.tagId,
                query = filter.query,
                sortOrder = filter.sortOrder,
                starredOnly = filter.starredOnly
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allTags: StateFlow<List<Tag>> = repository.observeAllTags()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val tagsWithCount: StateFlow<List<TagWithCount>> = repository.observeTagsWithCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun setSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(query = query)
    }

    fun setArchivedView(archived: Boolean) {
        _filterState.value = _filterState.value.copy(isArchived = archived)
    }

    fun setTypeFilter(type: ItemType?) {
        _filterState.value = _filterState.value.copy(type = type)
    }

    fun setTagFilter(tagId: Long?) {
        val current = _filterState.value.tagId
        _filterState.value = _filterState.value.copy(tagId = if (current == tagId) null else tagId)
    }

    fun setSortOrder(sortOrder: SortOrder) {
        _filterState.value = _filterState.value.copy(sortOrder = sortOrder)
    }

    fun setStarredOnly(starredOnly: Boolean) {
        _filterState.value = _filterState.value.copy(starredOnly = starredOnly)
    }

    fun applyDrawerFilter(
        isArchived: Boolean = false,
        type: ItemType? = null,
        starredOnly: Boolean = false
    ) {
        _filterState.value = _filterState.value.copy(
            isArchived = isArchived,
            type = type,
            starredOnly = starredOnly,
            tagId = null
        )
    }

    fun resetFilters() {
        _filterState.value = _filterState.value.copy(
            type = null,
            tagId = null,
            sortOrder = SortOrder.NEWEST,
            starredOnly = false
        )
    }

    suspend fun findDuplicate(cleanUrl: String?, snippetText: String?): SavedItem? =
        withContext(Dispatchers.IO) {
            repository.findDuplicate(cleanUrl, snippetText)
        }

    fun saveNewItem(
        type: ItemType,
        title: String,
        url: String?,
        cleanUrl: String?,
        domain: String?,
        snippetText: String?,
        note: String,
        tagNames: List<String>,
        isTitleUserEdited: Boolean = false,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveNewItem(
                type = type,
                title = title,
                url = url,
                cleanUrl = cleanUrl,
                domain = domain,
                snippetText = snippetText,
                note = note,
                tagNames = tagNames,
                isTitleUserEdited = isTitleUserEdited
            )
            onSaved()
        }
    }

    fun refreshMetadata(itemId: Long, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val fetched = withContext(Dispatchers.IO) {
                repository.fetchAndApplyMetadata(itemId, forceRefresh = true)
            }
            onResult(fetched)
        }
    }

    fun updateItemDetails(
        existing: SavedItem,
        newTitle: String,
        newNote: String,
        tagNames: List<String>,
        onUpdated: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateItemDetails(
                existing = existing,
                newTitle = newTitle,
                newNote = newNote,
                tagNames = tagNames
            )
            onUpdated()
        }
    }

    fun toggleStar(item: SavedItem) {
        viewModelScope.launch {
            repository.toggleStar(item)
        }
    }

    fun setArchived(itemId: Long, archived: Boolean) {
        viewModelScope.launch {
            repository.setArchived(itemId, archived)
        }
    }

    fun deleteItem(itemId: Long) {
        viewModelScope.launch {
            repository.deleteItem(itemId)
        }
    }

    // Phase 4: Bulk operations
    fun bulkSetStarred(ids: List<Long>, starred: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.bulkSetStarred(ids, starred)
            onDone()
        }
    }

    fun bulkSetArchived(ids: List<Long>, archived: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.bulkSetArchived(ids, archived)
            onDone()
        }
    }

    fun bulkAddTags(itemIds: List<Long>, tagNames: List<String>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.bulkAddTags(itemIds, tagNames)
            onDone()
        }
    }

    fun bulkRemoveTags(itemIds: List<Long>, tagIds: List<Long>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.bulkRemoveTags(itemIds, tagIds)
            onDone()
        }
    }

    fun bulkDeleteWithUndo(ids: List<Long>, onDeleted: (List<SavedItemWithTags>) -> Unit) {
        viewModelScope.launch {
            val snapshot = repository.bulkDeleteItemsWithSnapshot(ids)
            onDeleted(snapshot)
        }
    }

    fun restoreDeletedItems(entries: List<SavedItemWithTags>) {
        viewModelScope.launch {
            repository.restoreItemsWithTags(entries)
        }
    }

    // Phase 4: Tag Manager
    fun createTag(name: String) {
        viewModelScope.launch {
            repository.createTag(name)
        }
    }

    fun renameTag(tagId: Long, newName: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.renameTag(tagId, newName)
            onDone(ok)
        }
    }

    fun mergeTags(sourceTagId: Long, targetTagId: Long, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.mergeTags(sourceTagId, targetTagId)
            if (ok && _filterState.value.tagId == sourceTagId) {
                _filterState.value = _filterState.value.copy(tagId = targetTagId)
            }
            onDone(ok)
        }
    }

    fun deleteTag(tagId: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteTag(tagId)
            if (_filterState.value.tagId == tagId) {
                _filterState.value = _filterState.value.copy(tagId = null)
            }
            onDone()
        }
    }

    fun exportJson(onReady: (Result<Pair<Int, String>>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { repository.exportJson() } }
            onReady(result)
        }
    }

    fun exportNetscapeHtml(onReady: (Result<Pair<Int, String>>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { repository.exportNetscapeHtml() } }
            onReady(result)
        }
    }

    fun importJson(jsonText: String, onDone: (Result<ImportResult>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { repository.importJson(jsonText) } }
            onDone(result)
        }
    }

    fun importNetscapeHtml(htmlText: String, onDone: (Result<ImportResult>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { repository.importNetscapeHtml(htmlText) } }
            onDone(result)
        }
    }

    class Factory(private val repository: BookmarkRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BookmarksViewModel(repository) as T
        }
    }
}

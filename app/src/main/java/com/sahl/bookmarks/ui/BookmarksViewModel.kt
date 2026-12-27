package com.sahl.bookmarks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahl.bookmarks.data.BookmarkCounts
import com.sahl.bookmarks.data.BookmarkRepository
import com.sahl.bookmarks.data.DomainWithCount
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SavedItem
import com.sahl.bookmarks.data.SavedItemWithTags
import com.sahl.bookmarks.data.SmartFilter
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
    val selectedTagIds: Set<Long> = emptySet(),
    val query: String = "",
    val sortOrder: SortOrder = SortOrder.NEWEST,
    val starredOnly: Boolean = false,
    val smartFilter: SmartFilter = SmartFilter.NONE,
    val domainFilter: String? = null
) {
    val hasActiveFilterOrSort: Boolean
        get() = sortOrder != SortOrder.NEWEST ||
            starredOnly ||
            type != null ||
            selectedTagIds.isNotEmpty() ||
            smartFilter != SmartFilter.NONE ||
            !domainFilter.isNullOrBlank()
}

data class BatchRefreshProgress(
    val done: Int,
    val total: Int
)

@OptIn(ExperimentalCoroutinesApi::class)
class BookmarksViewModel(
    private val repository: BookmarkRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    private val _batchRefreshProgress = MutableStateFlow<BatchRefreshProgress?>(null)
    val batchRefreshProgress: StateFlow<BatchRefreshProgress?> = _batchRefreshProgress.asStateFlow()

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
                selectedTagIds = filter.selectedTagIds,
                query = filter.query,
                sortOrder = filter.sortOrder,
                starredOnly = filter.starredOnly,
                smartFilter = filter.smartFilter,
                domainFilter = filter.domainFilter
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

    val domainsWithCount: StateFlow<List<DomainWithCount>> = repository.observeDomainsWithCount()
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

    fun toggleTagFilter(tagId: Long) {
        val current = _filterState.value.selectedTagIds
        val next = if (tagId in current) current - tagId else current + tagId
        _filterState.value = _filterState.value.copy(selectedTagIds = next)
    }

    fun clearTagFilters() {
        _filterState.value = _filterState.value.copy(selectedTagIds = emptySet())
    }

    fun setSortOrder(sortOrder: SortOrder) {
        _filterState.value = _filterState.value.copy(sortOrder = sortOrder)
    }

    fun setStarredOnly(starredOnly: Boolean) {
        _filterState.value = _filterState.value.copy(starredOnly = starredOnly)
    }

    fun setSmartFilter(smartFilter: SmartFilter) {
        val next = if (_filterState.value.smartFilter == smartFilter) SmartFilter.NONE else smartFilter
        _filterState.value = _filterState.value.copy(smartFilter = next)
    }

    fun setDomainFilter(domain: String?) {
        val normalized = domain?.trim()?.takeIf { it.isNotEmpty() }
        _filterState.value = _filterState.value.copy(
            domainFilter = if (_filterState.value.domainFilter.equals(normalized, ignoreCase = true)) null else normalized
        )
    }

    fun applyDrawerFilter(
        isArchived: Boolean = false,
        type: ItemType? = null,
        starredOnly: Boolean = false,
        smartFilter: SmartFilter = SmartFilter.NONE,
        domainFilter: String? = null
    ) {
        _filterState.value = _filterState.value.copy(
            isArchived = isArchived,
            type = type,
            starredOnly = starredOnly,
            smartFilter = smartFilter,
            domainFilter = domainFilter,
            selectedTagIds = emptySet()
        )
    }

    fun resetFilters() {
        _filterState.value = _filterState.value.copy(
            type = null,
            selectedTagIds = emptySet(),
            sortOrder = SortOrder.NEWEST,
            starredOnly = false,
            smartFilter = SmartFilter.NONE,
            domainFilter = null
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
        isStarred: Boolean = false,
        description: String = "",
        authorName: String = "",
        saveOfflineCopy: Boolean = false,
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
                isTitleUserEdited = isTitleUserEdited,
                isStarred = isStarred,
                description = description,
                authorName = authorName,
                saveOfflineCopy = saveOfflineCopy
            )
            onSaved()
        }
    }

    fun mergeIntoExisting(
        existingId: Long,
        additionalNote: String,
        additionalTags: List<String>,
        starIfRequested: Boolean = false,
        onMerged: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val ok = repository.mergeIntoExisting(
                existingId = existingId,
                additionalNote = additionalNote,
                additionalTags = additionalTags,
                starIfRequested = starIfRequested,
                restoreToInbox = true
            )
            onMerged(ok)
        }
    }

    fun saveMultipleUrls(
        rawUrls: List<String>,
        tagNames: List<String>,
        note: String = "",
        isStarred: Boolean = false,
        onDone: (ImportResult) -> Unit
    ) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                repository.saveMultipleUrls(rawUrls, tagNames, note, isStarred)
            }
            onDone(res)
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

    fun refreshAllMissingMetadata(onComplete: (Int) -> Unit) {
        if (_batchRefreshProgress.value != null) return
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) {
                repository.refreshAllMissingMetadata { done, total ->
                    _batchRefreshProgress.value = BatchRefreshProgress(done, total)
                }
            }
            _batchRefreshProgress.value = null
            onComplete(updated)
        }
    }

    fun saveOfflineCopy(itemId: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                repository.fetchAndSaveOfflineContent(itemId)
            }
            onResult(ok)
        }
    }

    fun clearOfflineCopy(itemId: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.clearOfflineContent(itemId)
            onDone()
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

    fun setRead(itemId: Long, isRead: Boolean) {
        viewModelScope.launch {
            repository.setRead(itemId, isRead)
        }
    }

    fun recordOpen(itemId: Long) {
        viewModelScope.launch {
            repository.recordOpen(itemId)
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

    // Bulk operations
    fun bulkSetStarred(ids: List<Long>, starred: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.bulkSetStarred(ids, starred)
            onDone()
        }
    }

    fun bulkSetRead(ids: List<Long>, isRead: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.bulkSetRead(ids, isRead)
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

    // Tag Manager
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
            val current = _filterState.value.selectedTagIds
            if (ok && sourceTagId in current) {
                _filterState.value = _filterState.value.copy(
                    selectedTagIds = (current - sourceTagId) + targetTagId
                )
            }
            onDone(ok)
        }
    }

    fun deleteTag(tagId: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteTag(tagId)
            if (tagId in _filterState.value.selectedTagIds) {
                _filterState.value = _filterState.value.copy(
                    selectedTagIds = _filterState.value.selectedTagIds - tagId
                )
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

    fun exportMarkdown(onReady: (Result<Pair<Int, String>>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { repository.exportMarkdown() } }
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

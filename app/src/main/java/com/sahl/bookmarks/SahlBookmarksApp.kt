package com.sahl.bookmarks

import android.app.Application
import com.sahl.bookmarks.data.BookmarkDatabase
import com.sahl.bookmarks.data.BookmarkRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class SahlBookmarksApp : Application() {
    val applicationScope: CoroutineScope by lazy {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
    val database: BookmarkDatabase by lazy { BookmarkDatabase.getInstance(this) }
    val repository: BookmarkRepository by lazy {
        BookmarkRepository(database.bookmarkDao(), applicationScope)
    }
}

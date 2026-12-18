package com.sahl.bookmarks

import android.app.Application
import com.sahl.bookmarks.data.BookmarkDatabase
import com.sahl.bookmarks.data.BookmarkRepository

class SahlBookmarksApp : Application() {
    val database: BookmarkDatabase by lazy { BookmarkDatabase.getInstance(this) }
    val repository: BookmarkRepository by lazy { BookmarkRepository(database.bookmarkDao()) }
}

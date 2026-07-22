package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class BrowserRepository(private val db: AppDatabase) {

    // Bookmarks
    val bookmarks: Flow<List<BookmarkEntity>> = db.bookmarkDao().getAllBookmarks()

    suspend fun addBookmark(title: String, url: String, faviconUrl: String? = null): Long {
        if (url.isBlank()) return -1
        val bookmark = BookmarkEntity(title = title.ifBlank { url }, url = url, faviconUrl = faviconUrl)
        return db.bookmarkDao().insertBookmark(bookmark)
    }

    suspend fun deleteBookmark(bookmark: BookmarkEntity) = db.bookmarkDao().deleteBookmark(bookmark)
    suspend fun deleteBookmarkByUrl(url: String) = db.bookmarkDao().deleteBookmarkByUrl(url)
    fun isBookmarked(url: String): Flow<Boolean> = db.bookmarkDao().isBookmarked(url)

    // History
    val history: Flow<List<HistoryEntity>> = db.historyDao().getAllHistory()

    fun searchHistory(query: String): Flow<List<HistoryEntity>> = db.historyDao().searchHistory(query)

    suspend fun addHistory(title: String, url: String, faviconUrl: String? = null): Long {
        if (url.isBlank() || url.startsWith("about:") || url.startsWith("content:")) return -1
        val history = HistoryEntity(title = title.ifBlank { url }, url = url, faviconUrl = faviconUrl)
        return db.historyDao().insertHistory(history)
    }

    suspend fun deleteHistory(history: HistoryEntity) = db.historyDao().deleteHistory(history)
    suspend fun clearHistory() = db.historyDao().clearAllHistory()

    // Tabs
    val tabs: Flow<List<TabEntity>> = db.tabDao().getAllTabs()

    suspend fun saveTab(tab: TabEntity): Long = db.tabDao().insertTab(tab)
    suspend fun updateTab(tab: TabEntity) = db.tabDao().updateTab(tab)
    suspend fun deleteTab(tab: TabEntity) = db.tabDao().deleteTab(tab)
    suspend fun clearAllTabs() = db.tabDao().clearAllTabs()

    // Recently Closed Tabs
    val recentlyClosedTabs: Flow<List<RecentlyClosedTabEntity>> = db.recentlyClosedTabDao().getRecentlyClosedTabs()

    suspend fun addRecentlyClosedTab(title: String, url: String, isIncognito: Boolean) {
        if (url.isBlank() || isIncognito) return
        db.recentlyClosedTabDao().insertClosedTab(RecentlyClosedTabEntity(title = title, url = url, isIncognito = isIncognito))
    }

    suspend fun deleteRecentlyClosedTab(id: Long) = db.recentlyClosedTabDao().deleteClosedTab(id)

    // Downloads
    val downloads: Flow<List<DownloadEntity>> = db.downloadDao().getAllDownloads()

    suspend fun addDownload(fileName: String, url: String, filePath: String, fileSize: Long, mimeType: String): Long {
        val download = DownloadEntity(
            fileName = fileName,
            url = url,
            filePath = filePath,
            fileSize = fileSize,
            mimeType = mimeType,
            status = "COMPLETED"
        )
        return db.downloadDao().insertDownload(download)
    }

    suspend fun deleteDownload(download: DownloadEntity) = db.downloadDao().deleteDownload(download)
    suspend fun clearDownloads() = db.downloadDao().clearAllDownloads()
}

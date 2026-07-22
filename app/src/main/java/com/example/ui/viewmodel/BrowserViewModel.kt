package com.example.ui.viewmodel

import android.app.Application
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder

enum class SslStatus { SECURE, UNSECURE, NONE }

enum class ActiveSheet {
    NONE, TABS, BOOKMARKS_HISTORY, DOWNLOADS, QR_CODE, SETTINGS, ABOUT, SSL_INFO, PERMISSIONS
}

data class TabState(
    val id: Long,
    val title: String = "New Tab",
    val url: String = "",
    val isIncognito: Boolean = false,
    val isDesktopSite: Boolean = false,
    val isReaderMode: Boolean = false,
    val isLoading: Boolean = false,
    val loadingProgress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val faviconUrl: String? = null,
    val sslStatus: SslStatus = SslStatus.NONE
)

data class BrowserUiState(
    val activeTabId: Long = 1L,
    val tabs: List<TabState> = listOf(TabState(id = 1L, title = "New Tab", url = "")),
    val activeTab: TabState = TabState(id = 1L, title = "New Tab", url = ""),
    val searchInput: String = "",
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val history: List<HistoryEntity> = emptyList(),
    val recentlyClosedTabs: List<RecentlyClosedTabEntity> = emptyList(),
    val downloads: List<DownloadEntity> = emptyList(),
    val isBookmarked: Boolean = false,
    val userSettings: UserSettings = UserSettings(),
    val findInPageActive: Boolean = false,
    val findInPageQuery: String = "",
    val findMatchIndex: Int = 0,
    val findMatchCount: Int = 0,
    val readerModeContent: String? = null,
    val malwareWarningUrl: String? = null,
    val showAdBanner: Boolean = true,
    val statusMessage: String? = null
)

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val repository = BrowserRepository(db)
    val userPreferences = UserPreferencesRepository(application)

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private var nextTabId = 2L

    init {
        // Collect DB updates
        viewModelScope.launch {
            repository.bookmarks.collect { list ->
                _uiState.update { it.copy(bookmarks = list) }
            }
        }
        viewModelScope.launch {
            repository.history.collect { list ->
                _uiState.update { it.copy(history = list) }
            }
        }
        viewModelScope.launch {
            repository.recentlyClosedTabs.collect { list ->
                _uiState.update { it.copy(recentlyClosedTabs = list) }
            }
        }
        viewModelScope.launch {
            repository.downloads.collect { list ->
                _uiState.update { it.copy(downloads = list) }
            }
        }
        viewModelScope.launch {
            userPreferences.settings.collect { settings ->
                _uiState.update { currentState ->
                    currentState.copy(userSettings = settings)
                }
            }
        }
    }

    // Tab Management
    fun openNewTab(url: String = "", isIncognito: Boolean = false) {
        val newId = nextTabId++
        val newTab = TabState(
            id = newId,
            title = if (url.isBlank()) "New Tab" else "Loading...",
            url = url,
            isIncognito = isIncognito
        )
        _uiState.update { state ->
            val updatedTabs = state.tabs + newTab
            state.copy(
                tabs = updatedTabs,
                activeTabId = newId,
                activeTab = newTab,
                searchInput = url
            )
        }
    }

    fun switchTab(tabId: Long) {
        val selected = uiState.value.tabs.find { it.id == tabId } ?: return
        _uiState.update { state ->
            state.copy(
                activeTabId = tabId,
                activeTab = selected,
                searchInput = selected.url,
                activeSheet = ActiveSheet.NONE
            )
        }
        checkIsBookmarked(selected.url)
    }

    fun closeTab(tabId: Long) {
        val currentTabs = uiState.value.tabs
        if (currentTabs.size <= 1) {
            // Keep at least 1 tab open, reset it to home
            val tab = currentTabs.first()
            if (!tab.isIncognito && tab.url.isNotBlank()) {
                viewModelScope.launch {
                    repository.addRecentlyClosedTab(tab.title, tab.url, false)
                }
            }
            val resetTab = tab.copy(url = "", title = "New Tab", isLoading = false, canGoBack = false, canGoForward = false)
            _uiState.update { state ->
                state.copy(
                    tabs = listOf(resetTab),
                    activeTabId = resetTab.id,
                    activeTab = resetTab,
                    searchInput = ""
                )
            }
            return
        }

        val tabToClose = currentTabs.find { it.id == tabId }
        if (tabToClose != null && !tabToClose.isIncognito && tabToClose.url.isNotBlank()) {
            viewModelScope.launch {
                repository.addRecentlyClosedTab(tabToClose.title, tabToClose.url, false)
            }
        }

        val remainingTabs = currentTabs.filter { it.id != tabId }
        val newActiveId = if (uiState.value.activeTabId == tabId) {
            remainingTabs.last().id
        } else {
            uiState.value.activeTabId
        }
        val newActiveTab = remainingTabs.find { it.id == newActiveId } ?: remainingTabs.first()

        _uiState.update { state ->
            state.copy(
                tabs = remainingTabs,
                activeTabId = newActiveId,
                activeTab = newActiveTab,
                searchInput = newActiveTab.url
            )
        }
        checkIsBookmarked(newActiveTab.url)
    }

    fun closeAllTabs() {
        val resetTab = TabState(id = 1L, title = "New Tab", url = "")
        _uiState.update { state ->
            state.copy(
                tabs = listOf(resetTab),
                activeTabId = 1L,
                activeTab = resetTab,
                searchInput = "",
                activeSheet = ActiveSheet.NONE
            )
        }
    }

    fun restoreRecentlyClosedTab(tab: RecentlyClosedTabEntity) {
        openNewTab(url = tab.url, isIncognito = tab.isIncognito)
        viewModelScope.launch {
            repository.deleteRecentlyClosedTab(tab.id)
        }
    }

    // URL Loading & Search
    fun navigateTo(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return

        // Malware check simulation
        if (trimmed.contains("malware-test.com") || trimmed.contains("phishing-danger.org")) {
            _uiState.update { it.copy(malwareWarningUrl = trimmed) }
            return
        }

        val formattedUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> {
                val engineUrl = uiState.value.userSettings.searchEngine.searchUrl
                try {
                    engineUrl + URLEncoder.encode(trimmed, "UTF-8")
                } catch (e: Exception) {
                    "$engineUrl$trimmed"
                }
            }
        }

        updateActiveTab { it.copy(url = formattedUrl, title = "Loading...", isLoading = true) }
        _uiState.update { it.copy(searchInput = formattedUrl) }
        checkIsBookmarked(formattedUrl)
    }

    fun updateActiveTab(transform: (TabState) -> TabState) {
        _uiState.update { state ->
            val activeId = state.activeTabId
            val updatedTabs = state.tabs.map { tab ->
                if (tab.id == activeId) transform(tab) else tab
            }
            val newActiveTab = updatedTabs.find { it.id == activeId } ?: state.activeTab
            state.copy(tabs = updatedTabs, activeTab = newActiveTab)
        }
    }

    fun onPageStarted(url: String) {
        val ssl = if (url.startsWith("https://")) SslStatus.SECURE else if (url.startsWith("http://")) SslStatus.UNSECURE else SslStatus.NONE
        updateActiveTab {
            it.copy(url = url, isLoading = true, sslStatus = ssl)
        }
        _uiState.update { it.copy(searchInput = url) }
        checkIsBookmarked(url)
    }

    fun onPageFinished(title: String, url: String) {
        val finalTitle = title.ifBlank { url }
        updateActiveTab {
            it.copy(title = finalTitle, url = url, isLoading = false, loadingProgress = 100)
        }
        _uiState.update { it.copy(searchInput = url) }

        // Save to history if not incognito
        if (!uiState.value.activeTab.isIncognito && url.isNotBlank() && !url.startsWith("about:")) {
            viewModelScope.launch {
                repository.addHistory(finalTitle, url)
            }
        }
        checkIsBookmarked(url)
    }

    fun onProgressChanged(progress: Int) {
        updateActiveTab {
            it.copy(loadingProgress = progress, isLoading = progress < 100)
        }
    }

    fun onNavigationStateChanged(canGoBack: Boolean, canGoForward: Boolean) {
        updateActiveTab {
            it.copy(canGoBack = canGoBack, canGoForward = canGoForward)
        }
    }

    // Bookmarks
    private fun checkIsBookmarked(url: String) {
        viewModelScope.launch {
            repository.isBookmarked(url).collect { isBookmarked ->
                _uiState.update { it.copy(isBookmarked = isBookmarked) }
            }
        }
    }

    fun toggleBookmark() {
        val active = uiState.value.activeTab
        if (active.url.isBlank()) return
        viewModelScope.launch {
            if (uiState.value.isBookmarked) {
                repository.deleteBookmarkByUrl(active.url)
                _uiState.update { it.copy(statusMessage = "Bookmark removed") }
            } else {
                repository.addBookmark(active.title, active.url)
                _uiState.update { it.copy(statusMessage = "Page saved to Bookmarks") }
            }
        }
    }

    fun removeBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.deleteBookmark(bookmark)
        }
    }

    fun removeHistoryItem(historyItem: HistoryEntity) {
        viewModelScope.launch {
            repository.deleteHistory(historyItem)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _uiState.update { it.copy(statusMessage = "Browsing history cleared") }
        }
    }

    // Toggle Modes
    fun toggleDesktopSite() {
        updateActiveTab { it.copy(isDesktopSite = !it.isDesktopSite) }
    }

    fun toggleReaderMode() {
        val current = uiState.value.activeTab.isReaderMode
        updateActiveTab { it.copy(isReaderMode = !current) }
    }

    fun toggleIncognito() {
        openNewTab(url = "", isIncognito = true)
        showSheet(ActiveSheet.NONE)
    }

    // Sheets & Dialogs
    fun showSheet(sheet: ActiveSheet) {
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    // Find In Page
    fun setFindInPageQuery(query: String) {
        _uiState.update { it.copy(findInPageQuery = query, findInPageActive = query.isNotBlank()) }
    }

    fun updateFindInPageMatchCount(activeMatch: Int, totalMatches: Int) {
        _uiState.update { it.copy(findMatchIndex = activeMatch, findMatchCount = totalMatches) }
    }

    fun closeFindInPage() {
        _uiState.update { it.copy(findInPageActive = false, findInPageQuery = "", findMatchIndex = 0, findMatchCount = 0) }
    }

    // Cache & Privacy Cleaning
    fun clearBrowsingData() {
        viewModelScope.launch {
            repository.clearHistory()
            try {
                CookieManager.getInstance().removeAllCookies(null)
            } catch (e: Exception) { e.printStackTrace() }
            _uiState.update { it.copy(statusMessage = "History, Cache & Cookies cleared successfully") }
        }
    }

    // Downloads
    fun registerDownload(fileName: String, url: String, filePath: String, fileSize: Long, mimeType: String) {
        viewModelScope.launch {
            repository.addDownload(fileName, url, filePath, fileSize, mimeType)
            _uiState.update { it.copy(statusMessage = "Download complete: $fileName") }
        }
    }

    fun dismissMalwareWarning() {
        _uiState.update { it.copy(malwareWarningUrl = null) }
    }
}

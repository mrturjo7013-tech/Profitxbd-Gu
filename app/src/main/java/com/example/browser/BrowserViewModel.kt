package com.example.browser

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookmarkEntity
import com.example.data.BrowserDatabase
import com.example.data.BrowserRepository
import com.example.data.HistoryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val database = BrowserDatabase.getInstance(application)
    private val repository = BrowserRepository(database.bookmarkDao(), database.historyDao())
    private val preferences = BrowserPreferences(application)

    private var navSeq = 0L
    private fun nextSeq(): Long = ++navSeq

    private val initialTab = BrowserTab()
    private val _uiState = MutableStateFlow(
        BrowserUiState(
            tabs = listOf(initialTab),
            activeTabId = initialTab.id,
            settings = preferences.load(),
        ),
    )
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val speedDial: StateFlow<List<BookmarkEntity>> = repository.speedDial
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repository.recentHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _closedTabIds = MutableStateFlow<Set<String>>(emptySet())
    val closedTabIds: StateFlow<Set<String>> = _closedTabIds.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDefaultSpeedDialIfEmpty()
        }
        viewModelScope.launch {
            bookmarks.collect { list ->
                val activeUrl = _uiState.value.activeTab.url
                _uiState.update { state ->
                    state.copy(isCurrentUrlBookmarked = list.any { it.url == activeUrl })
                }
            }
        }
    }

    fun consumeClosedTabIds(ids: Set<String>) {
        _closedTabIds.update { it - ids }
    }

    fun openUrlOrSearch(rawInput: String, targetTabId: String = _uiState.value.activeTabId) {
        val resolved = UrlUtils.resolveInputToUrl(rawInput, _uiState.value.settings.searchEngine)
        _uiState.update { state ->
            val updatedTabs = state.tabs.map { tab ->
                if (tab.id == targetTabId) {
                    tab.copy(
                        url = resolved,
                        isLoading = resolved != BrowserTab.HOME_URL,
                        progress = if (resolved == BrowserTab.HOME_URL) 100 else 15,
                        title = if (resolved == BrowserTab.HOME_URL) "নতুন ট্যাব" else UrlUtils.extractHost(resolved),
                        isSecure = resolved.startsWith("https://", true),
                    )
                } else {
                    tab
                }
            }
            state.copy(
                tabs = updatedTabs,
                isOmniboxOpen = false,
                omniboxQuery = "",
                activeSheet = ActiveSheet.None,
                isCurrentUrlBookmarked = bookmarks.value.any { it.url == resolved },
                navCommand = if (resolved != BrowserTab.HOME_URL) {
                    WebNavCommand.LoadUrl(targetTabId, resolved, nextSeq())
                } else {
                    null
                },
            )
        }
    }

    fun goHome() {
        val activeId = _uiState.value.activeTabId
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map {
                    if (it.id == activeId) {
                        it.copy(
                            url = BrowserTab.HOME_URL,
                            title = "নতুন ট্যাব",
                            isLoading = false,
                            progress = 100,
                            canGoBack = false,
                            canGoForward = false,
                            isSecure = false,
                        )
                    } else {
                        it
                    }
                },
                activeSheet = ActiveSheet.None,
                findState = FindInPageState(),
                isCurrentUrlBookmarked = false,
            )
        }
    }

    fun openNewTab(incognito: Boolean = false, url: String = BrowserTab.HOME_URL) {
        val newTab = BrowserTab(url = url, isIncognito = incognito)
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs + newTab,
                activeTabId = newTab.id,
                activeSheet = ActiveSheet.None,
                isOmniboxOpen = false,
                findState = FindInPageState(),
                isCurrentUrlBookmarked = bookmarks.value.any { it.url == url },
                navCommand = if (url != BrowserTab.HOME_URL) {
                    WebNavCommand.LoadUrl(newTab.id, url, nextSeq())
                } else {
                    null
                },
            )
        }
        if (incognito) showToast("ইনকগনিটো ট্যাব খোলা হয়েছে")
    }

    fun switchTab(tabId: String) {
        val target = _uiState.value.tabs.firstOrNull { it.id == tabId } ?: return
        _uiState.update { state ->
            state.copy(
                activeTabId = tabId,
                activeSheet = ActiveSheet.None,
                findState = FindInPageState(),
                isCurrentUrlBookmarked = bookmarks.value.any { it.url == target.url },
            )
        }
    }

    fun closeTab(tabId: String) {
        val currentTabs = _uiState.value.tabs
        val closingTab = currentTabs.firstOrNull { it.id == tabId } ?: return
        _closedTabIds.update { it + tabId }

        if (currentTabs.size <= 1) {
            val replacement = BrowserTab()
            _uiState.update { state ->
                state.copy(
                    tabs = listOf(replacement),
                    activeTabId = replacement.id,
                    activeSheet = ActiveSheet.None,
                    findState = FindInPageState(),
                    isCurrentUrlBookmarked = false,
                )
            }
        } else {
            val idx = currentTabs.indexOf(closingTab)
            val remaining = currentTabs.filterNot { it.id == tabId }
            val nextActiveId = if (_uiState.value.activeTabId == tabId) {
                remaining[idx.coerceAtMost(remaining.lastIndex)].id
            } else {
                _uiState.value.activeTabId
            }
            val nextActive = remaining.first { it.id == nextActiveId }
            _uiState.update { state ->
                state.copy(
                    tabs = remaining,
                    activeTabId = nextActiveId,
                    isCurrentUrlBookmarked = bookmarks.value.any { it.url == nextActive.url },
                )
            }
        }
    }

    fun closeAllTabs() {
        val oldIds = _uiState.value.tabs.map { it.id }.toSet()
        _closedTabIds.update { it + oldIds }
        val fresh = BrowserTab()
        _uiState.update { state ->
            state.copy(
                tabs = listOf(fresh),
                activeTabId = fresh.id,
                activeSheet = ActiveSheet.None,
                findState = FindInPageState(),
                isCurrentUrlBookmarked = false,
            )
        }
        showToast("সব ট্যাব বন্ধ করা হয়েছে")
    }

    fun goBack() {
        val active = _uiState.value.activeTab
        if (active.isHome) return
        _uiState.update { it.copy(navCommand = WebNavCommand.GoBack(active.id, nextSeq())) }
    }

    fun goForward() {
        val active = _uiState.value.activeTab
        if (active.isHome) return
        _uiState.update { it.copy(navCommand = WebNavCommand.GoForward(active.id, nextSeq())) }
    }

    fun reloadOrStop() {
        val active = _uiState.value.activeTab
        if (active.isHome) return
        val cmd = if (active.isLoading) {
            WebNavCommand.Stop(active.id, nextSeq())
        } else {
            WebNavCommand.Reload(active.id, nextSeq())
        }
        _uiState.update { it.copy(navCommand = cmd) }
    }

    fun toggleDesktopMode() {
        val active = _uiState.value.activeTab
        val next = !active.isDesktopMode
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map {
                    if (it.id == active.id) it.copy(isDesktopMode = next) else it
                },
                activeSheet = ActiveSheet.None,
                navCommand = if (!active.isHome) WebNavCommand.Reload(active.id, nextSeq()) else null,
            )
        }
        showToast(if (next) "ডেস্কটপ সাইট চালু" else "মোবাইল সাইট চালু")
    }

    fun onWebPageStarted(tabId: String, url: String) {
        _uiState.update { state ->
            val updated = state.tabs.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = url,
                        isLoading = true,
                        progress = 15,
                        isSecure = url.startsWith("https://", true),
                    )
                } else {
                    tab
                }
            }
            state.copy(
                tabs = updated,
                isCurrentUrlBookmarked = if (tabId == state.activeTabId) {
                    bookmarks.value.any { it.url == url }
                } else {
                    state.isCurrentUrlBookmarked
                },
            )
        }
    }

    fun onWebProgress(tabId: String, progress: Int) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(progress = progress, isLoading = progress < 100)
                    } else {
                        tab
                    }
                },
            )
        }
    }

    fun onWebPageFinished(
        tabId: String,
        url: String,
        title: String,
        canGoBack: Boolean,
        canGoForward: Boolean,
    ) {
        val displayTitle = UrlUtils.shortDisplayTitle(title, url)
        var shouldRecordHistory = false
        _uiState.update { state ->
            val target = state.tabs.firstOrNull { it.id == tabId }
            shouldRecordHistory = target != null && !target.isIncognito && !url.startsWith("vela://") && url != "about:blank"
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            url = url,
                            title = displayTitle,
                            progress = 100,
                            isLoading = false,
                            canGoBack = canGoBack,
                            canGoForward = canGoForward,
                            isSecure = url.startsWith("https://", true),
                        )
                    } else {
                        tab
                    }
                },
                isCurrentUrlBookmarked = if (tabId == state.activeTabId) {
                    bookmarks.value.any { it.url == url }
                } else {
                    state.isCurrentUrlBookmarked
                },
            )
        }
        if (shouldRecordHistory) {
            viewModelScope.launch {
                repository.recordHistory(displayTitle, url)
            }
        }
    }

    fun onWebTitleReceived(tabId: String, title: String) {
        if (title.isBlank()) return
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) tab.copy(title = title) else tab
                },
            )
        }
    }

    fun onFindResult(current: Int, total: Int) {
        _uiState.update { state ->
            state.copy(findState = state.findState.copy(currentMatch = current, totalMatches = total))
        }
    }

    fun openFindInPage() {
        if (_uiState.value.activeTab.isHome) {
            showToast("আগে একটি ওয়েবসাইট খুলুন")
            return
        }
        _uiState.update {
            it.copy(
                activeSheet = ActiveSheet.None,
                findState = FindInPageState(active = true),
            )
        }
    }

    fun updateFindQuery(query: String) {
        val activeId = _uiState.value.activeTabId
        _uiState.update { state ->
            state.copy(
                findState = state.findState.copy(query = query, currentMatch = 0, totalMatches = 0),
                navCommand = if (query.isNotBlank()) {
                    WebNavCommand.Find(activeId, query, nextSeq())
                } else {
                    WebNavCommand.ClearFind(activeId, nextSeq())
                },
            )
        }
    }

    fun findNext(forward: Boolean) {
        val activeId = _uiState.value.activeTabId
        _uiState.update { it.copy(navCommand = WebNavCommand.FindNext(activeId, forward, nextSeq())) }
    }

    fun closeFindInPage() {
        val activeId = _uiState.value.activeTabId
        _uiState.update {
            it.copy(
                findState = FindInPageState(),
                navCommand = WebNavCommand.ClearFind(activeId, nextSeq()),
            )
        }
    }

    fun openOmnibox() {
        val active = _uiState.value.activeTab
        _uiState.update {
            it.copy(
                isOmniboxOpen = true,
                omniboxQuery = if (active.isHome) "" else active.url,
                activeSheet = ActiveSheet.None,
            )
        }
    }

    fun updateOmniboxQuery(query: String) {
        _uiState.update { it.copy(omniboxQuery = query) }
    }

    fun closeOmnibox() {
        _uiState.update { it.copy(isOmniboxOpen = false) }
    }

    fun showSheet(sheet: ActiveSheet) {
        _uiState.update { it.copy(activeSheet = sheet, isOmniboxOpen = false) }
    }

    fun dismissSheet() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.None) }
    }

    // ---- Signature Via-style Cookie Manager Actions ----

    fun openCookieInspector(overrideUrl: String? = null) {
        val active = _uiState.value.activeTab
        val url = overrideUrl ?: if (active.isHome) "" else active.url
        val refreshed = CookieToolHelper.readCookiesForUrl(url).copy(
            viewMode = _uiState.value.cookieState.viewMode,
        )
        _uiState.update {
            it.copy(
                activeSheet = ActiveSheet.Cookies,
                isOmniboxOpen = false,
                cookieState = refreshed,
            )
        }
    }

    fun refreshCookies(url: String = _uiState.value.cookieState.targetUrl) {
        val refreshed = CookieToolHelper.readCookiesForUrl(url).copy(
            viewMode = _uiState.value.cookieState.viewMode,
        )
        _uiState.update { it.copy(cookieState = refreshed) }
    }

    fun setCookieViewMode(mode: CookieViewMode) {
        _uiState.update { it.copy(cookieState = it.cookieState.copy(viewMode = mode)) }
    }

    fun copyRawCookies() {
        val raw = _uiState.value.cookieState.rawCookies
        if (raw.isBlank()) {
            showToast("কপি করার মতো কোনো কুকিজ নেই")
            return
        }
        copyToClipboard("Vela Cookies", raw)
        showToast("কুকিজ ক্লিপবোর্ডে কপি করা হয়েছে")
    }

    fun copyJsonCookies() {
        val entries = _uiState.value.cookieState.entries
        if (entries.isEmpty()) {
            showToast("কপি করার মতো কোনো কুকিজ নেই")
            return
        }
        copyToClipboard("Vela Cookies JSON", _uiState.value.cookieState.jsonCookies)
        showToast("JSON কুকিজ কপি করা হয়েছে")
    }

    fun copySingleCookie(entry: CookieEntry) {
        copyToClipboard(entry.name, "${entry.name}=${entry.value}")
        showToast("${entry.name} কপি করা হয়েছে")
    }

    fun importCookieString(cookieInput: String, reloadAfter: Boolean = true) {
        val url = _uiState.value.cookieState.targetUrl
        val count = CookieToolHelper.setCookieString(url, cookieInput)
        refreshCookies(url)
        if (count > 0) {
            showToast("$count টি কুকিজ সেভ করা হয়েছে")
            if (reloadAfter && !_uiState.value.activeTab.isHome) {
                _uiState.update { it.copy(navCommand = WebNavCommand.Reload(it.activeTabId, nextSeq())) }
            }
        } else {
            showToast("সঠিক ফরম্যাটে দিন (name=value)")
        }
    }

    fun saveSingleCookie(name: String, value: String) {
        val url = _uiState.value.cookieState.targetUrl
        val ok = CookieToolHelper.setSingleCookie(url, name, value)
        refreshCookies(url)
        if (ok) {
            showToast("কুকিজ আপডেট হয়েছে")
        } else {
            showToast("কুকিজের নাম লিখুন")
        }
    }

    fun deleteSingleCookie(name: String) {
        val url = _uiState.value.cookieState.targetUrl
        CookieToolHelper.deleteCookie(url, name)
        refreshCookies(url)
        showToast("$name মুছে ফেলা হয়েছে")
    }

    fun clearSiteCookies() {
        val url = _uiState.value.cookieState.targetUrl
        if (url.isBlank()) return
        CookieToolHelper.clearCookiesForUrl(url)
        refreshCookies(url)
        showToast("সাইটের সব কুকিজ মুছে ফেলা হয়েছে")
    }

    // ---- Bookmarks & History ----

    fun toggleCurrentBookmark() {
        val active = _uiState.value.activeTab
        if (active.isHome) {
            showToast("হোম পেজ বুকমার্ক করা যাবে না")
            return
        }
        viewModelScope.launch {
            val added = repository.toggleBookmark(active.title, active.url)
            showToast(if (added) "বুকমার্কে যোগ হয়েছে" else "বুকমার্ক সরানো হয়েছে")
        }
    }

    fun addSpeedDial(title: String, rawUrl: String) {
        val normalized = UrlUtils.extractFullOriginUrl(rawUrl)
        if (normalized.isBlank()) {
            showToast("সঠিক URL লিখুন")
            return
        }
        viewModelScope.launch {
            repository.addSpeedDial(title.ifBlank { UrlUtils.extractHost(normalized) }, normalized)
            _uiState.update { it.copy(activeSheet = ActiveSheet.None) }
            showToast("শর্টকাট যোগ করা হয়েছে")
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
            showToast("বুকমার্ক মুছে ফেলা হয়েছে")
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistoryItem(id) }
    }

    fun clearAllBrowsingData(clearHistory: Boolean, clearCookies: Boolean, clearCache: Boolean) {
        viewModelScope.launch {
            if (clearHistory) repository.clearHistory()
            if (clearCookies) CookieToolHelper.clearAllCookies()
            if (clearCache) {
                _uiState.update { it.copy(navCommand = WebNavCommand.ClearCache(nextSeq())) }
            }
            _uiState.update { it.copy(activeSheet = ActiveSheet.None) }
            showToast("ব্রাউজিং ডেটা পরিষ্কার করা হয়েছে")
        }
    }

    // ---- Settings & Utility ----

    fun updateSettings(transform: (BrowserSettings) -> BrowserSettings) {
        val next = transform(_uiState.value.settings)
        preferences.save(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun cycleThemeMode() {
        val modes = ThemeMode.entries
        val current = _uiState.value.settings.themeMode
        val next = modes[(modes.indexOf(current) + 1) % modes.size]
        updateSettings { it.copy(themeMode = next) }
        showToast("থিম: ${next.labelBn}")
    }

    fun copyCurrentUrl() {
        val url = _uiState.value.activeTab.url
        if (url.isBlank() || url == BrowserTab.HOME_URL) return
        copyToClipboard("URL", url)
        showToast("লিংক কপি করা হয়েছে")
    }

    fun readClipboardText(): String {
        val cb = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        return cb.primaryClip?.getItemAt(0)?.coerceToText(getApplication())?.toString().orEmpty()
    }

    fun copyToClipboard(label: String, text: String) {
        val cb = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareCurrentUrl(context: Context) {
        val active = _uiState.value.activeTab
        if (active.isHome) return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, active.title)
            putExtra(Intent.EXTRA_TEXT, active.url)
        }
        context.startActivity(Intent.createChooser(intent, "লিংক শেয়ার করুন"))
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun consumeNavCommand(seq: Long) {
        _uiState.update { state ->
            if (state.navCommand?.seq == seq) state.copy(navCommand = null) else state
        }
    }
}

package com.example.browser

import java.util.UUID

enum class SearchEngine(val label: String, val shortLabel: String, val searchTemplate: String) {
    GOOGLE("Google", "G", "https://www.google.com/search?q=%s"),
    DUCKDUCKGO("DuckDuckGo", "D", "https://duckduckgo.com/?q=%s"),
    BING("Bing", "B", "https://www.bing.com/search?q=%s"),
    BRAVE("Brave Search", "Br", "https://search.brave.com/search?q=%s"),
}

enum class ThemeMode(val labelBn: String) {
    SYSTEM("সিস্টেম"),
    LIGHT("লাইট"),
    DARK("ডার্ক"),
}

enum class ToolbarPosition(val labelBn: String) {
    BOTTOM("নিচে (Via স্টাইল)"),
    TOP("উপরে"),
}

enum class CookieViewMode(val label: String) {
    RAW("RAW"),
    LIST("তালিকা"),
    JSON("JSON"),
}

sealed interface ActiveSheet {
    data object None : ActiveSheet
    data object Menu : ActiveSheet
    data object Tabs : ActiveSheet
    data object Cookies : ActiveSheet
    data object Bookmarks : ActiveSheet
    data object History : ActiveSheet
    data object Settings : ActiveSheet
    data object AddSpeedDial : ActiveSheet
    data object ClearDataConfirm : ActiveSheet
}

data class CookieEntry(
    val name: String,
    val value: String,
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val url: String = HOME_URL,
    val title: String = "নতুন ট্যাব",
    val progress: Int = 100,
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isIncognito: Boolean = false,
    val isDesktopMode: Boolean = false,
    val isSecure: Boolean = false,
) {
    val isHome: Boolean get() = url.isBlank() || url == HOME_URL
    companion object {
        const val HOME_URL = "vela://home"
    }
}

data class BrowserSettings(
    val searchEngine: SearchEngine = SearchEngine.GOOGLE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val toolbarPosition: ToolbarPosition = ToolbarPosition.BOTTOM,
    val javaScriptEnabled: Boolean = true,
    val thirdPartyCookiesEnabled: Boolean = true,
    val blockPopups: Boolean = true,
)

data class CookieSheetState(
    val targetUrl: String = "",
    val rawCookies: String = "",
    val entries: List<CookieEntry> = emptyList(),
    val jsonCookies: String = "[]",
    val viewMode: CookieViewMode = CookieViewMode.RAW,
    val lastRefreshedAt: Long = 0L,
)

data class FindInPageState(
    val active: Boolean = false,
    val query: String = "",
    val currentMatch: Int = 0,
    val totalMatches: Int = 0,
)

data class BrowserUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab()),
    val activeTabId: String = "",
    val activeSheet: ActiveSheet = ActiveSheet.None,
    val isOmniboxOpen: Boolean = false,
    val omniboxQuery: String = "",
    val cookieState: CookieSheetState = CookieSheetState(),
    val findState: FindInPageState = FindInPageState(),
    val settings: BrowserSettings = BrowserSettings(),
    val isCurrentUrlBookmarked: Boolean = false,
    val toastMessage: String? = null,
    val reloadSignal: Pair<String, Int>? = null,
    val navCommand: WebNavCommand? = null,
) {
    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
}

sealed interface WebNavCommand {
    val seq: Long
    data class LoadUrl(val tabId: String, val url: String, override val seq: Long) : WebNavCommand
    data class GoBack(val tabId: String, override val seq: Long) : WebNavCommand
    data class GoForward(val tabId: String, override val seq: Long) : WebNavCommand
    data class Reload(val tabId: String, override val seq: Long) : WebNavCommand
    data class Stop(val tabId: String, override val seq: Long) : WebNavCommand
    data class Find(val tabId: String, val query: String, override val seq: Long) : WebNavCommand
    data class FindNext(val tabId: String, val forward: Boolean, override val seq: Long) : WebNavCommand
    data class ClearFind(val tabId: String, override val seq: Long) : WebNavCommand
    data class ClearCache(override val seq: Long = System.nanoTime()) : WebNavCommand
}

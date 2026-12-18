package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.browser.ActiveSheet
import com.example.browser.BrowserViewModel
import com.example.browser.ToolbarPosition
import com.example.browser.WebViewHost
import com.example.data.BookmarkEntity
import com.example.ui.components.AddSpeedDialDialog
import com.example.ui.components.BookmarksSheet
import com.example.ui.components.BrowserMenuSheet
import com.example.ui.components.BrowserToolbar
import com.example.ui.components.ClearDataDialog
import com.example.ui.components.CookieInspectorSheet
import com.example.ui.components.FindInPageBar
import com.example.ui.components.HistorySheet
import com.example.ui.components.OmniboxOverlay
import com.example.ui.components.SettingsSheet
import com.example.ui.components.TabSwitcherSheet

@Composable
fun BrowserScreen(viewModel: BrowserViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val speedDial by viewModel.speedDial.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val closedTabIds by viewModel.closedTabIds.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var shortcutPendingDelete by remember { mutableStateOf<BookmarkEntity?>(null) }

    val activeTab = uiState.activeTab
    val isTopToolbar = uiState.settings.toolbarPosition == ToolbarPosition.TOP

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeToast()
    }

    // Handle Android Back button cleanly like a real browser
    BackHandler(enabled = uiState.activeSheet != ActiveSheet.None || uiState.findState.active || activeTab.canGoBack) {
        when {
            uiState.activeSheet != ActiveSheet.None -> viewModel.dismissSheet()
            uiState.findState.active -> viewModel.closeFindInPage()
            activeTab.canGoBack -> viewModel.goBack()
        }
    }

    val toolbarContent: @Composable () -> Unit = {
        BrowserToolbar(
            activeTab = activeTab,
            tabCount = uiState.tabs.size,
            isTopPosition = isTopToolbar,
            onBackClick = viewModel::goBack,
            onForwardClick = viewModel::goForward,
            onHomeClick = viewModel::goHome,
            onAddressClick = viewModel::openOmnibox,
            onCookieClick = { viewModel.openCookieInspector() },
            onReloadOrStopClick = viewModel::reloadOrStop,
            onTabsClick = { viewModel.showSheet(ActiveSheet.Tabs) },
            onMenuClick = { viewModel.showSheet(ActiveSheet.Menu) },
            modifier = Modifier
                .then(
                    if (isTopToolbar) Modifier.statusBarsPadding()
                    else Modifier.navigationBarsPadding().imePadding(),
                ),
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (isTopToolbar) 12.dp else 72.dp),
                )
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { _ ->
            Column(modifier = Modifier.fillMaxSize()) {
                if (isTopToolbar) {
                    toolbarContent()
                } else {
                    // Subtle status bar safe padding above web content
                    Box(modifier = Modifier.fillMaxWidth().statusBarsPadding())
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    if (activeTab.isHome) {
                        HomeStartPage(
                            speedDial = speedDial,
                            searchEngine = uiState.settings.searchEngine,
                            isIncognito = activeTab.isIncognito,
                            onSearchClick = viewModel::openOmnibox,
                            onPasteAndGo = {
                                val text = viewModel.readClipboardText()
                                if (text.isBlank()) viewModel.showToast("ক্লিপবোর্ড খালি")
                                else viewModel.openUrlOrSearch(text)
                            },
                            onShortcutClick = { viewModel.openUrlOrSearch(it.url) },
                            onShortcutLongClick = { shortcutPendingDelete = it },
                            onAddShortcutClick = { viewModel.showSheet(ActiveSheet.AddSpeedDial) },
                            onOpenCookies = { viewModel.openCookieInspector() },
                            onOpenBookmarks = { viewModel.showSheet(ActiveSheet.Bookmarks) },
                            onOpenHistory = { viewModel.showSheet(ActiveSheet.History) },
                        )
                    } else {
                        WebViewHost(
                            activeTab = activeTab,
                            settings = uiState.settings,
                            closedTabIds = closedTabIds,
                            navCommand = uiState.navCommand,
                            onClosedTabIdsConsumed = viewModel::consumeClosedTabIds,
                            onNavCommandConsumed = viewModel::consumeNavCommand,
                            onPageStarted = viewModel::onWebPageStarted,
                            onProgress = viewModel::onWebProgress,
                            onPageFinished = viewModel::onWebPageFinished,
                            onTitleReceived = viewModel::onWebTitleReceived,
                            onFindResult = viewModel::onFindResult,
                            onToast = viewModel::showToast,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    // Find in page floating bar
                    if (uiState.findState.active) {
                        FindInPageBar(
                            state = uiState.findState,
                            onQueryChange = viewModel::updateFindQuery,
                            onPrev = { viewModel.findNext(false) },
                            onNext = { viewModel.findNext(true) },
                            onClose = viewModel::closeFindInPage,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    }
                }

                if (!isTopToolbar) {
                    toolbarContent()
                } else {
                    Box(modifier = Modifier.fillMaxWidth().navigationBarsPadding())
                }
            }
        }

        // Focused Omnibox Overlay
        AnimatedVisibility(
            visible = uiState.isOmniboxOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            OmniboxOverlay(
                query = uiState.omniboxQuery,
                currentUrl = activeTab.url,
                isHome = activeTab.isHome,
                bookmarks = bookmarks,
                history = history,
                onQueryChange = viewModel::updateOmniboxQuery,
                onSubmit = { viewModel.openUrlOrSearch(it) },
                onDismiss = viewModel::closeOmnibox,
                onCopyUrl = viewModel::copyCurrentUrl,
                onPasteAndGo = {
                    val clip = viewModel.readClipboardText()
                    if (clip.isBlank()) viewModel.showToast("ক্লিপবোর্ড খালি")
                    else viewModel.openUrlOrSearch(clip)
                },
                onShareUrl = { viewModel.shareCurrentUrl(context) },
                onOpenCookies = { viewModel.openCookieInspector() },
            )
        }
    }

    // Active Modal Bottom Sheets & Dialogs
    when (uiState.activeSheet) {
        ActiveSheet.None -> Unit
        ActiveSheet.Menu -> {
            BrowserMenuSheet(
                activeTab = activeTab,
                isBookmarked = uiState.isCurrentUrlBookmarked,
                themeMode = uiState.settings.themeMode,
                onBack = viewModel::goBack,
                onForward = viewModel::goForward,
                onReload = viewModel::reloadOrStop,
                onHome = viewModel::goHome,
                onCookies = { viewModel.openCookieInspector() },
                onToggleBookmark = {
                    viewModel.dismissSheet()
                    viewModel.toggleCurrentBookmark()
                },
                onBookmarks = { viewModel.showSheet(ActiveSheet.Bookmarks) },
                onHistory = { viewModel.showSheet(ActiveSheet.History) },
                onToggleDesktop = viewModel::toggleDesktopMode,
                onNewIncognito = { viewModel.openNewTab(incognito = true) },
                onFindInPage = viewModel::openFindInPage,
                onShare = {
                    viewModel.dismissSheet()
                    viewModel.shareCurrentUrl(context)
                },
                onCopyUrl = {
                    viewModel.dismissSheet()
                    viewModel.copyCurrentUrl()
                },
                onCycleTheme = viewModel::cycleThemeMode,
                onClearData = { viewModel.showSheet(ActiveSheet.ClearDataConfirm) },
                onSettings = { viewModel.showSheet(ActiveSheet.Settings) },
                onDismiss = viewModel::dismissSheet,
            )
        }
        ActiveSheet.Tabs -> {
            TabSwitcherSheet(
                tabs = uiState.tabs,
                activeTabId = uiState.activeTabId,
                onSelectTab = viewModel::switchTab,
                onCloseTab = viewModel::closeTab,
                onNewTab = { viewModel.openNewTab(incognito = false) },
                onNewIncognitoTab = { viewModel.openNewTab(incognito = true) },
                onCloseAllTabs = viewModel::closeAllTabs,
                onDismiss = viewModel::dismissSheet,
            )
        }
        ActiveSheet.Cookies -> {
            CookieInspectorSheet(
                state = uiState.cookieState,
                onViewModeChange = viewModel::setCookieViewMode,
                onLoadDomainCookies = { viewModel.refreshCookies(it) },
                onRefresh = { viewModel.refreshCookies() },
                onCopyAllRaw = viewModel::copyRawCookies,
                onCopyJson = viewModel::copyJsonCookies,
                onCopySingle = viewModel::copySingleCookie,
                onImportRaw = viewModel::importCookieString,
                onSaveSingle = viewModel::saveSingleCookie,
                onDeleteSingle = viewModel::deleteSingleCookie,
                onClearSite = viewModel::clearSiteCookies,
                onDismiss = viewModel::dismissSheet,
            )
        }
        ActiveSheet.Bookmarks -> {
            BookmarksSheet(
                bookmarks = bookmarks,
                onOpenUrl = { viewModel.openUrlOrSearch(it) },
                onDeleteBookmark = viewModel::deleteBookmark,
                onAddClick = { viewModel.showSheet(ActiveSheet.AddSpeedDial) },
                onDismiss = viewModel::dismissSheet,
            )
        }
        ActiveSheet.History -> {
            HistorySheet(
                history = history,
                onOpenUrl = { viewModel.openUrlOrSearch(it) },
                onDeleteItem = viewModel::deleteHistoryItem,
                onClearAll = {
                    viewModel.clearAllBrowsingData(clearHistory = true, clearCookies = false, clearCache = false)
                },
                onDismiss = viewModel::dismissSheet,
            )
        }
        ActiveSheet.Settings -> {
            SettingsSheet(
                settings = uiState.settings,
                onUpdate = viewModel::updateSettings,
                onDismiss = viewModel::dismissSheet,
            )
        }
        ActiveSheet.AddSpeedDial -> {
            AddSpeedDialDialog(
                initialTitle = if (activeTab.isHome) "" else activeTab.title,
                initialUrl = if (activeTab.isHome) "" else activeTab.url,
                onSave = viewModel::addSpeedDial,
                onDismiss = viewModel::dismissSheet,
            )
        }
        ActiveSheet.ClearDataConfirm -> {
            ClearDataDialog(
                onConfirm = viewModel::clearAllBrowsingData,
                onDismiss = viewModel::dismissSheet,
            )
        }
    }

    shortcutPendingDelete?.let { bm ->
        AlertDialog(
            onDismissRequest = { shortcutPendingDelete = null },
            title = { Text("শর্টকাট সরাবেন?") },
            text = { Text("'${bm.title}' হোম স্ক্রিন থেকে সরিয়ে ফেলা হবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteBookmark(bm.id)
                        shortcutPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("সরান")
                }
            },
            dismissButton = {
                TextButton(onClick = { shortcutPendingDelete = null }) { Text("বাতিল") }
            },
        )
    }
}

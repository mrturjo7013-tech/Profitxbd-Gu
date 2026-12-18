package com.example.browser

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewHost(
    activeTab: BrowserTab,
    settings: BrowserSettings,
    closedTabIds: Set<String>,
    navCommand: WebNavCommand?,
    onClosedTabIdsConsumed: (Set<String>) -> Unit,
    onNavCommandConsumed: (Long) -> Unit,
    onPageStarted: (tabId: String, url: String) -> Unit,
    onProgress: (tabId: String, progress: Int) -> Unit,
    onPageFinished: (tabId: String, url: String, title: String, canBack: Boolean, canForward: Boolean) -> Unit,
    onTitleReceived: (tabId: String, title: String) -> Unit,
    onFindResult: (current: Int, total: Int) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val webViews = remember { mutableMapOf<String, WebView>() }
    val defaultUserAgents = remember { mutableMapOf<String, String>() }
    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        filePathCallback?.onReceiveValue(uris.toTypedArray())
        filePathCallback = null
    }

    fun getOrCreateWebView(tab: BrowserTab): WebView {
        val existing = webViews[tab.id]
        if (existing != null) {
            existing.settings.javaScriptEnabled = settings.javaScriptEnabled
            existing.settings.javaScriptCanOpenWindowsAutomatically = !settings.blockPopups
            CookieManager.getInstance().setAcceptThirdPartyCookies(existing, settings.thirdPartyCookiesEnabled)
            val baseUa = defaultUserAgents[tab.id] ?: existing.settings.userAgentString
            existing.settings.userAgentString = if (tab.isDesktopMode) DESKTOP_USER_AGENT else baseUa
            existing.settings.useWideViewPort = true
            existing.settings.loadWithOverviewMode = true
            return existing
        }

        val wv = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            defaultUserAgents[tab.id] = this.settings.userAgentString
            this.settings.apply {
                javaScriptEnabled = settings.javaScriptEnabled
                domStorageEnabled = !tab.isIncognito
                databaseEnabled = !tab.isIncognito
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                javaScriptCanOpenWindowsAutomatically = !settings.blockPopups
                if (tab.isIncognito) {
                    cacheMode = WebSettings.LOAD_NO_CACHE
                }
                if (tab.isDesktopMode) {
                    userAgentString = DESKTOP_USER_AGENT
                }
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, settings.thirdPartyCookiesEnabled)

            setFindListener { activeOrdinal, numberOfMatches, _ ->
                onFindResult(if (numberOfMatches > 0) activeOrdinal + 1 else 0, numberOfMatches)
            }

            setDownloadListener(
                DownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
                    handleDownload(context, url, userAgent, contentDisposition, mimetype, onToast)
                },
            )

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase().orEmpty()
                    if (scheme == "http" || scheme == "https" || scheme == "about" || scheme == "file") {
                        return false
                    }
                    return runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    }.getOrElse {
                        true
                    }
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    if (!url.isNullOrBlank()) {
                        onPageStarted(tab.id, url)
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    CookieManager.getInstance().flush()
                    if (view != null && !url.isNullOrBlank()) {
                        onPageFinished(
                            tab.id,
                            url,
                            view.title.orEmpty(),
                            view.canGoBack(),
                            view.canGoForward(),
                        )
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    onProgress(tab.id, newProgress)
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    if (!title.isNullOrBlank()) {
                        onTitleReceived(tab.id, title)
                    }
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    callback: ValueCallback<Array<Uri>>?,
                    params: FileChooserParams?,
                ): Boolean {
                    filePathCallback?.onReceiveValue(null)
                    filePathCallback = callback
                    val types = params?.acceptTypes?.filter { it.isNotBlank() }?.toTypedArray()
                        ?.takeIf { it.isNotEmpty() } ?: arrayOf("*/*")
                    return runCatching {
                        fileChooserLauncher.launch(types)
                        true
                    }.getOrElse {
                        filePathCallback = null
                        false
                    }
                }
            }

            if (!tab.isHome) {
                loadUrl(tab.url)
            }
        }
        webViews[tab.id] = wv
        return wv
    }

    // Cleanup closed tabs to prevent memory leaks
    LaunchedEffect(closedTabIds) {
        if (closedTabIds.isNotEmpty()) {
            closedTabIds.forEach { id ->
                webViews.remove(id)?.let { wv ->
                    wv.stopLoading()
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    wv.destroy()
                }
                defaultUserAgents.remove(id)
            }
            onClosedTabIdsConsumed(closedTabIds)
        }
    }

    // Execute imperative WebView commands from ViewModel
    LaunchedEffect(navCommand) {
        val cmd = navCommand ?: return@LaunchedEffect
        when (cmd) {
            is WebNavCommand.LoadUrl -> {
                val wv = webViews[cmd.tabId]
                if (wv != null && wv.url != cmd.url) {
                    wv.loadUrl(cmd.url)
                }
            }
            is WebNavCommand.GoBack -> {
                webViews[cmd.tabId]?.let { if (it.canGoBack()) it.goBack() }
            }
            is WebNavCommand.GoForward -> {
                webViews[cmd.tabId]?.let { if (it.canGoForward()) it.goForward() }
            }
            is WebNavCommand.Reload -> {
                webViews[cmd.tabId]?.reload()
            }
            is WebNavCommand.Stop -> {
                webViews[cmd.tabId]?.stopLoading()
            }
            is WebNavCommand.Find -> {
                webViews[cmd.tabId]?.findAllAsync(cmd.query)
            }
            is WebNavCommand.FindNext -> {
                webViews[cmd.tabId]?.findNext(cmd.forward)
            }
            is WebNavCommand.ClearFind -> {
                webViews[cmd.tabId]?.clearMatches()
            }
            is WebNavCommand.ClearCache -> {
                webViews.values.forEach { it.clearCache(true) }
            }
        }
        onNavCommandConsumed(cmd.seq)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViews.values.forEach { wv ->
                wv.stopLoading()
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.destroy()
            }
            webViews.clear()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx -> FrameLayout(ctx) },
        update = { container ->
            val currentWv = getOrCreateWebView(activeTab)
            if (container.childCount != 1 || container.getChildAt(0) !== currentWv) {
                container.removeAllViews()
                (currentWv.parent as? ViewGroup)?.removeView(currentWv)
                container.addView(currentWv)
            }
        },
    )
}

private fun handleDownload(
    context: Context,
    url: String,
    userAgent: String,
    contentDisposition: String,
    mimetype: String,
    onToast: (String) -> Unit,
) {
    runCatching {
        val fileName = URLUtil.guessFileName(url, contentDisposition, mimetype)
        val request = DownloadManager.Request(Uri.parse(url)).apply {
            setMimeType(mimetype)
            addRequestHeader("User-Agent", userAgent)
            val cookies = CookieManager.getInstance().getCookie(url)
            if (!cookies.isNullOrBlank()) {
                addRequestHeader("Cookie", cookies)
            }
            setDescription("Vela Browser ডাউনলোড")
            setTitle(fileName)
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        }
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
        onToast("ডাউনলোড শুরু হয়েছে: $fileName")
    }.onFailure {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            onToast("ডাউনলোড শুরু করা যায়নি")
        }
    }
}

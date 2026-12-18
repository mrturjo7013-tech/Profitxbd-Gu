package com.example.browser

import android.net.Uri
import java.net.URLEncoder

object UrlUtils {
    private val domainPattern = Regex("^[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)+(:\\d+)?(/.*)?$")
    private val ipOrLocalPattern = Regex("^(localhost|(\\d{1,3}\\.){3}\\d{1,3})(:\\d+)?(/.*)?$", RegexOption.IGNORE_CASE)

    fun resolveInputToUrl(rawInput: String, searchEngine: SearchEngine): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return BrowserTab.HOME_URL
        if (trimmed == BrowserTab.HOME_URL) return BrowserTab.HOME_URL

        val lower = trimmed.lowercase()
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return trimmed
        }
        if (lower.startsWith("about:") || lower.startsWith("file://")) {
            return trimmed
        }
        if (!trimmed.contains(" ") && (domainPattern.matches(trimmed) || ipOrLocalPattern.matches(trimmed))) {
            return if (ipOrLocalPattern.matches(trimmed)) "http://$trimmed" else "https://$trimmed"
        }

        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        return String.format(searchEngine.searchTemplate, encoded)
    }

    fun extractHost(url: String): String {
        if (url.isBlank() || url == BrowserTab.HOME_URL) return ""
        return runCatching {
            val uri = Uri.parse(url)
            (uri.host ?: url).removePrefix("www.")
        }.getOrDefault(url)
    }

    fun extractFullOriginUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank() || trimmed == BrowserTab.HOME_URL) return ""
        return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun shortDisplayTitle(title: String, url: String): String {
        val cleanTitle = title.trim()
        if (cleanTitle.isNotEmpty() && cleanTitle != "about:blank" && cleanTitle != url) {
            return cleanTitle
        }
        val host = extractHost(url)
        return host.ifBlank { "নতুন ট্যাব" }
    }

    fun initialBadge(title: String, url: String): String {
        val source = title.trim().ifBlank { extractHost(url) }
        val first = source.firstOrNull { it.isLetterOrDigit() } ?: return "V"
        return first.uppercaseChar().toString()
    }
}

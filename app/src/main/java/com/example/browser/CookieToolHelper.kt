package com.example.browser

import android.net.Uri
import android.webkit.CookieManager
import org.json.JSONArray
import org.json.JSONObject

object CookieToolHelper {

    fun readCookiesForUrl(rawUrl: String): CookieSheetState {
        val normalizedUrl = UrlUtils.extractFullOriginUrl(rawUrl)
        if (normalizedUrl.isBlank()) {
            return CookieSheetState(targetUrl = "", lastRefreshedAt = System.currentTimeMillis())
        }

        val manager = CookieManager.getInstance()
        manager.flush()
        val raw = manager.getCookie(normalizedUrl).orEmpty().trim()
        val entries = parseCookieHeader(raw)
        val host = UrlUtils.extractHost(normalizedUrl)
        val json = formatAsJson(entries, host)

        return CookieSheetState(
            targetUrl = normalizedUrl,
            rawCookies = raw,
            entries = entries,
            jsonCookies = json,
            lastRefreshedAt = System.currentTimeMillis(),
        )
    }

    fun parseCookieHeader(raw: String): List<CookieEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";")
            .mapNotNull { part ->
                val trimmed = part.trim()
                val eqIndex = trimmed.indexOf('=')
                if (eqIndex <= 0) {
                    if (trimmed.isNotEmpty()) CookieEntry(trimmed, "") else null
                } else {
                    val name = trimmed.substring(0, eqIndex).trim()
                    val value = trimmed.substring(eqIndex + 1).trim()
                    if (name.isNotEmpty()) CookieEntry(name, value) else null
                }
            }
    }

    fun formatAsJson(entries: List<CookieEntry>, domain: String): String {
        val array = JSONArray()
        for (entry in entries) {
            val obj = JSONObject()
            obj.put("name", entry.name)
            obj.put("value", entry.value)
            if (domain.isNotBlank()) {
                obj.put("domain", domain)
            }
            array.put(obj)
        }
        return array.toString(2)
    }

    /**
     * Supports setting either a single cookie ("name=value") or bulk header string
     * ("a=1; b=2; c=3") into the real WebView CookieManager.
     */
    fun setCookieString(rawUrl: String, cookieInput: String): Int {
        val normalizedUrl = UrlUtils.extractFullOriginUrl(rawUrl)
        if (normalizedUrl.isBlank() || cookieInput.isBlank()) return 0

        val manager = CookieManager.getInstance()
        manager.setAcceptCookie(true)
        var applied = 0
        val parts = cookieInput.split(";")
        for (part in parts) {
            val trimmed = part.trim()
            if (trimmed.contains("=")) {
                val eqIndex = trimmed.indexOf('=')
                val name = trimmed.substring(0, eqIndex).trim()
                if (name.isNotEmpty() &&
                    !name.equals("path", true) &&
                    !name.equals("domain", true) &&
                    !name.equals("expires", true) &&
                    !name.equals("max-age", true) &&
                    !name.equals("samesite", true)
                ) {
                    manager.setCookie(normalizedUrl, "$trimmed; Path=/")
                    applied++
                }
            }
        }
        manager.flush()
        return applied
    }

    fun setSingleCookie(rawUrl: String, name: String, value: String): Boolean {
        val normalizedUrl = UrlUtils.extractFullOriginUrl(rawUrl)
        val cleanName = name.trim()
        if (normalizedUrl.isBlank() || cleanName.isBlank()) return false

        val manager = CookieManager.getInstance()
        manager.setAcceptCookie(true)
        manager.setCookie(normalizedUrl, "$cleanName=${value.trim()}; Path=/")
        manager.flush()
        return true
    }

    fun deleteCookie(rawUrl: String, cookieName: String) {
        val normalizedUrl = UrlUtils.extractFullOriginUrl(rawUrl)
        if (normalizedUrl.isBlank() || cookieName.isBlank()) return

        val manager = CookieManager.getInstance()
        val expire = "Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/"
        manager.setCookie(normalizedUrl, "$cookieName=; $expire")

        val host = runCatching { Uri.parse(normalizedUrl).host }.getOrNull().orEmpty()
        if (host.isNotBlank()) {
            val bare = host.removePrefix("www.")
            manager.setCookie("https://$host", "$cookieName=; $expire; Domain=$host")
            manager.setCookie("https://$bare", "$cookieName=; $expire; Domain=.$bare")
            manager.setCookie("http://$host", "$cookieName=; $expire; Domain=$host")
        }
        manager.flush()
    }

    fun clearCookiesForUrl(rawUrl: String) {
        val current = readCookiesForUrl(rawUrl)
        for (entry in current.entries) {
            deleteCookie(rawUrl, entry.name)
        }
        CookieManager.getInstance().flush()
    }

    fun clearAllCookies() {
        val manager = CookieManager.getInstance()
        manager.removeAllCookies(null)
        manager.flush()
    }
}

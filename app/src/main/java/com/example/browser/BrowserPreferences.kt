package com.example.browser

import android.content.Context
import android.content.SharedPreferences

class BrowserPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("vela_browser_prefs", Context.MODE_PRIVATE)

    fun load(): BrowserSettings {
        val searchName = prefs.getString(KEY_SEARCH_ENGINE, SearchEngine.GOOGLE.name)
        val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        val toolbarName = prefs.getString(KEY_TOOLBAR_POS, ToolbarPosition.BOTTOM.name)

        return BrowserSettings(
            searchEngine = SearchEngine.entries.firstOrNull { it.name == searchName } ?: SearchEngine.GOOGLE,
            themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM,
            toolbarPosition = ToolbarPosition.entries.firstOrNull { it.name == toolbarName } ?: ToolbarPosition.BOTTOM,
            javaScriptEnabled = prefs.getBoolean(KEY_JS_ENABLED, true),
            thirdPartyCookiesEnabled = prefs.getBoolean(KEY_THIRD_PARTY_COOKIES, true),
            blockPopups = prefs.getBoolean(KEY_BLOCK_POPUPS, true),
        )
    }

    fun save(settings: BrowserSettings) {
        prefs.edit()
            .putString(KEY_SEARCH_ENGINE, settings.searchEngine.name)
            .putString(KEY_THEME_MODE, settings.themeMode.name)
            .putString(KEY_TOOLBAR_POS, settings.toolbarPosition.name)
            .putBoolean(KEY_JS_ENABLED, settings.javaScriptEnabled)
            .putBoolean(KEY_THIRD_PARTY_COOKIES, settings.thirdPartyCookiesEnabled)
            .putBoolean(KEY_BLOCK_POPUPS, settings.blockPopups)
            .apply()
    }

    companion object {
        private const val KEY_SEARCH_ENGINE = "search_engine"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_TOOLBAR_POS = "toolbar_pos"
        private const val KEY_JS_ENABLED = "js_enabled"
        private const val KEY_THIRD_PARTY_COOKIES = "third_party_cookies"
        private const val KEY_BLOCK_POPUPS = "block_popups"
    }
}

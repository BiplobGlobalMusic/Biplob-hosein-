package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SearchEngine(val displayName: String, val searchUrl: String, val iconUrl: String) {
    GOOGLE("Google", "https://www.google.com/search?q=", "https://www.google.com/favicon.ico"),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=", "https://duckduckgo.com/favicon.ico"),
    BING("Bing", "https://www.bing.com/search?q=", "https://www.bing.com/favicon.ico"),
    YAHOO("Yahoo", "https://search.yahoo.com/search?p=", "https://search.yahoo.com/favicon.ico"),
    ECOSIA("Ecosia", "https://www.ecosia.org/search?q=", "https://www.ecosia.org/favicon.ico")
}

data class UserSettings(
    val searchEngine: SearchEngine = SearchEngine.GOOGLE,
    val adBlockEnabled: Boolean = true,
    val popupBlockerEnabled: Boolean = true,
    val desktopSiteDefault: Boolean = false,
    val javaScriptEnabled: Boolean = true,
    val clearDataOnExit: Boolean = false,
    val appTheme: String = "SYSTEM", // SYSTEM, LIGHT, DARK
    val gdprConsentGiven: Boolean = true
)

class UserPreferencesRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("browser_user_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun loadSettings(): UserSettings {
        val searchEngineName = prefs.getString("search_engine", SearchEngine.GOOGLE.name) ?: SearchEngine.GOOGLE.name
        val engine = try { SearchEngine.valueOf(searchEngineName) } catch (e: Exception) { SearchEngine.GOOGLE }

        return UserSettings(
            searchEngine = engine,
            adBlockEnabled = prefs.getBoolean("ad_block", true),
            popupBlockerEnabled = prefs.getBoolean("popup_blocker", true),
            desktopSiteDefault = prefs.getBoolean("desktop_default", false),
            javaScriptEnabled = prefs.getBoolean("js_enabled", true),
            clearDataOnExit = prefs.getBoolean("clear_on_exit", false),
            appTheme = prefs.getString("app_theme", "SYSTEM") ?: "SYSTEM",
            gdprConsentGiven = prefs.getBoolean("gdpr_consent", true)
        )
    }

    fun updateSearchEngine(engine: SearchEngine) {
        prefs.edit().putString("search_engine", engine.name).apply()
        _settings.value = _settings.value.copy(searchEngine = engine)
    }

    fun updateAdBlock(enabled: Boolean) {
        prefs.edit().putBoolean("ad_block", enabled).apply()
        _settings.value = _settings.value.copy(adBlockEnabled = enabled)
    }

    fun updatePopupBlocker(enabled: Boolean) {
        prefs.edit().putBoolean("popup_blocker", enabled).apply()
        _settings.value = _settings.value.copy(popupBlockerEnabled = enabled)
    }

    fun updateDesktopDefault(enabled: Boolean) {
        prefs.edit().putBoolean("desktop_default", enabled).apply()
        _settings.value = _settings.value.copy(desktopSiteDefault = enabled)
    }

    fun updateJavaScript(enabled: Boolean) {
        prefs.edit().putBoolean("js_enabled", enabled).apply()
        _settings.value = _settings.value.copy(javaScriptEnabled = enabled)
    }

    fun updateAppTheme(theme: String) {
        prefs.edit().putString("app_theme", theme).apply()
        _settings.value = _settings.value.copy(appTheme = theme)
    }
}

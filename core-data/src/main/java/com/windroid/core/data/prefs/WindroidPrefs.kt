package com.windroid.core.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.windroidDataStore: DataStore<Preferences> by preferencesDataStore(name = "windroid_prefs")

@Singleton
class WindroidPrefs @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val ACCENT_COLOR_HEX = stringPreferencesKey("accent_color_hex")
        val ROOT_MODE_ENABLED = booleanPreferencesKey("root_mode_enabled")
        val EXPLORER_ROOT_TOGGLE = booleanPreferencesKey("explorer_root_toggle")
        val SCREEN_TIMEOUT_MS = intPreferencesKey("screen_timeout_ms")
        val ANIMATION_SCALE = floatPreferencesKey("animation_scale")
        val SHOW_TASKBAR_WIDGETS = booleanPreferencesKey("show_taskbar_widgets")
        val LANGUAGE_TAG = stringPreferencesKey("language_tag")
    }

    val darkTheme: Flow<Boolean> = context.windroidDataStore.data.map { it[Keys.DARK_THEME] ?: true }
    val dynamicColor: Flow<Boolean> = context.windroidDataStore.data.map { it[Keys.DYNAMIC_COLOR] ?: false }
    val accentHex: Flow<String> = context.windroidDataStore.data.map { it[Keys.ACCENT_COLOR_HEX] ?: "#60CDFF" }
    val rootModeEnabled: Flow<Boolean> = context.windroidDataStore.data.map { it[Keys.ROOT_MODE_ENABLED] ?: true }
    val explorerRootToggle: Flow<Boolean> = context.windroidDataStore.data.map { it[Keys.EXPLORER_ROOT_TOGGLE] ?: false }
    val screenTimeoutMs: Flow<Int> = context.windroidDataStore.data.map { it[Keys.SCREEN_TIMEOUT_MS] ?: 60_000 }
    val animationScale: Flow<Float> = context.windroidDataStore.data.map { it[Keys.ANIMATION_SCALE] ?: 1.0f }
    val showTaskbarWidgets: Flow<Boolean> = context.windroidDataStore.data.map { it[Keys.SHOW_TASKBAR_WIDGETS] ?: true }
    val languageTag: Flow<String> = context.windroidDataStore.data.map { it[Keys.LANGUAGE_TAG] ?: "tr" }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.windroidDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.windroidDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAccentHex(hex: String) {
        context.windroidDataStore.edit { it[Keys.ACCENT_COLOR_HEX] = hex }
    }

    suspend fun setRootModeEnabled(enabled: Boolean) {
        context.windroidDataStore.edit { it[Keys.ROOT_MODE_ENABLED] = enabled }
    }

    suspend fun setExplorerRootToggle(enabled: Boolean) {
        context.windroidDataStore.edit { it[Keys.EXPLORER_ROOT_TOGGLE] = enabled }
    }

    suspend fun setScreenTimeoutMs(ms: Int) {
        context.windroidDataStore.edit { it[Keys.SCREEN_TIMEOUT_MS] = ms }
    }

    suspend fun setAnimationScale(scale: Float) {
        context.windroidDataStore.edit { it[Keys.ANIMATION_SCALE] = scale }
    }

    suspend fun setShowTaskbarWidgets(show: Boolean) {
        context.windroidDataStore.edit { it[Keys.SHOW_TASKBAR_WIDGETS] = show }
    }

    suspend fun setLanguageTag(tag: String) {
        context.windroidDataStore.edit { it[Keys.LANGUAGE_TAG] = tag }
    }
}

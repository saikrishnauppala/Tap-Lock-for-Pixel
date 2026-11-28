package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tapLockDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "taplock_preferences"
)

class SettingsRepository(private val appContext: Context) {

  private val fastPrefs: SharedPreferences =
    appContext.getSharedPreferences(FAST_PREFS_NAME, Context.MODE_PRIVATE)

  val settingsFlow: Flow<TapLockSettings> =
    appContext.tapLockDataStore.data.map { prefs ->
      TapLockSettings(
        doubleTapWindowMs = prefs[KEY_DOUBLE_TAP_WINDOW_MS] ?: DEFAULT_DOUBLE_TAP_WINDOW_MS,
        hapticFeedbackEnabled = prefs[KEY_HAPTIC_ENABLED] ?: true,
        widgetStyle = WidgetStyle.fromKey(prefs[KEY_WIDGET_STYLE]),
        dynamicColorEnabled = prefs[KEY_DYNAMIC_COLOR] ?: false,
      )
    }

  suspend fun setDoubleTapWindowMs(windowMs: Int) {
    val clamped = windowMs.coerceIn(MIN_WINDOW_MS, MAX_WINDOW_MS)
    fastPrefs.edit().putInt(PREF_DOUBLE_TAP_WINDOW_MS, clamped).apply()
    appContext.tapLockDataStore.edit { it[KEY_DOUBLE_TAP_WINDOW_MS] = clamped }
  }

  suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
    fastPrefs.edit().putBoolean(PREF_HAPTIC_ENABLED, enabled).apply()
    appContext.tapLockDataStore.edit { it[KEY_HAPTIC_ENABLED] = enabled }
  }

  suspend fun setWidgetStyle(style: WidgetStyle) {
    fastPrefs.edit().putString(PREF_WIDGET_STYLE, style.key).apply()
    appContext.tapLockDataStore.edit { it[KEY_WIDGET_STYLE] = style.key }
  }

  suspend fun setDynamicColorEnabled(enabled: Boolean) {
    appContext.tapLockDataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
  }

  // Fast synchronous reads for AppWidgetProvider instant double-tap detection
  fun readSyncDoubleTapWindowMs(): Int =
    fastPrefs.getInt(PREF_DOUBLE_TAP_WINDOW_MS, DEFAULT_DOUBLE_TAP_WINDOW_MS)

  fun readSyncHapticEnabled(): Boolean =
    fastPrefs.getBoolean(PREF_HAPTIC_ENABLED, true)

  fun readSyncWidgetStyle(): WidgetStyle =
    WidgetStyle.fromKey(fastPrefs.getString(PREF_WIDGET_STYLE, WidgetStyle.INVISIBLE.key))

  fun getLastWidgetTapElapsedMs(): Long =
    fastPrefs.getLong(PREF_LAST_WIDGET_TAP_MS, 0L)

  fun setLastWidgetTapElapsedMs(elapsedMs: Long) {
    fastPrefs.edit().putLong(PREF_LAST_WIDGET_TAP_MS, elapsedMs).apply()
  }

  companion object {
    const val DEFAULT_DOUBLE_TAP_WINDOW_MS = 400
    const val MIN_WINDOW_MS = 180
    const val MAX_WINDOW_MS = 800

    private const val FAST_PREFS_NAME = "taplock_widget_sync"
    private const val PREF_DOUBLE_TAP_WINDOW_MS = "double_tap_window_ms"
    private const val PREF_HAPTIC_ENABLED = "haptic_enabled"
    private const val PREF_WIDGET_STYLE = "widget_style"
    private const val PREF_LAST_WIDGET_TAP_MS = "last_widget_tap_ms"

    private val KEY_DOUBLE_TAP_WINDOW_MS = intPreferencesKey("double_tap_window_ms")
    private val KEY_HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    private val KEY_WIDGET_STYLE = stringPreferencesKey("widget_style")
    private val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
  }
}

package com.licham.viet.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.licham.viet.WidgetSync

class AppRepository(context: Context) {

    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var themePreference by mutableStateOf(
        prefs.getString(KEY_THEME_PREFERENCE, "system") ?: "system"
    )
        private set

    var appColorPreset by mutableIntStateOf(
        prefs.getInt(KEY_COLOR_PRESET, 0)
    )
        private set

    var appBgPreset by mutableIntStateOf(
        prefs.getInt(KEY_BG_PRESET, 0)
    )
        private set

    var appFontScale by mutableFloatStateOf(
        prefs.getFloat(KEY_FONT_SCALE, 1.0f)
    )
        private set

    var showCanChiOnWidget by mutableStateOf(
        prefs.getBoolean(KEY_SHOW_CAN_CHI, true)
    )
        private set

    var showEventsOnWidget by mutableStateOf(
        prefs.getBoolean(KEY_SHOW_EVENTS, true)
    )
        private set

    fun setThemePreference(value: String) {
        themePreference = value
        prefs.edit().putString(KEY_THEME_PREFERENCE, value).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun setColorPreset(value: Int) {
        appColorPreset = value
        prefs.edit().putInt(KEY_COLOR_PRESET, value).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun setBgPreset(value: Int) {
        appBgPreset = value
        prefs.edit().putInt(KEY_BG_PRESET, value).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun setFontScale(value: Float) {
        val clamped = value.coerceIn(0.85f, 1.35f)
        appFontScale = clamped
        prefs.edit().putFloat(KEY_FONT_SCALE, clamped).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun setShowCanChiOnWidget(enabled: Boolean) {
        showCanChiOnWidget = enabled
        prefs.edit().putBoolean(KEY_SHOW_CAN_CHI, enabled).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun setShowEventsOnWidget(enabled: Boolean) {
        showEventsOnWidget = enabled
        prefs.edit().putBoolean(KEY_SHOW_EVENTS, enabled).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    companion object {
        const val PREFS_NAME = "lich_nhu_y_prefs"
        const val KEY_THEME_PREFERENCE = "theme_preference"
        const val KEY_COLOR_PRESET = "color_preset"
        const val KEY_BG_PRESET = "bg_preset"
        const val KEY_FONT_SCALE = "font_scale"
        const val KEY_SHOW_CAN_CHI = "show_can_chi"
        const val KEY_SHOW_EVENTS = "show_events"
    }
}

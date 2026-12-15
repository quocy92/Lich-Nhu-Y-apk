package com.licham.viet.widget

import android.content.Context
import com.licham.viet.data.AppColorPreset
import com.licham.viet.data.AppRepository
import com.licham.viet.data.ThemePreference
import com.licham.viet.data.WidgetBgPreset

data class WidgetPrefs(
    val themePreference: ThemePreference,
    val accentPreset: AppColorPreset,
    val bgPreset: WidgetBgPreset,
    val fontScale: Float,
    val showCanChi: Boolean,
    val showEvents: Boolean
) {
    val isDark: Boolean
        get() = themePreference == ThemePreference.DARK || bgPreset.isDarkSurface

    val bgHex: Long
        get() = bgPreset.bgHex

    val primaryHex: Long
        get() = accentPreset.primaryHex
}

object WidgetPrefsReader {

    fun read(context: Context): WidgetPrefs {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)

        val rawTheme = prefs.getString(AppRepository.KEY_THEME_PREFERENCE, ThemePreference.DEFAULT.name)
            ?: ThemePreference.DEFAULT.name
        val themePref = ThemePreference.entries.firstOrNull {
            it.name.equals(rawTheme, ignoreCase = true)
        } ?: ThemePreference.DEFAULT

        val accentIndex = prefs.getInt(AppRepository.KEY_COLOR_PRESET, 0)
        val accentPreset = AppColorPreset.entries.getOrElse(accentIndex) {
            AppColorPreset.JADE
        }

        val bgIndex = prefs.getInt(AppRepository.KEY_WIDGET_BG_PRESET, 0)
        val bgPreset = WidgetBgPreset.entries.getOrElse(bgIndex) {
            WidgetBgPreset.LIGHT
        }

        val fontScale: Float = prefs.getFloat(AppRepository.KEY_WIDGET_FONT_SCALE, 1.0f)
            .coerceIn(0.8f, 1.4f)

        val showCanChi = prefs.getBoolean(AppRepository.KEY_SHOW_CAN_CHI, true)
        val showEvents = prefs.getBoolean(AppRepository.KEY_SHOW_EVENTS, true)

        return WidgetPrefs(
            themePreference = themePref,
            accentPreset = accentPreset,
            bgPreset = bgPreset,
            fontScale = fontScale,
            showCanChi = showCanChi,
            showEvents = showEvents
        )
    }
}

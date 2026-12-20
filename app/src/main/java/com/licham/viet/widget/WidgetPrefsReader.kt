package com.licham.viet.widget

import android.content.Context
import com.licham.viet.data.AppColorPreset
import com.licham.viet.data.AppRepository
import com.licham.viet.data.ThemePreference

data class WidgetPrefs(
    val themePreference: ThemePreference,
    val accentPreset: AppColorPreset,
    val fontScale: Float,
    val showCanChi: Boolean,
    val showEvents: Boolean
) {
    val isDark: Boolean
        get() = themePreference == ThemePreference.DARK

    val bgHex: Long
        get() = if (isDark) 0xFF181A20L else 0xFFF5F7FCL

    val primaryHex: Long
        get() = accentPreset.primaryHex

    val darkHex: Long
        get() = accentPreset.darkHex
}

object WidgetPrefsReader {

    fun read(context: Context): WidgetPrefs {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)

        val rawTheme = prefs.getString(AppRepository.KEY_THEME_PREFERENCE, ThemePreference.DEFAULT.name)
            ?: ThemePreference.DEFAULT.name
        val themePref = ThemePreference.entries.firstOrNull {
            it.name.equals(rawTheme, ignoreCase = true)
        } ?: ThemePreference.DEFAULT

        val defaultAccentIndex = AppColorPreset.CRIMSON.ordinal
        val accentIndex = runCatching {
            prefs.getInt(AppRepository.KEY_COLOR_PRESET, defaultAccentIndex)
        }.getOrElse {
            prefs.getString(AppRepository.KEY_COLOR_PRESET, null)?.toIntOrNull() ?: defaultAccentIndex
        }
        val accentPreset = AppColorPreset.entries.getOrElse(accentIndex) {
            AppColorPreset.CRIMSON
        }

        val fontScale: Float = runCatching {
            prefs.getFloat(AppRepository.KEY_WIDGET_FONT_SCALE, 1.0f)
        }.getOrElse {
            prefs.getString(AppRepository.KEY_WIDGET_FONT_SCALE, null)?.toFloatOrNull() ?: 1.0f
        }.coerceIn(0.85f, 1.30f)

        val showCanChi = prefs.getBoolean(AppRepository.KEY_SHOW_CAN_CHI, true)
        val showEvents = prefs.getBoolean(AppRepository.KEY_SHOW_EVENTS, true)

        return WidgetPrefs(
            themePreference = themePref,
            accentPreset = accentPreset,
            fontScale = fontScale,
            showCanChi = showCanChi,
            showEvents = showEvents
        )
    }
}

package com.licham.viet.widget

import android.content.Context
import com.licham.viet.data.AppRepository

data class WidgetPrefs(
    val isDark: Boolean,
    val bgHex: Long,
    val primaryHex: Long,
    val fontScale: Float,
    val showCanChi: Boolean,
    val showEvents: Boolean
)

object WidgetPrefsReader {

    fun read(context: Context): WidgetPrefs {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)
        val theme = prefs.getString(AppRepository.KEY_THEME_PREFERENCE, "DEFAULT") ?: "DEFAULT"
        val bgPreset = prefs.getInt(AppRepository.KEY_BG_PRESET, 0)
        val isDark = theme.equals("DARK", ignoreCase = true) || bgPreset == 3

        val bgHex = when (prefs.getInt(AppRepository.KEY_WIDGET_BG_PRESET, 0)) {
            1 -> 0xFF181A20L
            2 -> 0xFFFEF3C7L
            3 -> 0xFFCCFBF1L
            else -> 0xFFF5F7FCL
        }

        val primaryHex = when (prefs.getInt(AppRepository.KEY_COLOR_PRESET, 0)) {
            1 -> 0xFFDC2626L
            2 -> 0xFFD97706L
            3 -> 0xFF4F46E5L
            else -> 0xFF0D9488L
        }

        val fontScale: Float = prefs.getFloat(AppRepository.KEY_WIDGET_FONT_SCALE, 1.0f)
            .coerceIn(0.8f, 1.4f)

        val showCanChi = prefs.getBoolean(AppRepository.KEY_SHOW_CAN_CHI, true)
        val showEvents = prefs.getBoolean(AppRepository.KEY_SHOW_EVENTS, true)

        return WidgetPrefs(
            isDark = isDark,
            bgHex = bgHex,
            primaryHex = primaryHex,
            fontScale = fontScale,
            showCanChi = showCanChi,
            showEvents = showEvents
        )
    }
}

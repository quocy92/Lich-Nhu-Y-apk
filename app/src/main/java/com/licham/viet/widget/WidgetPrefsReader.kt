package com.licham.viet.widget

import android.content.Context
import com.licham.viet.data.AppRepository

object WidgetPrefsReader {

    fun isDarkTheme(context: Context): Boolean {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)
        val theme = prefs.getString(AppRepository.KEY_THEME_PREFERENCE, "system") ?: "system"
        val bgPreset = prefs.getInt(AppRepository.KEY_BG_PRESET, 0)
        return theme.equals("dark", ignoreCase = true) || bgPreset == 3
    }

    fun bgHex(context: Context): Long {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)
        return when (prefs.getInt(AppRepository.KEY_WIDGET_BG_PRESET, 0)) {
            1 -> 0xFF181A20L
            2 -> 0xFFFEF3C7L
            3 -> 0xFFCCFBF1L
            else -> 0xFFF5F7FCL
        }
    }

    fun primaryHex(context: Context): Long {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)
        return when (prefs.getInt(AppRepository.KEY_COLOR_PRESET, 0)) {
            1 -> 0xFFDC2626L
            2 -> 0xFFD97706L
            3 -> 0xFF4F46E5L
            else -> 0xFF0D9488L
        }
    }

    fun fontScale(context: Context): Float {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(AppRepository.KEY_WIDGET_FONT_SCALE, 1.0f).coerceIn(0.8f, 1.4f)
    }

    fun showCanChi(context: Context): Boolean {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(AppRepository.KEY_SHOW_CAN_CHI, true)
    }

    fun showEvents(context: Context): Boolean {
        val prefs = context.getSharedPreferences(AppRepository.PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(AppRepository.KEY_SHOW_EVENTS, true)
    }
}

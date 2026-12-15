package com.licham.viet.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.licham.viet.WidgetSync
import java.time.LocalDate
import java.util.UUID

enum class ThemePreference(val label: String) {
    SYSTEM("Hệ thống"),
    LIGHT("Sáng"),
    DARK("Tối")
}

enum class AppColorPreset(val label: String, val primaryHex: Long, val darkHex: Long) {
    JADE("Ngọc Bích", 0xFF0D9488, 0xFF0F766E),
    CRIMSON("Son Đỏ", 0xFFDC2626, 0xFFB91C1C),
    GOLD("Hoàng Kim", 0xFFD97706, 0xFFB45309),
    INDIGO("Lam Ngọc", 0xFF4F46E5, 0xFF4338CA)
}

enum class AppBgPreset(val label: String, val colorHex: Long) {
    PAPER("Giấy Lụa", 0xFFF5F7FC),
    WARM("Ấm Áp", 0xFFFAF6F0),
    MIST("Sương Mù", 0xFFF1F5F9),
    NIGHT("Đêm Trầm", 0xFF12151C)
}

enum class WidgetBgPreset(val label: String, val bgHex: Long) {
    LIGHT("Sáng", 0xFFF5F7FC),
    DARK("Tối", 0xFF181A20),
    GOLD("Vàng Nhạt", 0xFFFEF3C7),
    JADE("Ngọc Nhạt", 0xFFCCFBF1)
}

enum class EventCategory(val label: String) {
    HOLIDAY("Lễ Tết"),
    FAMILY("Gia đình"),
    WORK("Công việc"),
    OTHER("Khác")
}

data class UserProfile(
    val name: String = "Người dùng",
    val birthYear: Int = 1992,
    val gender: String = "Nam",
    val locationName: String = "Hà Tĩnh"
)

data class CustomEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val solarDate: LocalDate = LocalDate.now(),
    val category: EventCategory = EventCategory.OTHER,
    val note: String = ""
)

class AppRepository(context: Context) {

    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var selectedDate by mutableStateOf(LocalDate.now())

    var userProfile by mutableStateOf(
        UserProfile(
            name = prefs.getString(KEY_USER_NAME, "Người dùng") ?: "Người dùng",
            birthYear = prefs.getInt(KEY_USER_BIRTH_YEAR, 1992),
            gender = prefs.getString(KEY_USER_GENDER, "Nam") ?: "Nam",
            locationName = prefs.getString(KEY_USER_LOCATION, "Hà Tĩnh") ?: "Hà Tĩnh"
        )
    )
        private set

    val savedDates = mutableStateListOf<LocalDate>()
    val customEvents = mutableStateListOf<CustomEvent>()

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

    var widgetBgPreset by mutableIntStateOf(
        prefs.getInt(KEY_WIDGET_BG_PRESET, 0)
    )
        private set

    var widgetFontScale by mutableFloatStateOf(
        prefs.getFloat(KEY_WIDGET_FONT_SCALE, 1.0f)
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

    fun updateTheme(value: Any) {
        val raw = when (value) {
            is ThemePreference -> value.name.lowercase()
            is String -> value
            else -> value.toString()
        }
        themePreference = raw
        prefs.edit().putString(KEY_THEME_PREFERENCE, raw).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun updateThemePreference(value: String) = updateTheme(value)

    fun updateAppColorPreset(value: Any) {
        val index = when (value) {
            is AppColorPreset -> value.ordinal
            is Int -> value
            else -> 0
        }
        appColorPreset = index
        prefs.edit().putInt(KEY_COLOR_PRESET, index).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun setColorPreset(value: Int) = updateAppColorPreset(value)

    fun updateAppBgPreset(value: Any) {
        val index = when (value) {
            is AppBgPreset -> value.ordinal
            is Int -> value
            else -> 0
        }
        appBgPreset = index
        prefs.edit().putInt(KEY_BG_PRESET, index).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun setBgPreset(value: Int) = updateAppBgPreset(value)

    fun updateAppFontScale(value: Float) {
        val clamped = value.coerceIn(0.85f, 1.35f)
        appFontScale = clamped
        prefs.edit().putFloat(KEY_FONT_SCALE, clamped).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun setFontScale(value: Float) = updateAppFontScale(value)

    fun updateWidgetBgPreset(value: Any) {
        val index = when (value) {
            is WidgetBgPreset -> value.ordinal
            is Int -> value
            else -> 0
        }
        widgetBgPreset = index
        prefs.edit().putInt(KEY_WIDGET_BG_PRESET, index).apply()
        WidgetSync.refreshAllNow(appContext)
    }

    fun updateWidgetFontScale(value: Float) {
        val clamped = value.coerceIn(0.85f, 1.35f)
        widgetFontScale = clamped
        prefs.edit().putFloat(KEY_WIDGET_FONT_SCALE, clamped).apply()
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

    fun toggleSavedDate(date: LocalDate) {
        if (savedDates.contains(date)) {
            savedDates.remove(date)
        } else {
            savedDates.add(date)
        }
    }

    fun addEvent(
        title: String,
        solarDate: LocalDate = selectedDate,
        category: EventCategory = EventCategory.OTHER,
        note: String = ""
    ) {
        if (title.isBlank()) return
        customEvents.add(
            CustomEvent(
                title = title.trim(),
                solarDate = solarDate,
                category = category,
                note = note.trim()
            )
        )
    }

    fun removeEvent(id: String) {
        customEvents.removeAll { it.id == id }
    }

    fun updateProfile(profile: UserProfile) {
        userProfile = profile
        prefs.edit()
            .putString(KEY_USER_NAME, profile.name)
            .putInt(KEY_USER_BIRTH_YEAR, profile.birthYear)
            .putString(KEY_USER_GENDER, profile.gender)
            .putString(KEY_USER_LOCATION, profile.locationName)
            .apply()
    }

    fun resetAllData() {
        savedDates.clear()
        customEvents.clear()
        selectedDate = LocalDate.now()
        prefs.edit().clear().apply()
        userProfile = UserProfile()
        themePreference = "system"
        appColorPreset = 0
        appBgPreset = 0
        appFontScale = 1.0f
        widgetBgPreset = 0
        widgetFontScale = 1.0f
        showCanChiOnWidget = true
        showEventsOnWidget = true
        WidgetSync.refreshAllNow(appContext)
    }

    companion object {
        const val PREFS_NAME = "lich_nhu_y_prefs"
        const val KEY_THEME_PREFERENCE = "theme_preference"
        const val KEY_COLOR_PRESET = "color_preset"
        const val KEY_BG_PRESET = "bg_preset"
        const val KEY_FONT_SCALE = "font_scale"
        const val KEY_WIDGET_BG_PRESET = "widget_bg_preset"
        const val KEY_WIDGET_FONT_SCALE = "widget_font_scale"
        const val KEY_SHOW_CAN_CHI = "show_can_chi"
        const val KEY_SHOW_EVENTS = "show_events"
        const val KEY_USER_NAME = "user_name"
        const val KEY_USER_BIRTH_YEAR = "user_birth_year"
        const val KEY_USER_GENDER = "user_gender"
        const val KEY_USER_LOCATION = "user_location"
    }
}

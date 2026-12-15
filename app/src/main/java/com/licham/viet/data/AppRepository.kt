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
    DEFAULT("Mặc định"),
    SYSTEM("Hệ thống"),
    LIGHT("Sáng"),
    DARK("Tối")
}

enum class AppColorPreset(
    val label: String,
    val primaryHex: Long,
    val darkHex: Long
) {
    JADE("Ngọc Bích", 0xFF0D9488L, 0xFF0F766EL),
    CRIMSON("Son Đỏ", 0xFFDC2626L, 0xFFB91C1CL),
    GOLD("Hoàng Kim", 0xFFD97706L, 0xFFB45309L),
    INDIGO("Lam Ngọc", 0xFF4F46E5L, 0xFF4338CAL)
}

enum class AppBgPreset(
    val label: String,
    val colorHex: Long,
    val isDarkSurface: Boolean = false
) {
    PAPER("Giấy Lụa", 0xFFF5F7FCL, false),
    WARM("Ấm Áp", 0xFFFAF6F0L, false),
    MIST("Sương Mù", 0xFFF1F5F9L, false),
    NIGHT("Đêm Trầm", 0xFF12151CL, true)
}

enum class WidgetBgPreset(
    val label: String,
    val bgHex: Long,
    val isDarkSurface: Boolean = false
) {
    LIGHT("Sáng", 0xFFF5F7FCL, false),
    DARK("Tối", 0xFF181A20L, true),
    GOLD("Vàng Nhạt", 0xFFFEF3C7L, false),
    JADE("Ngọc Nhạt", 0xFFCCFBF1L, false)
}

enum class EventCategory(val label: String) {
    GIO("Giỗ chạp"),
    SINH_NHAT("Sinh nhật"),
    CA_NHAN("Cá nhân"),
    HOLIDAY("Lễ Tết"),
    FAMILY("Gia đình"),
    WORK("Công việc"),
    OTHER("Khác")
}

data class UserProfile(
    val name: String = "Người dùng",
    val birthDate: LocalDate = LocalDate.of(1992, 1, 1),
    val isMale: Boolean = true,
    val locationName: String = "Hà Tĩnh"
) {
    val birthYear: Int get() = birthDate.year
    val gender: String get() = if (isMale) "Nam" else "Nữ"
}

data class CustomEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val solarDate: LocalDate = LocalDate.now(),
    val date: LocalDate = solarDate,
    val category: EventCategory = EventCategory.CA_NHAN,
    val note: String = "",
    val isLunar: Boolean = false
)

data class QueResult(
    val title: String = "Quẻ Cát",
    val summary: String = "Hanh thông, thuận lợi cho việc khởi đầu.",
    val advice: String = "Giữ tâm an hòa, hành động đúng thời điểm."
)

class AppRepository(context: Context) {

    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var selectedDate by mutableStateOf(LocalDate.now())

    var userProfile by mutableStateOf(
        UserProfile(
            name = prefs.getString(KEY_USER_NAME, "Người dùng") ?: "Người dùng",
            birthDate = LocalDate.ofEpochDay(
                prefs.getLong(
                    KEY_USER_BIRTH_EPOCH,
                    LocalDate.of(1992, 1, 1).toEpochDay()
                )
            ),
            isMale = prefs.getBoolean(KEY_USER_IS_MALE, true),
            locationName = prefs.getString(KEY_USER_LOCATION, "Hà Tĩnh") ?: "Hà Tĩnh"
        )
    )
        private set

    val savedDates = mutableStateListOf<LocalDate>()
    val customEvents = mutableStateListOf<CustomEvent>()

    var gieoQueStreak by mutableIntStateOf(
        prefs.getInt(KEY_GIEO_QUE_STREAK, 0)
    )
        private set

    var lastQueResult by mutableStateOf<QueResult?>(null)
        private set

    private val fortunePool = listOf(
        QueResult(
            title = "Đại Cát - Long Vân Khánh Hội",
            summary = "Vận khí hanh thông, gặp quý nhân trợ lực, công việc dễ đạt kết quả tốt.",
            advice = "Nên chủ động triển khai kế hoạch quan trọng nhưng giữ sự khiêm tốn."
        ),
        QueResult(
            title = "Trung Cát - Xuân Phong Đắc Ý",
            summary = "Gia đạo hòa thuận, tinh thần sáng suốt, các mối quan hệ có tín hiệu tích cực.",
            advice = "Tránh nóng vội quyết định lớn vào giờ xung, ưu tiên trao đổi rõ ràng."
        ),
        QueResult(
            title = "Bình An - Tĩnh Thủy Lưu Thâm",
            summary = "Mọi việc diễn ra ổn định, phù hợp củng cố nền tảng và nghỉ ngơi điều độ.",
            advice = "Tập trung hoàn thiện việc đang dang dở trước khi mở rộng thêm."
        )
    )

    var themePreference by mutableStateOf(
        prefs.getString(KEY_THEME_PREFERENCE, ThemePreference.DEFAULT.name)
            ?: ThemePreference.DEFAULT.name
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
            is ThemePreference -> value.name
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
        category: EventCategory = EventCategory.CA_NHAN,
        note: String = "",
        date: LocalDate = solarDate,
        isLunar: Boolean = false
    ) {
        if (title.isBlank()) return
        val resolvedDate = if (date != solarDate) date else solarDate
        customEvents.add(
            CustomEvent(
                title = title.trim(),
                solarDate = resolvedDate,
                date = resolvedDate,
                category = category,
                note = note.trim(),
                isLunar = isLunar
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
            .putLong(KEY_USER_BIRTH_EPOCH, profile.birthDate.toEpochDay())
            .putBoolean(KEY_USER_IS_MALE, profile.isMale)
            .putString(KEY_USER_LOCATION, profile.locationName)
            .apply()
    }

    fun drawFortune(): QueResult {
        val idx = ((selectedDate.dayOfYear + gieoQueStreak) % fortunePool.size + fortunePool.size) % fortunePool.size
        val result = fortunePool[idx]
        lastQueResult = result
        gieoQueStreak += 1
        prefs.edit().putInt(KEY_GIEO_QUE_STREAK, gieoQueStreak).apply()
        return result
    }

    fun resetAllData() {
        savedDates.clear()
        customEvents.clear()
        selectedDate = LocalDate.now()
        lastQueResult = null
        gieoQueStreak = 0
        prefs.edit().clear().apply()
        userProfile = UserProfile()
        themePreference = ThemePreference.DEFAULT.name
        appColorPreset = 0
        appBgPreset = 0
        appFontScale = 1.0f
        widgetBgPreset = 0
        widgetFontScale = 1.0f
        showCanChiOnWidget = true
        showEventsOnWidget = true
        WidgetSync.refreshAllNow(appContext)
    }
    fun addEvent(
        title: String,
        isLunar: Boolean,
        dateOrSolar: Any,
        category: EventCategory = EventCategory.CA_NHAN,
        note: String = ""
    ) {
        val resolvedDate = when (dateOrSolar) {
            is LocalDate -> dateOrSolar
            is String -> runCatching { LocalDate.parse(dateOrSolar) }.getOrDefault(selectedDate)
            else -> selectedDate
        }
        addEvent(
            title = title,
            solarDate = resolvedDate,
            category = category,
            note = note,
            date = resolvedDate,
            isLunar = isLunar
        )
    }

    fun updateProfile(
        name: String,
        birthDate: LocalDate = userProfile.birthDate,
        isMale: Boolean = userProfile.isMale,
        locationName: String = userProfile.locationName
    ) {
        updateProfile(
            UserProfile(
                name = name,
                birthDate = birthDate,
                isMale = isMale,
                locationName = locationName
            )
        )
    }
val currentThemePreference: ThemePreference
        get() = ThemePreference.entries.firstOrNull {
            it.name.equals(themePreference, ignoreCase = true)
        } ?: ThemePreference.DEFAULT

    val currentColorPreset: AppColorPreset
        get() = AppColorPreset.entries.getOrElse(appColorPreset) { AppColorPreset.JADE }

    val currentBgPreset: AppBgPreset
        get() = AppBgPreset.entries.getOrElse(appBgPreset) { AppBgPreset.PAPER }

    val currentWidgetBgPreset: WidgetBgPreset
        get() = WidgetBgPreset.entries.getOrElse(widgetBgPreset) { WidgetBgPreset.LIGHT }

    fun addEvent(
        title: String,
        vararg extraArgs: Any?
    ) {
        if (title.isBlank()) return
        var parsedDate: LocalDate = selectedDate
        var parsedCategory: EventCategory = EventCategory.CA_NHAN
        var parsedNote: String = ""
        var parsedIsLunar: Boolean = false

        for (arg in extraArgs) {
            when (arg) {
                is LocalDate -> parsedDate = arg
                is EventCategory -> parsedCategory = arg
                is Boolean -> parsedIsLunar = arg
                is String -> {
                    val asDate = runCatching { LocalDate.parse(arg) }.getOrNull()
                    if (asDate != null) {
                        parsedDate = asDate
                    } else if (parsedNote.isEmpty()) {
                        parsedNote = arg
                    }
                }
            }
        }

        customEvents.add(
            CustomEvent(
                title = title.trim(),
                solarDate = parsedDate,
                date = parsedDate,
                category = parsedCategory,
                note = parsedNote.trim(),
                isLunar = parsedIsLunar
            )
        )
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
        const val KEY_USER_BIRTH_EPOCH = "user_birth_epoch"
        const val KEY_USER_IS_MALE = "user_is_male"
        const val KEY_USER_LOCATION = "user_location"
        const val KEY_GIEO_QUE_STREAK = "gieo_que_streak"
    }
}

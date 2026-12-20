package com.licham.viet.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.licham.viet.WidgetSync
import com.licham.viet.reminder.EventReminderScheduler
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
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

enum class AppWallpaperMode(val label: String) {
    NONE("Màu nền"),
    MOON_CLOUD("Trăng Mây"),
    CUSTOM("Ảnh điện thoại")
}

object WallpaperStorage {
    private const val DIR_NAME = "wallpapers"
    private const val CUSTOM_FILE_NAME = "custom_wallpaper.jpg"

    fun importFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val outFile = File(dir, CUSTOM_FILE_NAME)
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            outFile.absolutePath
        }.getOrNull()
    }

    fun clearCustom(context: Context) {
        runCatching {
            val file = File(File(context.filesDir, DIR_NAME), CUSTOM_FILE_NAME)
            if (file.exists()) file.delete()
        }
    }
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
    val birthDate: LocalDate? = null,
    val isMale: Boolean = true,
    val locationName: String = "Hà Tĩnh"
) {
    val birthYear: Int? get() = birthDate?.year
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

    var userProfile by mutableStateOf(loadUserProfile())
        private set

    val savedDates = mutableStateListOf<LocalDate>()
    val customEvents = mutableStateListOf<CustomEvent>()

    init {
        loadSavedEvents()
    }

    var gieoQueStreak by mutableIntStateOf(
        safeGetInt(KEY_GIEO_QUE_STREAK, 0)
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
        safeGetString(KEY_THEME_PREFERENCE, ThemePreference.DEFAULT.name)
    )
        private set

    var appColorPreset by mutableIntStateOf(
        safeGetInt(KEY_COLOR_PRESET, 0)
    )
        private set

    var appBgPreset by mutableIntStateOf(
        safeGetInt(KEY_BG_PRESET, 0)
    )
        private set

    var appWallpaperMode by mutableStateOf(
        safeGetString(KEY_WALLPAPER_MODE, AppWallpaperMode.NONE.name)
    )
        private set

    var appWallpaperCustomPath by mutableStateOf(
        safeGetString(KEY_WALLPAPER_CUSTOM_PATH, "")
    )
        private set

    var appFontScale by mutableFloatStateOf(
        safeGetFloat(KEY_FONT_SCALE, 1.0f)
    )
        private set

    var widgetBgPreset by mutableIntStateOf(0)
        private set

    var widgetFontScale by mutableFloatStateOf(
        safeGetFloat(KEY_WIDGET_FONT_SCALE, 1.0f)
    )
        private set

    var showCanChiOnWidget by mutableStateOf(
        safeGetBoolean(KEY_SHOW_CAN_CHI, true)
    )
        private set

    var showEventsOnWidget by mutableStateOf(
        safeGetBoolean(KEY_SHOW_EVENTS, true)
    )
        private set

    val currentThemePreference: ThemePreference
        get() = ThemePreference.entries.firstOrNull {
            it.name.equals(themePreference, ignoreCase = true)
        } ?: ThemePreference.DEFAULT

    val currentColorPreset: AppColorPreset
        get() = AppColorPreset.entries.getOrElse(appColorPreset) { AppColorPreset.JADE }

    val currentBgPreset: AppBgPreset
        get() = AppBgPreset.entries.getOrElse(appBgPreset) { AppBgPreset.PAPER }

    val currentWallpaperMode: AppWallpaperMode
        get() = AppWallpaperMode.entries.firstOrNull {
            it.name.equals(appWallpaperMode, ignoreCase = true)
        } ?: AppWallpaperMode.NONE

    val currentWidgetBgPreset: WidgetBgPreset
        get() = WidgetBgPreset.LIGHT

    private fun loadUserProfile(): UserProfile {
        val epochDay = safeGetLong(KEY_USER_BIRTH_EPOCH, UNSET_BIRTH_EPOCH)
        val birthDate = if (epochDay == UNSET_BIRTH_EPOCH) {
            null
        } else {
            runCatching { LocalDate.ofEpochDay(epochDay) }.getOrNull()
        }
        return UserProfile(
            name = safeGetString(KEY_USER_NAME, "Người dùng"),
            birthDate = birthDate,
            isMale = safeGetBoolean(KEY_USER_IS_MALE, true),
            locationName = safeGetString(KEY_USER_LOCATION, "Hà Tĩnh")
        )
    }

    private fun safeGetString(key: String, default: String): String =
        runCatching { prefs.getString(key, default) ?: default }.getOrDefault(default)

    private fun safeGetInt(key: String, default: Int): Int =
        runCatching { prefs.getInt(key, default) }.getOrElse {
            runCatching { prefs.getString(key, null)?.toIntOrNull() }.getOrNull() ?: default
        }

    private fun safeGetLong(key: String, default: Long): Long =
        runCatching { prefs.getLong(key, default) }.getOrElse {
            runCatching { prefs.getString(key, null)?.toLongOrNull() }.getOrNull() ?: default
        }

    private fun safeGetFloat(key: String, default: Float): Float =
        runCatching { prefs.getFloat(key, default) }.getOrElse {
            runCatching { prefs.getString(key, null)?.toFloatOrNull() }.getOrNull() ?: default
        }

    private fun safeGetBoolean(key: String, default: Boolean): Boolean =
        runCatching { prefs.getBoolean(key, default) }.getOrElse {
            runCatching { prefs.getString(key, null)?.toBooleanStrictOrNull() }.getOrNull() ?: default
        }

    private fun refreshWidgetsSafely() {
        runCatching { WidgetSync.refreshAllNow(appContext) }
    }

    private fun persistEvents() {
        val array = JSONArray()
        customEvents.forEach { ev ->
            val obj = JSONObject().apply {
                put("id", ev.id)
                put("title", ev.title)
                put("solarEpochDay", ev.solarDate.toEpochDay())
                put("category", ev.category.name)
                put("note", ev.note)
                put("isLunar", ev.isLunar)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_EVENTS_JSON, array.toString()).commit()
    }

    private fun loadSavedEvents() {
        val raw = safeGetString(KEY_CUSTOM_EVENTS_JSON, "")
        if (raw.isBlank()) return
        runCatching {
            val array = JSONArray(raw)
            val loaded = mutableListOf<CustomEvent>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { UUID.randomUUID().toString() }
                val title = obj.optString("title").trim()
                if (title.isBlank()) continue
                val epochDay = obj.optLong("solarEpochDay", LocalDate.now().toEpochDay())
                val solar = LocalDate.ofEpochDay(epochDay)
                val catName = obj.optString("category", EventCategory.CA_NHAN.name)
                val category = EventCategory.entries.firstOrNull { it.name == catName }
                    ?: EventCategory.CA_NHAN
                val note = obj.optString("note", "")
                val isLunar = obj.optBoolean("isLunar", false)
                loaded.add(
                    CustomEvent(
                        id = id,
                        title = title,
                        solarDate = solar,
                        date = solar,
                        category = category,
                        note = note,
                        isLunar = isLunar
                    )
                )
            }
            customEvents.clear()
            customEvents.addAll(loaded)
        }
    }

    private fun scheduleEventReminder(event: CustomEvent) {
        val lunar = LunarCalendarEngine.convertSolar2Lunar(event.solarDate)
        val dateText = if (event.isLunar) {
            "${lunar.day}/${lunar.month}/${lunar.year} ÂL (${event.solarDate.dayOfMonth}/${event.solarDate.monthValue}/${event.solarDate.year} DL)"
        } else {
            "${event.solarDate.dayOfMonth}/${event.solarDate.monthValue}/${event.solarDate.year} DL (${lunar.day}/${lunar.month} ÂL)"
        }
        val body = if (event.note.isNotBlank()) "$dateText • ${event.note}" else "Ngày $dateText"

        runCatching {
            EventReminderScheduler.scheduleReminder(
                context = appContext,
                notificationId = event.id.hashCode(),
                triggerAt = event.solarDate.atTime(7, 30),
                title = "Nhắc ${event.category.label}: ${event.title}",
                message = body
            )
        }
    }

    fun resyncAllReminders() {
        loadSavedEvents()
        val today = LocalDate.now()
        customEvents
            .filter { !it.solarDate.isBefore(today) }
            .forEach { scheduleEventReminder(it) }
    }

    fun updateTheme(value: Any) {
        val raw = when (value) {
            is ThemePreference -> value.name
            is String -> value
            else -> value.toString()
        }
        themePreference = raw
        prefs.edit().putString(KEY_THEME_PREFERENCE, raw).commit()
        refreshWidgetsSafely()
    }

    fun updateThemePreference(value: String) = updateTheme(value)

    fun updateAppColorPreset(value: Any) {
        val index = when (value) {
            is AppColorPreset -> value.ordinal
            is Int -> value
            else -> 0
        }
        appColorPreset = index
        prefs.edit().putInt(KEY_COLOR_PRESET, index).commit()
        refreshWidgetsSafely()
    }

    fun setColorPreset(value: Int) = updateAppColorPreset(value)

    fun updateAppBgPreset(value: Any) {
        val index = when (value) {
            is AppBgPreset -> value.ordinal
            is Int -> value
            else -> 0
        }
        appBgPreset = index
        prefs.edit().putInt(KEY_BG_PRESET, index).commit()
        refreshWidgetsSafely()
    }

    fun setBgPreset(value: Int) = updateAppBgPreset(value)

    fun updateAppWallpaperMode(mode: AppWallpaperMode) {
        appWallpaperMode = mode.name
        prefs.edit().putString(KEY_WALLPAPER_MODE, mode.name).commit()
    }

    fun updateCustomWallpaperPath(path: String) {
        appWallpaperCustomPath = path
        appWallpaperMode = AppWallpaperMode.CUSTOM.name
        prefs.edit()
            .putString(KEY_WALLPAPER_CUSTOM_PATH, path)
            .putString(KEY_WALLPAPER_MODE, AppWallpaperMode.CUSTOM.name)
            .commit()
    }

    fun clearCustomWallpaper() {
        WallpaperStorage.clearCustom(appContext)
        appWallpaperCustomPath = ""
        if (currentWallpaperMode == AppWallpaperMode.CUSTOM) {
            updateAppWallpaperMode(AppWallpaperMode.NONE)
        } else {
            prefs.edit().putString(KEY_WALLPAPER_CUSTOM_PATH, "").commit()
        }
    }

    fun updateAppFontScale(value: Float) {
        val clamped = value.coerceIn(0.85f, 1.35f)
        appFontScale = clamped
        prefs.edit().putFloat(KEY_FONT_SCALE, clamped).commit()
        refreshWidgetsSafely()
    }

    fun setFontScale(value: Float) = updateAppFontScale(value)

    fun updateWidgetBgPreset(value: Any) {
        // Đã bỏ phần cài đặt màu nền widget; giữ hàm để tương thích ngược
        widgetBgPreset = 0
        prefs.edit().putInt(KEY_WIDGET_BG_PRESET, 0).commit()
        refreshWidgetsSafely()
    }

    fun updateWidgetFontScale(value: Float) {
        val clamped = value.coerceIn(0.85f, 1.35f)
        widgetFontScale = clamped
        prefs.edit().putFloat(KEY_WIDGET_FONT_SCALE, clamped).commit()
        refreshWidgetsSafely()
    }

    fun updateShowCanChiOnWidget(enabled: Boolean) {
        showCanChiOnWidget = enabled
        prefs.edit().putBoolean(KEY_SHOW_CAN_CHI, enabled).commit()
        refreshWidgetsSafely()
    }

    fun updateShowEventsOnWidget(enabled: Boolean) {
        showEventsOnWidget = enabled
        prefs.edit().putBoolean(KEY_SHOW_EVENTS, enabled).commit()
        refreshWidgetsSafely()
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
        val newEvent = CustomEvent(
            title = title.trim(),
            solarDate = resolvedDate,
            date = resolvedDate,
            category = category,
            note = note.trim(),
            isLunar = isLunar
        )
        customEvents.add(newEvent)
        persistEvents()
        scheduleEventReminder(newEvent)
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

    fun removeEvent(id: String) {
        val targets = customEvents.filter { it.id == id }
        targets.forEach { ev ->
            runCatching {
                EventReminderScheduler.cancelReminder(appContext, ev.id.hashCode())
            }
        }
        customEvents.removeAll { it.id == id }
        persistEvents()
    }

    fun updateProfile(profile: UserProfile) {
        userProfile = profile
        prefs.edit()
            .putString(KEY_USER_NAME, profile.name)
            .putLong(KEY_USER_BIRTH_EPOCH, profile.birthDate?.toEpochDay() ?: UNSET_BIRTH_EPOCH)
            .putBoolean(KEY_USER_IS_MALE, profile.isMale)
            .putString(KEY_USER_LOCATION, profile.locationName)
            .commit()
    }

    fun updateProfile(
        name: String,
        birthDate: LocalDate? = userProfile.birthDate,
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

    fun drawFortune(): QueResult {
        val idx = ((selectedDate.dayOfYear + gieoQueStreak) % fortunePool.size + fortunePool.size) % fortunePool.size
        val result = fortunePool[idx]
        lastQueResult = result
        gieoQueStreak += 1
        prefs.edit().putInt(KEY_GIEO_QUE_STREAK, gieoQueStreak).apply()
        return result
    }

    fun resetAllData() {
        customEvents.forEach { ev ->
            runCatching {
                EventReminderScheduler.cancelReminder(appContext, ev.id.hashCode())
            }
        }
        WallpaperStorage.clearCustom(appContext)
        savedDates.clear()
        customEvents.clear()
        selectedDate = LocalDate.now()
        lastQueResult = null
        gieoQueStreak = 0
        prefs.edit().clear().commit()
        userProfile = UserProfile()
        themePreference = ThemePreference.DEFAULT.name
        appColorPreset = 0
        appBgPreset = 0
        appWallpaperMode = AppWallpaperMode.NONE.name
        appWallpaperCustomPath = ""
        appFontScale = 1.0f
        widgetBgPreset = 0
        widgetFontScale = 1.0f
        showCanChiOnWidget = true
        showEventsOnWidget = true
        refreshWidgetsSafely()
    }

    companion object {
        const val PREFS_NAME = "lich_nhu_y_prefs"
        const val UNSET_BIRTH_EPOCH = Long.MIN_VALUE
        const val KEY_THEME_PREFERENCE = "theme_preference"
        const val KEY_COLOR_PRESET = "color_preset"
        const val KEY_BG_PRESET = "bg_preset"
        const val KEY_WALLPAPER_MODE = "wallpaper_mode"
        const val KEY_WALLPAPER_CUSTOM_PATH = "wallpaper_custom_path"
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
        const val KEY_CUSTOM_EVENTS_JSON = "custom_events_json"
    }
}

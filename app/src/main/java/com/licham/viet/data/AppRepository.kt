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
        safeGetInt(KEY_COLOR_PRESET, AppColorPreset.CRIMSON.ordinal)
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
        get() = AppColorPreset.entries.getOrElse(appColorPreset) { AppColorPreset.CRIMSON }

    val currentBgPreset: AppBgPreset
        get() = AppBgPreset.entries.getOrElse(appBgPreset) { AppBgPreset.PAPER }

    val currentWallpaperMode: AppWallpaperMode
        get() = AppWallpaperMode.entries.firstOrNull {
            it.name.equals(appWallpaperMode, ignoreCase = true)
        } ?: AppWallpaperMode.NONE

    val currentWidgetBgPreset: WidgetBgPreset
        get() = WidgetBgPreset.LIGHT

    private fun safeGetString(key: String, default: String): String =
        runCatching { prefs.getString(key, default) ?: default }.getOrDefault(default)

    private fun safeGetInt(key: String, default: Int): Int =
        runCatching { prefs.getInt(key, default) }.getOrElse {
            runCatching { prefs.getString(key, null)?.toIntOrNull() }.getOrNull() ?: default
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
                put

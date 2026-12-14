package com.licham.viet.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.util.UUID

enum class EventCategory(val label: String) {
    GIO("Ngày giỗ"),
    SINH_NHAT("Ngày sinh nhật"),
    CA_NHAN("Cá nhân"),
    LE_TET("Lễ Tết")
}

data class UserEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val solarDate: LocalDate,
    val category: EventCategory,
    val isLunar: Boolean = false,
    val note: String = ""
)

data class FamilyMember(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val relation: String,
    val birthDate: LocalDate,
    val isMale: Boolean
)

data class UserProfile(
    val name: String = "Người Dùng Việt",
    val birthDate: LocalDate = LocalDate.of(1992, 7, 18),
    val isMale: Boolean = true
)

enum class ThemePreference(val label: String) {
    SYSTEM("Hệ thống"),
    LIGHT("Sáng"),
    DARK("Tối")
}

enum class AppColorPreset(val label: String, val primaryHex: Long, val darkHex: Long) {
    CRIMSON("Đỏ Như Ý", 0xFF9B0000, 0xFF6E0000),
    EMERALD("Xanh Ngọc", 0xFF0B6E4F, 0xFF084C37),
    OCEAN("Xanh Dương", 0xFF1B5E91, 0xFF113F63),
    ROYAL("Tím Hoàng Gia", 0xFF5C3D8E, 0xFF3E2663),
    AMBER("Vàng Hổ Phách", 0xFFB07814, 0xFF7D540B)
}

enum class AppBgPreset(val label: String, val colorHex: Long) {
    DEFAULT("Mặc định", 0xFFF5F7F6),
    PURE_WHITE("Trắng tinh", 0xFFFFFFFF),
    PAPER("Kem Giấy Dó", 0xFFFBF6EA),
    WARM_ROSE("Hồng Nhạt", 0xFFFBF0F0),
    MINT("Xanh Nhạt", 0xFFEAF5F0)
}

enum class WidgetBgPreset(val label: String, val bgHex: Long, val isDarkSurface: Boolean) {
    WHITE("Trắng", 0xFFFFFFFF, false),
    PAPER("Giấy Dó", 0xFFFDF6E7, false),
    CRIMSON("Đỏ Như Ý", 0xFF9B0000, true),
    EMERALD("Xanh Ngọc", 0xFF0B6E4F, true),
    DARK("Đen Tối", 0xFF161E1B, true)
}

data class WidgetStyleConfig(
    val bgPreset: WidgetBgPreset,
    val accentPreset: AppColorPreset,
    val fontScale: Float
)

object WidgetPrefsReader {
    private const val PREFS_NAME = "lich_am_prefs"

    fun read(context: Context): WidgetStyleConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val bgOrd = prefs.getInt("widget_bg_preset", 0)
        val accentOrd = prefs.getInt("app_color_preset", 0)
        val scale = prefs.getFloat("widget_font_scale", 1.0f).coerceIn(0.8f, 1.35f)
        return WidgetStyleConfig(
            bgPreset = WidgetBgPreset.entries.getOrElse(bgOrd) { WidgetBgPreset.WHITE },
            accentPreset = AppColorPreset.entries.getOrElse(accentOrd) { AppColorPreset.CRIMSON },
            fontScale = scale
        )
    }
}

class AppRepository(context: Context) {
    private val prefs = context.getSharedPreferences("lich_am_prefs", Context.MODE_PRIVATE)

    var selectedDate by mutableStateOf(LocalDate.now())
    var userProfile by mutableStateOf(loadProfile())
    var themePreference by mutableStateOf(loadTheme())
    var appColorPreset by mutableStateOf(
        AppColorPreset.entries.getOrElse(prefs.getInt("app_color_preset", 0)) { AppColorPreset.CRIMSON }
    )
    var appBgPreset by mutableStateOf(
        AppBgPreset.entries.getOrElse(prefs.getInt("app_bg_preset", 0)) { AppBgPreset.DEFAULT }
    )
    var appFontScale by mutableFloatStateOf(prefs.getFloat("app_font_scale", 1.0f).coerceIn(0.85f, 1.30f))

    var widgetBgPreset by mutableStateOf(
        WidgetBgPreset.entries.getOrElse(prefs.getInt("widget_bg_preset", 0)) { WidgetBgPreset.WHITE }
    )
    var widgetFontScale by mutableFloatStateOf(prefs.getFloat("widget_font_scale", 1.0f).coerceIn(0.85f, 1.30f))

    var gieoQueStreak by mutableStateOf(prefs.getInt("gieo_que_streak", 1))
    var lastQueResult by mutableStateOf<String?>(prefs.getString("last_que_result", null))

    val customEvents = mutableStateListOf<UserEvent>()
    val familyMembers = mutableStateListOf<FamilyMember>()
    val savedDates = mutableStateListOf<LocalDate>()

    init {
        loadInitialData()
    }

    private fun loadProfile(): UserProfile {
        val name = prefs.getString("user_name", "Trần Quốc Ý") ?: "Trần Quốc Ý"
        val year = prefs.getInt("user_year", 1992)
        val month = prefs.getInt("user_month", 7)
        val day = prefs.getInt("user_day", 18)
        val isMale = prefs.getBoolean("user_male", true)
        return UserProfile(name, LocalDate.of(year, month, day), isMale)
    }

    fun updateProfile(name: String, birthDate: LocalDate, isMale: Boolean) {
        userProfile = UserProfile(name.ifBlank { "Người Dùng Việt" }, birthDate, isMale)
        prefs.edit()
            .putString("user_name", userProfile.name)
            .putInt("user_year", birthDate.year)
            .putInt("user_month", birthDate.monthValue)
            .putInt("user_day", birthDate.dayOfMonth)
            .putBoolean("user_male", isMale)
            .apply()
    }

    private fun loadTheme(): ThemePreference {
        val ord = prefs.getInt("theme_pref", 0)
        return ThemePreference.entries.getOrElse(ord) { ThemePreference.SYSTEM }
    }

    fun updateTheme(pref: ThemePreference) {
        themePreference = pref
        prefs.edit().putInt("theme_pref", pref.ordinal).apply()
    }

    fun updateAppColorPreset(preset: AppColorPreset) {
        appColorPreset = preset
        prefs.edit().putInt("app_color_preset", preset.ordinal).apply()
    }

    fun updateAppBgPreset(preset: AppBgPreset) {
        appBgPreset = preset
        prefs.edit().putInt("app_bg_preset", preset.ordinal).apply()
    }

    fun updateAppFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.30f)
        appFontScale = clamped
        prefs.edit().putFloat("app_font_scale", clamped).apply()
    }

    fun updateWidgetBgPreset(preset: WidgetBgPreset) {
        widgetBgPreset = preset
        prefs.edit().putInt("widget_bg_preset", preset.ordinal).apply()
    }

    fun updateWidgetFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.30f)
        widgetFontScale = clamped
        prefs.edit().putFloat("widget_font_scale", clamped).apply()
    }

    private fun loadInitialData() {
        val rawEvents = prefs.getString("custom_events", null)
        if (rawEvents.isNullOrBlank()) {
            val today = LocalDate.now()
            customEvents.addAll(
                listOf(
                    UserEvent(
                        title = "Giỗ ông nội",
                        solarDate = today.plusDays(12),
                        category = EventCategory.GIO,
                        isLunar = true,
                        note = "Chuẩn bị mâm cúng truyền thống"
                    ),
                    UserEvent(
                        title = "Sinh nhật mẹ",
                        solarDate = today.plusDays(24),
                        category = EventCategory.SINH_NHAT,
                        isLunar = false,
                        note = "Đặt bánh và hoa tươi"
                    )
                )
            )
        } else {
            rawEvents.split("\n").filter { it.isNotBlank() }.forEach { line ->
                val parts = line.split("|")
                if (parts.size >= 5) {
                    runCatching {
                        customEvents.add(
                            UserEvent(
                                id = parts[0],
                                title = parts[1],
                                solarDate = LocalDate.parse(parts[2]),
                                category = EventCategory.valueOf(parts[3]),
                                isLunar = parts[4].toBoolean(),
                                note = parts.getOrElse(5) { "" }
                            )
                        )
                    }
                }
            }
        }

        val rawFamily = prefs.getString("family_members", null)
        if (rawFamily.isNullOrBlank()) {
            familyMembers.add(
                FamilyMember(
                    name = "Nguyễn Minh Anh",
                    relation = "Vợ / Chồng",
                    birthDate = LocalDate.of(1994, 10, 5),
                    isMale = false
                )
            )
        } else {
            rawFamily.split("\n").filter { it.isNotBlank() }.forEach { line ->
                val parts = line.split("|")
                if (parts.size >= 5) {
                    runCatching {
                        familyMembers.add(
                            FamilyMember(
                                id = parts[0],
                                name = parts[1],
                                relation = parts[2],
                                birthDate = LocalDate.parse(parts[3]),
                                isMale = parts[4].toBoolean()
                            )
                        )
                    }
                }
            }
        }

        val rawSaved = prefs.getString("saved_dates", "") ?: ""
        rawSaved.split(",").filter { it.isNotBlank() }.forEach {
            runCatching { savedDates.add(LocalDate.parse(it)) }
        }
    }

    fun addEvent(title: String, date: LocalDate, category: EventCategory, isLunar: Boolean, note: String = "") {
        customEvents.add(
            UserEvent(
                title = title.trim(),
                solarDate = date,
                category = category,
                isLunar = isLunar,
                note = note.trim()
            )
        )
        persistEvents()
    }

    fun removeEvent(id: String) {
        customEvents.removeAll { it.id == id }
        persistEvents()
    }

    private fun persistEvents() {
        val serialized = customEvents.joinToString("\n") {
            "${it.id}|${it.title.replace("|", " ")}|${it.solarDate}|${it.category.name}|${it.isLunar}|${it.note.replace("|", " ")}"
        }
        prefs.edit().putString("custom_events", serialized).apply()
    }

    fun addFamilyMember(name: String, relation: String, birthDate: LocalDate, isMale: Boolean) {
        familyMembers.add(FamilyMember(name = name.trim(), relation = relation.trim(), birthDate = birthDate, isMale = isMale))
        val serialized = familyMembers.joinToString("\n") {
            "${it.id}|${it.name.replace("|", " ")}|${it.relation.replace("|", " ")}|${it.birthDate}|${it.isMale}"
        }
        prefs.edit().putString("family_members", serialized).apply()
    }

    fun removeFamilyMember(id: String) {
        familyMembers.removeAll { it.id == id }
        val serialized = familyMembers.joinToString("\n") {
            "${it.id}|${it.name.replace("|", " ")}|${it.relation.replace("|", " ")}|${it.birthDate}|${it.isMale}"
        }
        prefs.edit().putString("family_members", serialized).apply()
    }

    fun toggleSavedDate(date: LocalDate) {
        if (savedDates.contains(date)) savedDates.remove(date) else savedDates.add(date)
        prefs.edit().putString("saved_dates", savedDates.joinToString(",") { it.toString() }).apply()
    }

    fun drawFortune(): String {
        val fortunes = listOf(
            "Quẻ Đại Cát - Thiên Hỏa Đồng Nhân: Quý nhân tương trợ, việc lớn hợp tác sẽ thành công rực rỡ.",
            "Quẻ Trung Cát - Địa Thiên Thái: Vạn sự hanh thông, gia đạo bình an, tài lộc tăng tiến đều đặn.",
            "Quẻ Tiểu Cát - Thủy Lôi Truân: Khởi đầu hơi chậm nhưng kiên trì sẽ gặt hái thành quả xứng đáng.",
            "Quẻ Bình Hòa - Phong Địa Quan: Nên quan sát kỹ lưỡng trước khi quyết định đầu tư hay di chuyển xa.",
            "Quẻ Cát Lành - Sơn Thiên Đại Súc: Tích lũy tri thức và tài chính hôm nay mang lại bước tiến lớn sắp tới."
        )
        val picked = fortunes.random()
        lastQueResult = picked
        gieoQueStreak = ((gieoQueStreak) % 7) + 1
        prefs.edit()
            .putString("last_que_result", picked)
            .putInt("gieo_que_streak", gieoQueStreak)
            .apply()
        return picked
    }

    fun resetAllData() {
        prefs.edit().clear().apply()
        customEvents.clear()
        familyMembers.clear()
        savedDates.clear()
        userProfile = UserProfile("Người Dùng Việt", LocalDate.of(1992, 7, 18), true)
        appColorPreset = AppColorPreset.CRIMSON
        appBgPreset = AppBgPreset.DEFAULT
        appFontScale = 1.0f
        widgetBgPreset = WidgetBgPreset.WHITE
        widgetFontScale = 1.0f
        themePreference = ThemePreference.SYSTEM
        gieoQueStreak = 0
        lastQueResult = null
    }
}

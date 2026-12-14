package com.licham.viet.data

import java.time.DayOfWeek
import java.time.LocalDate

/** Sự kiện sắp tới hiển thị trên widget. */
data class UpcomingEvent(
    val name: String,
    val date: LocalDate,
    val daysLeft: Int
) {
    val countdownText: String
        get() = when (daysLeft) {
            0 -> "Hôm nay"
            1 -> "Ngày mai"
            else -> "còn $daysLeft ngày"
        }
}

/**
 * Tính sự kiện/lễ sắp tới và loại ngày (Hoàng đạo / Hắc đạo) cho widget.
 * Chỉ dựa vào LunarCalendarEngine.convertSolar2Lunar(date) nên không phụ thuộc AppRepository.
 */
object WidgetEventHelper {

    private data class Fixed(val day: Int, val month: Int, val name: String)

    // Ngày lễ theo Dương lịch
    private val solarEvents = listOf(
        Fixed(1, 1, "Tết Dương lịch"),
        Fixed(14, 2, "Lễ Tình nhân"),
        Fixed(8, 3, "Quốc tế Phụ nữ"),
        Fixed(30, 4, "Giải phóng miền Nam"),
        Fixed(1, 5, "Quốc tế Lao động"),
        Fixed(1, 6, "Quốc tế Thiếu nhi"),
        Fixed(2, 9, "Quốc khánh"),
        Fixed(20, 10, "Phụ nữ Việt Nam"),
        Fixed(20, 11, "Nhà giáo Việt Nam"),
        Fixed(25, 12, "Lễ Giáng Sinh")
    )

    // Ngày lễ theo Âm lịch
    private val lunarEvents = listOf(
        Fixed(1, 1, "Tết Nguyên Đán"),
        Fixed(15, 1, "Tết Nguyên Tiêu"),
        Fixed(3, 3, "Tết Hàn Thực"),
        Fixed(10, 3, "Giỗ Tổ Hùng Vương"),
        Fixed(15, 4, "Lễ Phật Đản"),
        Fixed(5, 5, "Tết Đoan Ngọ"),
        Fixed(15, 7, "Lễ Vu Lan"),
        Fixed(15, 8, "Tết Trung Thu"),
        Fixed(23, 12, "Ông Công Ông Táo")
    )

    /** Sự kiện gần nhất tính từ [from] (kể cả hôm nay). */
    fun nextEvent(from: LocalDate = LocalDate.now(), horizonDays: Int = 400): UpcomingEvent? {
        val lunars = (0..horizonDays + 1).map {
            LunarCalendarEngine.convertSolar2Lunar(from.plusDays(it.toLong()))
        }
        for (offset in 0..horizonDays) {
            val date = from.plusDays(offset.toLong())
            val lunar = lunars[offset]
            val nextLunar = lunars[offset + 1]

            // Giao thừa: ngày mai là mùng 1 tháng Giêng
            if (nextLunar.day == 1 && nextLunar.month == 1) {
                return UpcomingEvent("Giao thừa", date, offset)
            }
            lunarEvents.firstOrNull { it.day == lunar.day && it.month == lunar.month }?.let {
                return UpcomingEvent(it.name, date, offset)
            }
            solarEvents.firstOrNull { it.day == date.dayOfMonth && it.month == date.monthValue }?.let {
                return UpcomingEvent(it.name, date, offset)
            }
        }
        return null
    }

    /**
     * Ngày Hoàng đạo theo 12 trực tinh (Thanh Long, Minh Đường, Kim Quỹ, Kim Đường/Bảo Quang,
     * Ngọc Đường, Tư Mệnh). Tháng dùng số tháng âm lịch.
     */
    fun isHoangDao(date: LocalDate, lunarMonth: Int): Boolean {
        val chiIndex = Math.floorMod(date.toEpochDay() + 2440588L + 1L, 12L).toInt() // 0 = Tý
        val start = when (lunarMonth) {
            1, 7 -> 0
            2, 8 -> 2
            3, 9 -> 4
            4, 10 -> 6
            5, 11 -> 8
            else -> 10
        }
        val pos = Math.floorMod(chiIndex - start, 12)
        return pos in setOf(0, 1, 4, 5, 7, 10)
    }

    fun weekdayLabel(date: LocalDate): String = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> "THỨ 2"
        DayOfWeek.TUESDAY -> "THỨ 3"
        DayOfWeek.WEDNESDAY -> "THỨ 4"
        DayOfWeek.THURSDAY -> "THỨ 5"
        DayOfWeek.FRIDAY -> "THỨ 6"
        DayOfWeek.SATURDAY -> "THỨ 7"
        DayOfWeek.SUNDAY -> "CHỦ NHẬT"
    }
}

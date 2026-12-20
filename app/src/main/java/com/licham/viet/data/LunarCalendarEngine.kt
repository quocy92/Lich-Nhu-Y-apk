package com.licham.viet.data

import java.time.DayOfWeek
import java.time.LocalDate

data class HolidayItem(
    val title: String,
    val solarDate: LocalDate
)

data class DayDetails(
    val solarDate: LocalDate,
    val weekdayName: String,
    val holidayName: String?
)

/**
 * Solar calendar & holiday engine (events and dates only).
 */
object CalendarEngine {

    fun getWeekdayVietnamese(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "Thứ Hai"
        DayOfWeek.TUESDAY -> "Thứ Ba"
        DayOfWeek.WEDNESDAY -> "Thứ Tư"
        DayOfWeek.THURSDAY -> "Thứ Năm"
        DayOfWeek.FRIDAY -> "Thứ Sáu"
        DayOfWeek.SATURDAY -> "Thứ Bảy"
        DayOfWeek.SUNDAY -> "Chủ Nhật"
    }

    fun getDayDetails(solarDate: LocalDate): DayDetails = DayDetails(
        solarDate = solarDate,
        weekdayName = getWeekdayVietnamese(solarDate.dayOfWeek),
        holidayName = getHolidayName(solarDate)
    )

    fun getHolidayName(solar: LocalDate): String? = when {
        solar.monthValue == 1 && solar.dayOfMonth == 1 -> "Tết Dương Lịch"
        solar.monthValue == 2 && solar.dayOfMonth == 14 -> "Lễ Tình Nhân (Valentine)"
        solar.monthValue == 3 && solar.dayOfMonth == 8 -> "Quốc tế Phụ nữ"
        solar.monthValue == 4 && solar.dayOfMonth == 30 -> "Giải phóng miền Nam"
        solar.monthValue == 5 && solar.dayOfMonth == 1 -> "Quốc tế Lao động"
        solar.monthValue == 6 && solar.dayOfMonth == 1 -> "Quốc tế Thiếu nhi"
        solar.monthValue == 9 && solar.dayOfMonth == 2 -> "Quốc khánh Việt Nam"
        solar.monthValue == 10 && solar.dayOfMonth == 20 -> "Ngày Phụ nữ Việt Nam"
        solar.monthValue == 11 && solar.dayOfMonth == 20 -> "Ngày Nhà giáo Việt Nam"
        solar.monthValue == 12 && solar.dayOfMonth == 22 -> "Thành lập QĐND Việt Nam"
        solar.monthValue == 12 && solar.dayOfMonth == 25 -> "Lễ Giáng Sinh"
        else -> null
    }

    fun getUpcomingHolidays(fromDate: LocalDate, daysAhead: Int = 60): List<HolidayItem> {
        val result = mutableListOf<HolidayItem>()
        for (offset in 0..daysAhead) {
            val date = fromDate.plusDays(offset.toLong())
            val name = getHolidayName(date)
            if (name != null) {
                result.add(HolidayItem(title = name, solarDate = date))
            }
        }
        return result
    }
}

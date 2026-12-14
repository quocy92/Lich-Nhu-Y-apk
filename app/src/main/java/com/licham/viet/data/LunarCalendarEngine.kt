package com.licham.viet.data

import java.text.Normalizer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
    val monthLength: Int,
    val julianDay: Int
)

data class GioHoangDao(
    val name: String,
    val range: String,
    val hanh: String,
    val startHour: Int,
    val endHour: Int
)

data class DayDetails(
    val solarDate: LocalDate,
    val lunarDate: LunarDate,
    val weekdayName: String,
    val yearCanChi: String,
    val monthCanChi: String,
    val dayCanChi: String,
    val hourCanChi: String,
    val napAm: String,
    val hanh: String,
    val tietKhi: String,
    val truc: String,
    val trucDesc: String,
    val sao: String,
    val saoGood: Boolean,
    val isHoangDao: Boolean,
    val score: Int,
    val scoreLabel: String,
    val tuoiXung: List<String>,
    val gioHoangDao: List<GioHoangDao>,
    val goodFactors: List<String>,
    val badFactors: List<String>,
    val shouldDo: List<String>,
    val shouldAvoid: List<String>,
    val luckyColors: List<String>,
    val luckyNumbers: List<Int>,
    val holidayName: String?
)

data class BatTrachResult(
    val birthYear: Int,
    val isMale: Boolean,
    val lunarYearCanChi: String,
    val napAm: String,
    val cungPhi: String,
    val menhGroup: String,
    val directions: List<DirectionAdvice>
)

data class DirectionAdvice(
    val direction: String,
    val starName: String,
    val isGood: Boolean,
    val meaning: String
)

data class LoBanSegment(
    val name: String,
    val isGood: Boolean,
    val description: String,
    val subSegments: List<String>
)

data class LoBanResult(
    val rulerName: String,
    val lengthCm: Double,
    val segment: LoBanSegment
)

data class HolidayItem(
    val title: String,
    val solarDate: LocalDate,
    val lunarLabel: String,
    val isLunarHoliday: Boolean
)

data class TaskEvaluation(
    val score: Int,
    val matchedTask: String,
    val isRecommended: Boolean,
    val advice: String
)

/**
 * Vietnamese Lunar Calendar & Traditional Astrology Engine.
 * Implements Ho Ngoc Duc's astronomical algorithm (UTC+7) for Solar <-> Lunar conversion.
 */
object LunarCalendarEngine {

    private const val TIME_ZONE = 7.0

    val CAN = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val CHI = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    private val CHI_HOURS = listOf(
        "23-1", "1-3", "3-5", "5-7", "7-9", "9-11",
        "11-13", "13-15", "15-17", "17-19", "19-21", "21-23"
    )
    private val CHI_HANH = listOf(
        "Hành Thủy", "Hành Thổ", "Hành Mộc", "Hành Mộc", "Hành Thổ", "Hành Hỏa",
        "Hành Hỏa", "Hành Thổ", "Hành Kim", "Hành Kim", "Hành Thổ", "Hành Thủy"
    )

    private val TIET_KHI = listOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
        "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
        "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"
    )

    private val TRUC_LIST = listOf(
        "Trực Kiến" to "Tốt cho xuất hành, nhậm chức; kỵ động thổ.",
        "Trực Trừ" to "Tốt cho dọn dẹp, chữa bệnh, giải hạn.",
        "Trực Mãn" to "Tốt cho cầu tài, khai trương, cưới hỏi.",
        "Trực Bình" to "Ngày bình hòa, tốt cho sửa chữa, giao dịch.",
        "Trực Định" to "Tốt cho ký kết, nhập học, kết hôn.",
        "Trực Chấp" to "Tốt cho xây dựng, khởi công; kỵ xuất hành xa.",
        "Trực Phá" to "Chỉ hợp phá dỡ công trình cũ, tránh việc lớn.",
        "Trực Nguy" to "Nên thận trọng, hạn chế khởi sự quan trọng.",
        "Trực Thành" to "Đại cát cho khai trương, cưới hỏi, ký hợp đồng.",
        "Trực Thu" to "Tốt cho thu hoạch, cất giữ, nạp tài.",
        "Trực Khai" to "Cát lợi cho mở cửa hàng, giao dịch, cầu phúc.",
        "Trực Bế" to "Hợp đắp đê, tu sửa nhỏ; tránh khai trương."
    )

    private val SAO_28 = listOf(
        "Giác" to true, "Cang" to false, "Đê" to false, "Phòng" to true,
        "Tâm" to false, "Vĩ" to true, "Cơ" to true, "Đẩu" to true,
        "Ngưu" to false, "Nữ" to false, "Hư" to false, "Nguy" to false,
        "Thất" to true, "Bích" to true, "Khuê" to false, "Lâu" to true,
        "Vị" to true, "Mão" to false, "Tất" to true, "Chủy" to false,
        "Sâm" to true, "Tỉnh" to true, "Quỷ" to false, "Liễu" to false,
        "Tinh" to false, "Trương" to true, "Dực" to false, "Chẩn" to true
    )

    private val NAP_AM_60 = listOf(
        "Hải Trung Kim" to "Kim", "Hải Trung Kim" to "Kim",
        "Lư Trung Hỏa" to "Hỏa", "Lư Trung Hỏa" to "Hỏa",
        "Đại Lâm Mộc" to "Mộc", "Đại Lâm Mộc" to "Mộc",
        "Lộ Bàng Thổ" to "Thổ", "Lộ Bàng Thổ" to "Thổ",
        "Kiếm Phong Kim" to "Kim", "Kiếm Phong Kim" to "Kim",
        "Sơn Đầu Hỏa" to "Hỏa", "Sơn Đầu Hỏa" to "Hỏa",
        "Giản Hạ Thủy" to "Thủy", "Giản Hạ Thủy" to "Thủy",
        "Thành Đầu Thổ" to "Thổ", "Thành Đầu Thổ" to "Thổ",
        "Bạch Lạp Kim" to "Kim", "Bạch Lạp Kim" to "Kim",
        "Dương Liễu Mộc" to "Mộc", "Dương Liễu Mộc" to "Mộc",
        "Tuyền Trung Thủy" to "Thủy", "Tuyền Trung Thủy" to "Thủy",
        "Ốc Thượng Thổ" to "Thổ", "Ốc Thượng Thổ" to "Thổ",
        "Tích Lịch Hỏa" to "Hỏa", "Tích Lịch Hỏa" to "Hỏa",
        "Tùng Bách Mộc" to "Mộc", "Tùng Bách Mộc" to "Mộc",
        "Trường Lưu Thủy" to "Thủy", "Trường Lưu Thủy" to "Thủy",
        "Sa Trung Kim" to "Kim", "Sa Trung Kim" to "Kim",
        "Sơn Hạ Hỏa" to "Hỏa", "Sơn Hạ Hỏa" to "Hỏa",
        "Bình Địa Mộc" to "Mộc", "Bình Địa Mộc" to "Mộc",
        "Bích Thượng Thổ" to "Thổ", "Bích Thượng Thổ" to "Thổ",
        "Kim Bạch Kim" to "Kim", "Kim Bạch Kim" to "Kim",
        "Phú Đăng Hỏa" to "Hỏa", "Phú Đăng Hỏa" to "Hỏa",
        "Thiên Hà Thủy" to "Thủy", "Thiên Hà Thủy" to "Thủy",
        "Đại Trạch Thổ" to "Thổ", "Đại Trạch Thổ" to "Thổ",
        "Thoa Xuyến Kim" to "Kim", "Thoa Xuyến Kim" to "Kim",
        "Tang Đố Mộc" to "Mộc", "Tang Đố Mộc" to "Mộc",
        "Đại Khê Thủy" to "Thủy", "Đại Khê Thủy" to "Thủy",
        "Sa Trung Thổ" to "Thổ", "Sa Trung Thổ" to "Thổ",
        "Thiên Thượng Hỏa" to "Hỏa", "Thiên Thượng Hỏa" to "Hỏa",
        "Thạch Lựu Mộc" to "Mộc", "Thạch Lựu Mộc" to "Mộc",
        "Đại Hải Thủy" to "Thủy", "Đại Hải Thủy" to "Thủy"
    )

    // Hoang Dao day Chi indices (0=Ty..11=Hoi) by lunar month group
    private val HOANG_DAO_DAYS_BY_MONTH = mapOf(
        1 to setOf(0, 1, 4, 5, 7, 10),
        7 to setOf(0, 1, 4, 5, 7, 10),
        2 to setOf(2, 3, 6, 7, 9, 0),
        8 to setOf(2, 3, 6, 7, 9, 0),
        3 to setOf(4, 5, 8, 9, 11, 2),
        9 to setOf(4, 5, 8, 9, 11, 2),
        4 to setOf(6, 7, 10, 11, 1, 4),
        10 to setOf(6, 7, 10, 11, 1, 4),
        5 to setOf(8, 9, 0, 1, 3, 6),
        11 to setOf(8, 9, 0, 1, 3, 6),
        6 to setOf(10, 11, 2, 3, 5, 8),
        12 to setOf(10, 11, 2, 3, 5, 8)
    )

    // Gio Hoang Dao indices by Day Chi (0..11)
    private val GIO_HOANG_DAO_BY_CHI = mapOf(
        0 to listOf(0, 1, 3, 6, 8, 9),
        6 to listOf(0, 1, 3, 6, 8, 9),
        1 to listOf(2, 3, 5, 8, 10, 11),
        7 to listOf(2, 3, 5, 8, 10, 11),
        2 to listOf(0, 1, 4, 5, 7, 10),
        8 to listOf(0, 1, 4, 5, 7, 10),
        3 to listOf(0, 2, 3, 6, 7, 9),
        9 to listOf(0, 2, 3, 6, 7, 9),
        4 to listOf(2, 4, 5, 8, 9, 11),
        10 to listOf(2, 4, 5, 8, 9, 11),
        5 to listOf(1, 4, 6, 7, 10, 11),
        11 to listOf(1, 4, 6, 7, 10, 11)
    )

    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = floor((14 - mm) / 12.0).toInt()
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + floor((153 * m + 2) / 5.0).toInt() + 365 * y +
            floor(y / 4.0).toInt() - floor(y / 100.0).toInt() + floor(y / 400.0).toInt() - 32045
        if (jd < 2299161) {
            jd = dd + floor((153 * m + 2) / 5.0).toInt() + 365 * y + floor(y / 4.0).toInt() - 32083
        }
        return jd
    }

    fun jdToDate(jd: Int): LocalDate {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = floor((4 * a + 3) / 146097.0).toInt()
            c = a - floor((b * 146097) / 4.0).toInt()
        } else {
            b = 0
            c = jd + 32082
        }
        val d = floor((4 * c + 3) / 1461.0).toInt()
        val e = c - floor((1461 * d) / 4.0).toInt()
        val m = floor((5 * e + 2) / 153.0).toInt()
        val day = e - floor((153 * m + 2) / 5.0).toInt() + 1
        val month = m + 3 - 12 * floor(m / 10.0).toInt()
        val year = b * 100 + d - 4800 + floor(m / 10.0).toInt()
        return LocalDate.of(year, month, day)
    }

    private fun getNewMoonDay(k: Int): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 = c1 - 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 = c1 + 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 = c1 - 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 = c1 - 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        val jdNew = jd1 + c1 - deltaT
        return floor(jdNew + 0.5 + TIME_ZONE / 24.0).toInt()
    }

    private fun getSunLongitudeRaw(jdn: Double): Double {
        val t = (jdn - 2451545.5 - TIME_ZONE / 24.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * floor(l / (PI * 2))
        return l
    }

    private fun getSunLongitudeSector(jdn: Int): Int {
        val l = getSunLongitudeRaw(jdn.toDouble())
        return floor(l / PI * 6).toInt()
    }

    private fun getSolarTermIndex(jdn: Int): Int {
        val l = getSunLongitudeRaw(jdn.toDouble())
        return floor(l / PI * 12).toInt().coerceIn(0, 23)
    }

    private fun getLunarMonth11(yy: Int): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k)
        val sunLong = getSunLongitudeSector(nm)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1)
        }
        return nm
    }

    private fun getLeapMonthOffset(a11: Int): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitudeSector(getNewMoonDay(k + i))
        do {
            last = arc
            i++
            arc = getSunLongitudeSector(getNewMoonDay(k + i))
        } while (arc != last && i < 14)
        return i - 1
    }

    fun convertSolar2Lunar(date: LocalDate): LunarDate {
        val dayNumber = jdFromDate(date.dayOfMonth, date.monthValue, date.year)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1)
        var nextMonthStart = getNewMoonDay(k + 2)
        if (monthStart > dayNumber) {
            nextMonthStart = monthStart
            monthStart = getNewMoonDay(k)
        }
        val monthLength = (nextMonthStart - monthStart).coerceIn(29, 30)

        var a11 = getLunarMonth11(date.year)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = date.year
            a11 = getLunarMonth11(date.year - 1)
        } else {
            lunarYear = date.year + 1
            b11 = getLunarMonth11(date.year + 1)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12
        if (lunarMonth >= 11 && diff < 4) lunarYear -= 1

        return LunarDate(
            day = lunarDay,
            month = lunarMonth,
            year = lunarYear,
            isLeap = lunarLeap,
            monthLength = monthLength,
            julianDay = dayNumber
        )
    }

    fun convertLunar2Solar(lunarDay: Int, lunarMonth: Int, lunarYear: Int, isLeap: Boolean = false): LocalDate {
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1)
            b11 = getLunarMonth11(lunarYear)
        } else {
            a11 = getLunarMonth11(lunarYear)
            b11 = getLunarMonth11(lunarYear + 1)
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        var off = lunarMonth - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (isLeap && lunarMonth != leapMonth) return LocalDate.of(lunarYear, lunarMonth.coerceIn(1, 12), lunarDay.coerceIn(1, 28))
            if (isLeap || off >= leapOff) off += 1
        }
        val monthStart = getNewMoonDay(k + off)
        return jdToDate(monthStart + lunarDay - 1)
    }

    fun getYearCanChi(lunarYear: Int): String {
        val canIdx = ((lunarYear + 6) % 10 + 10) % 10
        val chiIdx = ((lunarYear + 8) % 12 + 12) % 12
        return "${CAN[canIdx]} ${CHI[chiIdx]}"
    }

    fun getMonthCanChi(lunarYear: Int, lunarMonth: Int): String {
        val canIdx = ((lunarYear * 12 + lunarMonth + 3) % 10 + 10) % 10
        val chiIdx = ((lunarMonth + 1) % 12 + 12) % 12
        return "${CAN[canIdx]} ${CHI[chiIdx]}"
    }

    fun getDayCanChiIndices(julianDay: Int): Pair<Int, Int> {
        val canIdx = ((julianDay + 9) % 10 + 10) % 10
        val chiIdx = ((julianDay + 1) % 12 + 12) % 12
        return canIdx to chiIdx
    }

    fun getDayCanChi(julianDay: Int): String {
        val (canIdx, chiIdx) = getDayCanChiIndices(julianDay)
        return "${CAN[canIdx]} ${CHI[chiIdx]}"
    }

    fun getHourCanChi(julianDay: Int, time: LocalTime = LocalTime.now()): String {
        val (dayCanIdx, _) = getDayCanChiIndices(julianDay)
        val hour = time.hour
        val hourChiIdx = ((hour + 1) / 2) % 12
        val tyCanIdx = (dayCanIdx % 5) * 2
        val hourCanIdx = (tyCanIdx + hourChiIdx) % 10
        return "${CAN[hourCanIdx]} ${CHI[hourChiIdx]}"
    }

    fun getNapAm(canIdx: Int, chiIdx: Int): Pair<String, String> {
        // Solve sexagenary cycle index 0..59 from (canIdx % 10, chiIdx % 12)
        var idx = 0
        for (i in 0 until 60) {
            if (i % 10 == canIdx && i % 12 == chiIdx) {
                idx = i
                break
            }
        }
        return NAP_AM_60[idx]
    }

    fun getYearNapAm(lunarYear: Int): Pair<String, String> {
        val canIdx = ((lunarYear + 6) % 10 + 10) % 10
        val chiIdx = ((lunarYear + 8) % 12 + 12) % 12
        return getNapAm(canIdx, chiIdx)
    }

    fun getWeekdayVietnamese(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "Thứ Hai"
        DayOfWeek.TUESDAY -> "Thứ Ba"
        DayOfWeek.WEDNESDAY -> "Thứ Tư"
        DayOfWeek.THURSDAY -> "Thứ Năm"
        DayOfWeek.FRIDAY -> "Thứ Sáu"
        DayOfWeek.SATURDAY -> "Thứ Bảy"
        DayOfWeek.SUNDAY -> "Chủ Nhật"
    }

    fun getDayDetails(solarDate: LocalDate, time: LocalTime = LocalTime.now()): DayDetails {
        val lunar = convertSolar2Lunar(solarDate)
        val (dayCanIdx, dayChiIdx) = getDayCanChiIndices(lunar.julianDay)
        val (napAm, hanh) = getNapAm(dayCanIdx, dayChiIdx)

        val monthChiIdx = (lunar.month + 1) % 12
        val trucIdx = ((dayChiIdx - monthChiIdx) % 12 + 12) % 12
        val (trucName, trucDesc) = TRUC_LIST[trucIdx]

        // 28 Sao cycle
        val saoIdx = ((lunar.julianDay + 11) % 28 + 28) % 28
        val (saoName, saoGood) = SAO_28[saoIdx]

        val isHoangDao = HOANG_DAO_DAYS_BY_MONTH[lunar.month]?.contains(dayChiIdx) == true
        val tietKhi = TIET_KHI[getSolarTermIndex(lunar.julianDay)]

        // Gio Hoang Dao
        val tyCanIdx = (dayCanIdx % 5) * 2
        val gioIndices = GIO_HOANG_DAO_BY_CHI[dayChiIdx] ?: listOf(0, 1, 3, 6, 8, 9)
        val gioHoangDao = gioIndices.map { hIdx ->
            val hCan = CAN[(tyCanIdx + hIdx) % 10]
            val hChi = CHI[hIdx]
            val startH = if (hIdx == 0) 23 else hIdx * 2 - 1
            val endH = if (hIdx == 0) 1 else hIdx * 2 + 1
            GioHoangDao(
                name = "$hCan $hChi",
                range = "${CHI_HOURS[hIdx]}h",
                hanh = CHI_HANH[hIdx],
                startHour = startH,
                endHour = endH
            )
        }

        // Tuoi Xung (direct opposite + neighboring clash)
        val oppChi = (dayChiIdx + 6) % 12
        val oppCan1 = (dayCanIdx + 4) % 10
        val oppCan2 = (dayCanIdx + 6) % 10
        val tuoiXung = listOf(
            "${CAN[oppCan1]} ${CHI[oppChi]}",
            "${CAN[oppCan2]} ${CHI[oppChi]}",
            "${CAN[(dayCanIdx + 2) % 10]} ${CHI[(dayChiIdx + 3) % 12]}"
        )

        // Score calculation
        var score = 50
        if (isHoangDao) score += 20 else score -= 8
        if (saoGood) score += 14 else score -= 8
        if (trucIdx in setOf(2, 4, 8, 10)) score += 12 else if (trucIdx in setOf(6, 7)) score -= 12
        if (lunar.day == 1 || lunar.day == 15) score += 4
        score = score.coerceIn(22, 96)

        val scoreLabel = when {
            score >= 80 -> "Rất tốt (Đại cát)"
            score >= 65 -> "Tốt"
            score >= 45 -> "Trung bình"
            else -> "Kém (Nên thận trọng)"
        }

        val goodFactors = buildList {
            if (isHoangDao) add("Ngày Hoàng Đạo: thuận lợi cho các việc quan trọng, hanh thông.")
            add("$trucName: $trucDesc")
            if (saoGood) add("Sao $saoName (Cát tinh): mang lại sinh khí, quý nhân phù trợ.")
            add("Ngũ hành $napAm ($hanh): ổn định trường khí trong ngày.")
        }

        val badFactors = buildList {
            if (!isHoangDao) add("Ngày Hắc Đạo: hạn chế khởi sự lớn nếu chưa chọn giờ tốt.")
            if (!saoGood) add("Sao $saoName: cần tránh tranh chấp, ký kết vội vàng.")
            if (trucIdx in setOf(6, 7, 11)) add("$trucName: không thuận cho động thổ hay khai trương lớn.")
            add("Tuổi xung trong ngày: ${tuoiXung.joinToString(", ")} nên cẩn trọng di chuyển.")
        }

        val shouldDo = when {
            score >= 65 -> listOf("Khai trương, mở hàng, ký kết hợp đồng", "Cầu phúc, lễ bái, họp mặt gia đình", "Xuất hành hướng tài lộc vào giờ Hoàng Đạo")
            score >= 45 -> listOf("Giải quyết công việc thường nhật, dọn dẹp", "Lập kế hoạch, học tập, giao lưu bạn bè", "Chọn giờ Hoàng Đạo nếu cần giao dịch")
            else -> listOf("Nghỉ ngơi, tĩnh tâm, làm việc nhẹ nhàng", "Dọn dẹp nhà cửa, tu sửa nhỏ", "Hoàn thành công việc còn dang dở")
        }

        val shouldAvoid = when {
            score >= 65 -> listOf("Tranh cãi nóng vội trong gia đình", "Thức quá khuya hoặc quyết định thiếu kiểm tra")
            else -> listOf("Khởi công động thổ, khai trương lớn", "Cưới hỏi, ký kết hợp đồng giá trị cao", "Vay mượn tiền bạc hoặc tranh chấp pháp lý")
        }

        val luckyColors = when (hanh) {
            "Kim" -> listOf("Trắng", "Vàng kim", "Xám bạc")
            "Mộc" -> listOf("Xanh lá", "Xanh ngọc", "Đen")
            "Thủy" -> listOf("Xanh dương", "Đen", "Trắng")
            "Hỏa" -> listOf("Đỏ", "Cam", "Xanh lá")
            else -> listOf("Vàng đất", "Nâu", "Đỏ")
        }

        val luckyNumbers = listOf(
            ((dayCanIdx + 1) % 9) + 1,
            ((dayChiIdx + 3) % 9) + 1,
            ((lunar.day + lunar.month) % 9) + 1
        ).distinct()

        return DayDetails(
            solarDate = solarDate,
            lunarDate = lunar,
            weekdayName = getWeekdayVietnamese(solarDate.dayOfWeek),
            yearCanChi = getYearCanChi(lunar.year),
            monthCanChi = getMonthCanChi(lunar.year, lunar.month),
            dayCanChi = getDayCanChi(lunar.julianDay),
            hourCanChi = getHourCanChi(lunar.julianDay, time),
            napAm = napAm,
            hanh = hanh,
            tietKhi = tietKhi,
            truc = trucName,
            trucDesc = trucDesc,
            sao = saoName,
            saoGood = saoGood,
            isHoangDao = isHoangDao,
            score = score,
            scoreLabel = scoreLabel,
            tuoiXung = tuoiXung,
            gioHoangDao = gioHoangDao,
            goodFactors = goodFactors,
            badFactors = badFactors,
            shouldDo = shouldDo,
            shouldAvoid = shouldAvoid,
            luckyColors = luckyColors,
            luckyNumbers = luckyNumbers,
            holidayName = getHolidayName(solarDate, lunar)
        )
    }

    fun getHolidayName(solar: LocalDate, lunar: LunarDate): String? {
        return when {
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
            lunar.month == 1 && lunar.day == 1 -> "Mùng 1 Tết Nguyên Đán"
            lunar.month == 1 && lunar.day == 15 -> "Rằm tháng Giêng (Tết Nguyên Tiêu)"
            lunar.month == 3 && lunar.day == 10 -> "Giỗ Tổ Hùng Vương"
            lunar.month == 4 && lunar.day == 15 -> "Lễ Phật Đản"
            lunar.month == 5 && lunar.day == 5 -> "Tết Đoan Ngọ"
            lunar.month == 7 && lunar.day == 15 -> "Lễ Vu Lan"
            lunar.month == 8 && lunar.day == 15 -> "Tết Trung Thu"
            lunar.month == 12 && lunar.day == 23 -> "Ông Công Ông Táo"
            lunar.day == 1 -> "Mùng 1 tháng ${lunar.month} Âm lịch"
            lunar.day == 15 -> "Rằm tháng ${lunar.month} Âm lịch"
            else -> null
        }
    }

    fun getUpcomingHolidays(fromDate: LocalDate, daysAhead: Int = 60): List<HolidayItem> {
        val result = mutableListOf<HolidayItem>()
        for (offset in 0..daysAhead) {
            val date = fromDate.plusDays(offset.toLong())
            val lunar = convertSolar2Lunar(date)
            val name = getHolidayName(date, lunar)
            if (name != null) {
                val isLunar = lunar.day == 1 || lunar.day == 15 ||
                    (lunar.month == 3 && lunar.day == 10) ||
                    (lunar.month == 5 && lunar.day == 5) ||
                    (lunar.month == 12 && lunar.day == 23)
                result.add(
                    HolidayItem(
                        title = name,
                        solarDate = date,
                        lunarLabel = "${lunar.day}-${lunar.month} âm lịch",
                        isLunarHoliday = isLunar
                    )
                )
            }
        }
        return result
    }

    fun calculateBatTrach(birthYear: Int, isMale: Boolean): BatTrachResult {
        val sum = birthYear.toString().map { it.digitToInt() }.sum()
        var rem = sum % 9
        if (rem == 0) rem = 9
        var quai = if (isMale) (11 - rem) % 9 else (4 + rem) % 9
        if (quai == 0) quai = 9
        if (quai == 5) quai = if (isMale) 2 else 8

        val cungMap = mapOf(
            1 to ("Khảm" to "Đông Tứ Mệnh"),
            2 to ("Khôn" to "Tây Tứ Mệnh"),
            3 to ("Chấn" to "Đông Tứ Mệnh"),
            4 to ("Tốn" to "Đông Tứ Mệnh"),
            6 to ("Càn" to "Tây Tứ Mệnh"),
            7 to ("Đoài" to "Tây Tứ Mệnh"),
            8 to ("Cấn" to "Tây Tứ Mệnh"),
            9 to ("Ly" to "Đông Tứ Mệnh")
        )
        val (cungName, group) = cungMap[quai] ?: ("Cấn" to "Tây Tứ Mệnh")
        val (napAm, _) = getYearNapAm(birthYear)

        val goodDirectionsByQuai = mapOf(
            1 to mapOf("Đông Nam" to "Sinh Khí", "Đông" to "Thiên Y", "Nam" to "Diên Niên", "Bắc" to "Phục Vị"),
            3 to mapOf("Nam" to "Sinh Khí", "Bắc" to "Thiên Y", "Đông Nam" to "Diên Niên", "Đông" to "Phục Vị"),
            4 to mapOf("Bắc" to "Sinh Khí", "Nam" to "Thiên Y", "Đông" to "Diên Niên", "Đông Nam" to "Phục Vị"),
            9 to mapOf("Đông" to "Sinh Khí", "Đông Nam" to "Thiên Y", "Bắc" to "Diên Niên", "Nam" to "Phục Vị"),
            2 to mapOf("Đông Bắc" to "Sinh Khí", "Tây" to "Thiên Y", "Tây Bắc" to "Diên Niên", "Tây Nam" to "Phục Vị"),
            6 to mapOf("Tây" to "Sinh Khí", "Đông Bắc" to "Thiên Y", "Tây Nam" to "Diên Niên", "Tây Bắc" to "Phục Vị"),
            7 to mapOf("Tây Bắc" to "Sinh Khí", "Tây Nam" to "Thiên Y", "Đông Bắc" to "Diên Niên", "Tây" to "Phục Vị"),
            8 to mapOf("Tây Nam" to "Sinh Khí", "Tây Bắc" to "Thiên Y", "Tây" to "Diên Niên", "Đông Bắc" to "Phục Vị")
        )

        val allDirs = listOf("Bắc", "Đông Bắc", "Đông", "Đông Nam", "Nam", "Tây Nam", "Tây", "Tây Bắc")
        val goodMap = goodDirectionsByQuai[quai].orEmpty()
        val directions = allDirs.map { dir ->
            val goodStar = goodMap[dir]
            if (goodStar != null) {
                val meaning = when (goodStar) {
                    "Sinh Khí" -> "Thu hút tài lộc, thăng tiến danh vọng."
                    "Thiên Y" -> "Tốt cho sức khỏe, bình an, trường thọ."
                    "Diên Niên" -> "Củng cố hòa khí gia đình và các mối quan hệ."
                    else -> "Ổn định tinh thần, phù hợp bàn làm việc, phòng ngủ."
                }
                DirectionAdvice(dir, goodStar, true, meaning)
            } else {
                DirectionAdvice(dir, "Hướng Xấu", false, "Hạn chế đặt hướng chính, nên hóa giải bằng bố trí nội thất.")
            }
        }

        return BatTrachResult(
            birthYear = birthYear,
            isMale = isMale,
            lunarYearCanChi = getYearCanChi(birthYear),
            napAm = napAm,
            cungPhi = "$cungName - $group",
            menhGroup = group,
            directions = directions
        )
    }

    fun calculateWesternZodiac(day: Int, month: Int): String = when {
        (month == 3 && day >= 21) || (month == 4 && day <= 19) -> "Bạch Dương"
        (month == 4 && day >= 20) || (month == 5 && day <= 20) -> "Kim Ngưu"
        (month == 5 && day >= 21) || (month == 6 && day <= 21) -> "Song Tử"
        (month == 6 && day >= 22) || (month == 7 && day <= 22) -> "Cự Giải"
        (month == 7 && day >= 23) || (month == 8 && day <= 22) -> "Sư Tử"
        (month == 8 && day >= 23) || (month == 9 && day <= 22) -> "Xử Nữ"
        (month == 9 && day >= 23) || (month == 10 && day <= 23) -> "Thiên Bình"
        (month == 10 && day >= 24) || (month == 11 && day <= 22) -> "Bọ Cạp"
        (month == 11 && day >= 23) || (month == 12 && day <= 21) -> "Nhân Mã"
        (month == 12 && day >= 22) || (month == 1 && day <= 19) -> "Ma Kết"
        (month == 1 && day >= 20) || (month == 2 && day <= 18) -> "Bảo Bình"
        else -> "Song Ngư"
    }

    fun getZodiacHoroscope(sign: String, date: LocalDate): String {
        val seed = abs((sign.hashCode() + date.dayOfYear * 31)) % 4
        return when (seed) {
            0 -> "Trong hành trình hôm nay của $sign, sự nhẹ nhàng đang dần thay thế áp lực. Công việc có tín hiệu tích cực nếu bạn chủ động trao đổi."
            1 -> "$sign đón nguồn năng lượng hài hòa về tài chính và quan hệ. Hãy ưu tiên hoàn thành việc quan trọng vào buổi sáng."
            2 -> "Ngày thích hợp để $sign sắp xếp lại kế hoạch dài hạn, dành thời gian lắng nghe người thân và giữ nhịp sinh hoạt điều độ."
            else -> "Vận khí của $sign khá ổn định. Một lời khuyên từ bạn bè hoặc đồng nghiệp có thể mở ra hướng đi mới."
        }
    }

    fun calculateLoBan(rulerType: Int, lengthCm: Double): LoBanResult {
        return when (rulerType) {
            0 -> {
                // 52.2cm Thong Thuy (8 cung)
                val segments = listOf(
                    LoBanSegment("Quý Nhân", true, "Gặp quý nhân phù trợ, làm ăn phát đạt.", listOf("Quyền lộc", "Trung tín", "Tác quan", "Phát đạt", "Thông minh")),
                    LoBanSegment("Hiểm Họa", false, "Dễ gặp hao tài, thị phi, bệnh tật.", listOf("Án thành", "Hỗn nhân", "Thất hiếu", "Tai họa", "Trường bệnh")),
                    LoBanSegment("Thiên Tai", false, "Bất lợi sức khỏe, tai ương bất ngờ.", listOf("Hoàn tử", "Quan tài", "Thân tàn", "Thất tài", "Hệ quả")),
                    LoBanSegment("Thiên Tài", true, "May mắn tài lộc, con cháu hiếu thảo.", listOf("Thi thư", "Văn học", "Thanh quý", "Tác lộc", "Thiên lộc")),
                    LoBanSegment("Nhân Lộc", true, "Gia đạo yên ấm, sự nghiệp thăng tiến.", listOf("Trí tồn", "Phú quý", "Tiến bảo", "Thập thiện", "Văn chương")),
                    LoBanSegment("Cô Độc", false, "Dễ cô đơn, chia ly, hao tổn.", listOf("Bạc nghịch", "Vô vọng", "Ly tán", "Tửu dâm", "Dâm dật")),
                    LoBanSegment("Thiên Tặc", false, "Đề phòng trộm cắp, kiện tụng.", listOf("Phong bệnh", "Chiêu ôn", "Ôn tài", "Ngục tù", "Quang tài")),
                    LoBanSegment("Tể Tướng", true, "Đại cát, hanh thông mọi mặt.", listOf("Đại tài", "Thi thơ", "Hoạnh tài", "Hiếu tử", "Quý nhân"))
                )
                val cycle = ((lengthCm % 52.2) + 52.2) % 52.2
                val idx = floor(cycle / (52.2 / 8.0)).toInt().coerceIn(0, 7)
                LoBanResult("Thước 52.2 cm (Thông thủy)", lengthCm, segments[idx])
            }
            1 -> {
                // 42.9cm Duong Trach (8 cung)
                val segments = listOf(
                    LoBanSegment("Tài", true, "Tiền bạc dồi dào, vượng tài.", listOf("Tài đức", "Bảo khố", "Lục hợp", "Nghênh phúc")),
                    LoBanSegment("Bệnh", false, "Chú ý sức khỏe và hao tổn.", listOf("Thoái tài", "Công sự", "Lao chấp", "Cô quả")),
                    LoBanSegment("Ly", false, "Dễ xa cách, bất hòa.", listOf("Trưởng khố", "Kiếp tài", "Quan quỷ", "Thất thoát")),
                    LoBanSegment("Nghĩa", true, "Gia đình thuận hòa, thêm người thêm của.", listOf("Thêm đinh", "Ích lợi", "Quý tử", "Đại cát")),
                    LoBanSegment("Quan", true, "Thuận đường công danh, quyền chức.", listOf("Thuận khoa", "Hoạnh tài", "Tiến ích", "Phú quý")),
                    LoBanSegment("Kiếp", false, "Gặp trở ngại, mất mát.", listOf("Tử biệt", "Thoái khẩu", "Ly hương", "Tài thất")),
                    LoBanSegment("Hại", false, "Bất lợi khẩu thiệt, tai nạn.", listOf("Tai chí", "Tử tuyệt", "Bệnh lâm", "Khẩu thiệt")),
                    LoBanSegment("Bản", true, "Vững vàng căn bản, hưng thịnh.", listOf("Tài chí", "Đăng khoa", "Tiến bảo", "Hưng vượng"))
                )
                val cycle = ((lengthCm % 42.9) + 42.9) % 42.9
                val idx = floor(cycle / (42.9 / 8.0)).toInt().coerceIn(0, 7)
                LoBanResult("Thước 42.9 cm (Dương trạch)", lengthCm, segments[idx])
            }
            else -> {
                // 38.8cm Am Phan (10 cung)
                val segments = listOf(
                    LoBanSegment("Đinh", true, "Phúc lộc, có con cháu nối dõi.", listOf("Phúc tinh", "Đỗ đạt", "Tài vượng", "Đăng khoa")),
                    LoBanSegment("Hại", false, "Khẩu thiệt, bệnh tật.", listOf("Khẩu thiệt", "Lâm bệnh", "Tử tuyệt", "Tai chí")),
                    LoBanSegment("Vượng", true, "Thêm phúc thêm lộc, hưng thịnh.", listOf("Thiên đức", "Hỷ sự", "Tiến bảo", "Nạp phúc")),
                    LoBanSegment("Khổ", false, "Vất vả, kiện tụng.", listOf("Thất thoát", "Quan quỷ", "Kiếp tài", "Vô tự")),
                    LoBanSegment("Nghĩa", true, "Cát lành, hòa thuận.", listOf("Đại cát", "Tài vượng", "Ích lợi", "Thiên khố")),
                    LoBanSegment("Quan", true, "Đỗ đạt, thăng tiến.", listOf("Phú quý", "Tiến bảo", "Hoạnh tài", "Thuận khoa")),
                    LoBanSegment("Tử", false, "Ly hương, suy giảm.", listOf("Ly hương", "Tử biệt", "Thoái đinh", "Thất tài")),
                    LoBanSegment("Hưng", true, "Hưng vượng, quý tử.", listOf("Đăng khoa", "Quý tử", "Thêm đinh", "Hưng vượng")),
                    LoBanSegment("Thất", false, "Cô quả, hao tài.", listOf("Cô quả", "Lao chấp", "Công sự", "Thoái tài")),
                    LoBanSegment("Tài", true, "Nghênh phúc, bảo khố.", listOf("Nghênh phúc", "Lục hợp", "Tiến bảo", "Tài đức"))
                )
                val cycle = ((lengthCm % 38.8) + 38.8) % 38.8
                val idx = floor(cycle / (38.8 / 10.0)).toInt().coerceIn(0, 9)
                LoBanResult("Thước 38.8 cm (Âm phần)", lengthCm, segments[idx])
            }
        }
    }

    fun calculateLifePathNumber(date: LocalDate): Pair<Int, String> {
        var sum = (date.dayOfMonth.toString() + date.monthValue.toString() + date.year.toString())
            .map { it.digitToInt() }.sum()
        while (sum > 9 && sum != 11 && sum != 22 && sum != 33) {
            sum = sum.toString().map { it.digitToInt() }.sum()
        }
        val desc = when (sum) {
            1 -> "Số 1 - Người tiên phong: độc lập, quyết đoán, có tố chất lãnh đạo."
            2 -> "Số 2 - Người hòa giải: tinh tế, thấu cảm, giỏi hợp tác."
            3 -> "Số 3 - Người truyền cảm hứng: sáng tạo, hoạt ngôn, lạc quan."
            4 -> "Số 4 - Người kiến tạo: kỷ luật, thực tế, đáng tin cậy."
            5 -> "Số 5 - Người tự do: linh hoạt, thích khám phá và đổi mới."
            6 -> "Số 6 - Người chăm sóc: trách nhiệm, ấm áp, hướng về gia đình."
            7 -> "Số 7 - Người chiêm nghiệm: sâu sắc, ham học hỏi, trực giác mạnh."
            8 -> "Số 8 - Người điều hành: bản lĩnh tài chính, mục tiêu rõ ràng."
            9 -> "Số 9 - Người nhân ái: bao dung, lý tưởng lớn, giàu lòng trắc ẩn."
            11 -> "Số Master 11 - Trực giác tinh anh, truyền cảm hứng mạnh mẽ."
            22 -> "Số Master 22 - Kiến trúc sư đại tài, biến ý tưởng lớn thành hiện thực."
            else -> "Số Master 33 - Tinh thần phụng sự và lan tỏa yêu thương."
        }
        return sum to desc
    }

    fun checkCompatibility(year1: Int, year2: Int): Pair<Int, String> {
        val chi1 = ((year1 + 8) % 12 + 12) % 12
        val chi2 = ((year2 + 8) % 12 + 12) % 12
        val (nap1, hanh1) = getYearNapAm(year1)
        val (nap2, hanh2) = getYearNapAm(year2)

        val diff = abs(chi1 - chi2)
        val chiScore = when {
            diff == 4 || diff == 8 -> 28 to "Tam Hợp (rất thuận lợi đồng hành)"
            diff == 6 -> -15 to "Lục Xung (cần nhường nhịn, lắng nghe)"
            diff == 3 || diff == 9 -> -10 to "Tứ Hành Xung nhẹ"
            else -> 15 to "Địa chi bình hòa"
        }

        val sinhPairs = setOf("Kim" to "Thủy", "Thủy" to "Mộc", "Mộc" to "Hỏa", "Hỏa" to "Thổ", "Thổ" to "Kim")
        val hanhScore = when {
            hanh1 == hanh2 -> 18 to "Bình hòa đồng hành ($hanh1)"
            (hanh1 to hanh2) in sinhPairs || (hanh2 to hanh1) in sinhPairs -> 25 to "Ngũ hành Tương Sinh ($hanh1 & $hanh2)"
            else -> 6 to "Ngũ hành cần cân bằng ($hanh1 & $hanh2)"
        }

        val total = (52 + chiScore.first + hanhScore.first).coerceIn(25, 98)
        val summary = "Tuổi ${getYearCanChi(year1)} ($nap1) & ${getYearCanChi(year2)} ($nap2): ${chiScore.second}; ${hanhScore.second}."
        return total to summary
    }

    private fun normalizeVi(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase().trim(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace('đ', 'd')
    }

    fun evaluateDayForTask(details: DayDetails, rawQuery: String): TaskEvaluation {
        val q = normalizeVi(rawQuery)
        if (q.isBlank() || q == "tat ca") {
            return TaskEvaluation(
                score = details.score,
                matchedTask = "Tổng quan ngày",
                isRecommended = details.isHoangDao || details.score >= 60,
                advice = if (details.isHoangDao) "Ngày Hoàng Đạo, thuận lợi cho đa số công việc." else details.trucDesc
            )
        }

        val lDay = details.lunarDate.day
        val isTamNuong = lDay in setOf(3, 7, 13, 18, 22, 27)
        val isNguyetKy = lDay in setOf(5, 14, 23)
        var taskScore = details.score
        val taskLabel: String
        val advice: String

        when {
            q.contains("cuoi") || q.contains("ket hon") || q.contains("dam ngo") || q.contains("an hoi") -> {
                taskLabel = "Cưới hỏi / Hỷ sự"
                if (details.truc in listOf("Trực Thành", "Trực Định", "Trực Mãn", "Trực Khai")) taskScore += 14
                if (details.truc in listOf("Trực Phá", "Trực Nguy", "Trực Bế")) taskScore -= 18
                if (isTamNuong || isNguyetKy) taskScore -= 20
                advice = if (taskScore >= 65) "Cát lợi cho hỷ sự, nạp tài, ăn hỏi (${details.truc})." else "Nên chọn ngày Hoàng Đạo tránh Tam Nương / Nguyệt Kỵ."
            }
            q.contains("dong tho") || q.contains("xay") || q.contains("sua nha") || q.contains("nhap trach") || q.contains("don nha") -> {
                taskLabel = if (q.contains("nhap trach") || q.contains("don")) "Nhập trạch / Về nhà mới" else "Động thổ / Xây dựng"
                if (details.truc in listOf("Trực Chấp", "Trực Thành", "Trực Khai", "Trực Định")) taskScore += 14
                if (details.truc in listOf("Trực Kiến", "Trực Phá")) taskScore -= 16
                if (isNguyetKy) taskScore -= 15
                advice = if (taskScore >= 65) "Thuận khí trạch cát, thích hợp khởi sự nhà cửa (${details.truc})." else "Tránh khởi công lớn hoặc cần xem thêm giờ Hoàng Đạo."
            }
            q.contains("khai truong") || q.contains("mo hang") || q.contains("kinh doanh") || q.contains("ky hop dong") || q.contains("giao dich") -> {
                taskLabel = if (q.contains("hop dong")) "Ký kết hợp đồng" else "Khai trương / Kinh doanh"
                if (details.truc in listOf("Trực Thành", "Trực Khai", "Trực Mãn", "Trực Thu")) taskScore += 16
                if (details.saoGood) taskScore += 8
                if (details.truc == "Trực Phá" || details.truc == "Trực Bế") taskScore -= 18
                advice = if (taskScore >= 65) "Tài khí vượng, thuận lợi mở hàng, ký kết (${details.truc}, Sao ${details.sao})." else "Cẩn trọng điều khoản, nên chọn giờ Hoàng Đạo."
            }
            q.contains("mua xe") || q.contains("mua nha") || q.contains("mua dat") || q.contains("nhan xe") -> {
                taskLabel = "Mua tài sản / Xe / Nhà"
                if (details.truc in listOf("Trực Thành", "Trực Mãn", "Trực Thu", "Trực Khai")) taskScore += 14
                if (details.isHoangDao) taskScore += 8
                if (isTamNuong) taskScore -= 16
                advice = if (taskScore >= 65) "Tốt cho giao nhận tài sản lớn, cầu bình an (${details.truc})." else "Nên tránh ngày xấu hoặc chọn khung giờ Hoàng Đạo."
            }
            q.contains("xuat hanh") || q.contains("du lich") || q.contains("di xa") -> {
                taskLabel = "Xuất hành / Đi xa"
                if (details.truc in listOf("Trực Kiến", "Trực Khai", "Trực Thành")) taskScore += 14
                if (isNguyetKy) taskScore -= 16
                advice = if (taskScore >= 65) "Thượng lộ bình an, dễ gặp quý nhân (${details.gioHoangDao.first().range})." else "Chú ý giờ xuất hành tốt để hanh thông."
            }
            q.contains("cat toc") || q.contains("don dep") || q.contains("kham benh") || q.contains("chua benh") -> {
                taskLabel = if (q.contains("cat toc")) "Cắt tóc / Làm đẹp" else "Chữa bệnh / Dọn dẹp"
                if (details.truc in listOf("Trực Trừ", "Trực Khai", "Trực Bình")) taskScore += 15
                if (lDay == 1 || lDay == 15) taskScore -= 15
                advice = if (lDay == 1 || lDay == 15) "Theo quan niệm dân gian nên tránh cắt tóc ngày Mùng 1 và Rằm." else "Khá thuận lợi (${details.truc})."
            }
            q.contains("thi") || q.contains("phong van") || q.contains("xin viec") || q.contains("nhan viec") -> {
                taskLabel = "Thi cử / Phỏng vấn / Nhận việc"
                if (details.truc in listOf("Trực Định", "Trực Thành", "Trực Khai")) taskScore += 15
                if (details.saoGood) taskScore += 8
                advice = if (taskScore >= 65) "Minh mẫn, tự tin, dễ đạt kết quả cao (${details.truc})." else "Chuẩn bị kỹ và chọn giờ đẹp để tự tin hơn."
            }
            else -> {
                taskLabel = rawQuery.trim().replaceFirstChar { it.uppercase() }
                if (details.isHoangDao) taskScore += 6
                advice = if (taskScore >= 65) "Ngày tốt cho \"$taskLabel\" (${details.truc}, Sao ${details.sao})." else "Ngày trung bình cho \"$taskLabel\", nên chọn giờ Hoàng Đạo."
            }
        }

        val finalScore = taskScore.coerceIn(20, 98)
        return TaskEvaluation(
            score = finalScore,
            matchedTask = taskLabel,
            isRecommended = finalScore >= 62,
            advice = advice
        )
    }
}

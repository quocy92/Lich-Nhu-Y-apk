package com.licham.viet

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

data class LunarDate(val day: Int, val month: Int, val year: Int, val leap: Boolean) {
    val text get() = "$day/$month${if (leap) " nhuận" else ""}"
}

/** Âm lịch Việt Nam, múi giờ UTC+7 (thuật toán Hồ Ngọc Đức). */
object LunarCalendar {
    val zone: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")
    fun today(): LocalDate = LocalDate.now(zone)

    private val CAN = "Giáp Ất Bính Đinh Mậu Kỷ Canh Tân Nhâm Quý".split(" ")
    private val CHI = "Tý Sửu Dần Mão Thìn Tỵ Ngọ Mùi Thân Dậu Tuất Hợi".split(" ")
    private val TERMS = ("Xuân phân,Thanh minh,Cốc vũ,Lập hạ,Tiểu mãn,Mang chủng,Hạ chí,Tiểu thử," +
        "Đại thử,Lập thu,Xử thử,Bạch lộ,Thu phân,Hàn lộ,Sương giáng,Lập đông,Tiểu tuyết,Đại tuyết," +
        "Đông chí,Tiểu hàn,Đại hàn,Lập xuân,Vũ thủy,Kinh trập").split(",")
    private val HOANG_DAO = listOf("110100101100", "001101001011", "110011010010",
        "101100110100", "001011001101", "010010110011")

    private fun jdn(d: LocalDate) = (d.toEpochDay() + 2440588).toInt()
    private fun rad(x: Double) = x * PI / 180

    /** Ngày Julius (địa phương) của điểm Sóc thứ k. */
    private fun newMoon(k: Int): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3 +
            0.00033 * sin(rad(166.56 + 132.87 * t - 0.009173 * t2))
        val m = rad(359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3)
        val mp = rad(306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3)
        val f = rad(21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3)
        val c = (0.1734 - 0.000393 * t) * sin(m) + 0.0021 * sin(2 * m) - 0.4068 * sin(mp) +
            0.0161 * sin(2 * mp) - 0.0004 * sin(3 * mp) + 0.0104 * sin(2 * f) - 0.0051 * sin(m + mp) -
            0.0074 * sin(m - mp) + 0.0004 * sin(2 * f + m) - 0.0004 * sin(2 * f - m) -
            0.0006 * sin(2 * f + mp) + 0.0010 * sin(2 * f - mp) + 0.0005 * sin(2 * mp + m)
        val dt = if (t < -11) 0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        else -0.000278 + 0.000265 * t + 0.000262 * t2
        return floor(jd1 + c - dt + 0.5 + 7.0 / 24).toInt()
    }

    /** Kinh độ Mặt Trời (độ) lúc 0h địa phương của ngày jd. */
    private fun sunLongitude(jd: Int): Double {
        val t = (jd - 0.5 - 7.0 / 24 - 2451545.0) / 36525
        val t2 = t * t
        val m = rad(357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2)
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        val dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2 * m) + 0.000290 * sin(3 * m)
        return ((l0 + dl) % 360 + 360) % 360
    }

    private fun month11(year: Int): Int {
        val off = jdn(LocalDate.of(year, 12, 31)) - 2415021
        val k = floor(off / 29.530588853).toInt()
        val nm = newMoon(k)
        return if ((sunLongitude(nm) / 30).toInt() >= 9) newMoon(k - 1) else nm
    }

    private fun leapOffset(a11: Int): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var i = 1
        var arc = (sunLongitude(newMoon(k + i)) / 30).toInt()
        var last: Int
        do {
            last = arc
            i++
            arc = (sunLongitude(newMoon(k + i)) / 30).toInt()
        } while (arc != last && i < 14)
        return i - 1
    }

    fun toLunar(date: LocalDate): LunarDate {
        val day = jdn(date)
        val k = floor((day - 2415021.076998695) / 29.530588853).toInt()
        var start = newMoon(k + 1)
        if (start > day) start = newMoon(k)
        var a11 = month11(date.year)
        var b11 = a11
        var year: Int
        if (a11 >= start) {
            year = date.year
            a11 = month11(date.year - 1)
        } else {
            year = date.year + 1
            b11 = month11(date.year + 1)
        }
        val diff = (start - a11) / 29
        var month = diff + 11
        var leap = false
        if (b11 - a11 > 365) {
            val l = leapOffset(a11)
            if (diff >= l) {
                month = diff + 10
                leap = diff == l
            }
        }
        if (month > 12) month -= 12
        if (month >= 11 && diff < 4) year--
        return LunarDate(day - start + 1, month, year, leap)
    }

    fun canChiDay(d: LocalDate) = "${CAN[(jdn(d) + 9) % 10]} ${CHI[(jdn(d) + 1) % 12]}"
    fun canChiMonth(l: LunarDate) = "${CAN[(l.year * 12 + l.month + 3) % 10]} ${CHI[(l.month + 1) % 12]}"
    fun canChiYear(l: LunarDate) = "${CAN[(l.year + 6) % 10]} ${CHI[(l.year + 8) % 12]}"

    fun goodHours(d: LocalDate): String {
        val row = HOANG_DAO[(jdn(d) + 1) % 12 % 6]
        return (0..11).filter { row[it] == '1' }
            .joinToString { "${CHI[it]} (${(it * 2 + 23) % 24}-${(it * 2 + 1) % 24}h)" }
    }

    /** Tiết khí đang diễn ra tính đến hết ngày d. */
    fun solarTerm(d: LocalDate) = TERMS[(sunLongitude(jdn(d) + 1) / 15).toInt()]

    fun holiday(d: LocalDate): String? {
        val l = toLunar(d)
        val lunar = if (l.leap) null else mapOf("1/1" to "Tết Nguyên Đán", "15/1" to "Rằm tháng Giêng",
            "10/3" to "Giỗ Tổ Hùng Vương", "15/4" to "Phật Đản", "5/5" to "Tết Đoan Ngọ",
            "15/7" to "Vu Lan", "15/8" to "Tết Trung Thu", "23/12" to "Ông Công Ông Táo")["${l.day}/${l.month}"]
        return lunar ?: mapOf("1/1" to "Tết Dương lịch", "30/4" to "Giải phóng miền Nam",
            "1/5" to "Quốc tế Lao động", "2/9" to "Quốc khánh")["${d.dayOfMonth}/${d.monthValue}"]
    }
}

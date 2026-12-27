package com.licham.viet

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class LunarCalendarTest {
    private fun check(y: Int, m: Int, d: Int, expected: LunarDate) =
        assertEquals(expected, LunarCalendar.toLunar(LocalDate.of(y, m, d)))

    @Test fun tet() {
        check(1985, 1, 21, LunarDate(1, 1, 1985, false)) // khác lịch Trung Quốc
        check(2024, 2, 10, LunarDate(1, 1, 2024, false))
        check(2025, 1, 29, LunarDate(1, 1, 2025, false))
        check(2026, 2, 17, LunarDate(1, 1, 2026, false))
        check(2027, 2, 6, LunarDate(1, 1, 2027, false))
    }

    @Test fun leapMonths() {
        check(2023, 3, 22, LunarDate(1, 2, 2023, true))
        check(2025, 7, 25, LunarDate(1, 6, 2025, true))
    }

    @Test fun midAutumn() = check(2026, 9, 25, LunarDate(15, 8, 2026, false))

    @Test fun canChi() {
        assertEquals("Mậu Ngọ", LunarCalendar.canChiDay(LocalDate.of(2000, 1, 1)))
        assertEquals("Bính Ngọ", LunarCalendar.canChiYear(LunarCalendar.toLunar(LocalDate.of(2026, 3, 1))))
    }

    @Test fun solarTerm() {
        assertEquals("Đông chí", LunarCalendar.solarTerm(LocalDate.of(2026, 12, 27)))
        assertEquals("Lập xuân", LunarCalendar.solarTerm(LocalDate.of(2026, 2, 4)))
    }
}

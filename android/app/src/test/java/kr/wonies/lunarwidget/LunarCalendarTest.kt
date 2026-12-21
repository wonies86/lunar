package kr.wonies.lunarwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LunarCalendarTest {

    @Test
    fun today_2026_12_21_is_lunar_2026_11_13() {
        val lunar = LunarCalendar.lunarFromSolar(2026, 12, 21)
        assertNotNull(lunar)
        assertEquals(2026, lunar!!.year)
        assertEquals(11, lunar.month)
        assertEquals(13, lunar.day)
        assertFalse(lunar.isLeap)
    }

    @Test
    fun seollal_2026_is_feb_17() {
        assertEquals(LocalDate.of(2026, 2, 17), LunarCalendar.solarFromLunar(2026, 1, 1))
        val lunar = LunarCalendar.lunarFromSolar(2026, 2, 17)
        assertNotNull(lunar)
        assertEquals(1, lunar!!.month)
        assertEquals(1, lunar.day)
        assertFalse(lunar.isLeap)
    }

    @Test
    fun chuseok_2026_is_sep_25() {
        assertEquals(LocalDate.of(2026, 9, 25), LunarCalendar.solarFromLunar(2026, 8, 15))
        val lunar = LunarCalendar.lunarFromSolar(2026, 9, 25)
        assertNotNull(lunar)
        assertEquals(8, lunar!!.month)
        assertEquals(15, lunar.day)
    }

    @Test
    fun leap_sixth_month_2025_starts_jul_25() {
        assertEquals(LocalDate.of(2025, 7, 25), LunarCalendar.solarFromLunar(2025, 6, 1, true))
        val lunar = LunarCalendar.lunarFromSolar(2025, 7, 25)
        assertNotNull(lunar)
        assertEquals(2025, lunar!!.year)
        assertEquals(6, lunar.month)
        assertEquals(1, lunar.day)
        assertTrue(lunar.isLeap)
        // 2026년에는 윤6월이 없다
        assertNull(LunarCalendar.solarFromLunar(2026, 6, 1, true))
    }

    @Test
    fun seollal_2027_is_feb_7() {
        assertEquals(LocalDate.of(2027, 2, 7), LunarCalendar.solarFromLunar(2027, 1, 1))
        val lunar = LunarCalendar.lunarFromSolar(2027, 2, 7)
        assertNotNull(lunar)
        assertEquals(1, lunar!!.month)
        assertEquals(1, lunar.day)
    }

    @Test
    fun dongji_2026_is_dec_22() {
        assertEquals(22, LunarCalendar.solsticeDay(2026))
        val lunar = LunarCalendar.lunarFromSolar(2026, 12, 22)
        assertNotNull(lunar)
        val holiday = LunarCalendar.holidayOf(2026, 12, 22, lunar)
        assertNotNull(holiday)
        assertEquals("동지", holiday!!.name)
        assertNull(LunarCalendar.holidayOf(2026, 12, 21, LunarCalendar.lunarFromSolar(2026, 12, 21)))
    }

    @Test
    fun handless_days() {
        assertTrue(LunarCalendar.isHandless(LunarDate(2026, 11, 9, false)))
        assertTrue(LunarCalendar.isHandless(LunarDate(2026, 11, 10, false)))
        assertTrue(LunarCalendar.isHandless(LunarDate(2026, 11, 19, false)))
        assertTrue(LunarCalendar.isHandless(LunarDate(2026, 11, 20, false)))
        assertTrue(LunarCalendar.isHandless(LunarDate(2026, 11, 29, false)))
        assertTrue(LunarCalendar.isHandless(LunarDate(2026, 11, 30, false)))
        assertFalse(LunarCalendar.isHandless(LunarDate(2026, 11, 13, false)))
        assertFalse(LunarCalendar.isHandless(null))
    }

    @Test
    fun lunar_months_in_december_2026() {
        val names = LunarCalendar.lunarMonthsInSolarMonth(2026, 12)
            .map { LunarCalendar.lunarMonthShort(it) }
        assertEquals(listOf("10", "11"), names)
    }

    @Test
    fun every_day_1950_to_2050_round_trips() {
        var date = LocalDate.of(1950, 1, 1)
        val end = LocalDate.of(2050, 12, 31)
        var count = 0
        while (!date.isAfter(end)) {
            val lunar = LunarCalendar.lunarFromEp(date.toEpochDay())
            assertNotNull("음력 변환 실패: $date", lunar)
            val back = LunarCalendar.solarFromLunar(lunar!!.year, lunar.month, lunar.day, lunar.isLeap)
            assertEquals("왕복 변환 실패: $date -> $lunar", date, back)
            count++
            date = date.plusDays(1)
        }
        assertEquals(36890, count)
    }
}

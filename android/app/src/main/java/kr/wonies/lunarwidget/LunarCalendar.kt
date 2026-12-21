package kr.wonies.lunarwidget

import java.time.LocalDate

/** 음력 날짜 (한국천문연구원 음력 기준, 1949~2050 음력년 테이블) */
data class LunarDate(val year: Int, val month: Int, val day: Int, val isLeap: Boolean)

/** 명절 정보 (name: 전체 이름, short: 달력 칸에 표시하는 짧은 이름) */
data class Holiday(val name: String, val short: String)

/**
 * 1950~2050 한국천문연구원(KASI) 음력을 내장한 오프라인 변환기.
 * miniapps/lunar-calendar/index.html 의 LUNAR_TABLE / SOLSTICE_DAYS 와 동일한 데이터·알고리즘이다.
 */
object LunarCalendar {
    const val MIN_YEAR = 1950
    const val MAX_YEAR = 2050
    const val LUNAR_FIRST_YEAR = 1949

    /** 각 항목: [음력년 시작 epochDay, 윤달 월(0이면 없음), 월별 30일 여부 비트(음력 월 순서대로, 1=30일·0=29일)] */
    private val LUNAR_TABLE: Array<IntArray> = arrayOf(
        intArrayOf(-7642, 7, 0b1010100101011),
        intArrayOf(-7258, 0, 0b010100101101),
        intArrayOf(-6904, 0, 0b101010101101),
        intArrayOf(-6549, 5, 0b1010101101010),
        intArrayOf(-6165, 0, 0b110110110010),
        intArrayOf(-5810, 0, 0b110110100100),
        intArrayOf(-5456, 3, 0b1110101001001),
        intArrayOf(-5072, 0, 0b110101001010),
        intArrayOf(-4718, 8, 0b1101010010101),
        intArrayOf(-4334, 0, 0b101010010110),
        intArrayOf(-3980, 0, 0b010101010110),
        intArrayOf(-3626, 6, 0b0101010110101),
        intArrayOf(-3242, 0, 0b101011010101),
        intArrayOf(-2887, 0, 0b011011010010),
        intArrayOf(-2533, 4, 0b0111010100101),
        intArrayOf(-2149, 0, 0b111010100101),
        intArrayOf(-1794, 0, 0b111001001010),
        intArrayOf(-1440, 3, 0b0110010010110),
        intArrayOf(-1057, 0, 0b101010011011),
        intArrayOf(-702, 7, 0b1010101010110),
        intArrayOf(-318, 0, 0b010101101010),
        intArrayOf(36, 0, 0b101101011001),
        intArrayOf(391, 5, 0b1011101010010),
        intArrayOf(775, 0, 0b011101010010),
        intArrayOf(1129, 0, 0b011100100101),
        intArrayOf(1483, 4, 0b1011001001011),
        intArrayOf(1867, 0, 0b101001001011),
        intArrayOf(2221, 8, 0b1001010101011),
        intArrayOf(2605, 0, 0b001010101101),
        intArrayOf(2959, 0, 0b010101101011),
        intArrayOf(3314, 6, 0b0101101101001),
        intArrayOf(3698, 0, 0b110110101001),
        intArrayOf(4053, 0, 0b110110010010),
        intArrayOf(4407, 4, 0b1101100100101),
        intArrayOf(4791, 0, 0b110100100101),
        intArrayOf(5145, 10, 0b1101001001101),
        intArrayOf(5529, 0, 0b101001010110),
        intArrayOf(5883, 0, 0b001010110110),
        intArrayOf(6237, 6, 0b1010110101101),
        intArrayOf(6622, 0, 0b011011010100),
        intArrayOf(6976, 0, 0b110110101001),
        intArrayOf(7331, 5, 0b1110110010010),
        intArrayOf(7715, 0, 0b111010010010),
        intArrayOf(8069, 0, 0b110100100110),
        intArrayOf(8423, 3, 0b0101001010110),
        intArrayOf(8806, 0, 0b101001010111),
        intArrayOf(9161, 8, 0b1001010110110),
        intArrayOf(9545, 0, 0b101101011010),
        intArrayOf(9900, 0, 0b011011010100),
        intArrayOf(10254, 5, 0b0111011001001),
        intArrayOf(10638, 0, 0b011101001001),
        intArrayOf(10992, 0, 0b011010010011),
        intArrayOf(11346, 4, 0b1010100100111),
        intArrayOf(11730, 0, 0b010100101011),
        intArrayOf(12084, 0, 0b101001011011),
        intArrayOf(12439, 2, 0b1010101011010),
        intArrayOf(12823, 0, 0b001101101010),
        intArrayOf(13177, 7, 0b1101101010101),
        intArrayOf(13562, 0, 0b101110100100),
        intArrayOf(13916, 0, 0b101101001001),
        intArrayOf(14270, 5, 0b1101010010011),
        intArrayOf(14654, 0, 0b101010010101),
        intArrayOf(15008, 0, 0b010100101101),
        intArrayOf(15362, 3, 0b0101001011101),
        intArrayOf(15746, 0, 0b101010101101),
        intArrayOf(16101, 9, 0b1010110101010),
        intArrayOf(16485, 0, 0b010111010010),
        intArrayOf(16839, 0, 0b110110100101),
        intArrayOf(17194, 5, 0b1110101001010),
        intArrayOf(17578, 0, 0b110101001010),
        intArrayOf(17932, 0, 0b101010010101),
        intArrayOf(18286, 4, 0b1010100101101),
        intArrayOf(18670, 0, 0b010101010110),
        intArrayOf(19024, 0, 0b101010110101),
        intArrayOf(19379, 2, 0b1010110101010),
        intArrayOf(19763, 0, 0b011011010010),
        intArrayOf(20117, 6, 0b0111010100101),
        intArrayOf(20501, 0, 0b111010100101),
        intArrayOf(20856, 0, 0b111001001010),
        intArrayOf(21210, 5, 0b0110010010110),
        intArrayOf(21593, 0, 0b110010011011),
        intArrayOf(21948, 0, 0b010101011010),
        intArrayOf(22302, 3, 0b0101011010101),
        intArrayOf(22686, 0, 0b101101101001),
        intArrayOf(23041, 11, 0b1011101010010),
        intArrayOf(23425, 0, 0b011101010010),
        intArrayOf(23779, 0, 0b101100100101),
        intArrayOf(24133, 6, 0b1011001001011),
        intArrayOf(24517, 0, 0b101001001011),
        intArrayOf(24871, 0, 0b010010101011),
        intArrayOf(25225, 5, 0b0010101011011),
        intArrayOf(25609, 0, 0b010101101101),
        intArrayOf(25964, 0, 0b101101101001),
        intArrayOf(26319, 2, 0b1101101010010),
        intArrayOf(26703, 0, 0b110110010010),
        intArrayOf(27057, 7, 0b1110100100101),
        intArrayOf(27441, 0, 0b110100100101),
        intArrayOf(27795, 0, 0b101001001101),
        intArrayOf(28149, 5, 0b1010010101101),
        intArrayOf(28533, 0, 0b001010110110),
        intArrayOf(28887, 0, 0b010110110101),
        intArrayOf(29242, 3, 0b0110110101001),
    )

    /** 1950~2050년 동지(12월) 일자 문자열 (각 문자 - '0' + 20 = 12월 며칠) */
    private const val SOLSTICE_DAYS = "23222322222222222222222222222222222222222212221222122212221222122212221222122211221122112211221122112"

    fun epFromYMD(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).toEpochDay()

    fun lunarFromEp(ep: Long): LunarDate? {
        val t = LUNAR_TABLE
        if (ep < t[0][0].toLong()) return null
        var lo = 0
        var hi = t.size - 1
        while (lo < hi) {
            val mid = (lo + hi + 1) ushr 1
            if (t[mid][0].toLong() <= ep) lo = mid else hi = mid - 1
        }
        val start = t[lo][0].toLong()
        val leap = t[lo][1]
        val bits = t[lo][2]
        var off = (ep - start).toInt()
        val y = LUNAR_FIRST_YEAR + lo
        val n = if (leap != 0) 13 else 12
        for (k in 0 until n) {
            val mm: Int
            val isl: Boolean
            if (leap != 0) {
                if (k < leap) {
                    mm = k + 1
                    isl = false
                } else if (k == leap) {
                    mm = leap
                    isl = true
                } else {
                    mm = k
                    isl = false
                }
            } else {
                mm = k + 1
                isl = false
            }
            val len = if (((bits shr k) and 1) != 0) 30 else 29
            if (off < len) return LunarDate(y, mm, off + 1, isl)
            off -= len
        }
        return null
    }

    fun lunarFromSolar(year: Int, month: Int, day: Int): LunarDate? =
        lunarFromEp(epFromYMD(year, month, day))

    /** 음력 → 양력. 해당 음력년에 윤달이 없으면 isLeap=true 는 null */
    fun solarFromLunar(lunarYear: Int, month: Int, day: Int, isLeap: Boolean = false): LocalDate? {
        val idx = lunarYear - LUNAR_FIRST_YEAR
        if (idx < 0 || idx >= LUNAR_TABLE.size) return null
        val start = LUNAR_TABLE[idx][0].toLong()
        val leap = LUNAR_TABLE[idx][1]
        val bits = LUNAR_TABLE[idx][2]
        if (isLeap && leap != month) return null
        val n = if (leap != 0) 13 else 12
        var offset = 0
        for (k in 0 until n) {
            val mm: Int
            val isl: Boolean
            if (leap != 0) {
                if (k < leap) {
                    mm = k + 1
                    isl = false
                } else if (k == leap) {
                    mm = leap
                    isl = true
                } else {
                    mm = k
                    isl = false
                }
            } else {
                mm = k + 1
                isl = false
            }
            val len = if (((bits shr k) and 1) != 0) 30 else 29
            if (mm == month && isl == isLeap) {
                if (day < 1 || day > len) return null
                return LocalDate.ofEpochDay(start + offset + day - 1)
            }
            offset += len
        }
        return null
    }

    fun solsticeDay(year: Int): Int {
        if (year < MIN_YEAR || year > MAX_YEAR) return 0
        return SOLSTICE_DAYS[year - MIN_YEAR] - '0' + 20
    }

    fun holidayOf(solarYear: Int, solarMonth: Int, solarDay: Int, lunar: LunarDate?): Holiday? {
        if (lunar != null && !lunar.isLeap) {
            when {
                lunar.month == 1 && lunar.day == 1 -> return Holiday("설날", "설날")
                lunar.month == 1 && lunar.day == 15 -> return Holiday("정월대보름", "대보름")
                lunar.month == 5 && lunar.day == 5 -> return Holiday("단오", "단오")
                lunar.month == 7 && lunar.day == 7 -> return Holiday("칠석", "칠석")
                lunar.month == 8 && lunar.day == 15 -> return Holiday("추석", "추석")
            }
        }
        if (solarMonth == 12 && solarDay == solsticeDay(solarYear)) return Holiday("동지", "동지")
        return null
    }

    /** 손없는 날: 음력 9, 10, 19, 20, 29, 30일 */
    fun isHandless(lunar: LunarDate?): Boolean =
        lunar != null && (lunar.day % 10 == 9 || lunar.day % 10 == 0)

    fun lunarMonthLabel(lunar: LunarDate): String =
        (if (lunar.isLeap) "윤" else "") + lunar.month + "월"

    fun lunarMonthShort(lunar: LunarDate): String =
        (if (lunar.isLeap) "윤" else "") + lunar.month

    /** 양력 y년 m월에 걸쳐 있는 음력 월(첫 날 기준) 목록 */
    fun lunarMonthsInSolarMonth(year: Int, month: Int): List<LunarDate> {
        val first = LocalDate.of(year, month, 1)
        val last = first.withDayOfMonth(first.lengthOfMonth())
        val out = mutableListOf<LunarDate>()
        var prevKey = ""
        var d = first
        while (!d.isAfter(last)) {
            val l = lunarFromEp(d.toEpochDay())
            if (l != null) {
                val key = (if (l.isLeap) "L" else "") + l.month
                if (key != prevKey) {
                    out.add(l)
                    prevKey = key
                }
            }
            d = d.plusDays(1)
        }
        return out
    }
}

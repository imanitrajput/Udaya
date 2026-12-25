package com.samsara.udaya.util

import com.samsara.udaya.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.LocalDate

class LocaleHelperTest {

    @Test
    fun punjabiDecemberNeverAbbreviatesToTen() {
        val dec25 = LocalDate.of(2026, 12, 25)
        assertEquals("ਦਸੰਬਰ 2026", LocaleHelper.formatMonthYear(dec25, AppLanguage.PUNJABI))
        assertEquals("25 ਦਸੰਬਰ", LocaleHelper.formatDayMonth(dec25, AppLanguage.PUNJABI))
        assertEquals("25 ਦਸੰਬਰ 2026", LocaleHelper.formatDateLong(dec25, AppLanguage.PUNJABI))
        assertNotEquals("ਦਸ", LocaleHelper.gregorianMonthBadge(12, AppLanguage.PUNJABI))
    }

    @Test
    fun englishMonthFormattingUsesStandardShortAndFullNames() {
        val dec25 = LocalDate.of(2026, 12, 25)
        assertEquals("December 2026", LocaleHelper.formatMonthYear(dec25, AppLanguage.ENGLISH))
        assertEquals("25 Dec", LocaleHelper.formatDayMonth(dec25, AppLanguage.ENGLISH))
        assertEquals("25 Dec 2026", LocaleHelper.formatDateLong(dec25, AppLanguage.ENGLISH))
    }
}

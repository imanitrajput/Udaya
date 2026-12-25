package com.samsara.udaya.domain.engine

import com.samsara.udaya.domain.model.LocationConfig
import com.samsara.udaya.domain.model.MonthSystem
import com.samsara.udaya.domain.model.Paksha
import com.samsara.udaya.domain.model.Tithi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class MeeusPanchangEngineTest {

    private val sydney = LocationConfig.SYDNEY_DEFAULT
    private val delhi = LocationConfig(
        id = "delhi_in",
        name = "New Delhi",
        regionLabel = "DL",
        countryCode = "IN",
        regionCode = "IN-DL",
        latitude = 28.6139,
        longitude = 77.2090,
        zoneId = "Asia/Kolkata"
    )

    @Test
    fun sydneySummerSunriseSunsetAreReasonable() {
        val date = LocalDate.of(2026, 12, 24)
        val p = MeeusPanchangEngine.calculate(date, sydney)
        val zone = ZoneId.of("Australia/Sydney")
        val rise = ZonedDateTime.ofInstant(p.sunrise, zone)
        val set = ZonedDateTime.ofInstant(p.sunset, zone)

        // Sydney summer (AEDT UTC+11): sunrise ~05:40 AM, sunset ~08:05 PM
        assertEquals(5, rise.hour)
        assertTrue("Expected sunrise minute 30..55, got ${rise.minute}", rise.minute in 30..55)
        assertEquals(20, set.hour)
        assertTrue("Expected sunset minute 0..20, got ${set.minute}", set.minute in 0..20)
        assertTrue("Sunset must be after sunrise", p.sunset.isAfter(p.sunrise))
        assertTrue("Rahu Kaal inside daylight", !p.rahuKaal.start.isBefore(p.sunrise) && !p.rahuKaal.end.isAfter(p.sunset))
        assertTrue("Brahma Muhurta before sunrise", p.brahmaMuhurta.end.isBefore(p.sunrise))
    }

    @Test
    fun delhiWinterSunriseSunsetAreReasonable() {
        val date = LocalDate.of(2026, 12, 24)
        val p = MeeusPanchangEngine.calculate(date, delhi)
        val zone = ZoneId.of("Asia/Kolkata")
        val rise = ZonedDateTime.ofInstant(p.sunrise, zone)
        val set = ZonedDateTime.ofInstant(p.sunset, zone)

        // Delhi late December (IST UTC+5:30): sunrise ~07:10 AM, sunset ~05:30 PM
        assertEquals(7, rise.hour)
        assertTrue("Expected sunrise minute 0..25, got ${rise.minute}", rise.minute in 0..25)
        assertEquals(17, set.hour)
        assertTrue("Expected sunset minute 15..45, got ${set.minute}", set.minute in 15..45)
    }

    @Test
    fun purnimaAndAmavasyaOccurInExpectedCycleInDecember2026() {
        // Test Sydney (where Dec 24 sunrise sees Purnima directly; Delhi can observe Kshaya Tithi
        // when Purnima ends just minutes before sunrise on Dec 24)
        var foundAmavasya: LocalDate? = null
        var foundPurnima: LocalDate? = null

        for (day in 1..31) {
            val d = LocalDate.of(2026, 12, day)
            val p = MeeusPanchangEngine.calculate(d, sydney)
            if (p.tithi == Tithi.AMAVASYA) foundAmavasya = d
            if (p.tithi == Tithi.PURNIMA) foundPurnima = d
        }

        // Actual astronomical Dec 2026: New Moon ~Dec 9 UTC, Full Moon ~Dec 24 UTC
        assertNotNull("Amavasya should occur in Dec 2026 (Sydney)", foundAmavasya)
        assertNotNull("Purnima should occur in Dec 2026 (Sydney)", foundPurnima)
        assertTrue("Amavasya expected around Dec 8-10, got $foundAmavasya", foundAmavasya!!.dayOfMonth in 8..10)
        assertTrue("Purnima expected around Dec 23-25, got $foundPurnima", foundPurnima!!.dayOfMonth in 23..25)

        val amavasyaPanchang = MeeusPanchangEngine.calculate(foundAmavasya, sydney)
        val purnimaPanchang = MeeusPanchangEngine.calculate(foundPurnima, sydney)
        assertTrue("Amavasya illumination should be very low", amavasyaPanchang.moonIlluminationPercent <= 6)
        assertTrue("Purnima illumination should be very high", purnimaPanchang.moonIlluminationPercent >= 94)

        // Also confirm Delhi sees Amavasya and a near-full-moon transition around Dec 23-24
        val delhiAmavasya = (1..31)
            .map { MeeusPanchangEngine.calculate(LocalDate.of(2026, 12, it), delhi) }
            .firstOrNull { it.tithi == Tithi.AMAVASYA }
        assertNotNull("Amavasya should occur in Dec 2026 (Delhi)", delhiAmavasya)
        val delhiDec24 = MeeusPanchangEngine.calculate(LocalDate.of(2026, 12, 24), delhi)
        assertTrue("Delhi Dec 24 illumination should be high (>=95%), got ${delhiDec24.moonIlluminationPercent}%",
            delhiDec24.moonIlluminationPercent >= 95)
    }

    @Test
    fun purnimantaAndAmantaDifferDuringKrishnaPaksha() {
        // Pick a date strictly in Krishna Paksha (e.g., 3 days after Purnima)
        val date = LocalDate.of(2026, 12, 28)
        val p = MeeusPanchangEngine.calculate(date, delhi)
        assertEquals(Paksha.KRISHNA, p.tithi.paksha)
        if (!p.isAdhikaMonth) {
            val expectedPurnimantaIdx = (p.amantaMonth.index + 1) % 12
            assertEquals(expectedPurnimantaIdx, p.purnimantaMonth.index)
        }
        assertEquals(2083, p.vikramSamvat)
        assertEquals(1948, p.shakaYear)
    }

    @Test
    fun sydneyDstTransitionDoesNotBreakCalculations() {
        // Sydney DST ends first Sunday of April 2026 (Apr 5) and starts Oct 4, 2026
        val dates = listOf(
            LocalDate.of(2026, 4, 4),
            LocalDate.of(2026, 4, 5),
            LocalDate.of(2026, 10, 3),
            LocalDate.of(2026, 10, 4)
        )
        for (date in dates) {
            val p = MeeusPanchangEngine.calculate(date, sydney)
            assertTrue("Sunrise before sunset on $date", p.sunrise.isBefore(p.sunset))
            assertTrue("Illumination in 0..100 on $date", p.moonIlluminationPercent in 0..100)
        }
    }

    @Test
    fun holidayResolverEmitsDynamicVrats() {
        val vratDates = (1..31)
            .map { MeeusPanchangEngine.calculate(LocalDate.of(2026, 12, it), sydney) }
            .flatMap { HolidayResolver.dynamicVratsFor(it, MonthSystem.PURNIMANTA) }
        assertTrue("Expected Ekadashi vrats in Dec 2026", vratDates.any { it.titleKey == "vrat_ekadashi" })
        assertTrue("Expected Purnima in Dec 2026", vratDates.any { it.titleKey == "vrat_purnima" })
        assertTrue("Expected Amavasya in Dec 2026", vratDates.any { it.titleKey == "vrat_amavasya" })
    }

    @Test
    fun moonriseAndMoonsetAreComputedForDelhiAndSydney() {
        val dec25 = LocalDate.of(2026, 12, 25)
        val delhiP = MeeusPanchangEngine.calculate(dec25, delhi)
        val sydneyP = MeeusPanchangEngine.calculate(dec25, sydney)
        assertNotNull("Expected moonrise or moonset in Delhi on Dec 25", delhiP.moonrise ?: delhiP.moonset)
        assertNotNull("Expected moonrise or moonset in Sydney on Dec 25", sydneyP.moonrise ?: sydneyP.moonset)

        // Around full moon, moonrise is evening and moonset is morning
        val sydneySet = sydneyP.moonset?.let { ZonedDateTime.ofInstant(it, ZoneId.of("Australia/Sydney")) }
        val sydneyRise = sydneyP.moonrise?.let { ZonedDateTime.ofInstant(it, ZoneId.of("Australia/Sydney")) }
        if (sydneySet != null) {
            assertTrue("Sydney Dec 25 moonset expected in morning, got $sydneySet", sydneySet.hour in 4..10)
        }
        if (sydneyRise != null) {
            assertTrue("Sydney Dec 25 moonrise expected in evening, got $sydneyRise", sydneyRise.hour in 18..23)
        }
    }
}

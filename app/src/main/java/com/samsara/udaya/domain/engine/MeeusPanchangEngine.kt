package com.samsara.udaya.domain.engine

import com.samsara.udaya.domain.model.DailyPanchang
import com.samsara.udaya.domain.model.DataSource
import com.samsara.udaya.domain.model.LocationConfig
import com.samsara.udaya.domain.model.LunarMonth
import com.samsara.udaya.domain.model.Nakshatra
import com.samsara.udaya.domain.model.Paksha
import com.samsara.udaya.domain.model.SunriseConvention
import com.samsara.udaya.domain.model.TimeWindow
import com.samsara.udaya.domain.model.Tithi
import com.samsara.udaya.domain.model.Yoga
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure Kotlin astronomical Panchang engine based on Jean Meeus ("Astronomical Algorithms", 2nd ed.).
 * Computes Sunrise/Sunset, Udaya Tithi, Nakshatra, Yoga, Lunar Month (Amanta & Purnimanta),
 * Adhika Maas detection, Vikram Samvat & Shaka Year, Moon illumination, Rahu Kaal,
 * Abhijit Muhurat, Brahma Muhurta, and Pratah Sandhya completely offline.
 */
object MeeusPanchangEngine {

    private const val JD_UNIX_EPOCH = 2440587.5
    private const val JD_J2000 = 2451545.0
    private const val MS_PER_DAY = 86_400_000.0
    private const val DEG2RAD = PI / 180.0
    private const val RAD2DEG = 180.0 / PI

    // Rahu Kaal octant index (0-based out of 8 daylight segments) per DayOfWeek
    private val RAHU_KAAL_OCTANT = mapOf(
        DayOfWeek.MONDAY to 1,    // 2nd
        DayOfWeek.SATURDAY to 2,  // 3rd
        DayOfWeek.FRIDAY to 3,    // 4th
        DayOfWeek.WEDNESDAY to 4, // 5th
        DayOfWeek.THURSDAY to 5,  // 6th
        DayOfWeek.TUESDAY to 6,   // 7th
        DayOfWeek.SUNDAY to 7     // 8th
    )

    fun calculate(
        date: LocalDate,
        location: LocationConfig,
        sunriseConvention: SunriseConvention = SunriseConvention.UPPER_LIMB
    ): DailyPanchang {
        val zone = location.javaZoneId
        val (sunrise, sunset) = calculateSunriseSunset(date, location.latitude, location.longitude, zone, sunriseConvention)
        val (moonrise, moonset) = calculateMoonriseMoonset(date, location.latitude, location.longitude, zone)
        val sunriseJd = toJulianDay(sunrise)

        val elongation = elongationDeg(sunriseJd)
        val tithiIndex = floor(elongation / 12.0).toInt() + 1 // 1..30
        val tithi = Tithi.fromNumber(tithiIndex)
        val nextTithi = Tithi.fromNumber(tithiIndex + 1)
        val tithiEndsAt = findNextThreshold(
            startJd = sunriseJd,
            targetAngle = (tithiIndex * 12.0) % 360.0,
            maxHours = 36.0,
            angleFn = ::elongationDeg
        )

        val moonSidereal = siderealMoonLongitude(sunriseJd)
        val sunSidereal = siderealSunLongitude(sunriseJd)

        val nakshatraSpan = 360.0 / 27.0 // 13°20'
        val nakIndex = floor(moonSidereal / nakshatraSpan).toInt() % 27
        val nakshatra = Nakshatra.fromIndex(nakIndex)
        val nakshatraEndsAt = findNextThreshold(
            startJd = sunriseJd,
            targetAngle = ((nakIndex + 1) * nakshatraSpan) % 360.0,
            maxHours = 36.0,
            angleFn = ::siderealMoonLongitude
        )

        val yogaAngle = normalizeDeg(moonSidereal + sunSidereal)
        val yogaIndex = floor(yogaAngle / nakshatraSpan).toInt() % 27
        val yoga = Yoga.fromIndex(yogaIndex)
        val yogaEndsAt = findNextThreshold(
            startJd = sunriseJd,
            targetAngle = ((yogaIndex + 1) * nakshatraSpan) % 360.0,
            maxHours = 36.0,
            angleFn = { jd -> normalizeDeg(siderealMoonLongitude(jd) + siderealSunLongitude(jd)) }
        )

        val (amantaMonth, purnimantaMonth, isAdhika) = resolveLunarMonths(sunriseJd, tithi.paksha)
        val (vikramSamvat, shakaYear) = resolveYears(date, purnimantaMonth)

        val illumination = ((1.0 - cos(elongation * DEG2RAD)) / 2.0 * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
        val isWaxing = elongation < 180.0

        val dayDurationMs = Duration.between(sunrise, sunset).toMillis().coerceAtLeast(1L)
        val octantMs = dayDurationMs / 8.0
        val rahuOctant = RAHU_KAAL_OCTANT[date.dayOfWeek] ?: 7
        val rahuKaal = TimeWindow(
            start = sunrise.plusMillis((rahuOctant * octantMs).toLong()),
            end = sunrise.plusMillis(((rahuOctant + 1) * octantMs).toLong())
        )

        val solarNoon = sunrise.plusMillis(dayDurationMs / 2L)
        val muhuratHalfMs = (dayDurationMs / 30.0).toLong()
        val abhijitMuhurat = TimeWindow(
            start = solarNoon.minusMillis(muhuratHalfMs),
            end = solarNoon.plusMillis(muhuratHalfMs)
        )

        val brahmaMuhurta = TimeWindow(
            start = sunrise.minus(Duration.ofMinutes(96)),
            end = sunrise.minus(Duration.ofMinutes(48))
        )
        val pratahSandhya = TimeWindow(
            start = sunrise.minus(Duration.ofMinutes(48)),
            end = sunrise
        )

        return DailyPanchang(
            date = date,
            location = location,
            sunrise = sunrise,
            sunset = sunset,
            moonrise = moonrise,
            moonset = moonset,
            brahmaMuhurta = brahmaMuhurta,
            pratahSandhya = pratahSandhya,
            rahuKaal = rahuKaal,
            abhijitMuhurat = abhijitMuhurat,
            tithi = tithi,
            tithiEndsAt = tithiEndsAt,
            nextTithi = nextTithi,
            nakshatra = nakshatra,
            nakshatraEndsAt = nakshatraEndsAt,
            yoga = yoga,
            yogaEndsAt = yogaEndsAt,
            amantaMonth = amantaMonth,
            purnimantaMonth = purnimantaMonth,
            isAdhikaMonth = isAdhika,
            vikramSamvat = vikramSamvat,
            shakaYear = shakaYear,
            moonIlluminationPercent = illumination,
            isWaxing = isWaxing,
            dataSource = DataSource.LOCAL,
            sunriseConvention = sunriseConvention
        )
    }

    /**
     * Resolves (amantaMonth, purnimantaMonth, isAdhikaMonth) using bounding New Moons
     * and sidereal solar sign (Sankranti) ingress.
     */
    private fun resolveLunarMonths(
        sunriseJd: Double,
        paksha: Paksha
    ): Triple<LunarMonth, LunarMonth, Boolean> {
        val prevNewMoonJd = findPreviousNewMoon(sunriseJd)
        val nextNewMoonJd = findNextNewMoon(sunriseJd)

        val startSign = floor(siderealSunLongitude(prevNewMoonJd) / 30.0).toInt() % 12
        val endSign = floor(siderealSunLongitude(nextNewMoonJd) / 30.0).toInt() % 12
        val isAdhika = (startSign == endSign)

        // Traditional mapping: solar sign 11 (Meena) during New Moon leads to Mesha Sankranti -> Chaitra (0)
        val amantaIdx = (startSign + 1) % 12
        val amantaMonth = LunarMonth.fromIndex(amantaIdx)

        // In Purnimanta, Krishna Paksha takes the upcoming month's name (unless Adhika)
        val purnimantaIdx = if (paksha == Paksha.KRISHNA && !isAdhika) {
            (amantaIdx + 1) % 12
        } else {
            amantaIdx
        }
        val purnimantaMonth = LunarMonth.fromIndex(purnimantaIdx)

        return Triple(amantaMonth, purnimantaMonth, isAdhika)
    }

    private fun resolveYears(date: LocalDate, lunarMonth: LunarMonth): Pair<Int, Int> {
        // Before Chaitra (Jan–Mar typically in Magha/Phalguna/late Pausha), Samvat is year+56, Shaka is year-79
        val isBeforeHinduNewYear = date.monthValue <= 3 && (
            lunarMonth == LunarMonth.PAUSHA ||
                lunarMonth == LunarMonth.MAGHA ||
                lunarMonth == LunarMonth.PHALGUNA
            )
        val vikram = if (isBeforeHinduNewYear) date.year + 56 else date.year + 57
        val shaka = if (isBeforeHinduNewYear) date.year - 79 else date.year - 78
        return vikram to shaka
    }

    internal fun calculateSunriseSunset(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        zone: ZoneId,
        convention: SunriseConvention
    ): Pair<Instant, Instant> {
        val zenithDeg = when (convention) {
            SunriseConvention.UPPER_LIMB -> 90.833
            SunriseConvention.DISK_CENTER -> 90.0
        }
        val sunrise = solveSolarEvent(date, zone, latitude, longitude, zenithDeg, isSunrise = true)
        val sunset = solveSolarEvent(date, zone, latitude, longitude, zenithDeg, isSunrise = false)

        val fallbackRise = date.atTime(6, 0).atZone(zone).toInstant()
        val fallbackSet = date.atTime(18, 0).atZone(zone).toInstant()
        return (sunrise ?: fallbackRise) to (sunset ?: fallbackSet)
    }

    /**
     * Computes topocentric Moonrise and Moonset on the given local calendar date.
     * Returns null for an event if the Moon does not rise or set during that local day.
     */
    internal fun calculateMoonriseMoonset(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        zone: ZoneId
    ): Pair<Instant?, Instant?> {
        val localStart = date.atStartOfDay(zone).toInstant()
        val localEnd = date.plusDays(1).atStartOfDay(zone).toInstant()
        val startJd = toJulianDay(localStart)
        val endJd = toJulianDay(localEnd)
        val stepDays = 20.0 / 1440.0 // 20-minute scan interval

        var moonrise: Instant? = null
        var moonset: Instant? = null

        var prevJd = startJd
        var prevAlt = moonAltitudeAboveHorizonDeg(prevJd, latitude, longitude)

        while (prevJd < endJd) {
            val nextJd = (prevJd + stepDays).coerceAtMost(endJd)
            val nextAlt = moonAltitudeAboveHorizonDeg(nextJd, latitude, longitude)

            if (moonrise == null && prevAlt < 0.0 && nextAlt >= 0.0) {
                moonrise = bisectMoonHorizon(prevJd, nextJd, latitude, longitude, rising = true)
            } else if (moonset == null && prevAlt >= 0.0 && nextAlt < 0.0) {
                moonset = bisectMoonHorizon(prevJd, nextJd, latitude, longitude, rising = false)
            }

            if (moonrise != null && moonset != null) break
            prevJd = nextJd
            prevAlt = nextAlt
        }

        return moonrise to moonset
    }

    private fun bisectMoonHorizon(
        loInit: Double,
        hiInit: Double,
        latitude: Double,
        longitude: Double,
        rising: Boolean
    ): Instant {
        var lo = loInit
        var hi = hiInit
        repeat(14) {
            val mid = (lo + hi) * 0.5
            val alt = moonAltitudeAboveHorizonDeg(mid, latitude, longitude)
            if (if (rising) alt < 0.0 else alt >= 0.0) {
                lo = mid
            } else {
                hi = mid
            }
        }
        return fromJulianDay((lo + hi) * 0.5)
    }

    /**
     * Apparent altitude of the Moon's upper limb minus horizon threshold (degrees).
     * Zero indicates geometric moonrise/moonset (includes refraction, semidiameter, parallax).
     */
    private fun moonAltitudeAboveHorizonDeg(jd: Double, latitude: Double, longitude: Double): Double {
        val t = (jd - JD_J2000) / 36525.0
        val lambda = moonLongitude(jd)
        val beta = moonLatitudeDeg(jd, t)
        val parallax = moonHorizontalParallaxDeg(jd, t)

        val eps0 = 23.0 + (26.0 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60.0) / 60.0
        val epsRad = eps0 * DEG2RAD
        val lamRad = lambda * DEG2RAD
        val betRad = beta * DEG2RAD

        val sinDec = sin(betRad) * cos(epsRad) + cos(betRad) * sin(epsRad) * sin(lamRad)
        val decRad = asin(sinDec.coerceIn(-1.0, 1.0))
        val y = sin(lamRad) * cos(epsRad) - tan(betRad) * sin(epsRad)
        val x = cos(lamRad)
        val raDeg = normalizeDeg(atan2(y, x) * RAD2DEG)

        // Greenwich Mean Sidereal Time (degrees, Meeus Eq. 12.4)
        val gmstDeg = normalizeDeg(
            280.46061837 + 360.98564736629 * (jd - JD_J2000) +
                0.000387933 * t * t - t * t * t / 38710000.0
        )
        val lstDeg = normalizeDeg(gmstDeg + longitude)
        val haRad = (lstDeg - raDeg) * DEG2RAD

        val latRad = latitude * DEG2RAD
        val sinAlt = sin(latRad) * sin(decRad) + cos(latRad) * cos(decRad) * cos(haRad)
        val altDeg = asin(sinAlt.coerceIn(-1.0, 1.0)) * RAD2DEG

        // Upper-limb threshold with parallax & refraction (Meeus Ch. 15)
        val h0Deg = 0.7275 * parallax - 0.5667
        return altDeg - h0Deg
    }

    private fun moonLatitudeDeg(jd: Double, t: Double): Double {
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t) * DEG2RAD
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t) * DEG2RAD
        val mp = normalizeDeg(134.9633964 + 477198.8675055 * t) * DEG2RAD
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t) * DEG2RAD

        val sumB = 5128122 * sin(f) +
            280602 * sin(mp + f) +
            277693 * sin(mp - f) +
            173237 * sin(2 * d - f) +
            55413 * sin(2 * d - mp + f) +
            46271 * sin(2 * d - mp - f) +
            32573 * sin(2 * d + f) +
            17198 * sin(2 * mp + f) +
            9266 * sin(2 * d + mp - f) +
            8822 * sin(2 * mp - f) -
            8216 * sin(2 * d - m - f)
        return sumB / 1_000_000.0
    }

    private fun moonHorizontalParallaxDeg(jd: Double, t: Double): Double {
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t) * DEG2RAD
        val mp = normalizeDeg(134.9633964 + 477198.8675055 * t) * DEG2RAD
        val distKm = 385000.56 -
            20905.355 * cos(mp) -
            3699.111 * cos(2 * d - mp) -
            2955.968 * cos(2 * d) -
            569.925 * cos(2 * mp)
        return asin((6378.14 / distKm).coerceIn(-1.0, 1.0)) * RAD2DEG
    }

    private fun solveSolarEvent(
        date: LocalDate,
        zone: ZoneId,
        latitude: Double,
        longitude: Double,
        zenithDeg: Double,
        isSunrise: Boolean
    ): Instant? {
        val localStart = date.atStartOfDay(zone).toInstant()
        val localEnd = date.plusDays(1).atStartOfDay(zone).toInstant()
        // Reference UTC 00:00 of the same calendar date number (exact across all longitudes & DST)
        val utcRefMidnight = date.atStartOfDay(ZoneId.of("UTC")).toInstant()
        val utcRefJd = toJulianDay(utcRefMidnight)
        var candidateJd = toJulianDay(
            date.atTime(if (isSunrise) 6 else 18, 0).atZone(zone).toInstant()
        )

        repeat(4) {
            val (declinationDeg, eqTimeMinutes) = solarDeclinationAndEqTime(candidateJd)
            val latRad = latitude * DEG2RAD
            val decRad = declinationDeg * DEG2RAD
            val cosH = (cos(zenithDeg * DEG2RAD) - sin(latRad) * sin(decRad)) /
                (cos(latRad) * cos(decRad))
            if (cosH < -1.0 || cosH > 1.0) return null

            val hourAngleDeg = acos(cosH) * RAD2DEG
            val solarNoonMinutesUtc = 720.0 - 4.0 * longitude - eqTimeMinutes
            val eventMinutesUtc = if (isSunrise) {
                solarNoonMinutesUtc - 4.0 * hourAngleDeg
            } else {
                solarNoonMinutesUtc + 4.0 * hourAngleDeg
            }

            candidateJd = utcRefJd + eventMinutesUtc / 1440.0
            val candidate = fromJulianDay(candidateJd)
            if (candidate.isBefore(localStart)) candidateJd += 1.0
            else if (!candidate.isBefore(localEnd)) candidateJd -= 1.0
        }

        return fromJulianDay(candidateJd)
    }

    private fun solarDeclinationAndEqTime(jd: Double): Pair<Double, Double> {
        val t = (jd - JD_J2000) / 36525.0
        val l0 = normalizeDeg(280.46646 + t * (36000.76983 + t * 0.0003032))
        val m = normalizeDeg(357.52911 + t * (35999.05029 - 0.0001537 * t))
        val e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)
        val lambda = sunApparentLongitude(jd)
        val eps0 = 23.0 + (26.0 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60.0) / 60.0
        val omega = 125.04 - 1934.136 * t
        val eps = eps0 + 0.00256 * cos(omega * DEG2RAD)

        val declRad = asin(sin(eps * DEG2RAD) * sin(lambda * DEG2RAD))
        val y = tan((eps / 2.0) * DEG2RAD).let { it * it }
        val l0Rad = l0 * DEG2RAD
        val mRad = m * DEG2RAD
        val eqTimeRad = y * sin(2.0 * l0Rad) -
            2.0 * e * sin(mRad) +
            4.0 * e * y * sin(mRad) * cos(2.0 * l0Rad) -
            0.5 * y * y * sin(4.0 * l0Rad) -
            1.25 * e * e * sin(2.0 * mRad)
        return (declRad * RAD2DEG) to (4.0 * eqTimeRad * RAD2DEG)
    }

    internal fun sunApparentLongitude(jd: Double): Double {
        val t = (jd - JD_J2000) / 36525.0
        val l0 = normalizeDeg(280.46646 + t * (36000.76983 + t * 0.0003032))
        val m = normalizeDeg(357.52911 + t * (35999.05029 - 0.0001537 * t))
        val mRad = m * DEG2RAD
        val c = (1.914602 - t * (0.004817 + 0.000014 * t)) * sin(mRad) +
            (0.019993 - 0.000101 * t) * sin(2.0 * mRad) +
            0.000289 * sin(3.0 * mRad)
        val omega = 125.04 - 1934.136 * t
        return normalizeDeg(l0 + c - 0.00569 - 0.00478 * sin(omega * DEG2RAD))
    }

    /**
     * Lunar geocentric tropical ecliptic longitude (Meeus Ch. 47, principal periodic terms).
     */
    internal fun moonLongitude(jd: Double): Double {
        val t = (jd - JD_J2000) / 36525.0
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t

        val lp = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0)
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0)
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0)
        val mp = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0)
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0)

        val e = 1.0 - 0.002516 * t - 0.0000074 * t2
        val e2 = e * e

        val dR = d * DEG2RAD
        val mR = m * DEG2RAD
        val mpR = mp * DEG2RAD
        val fR = f * DEG2RAD

        var sumL = 0.0
        sumL += 6288774 * sin(mpR)
        sumL += 1274027 * sin(2 * dR - mpR)
        sumL += 658314 * sin(2 * dR)
        sumL += 213618 * sin(2 * mpR)
        sumL += -185116 * e * sin(mR)
        sumL += -114332 * sin(2 * fR)
        sumL += 58793 * sin(2 * dR - 2 * mpR)
        sumL += 57066 * e * sin(2 * dR - mR - mpR)
        sumL += 53322 * sin(2 * dR + mpR)
        sumL += 45758 * e * sin(2 * dR - mR)
        sumL += -40923 * e * sin(mR - mpR)
        sumL += -34720 * sin(dR)
        sumL += -30383 * e * sin(mR + mpR)
        sumL += 15327 * sin(2 * dR - 2 * fR)
        sumL += -12528 * sin(mpR + 2 * fR)
        sumL += 10980 * sin(mpR - 2 * fR)
        sumL += 10675 * sin(4 * dR - mpR)
        sumL += 10034 * sin(3 * mpR)
        sumL += 8548 * sin(4 * dR - 2 * mpR)
        sumL += -7888 * e * sin(2 * dR + mR - mpR)
        sumL += -6766 * e * sin(2 * dR + mR)
        sumL += -5163 * sin(dR - mpR)
        sumL += 4987 * e * sin(dR + mR)
        sumL += 4036 * e * sin(2 * dR - mR + mpR)
        sumL += 3994 * sin(2 * dR + 2 * mpR)
        sumL += 3861 * sin(4 * dR)
        sumL += 3665 * sin(2 * dR - 3 * mpR)
        sumL += -2689 * e * sin(mR - 2 * mpR)
        sumL += -2602 * sin(2 * dR - mpR + 2 * fR)
        sumL += 2390 * e * sin(2 * dR - mR - 2 * mpR)
        sumL += -2348 * sin(dR + mpR)
        sumL += 2236 * e2 * sin(2 * dR - 2 * mR)
        sumL += -2120 * e * sin(mR + 2 * mpR)
        sumL += -2069 * e2 * sin(2 * mR)
        sumL += 2048 * e2 * sin(2 * dR - 2 * mR - mpR)

        // Venus & Jupiter additive terms
        val a1 = normalizeDeg(119.75 + 131.849 * t) * DEG2RAD
        val a2 = normalizeDeg(53.09 + 479264.290 * t) * DEG2RAD
        sumL += 3958 * sin(a1) + 1962 * sin((lp - f) * DEG2RAD) + 318 * sin(a2)

        return normalizeDeg(lp + sumL / 1_000_000.0)
    }

    internal fun lahiriAyanamsa(jd: Double): Double {
        val centuriesFromJ2000 = (jd - JD_J2000) / 36525.0
        return 23.85305 + centuriesFromJ2000 * 1.39697128
    }

    internal fun siderealSunLongitude(jd: Double): Double =
        normalizeDeg(sunApparentLongitude(jd) - lahiriAyanamsa(jd))

    internal fun siderealMoonLongitude(jd: Double): Double =
        normalizeDeg(moonLongitude(jd) - lahiriAyanamsa(jd))

    internal fun elongationDeg(jd: Double): Double =
        normalizeDeg(moonLongitude(jd) - sunApparentLongitude(jd))

    private fun findPreviousNewMoon(jd: Double): Double {
        val currentElong = elongationDeg(jd)
        // Average synodic rate ~12.19075 deg/day
        var est = jd - (currentElong / 12.19075)
        repeat(8) {
            val e = signedDeltaDeg(elongationDeg(est), 0.0)
            est -= e / 12.19075
        }
        return est
    }

    private fun findNextNewMoon(jd: Double): Double {
        val currentElong = elongationDeg(jd)
        val remaining = (360.0 - currentElong) % 360.0
        var est = jd + (if (remaining < 0.01) 29.53059 else remaining / 12.19075)
        repeat(8) {
            val e = signedDeltaDeg(elongationDeg(est), 0.0)
            est -= e / 12.19075
        }
        return est
    }

    private fun findNextThreshold(
        startJd: Double,
        targetAngle: Double,
        maxHours: Double,
        angleFn: (Double) -> Double
    ): Instant? {
        val stepDays = 1.0 / 24.0 // 1-hour step
        val steps = maxHours.toInt() + 1
        var prevJd = startJd
        var prevDiff = signedDeltaDeg(angleFn(prevJd), targetAngle)

        for (i in 1..steps) {
            val nextJd = startJd + i * stepDays
            val nextDiff = signedDeltaDeg(angleFn(nextJd), targetAngle)
            if (prevDiff < 0.0 && nextDiff >= 0.0) {
                var lo = prevJd
                var hi = nextJd
                repeat(18) {
                    val mid = (lo + hi) * 0.5
                    val midDiff = signedDeltaDeg(angleFn(mid), targetAngle)
                    if (midDiff < 0.0) lo = mid else hi = mid
                }
                return fromJulianDay((lo + hi) * 0.5)
            }
            prevJd = nextJd
            prevDiff = nextDiff
        }
        return null
    }

    /** Signed difference (angle - target) mapped into [-180, +180). */
    private fun signedDeltaDeg(angle: Double, target: Double): Double {
        var d = (angle - target) % 360.0
        if (d < -180.0) d += 360.0
        if (d >= 180.0) d -= 360.0
        return d
    }

    private fun normalizeDeg(angle: Double): Double {
        val m = angle % 360.0
        return if (m < 0.0) m + 360.0 else m
    }

    internal fun toJulianDay(instant: Instant): Double =
        JD_UNIX_EPOCH + instant.toEpochMilli() / MS_PER_DAY

    internal fun fromJulianDay(jd: Double): Instant =
        Instant.ofEpochMilli(((jd - JD_UNIX_EPOCH) * MS_PER_DAY).toLong())
}

package com.samsara.udaya.domain.model

import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Serializable
data class LocationConfig(
    val id: String,
    val name: String,
    val regionLabel: String,
    val countryCode: String,
    val regionCode: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String,
    val isAutoDetected: Boolean = false
) {
    val displayName: String
        get() = if (regionLabel.isNotBlank()) "$name, $regionLabel" else name

    val javaZoneId: ZoneId
        get() = runCatching { ZoneId.of(zoneId) }.getOrDefault(ZoneId.of("Australia/Sydney"))

    val cacheKey: String
        get() = "$id|${"%.3f".format(java.util.Locale.US, latitude)}|${"%.3f".format(java.util.Locale.US, longitude)}|$zoneId"

    companion object {
        val INDIA_DEFAULT = LocationConfig(
            id = "delhi_in",
            name = "New Delhi",
            regionLabel = "DL",
            countryCode = "IN",
            regionCode = "IN-DL",
            latitude = 28.6139,
            longitude = 77.2090,
            zoneId = "Asia/Kolkata"
        )

        val SYDNEY_DEFAULT = LocationConfig(
            id = "sydney_au",
            name = "Sydney",
            regionLabel = "NSW",
            countryCode = "AU",
            regionCode = "AU-NSW",
            latitude = -33.8688,
            longitude = 151.2093,
            zoneId = "Australia/Sydney"
        )
    }
}

data class TimeWindow(
    val start: Instant,
    val end: Instant
)

data class DailyPanchang(
    val date: LocalDate,
    val location: LocationConfig,
    val sunrise: Instant,
    val sunset: Instant,
    val moonrise: Instant? = null,
    val moonset: Instant? = null,
    val brahmaMuhurta: TimeWindow,
    val pratahSandhya: TimeWindow,
    val rahuKaal: TimeWindow,
    val abhijitMuhurat: TimeWindow,
    val tithi: Tithi,
    val tithiEndsAt: Instant?,
    val nextTithi: Tithi,
    val nakshatra: Nakshatra,
    val nakshatraEndsAt: Instant?,
    val yoga: Yoga,
    val yogaEndsAt: Instant?,
    val amantaMonth: LunarMonth,
    val purnimantaMonth: LunarMonth,
    val isAdhikaMonth: Boolean,
    val vikramSamvat: Int,
    val shakaYear: Int,
    val moonIlluminationPercent: Int,
    val isWaxing: Boolean,
    val dataSource: DataSource = DataSource.LOCAL,
    val sunriseConvention: SunriseConvention = SunriseConvention.UPPER_LIMB
) {
    fun lunarMonthFor(system: MonthSystem): LunarMonth =
        if (system == MonthSystem.PURNIMANTA) purnimantaMonth else amantaMonth
}

data class HolidayItem(
    val id: String,
    val title: String,
    val titleKey: String? = null,
    val subtitle: String = "",
    val subtitleKey: String? = null,
    val date: LocalDate,
    val category: HolidayCategory,
    val regionCode: String? = null,
    val isDynamicVrat: Boolean = false,
    val isMajor: Boolean = false
)

enum class AppLanguage(val tag: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी (Hindi)"),
    MARATHI("mr", "मराठी"),
    GUJARATI("gu", "ગુજરાતી"),
    PUNJABI("pa", "ਪੰਜਾਬੀ"),
    TAMIL("ta", "தமிழ்"),
    TELUGU("te", "తెలుగు"),
    BENGALI("bn", "বাংলা");

    companion object {
        fun fromTag(tag: String?): AppLanguage {
            if (tag.isNullOrBlank()) return ENGLISH
            val normalized = tag.lowercase().substringBefore('-').substringBefore('_')
            return entries.firstOrNull { it.tag == normalized } ?: ENGLISH
        }
    }
}

@Serializable
enum class WidgetThemeMode {
    LIGHT,
    DARK,
    TRANSPARENT
}

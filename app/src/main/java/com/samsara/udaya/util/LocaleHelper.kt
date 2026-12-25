package com.samsara.udaya.util

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.samsara.udaya.R
import com.samsara.udaya.domain.model.AppLanguage
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.domain.model.LunarMonth
import com.samsara.udaya.domain.model.Nakshatra
import com.samsara.udaya.domain.model.Paksha
import com.samsara.udaya.domain.model.Tithi
import com.samsara.udaya.domain.model.Yoga
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object LocaleHelper {

    /**
     * Explicit full Gregorian month names per supported language.
     * Prevents ambiguous ICU abbreviations on Android (e.g., Punjabi abbreviating December to "ਦਸ",
     * which means the number 10).
     */
    private val GREGORIAN_MONTHS: Map<AppLanguage, List<String>> = mapOf(
        AppLanguage.ENGLISH to listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        ),
        AppLanguage.HINDI to listOf(
            "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
            "जुलाई", "अगस्त", "सितम्बर", "अक्टूबर", "नवम्बर", "दिसम्बर"
        ),
        AppLanguage.MARATHI to listOf(
            "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
            "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
        ),
        AppLanguage.GUJARATI to listOf(
            "જાન્યુઆરી", "ફેબ્રુઆરી", "માર્ચ", "એપ્રિલ", "મે", "જૂન",
            "જુલાઈ", "ઑગસ્ટ", "સપ્ટેમ્બર", "ઑક્ટોબર", "નવેમ્બર", "ડિસેમ્બર"
        ),
        AppLanguage.PUNJABI to listOf(
            "ਜਨਵਰੀ", "ਫ਼ਰਵਰੀ", "ਮਾਰਚ", "ਅਪ੍ਰੈਲ", "ਮਈ", "ਜੂਨ",
            "ਜੁਲਾਈ", "ਅਗਸਤ", "ਸਤੰਬਰ", "ਅਕਤੂਬਰ", "ਨਵੰਬਰ", "ਦਸੰਬਰ"
        ),
        AppLanguage.TAMIL to listOf(
            "ஜனவரி", "பிப்ரவரி", "மார்ச்", "ஏப்ரல்", "மே", "ஜூன்",
            "ஜூலை", "ஆகஸ்ட்", "செப்டம்பர்", "அக்டோபர்", "நவம்பர்", "டிசம்பர்"
        ),
        AppLanguage.TELUGU to listOf(
            "జనవరి", "ఫిబ్రవరి", "మార్చి", "ఏప్రిల్", "మే", "జూన్",
            "జూలై", "ఆగస్టు", "సెప్టెంబర్", "అక్టోబర్", "నవంబర్", "డిసెంబర్"
        ),
        AppLanguage.BENGALI to listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
    )

    private val GREGORIAN_MONTHS_EN_SHORT = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun gregorianMonthFull(monthValue: Int, language: AppLanguage): String {
        val idx = (monthValue - 1).coerceIn(0, 11)
        return GREGORIAN_MONTHS[language]?.get(idx) ?: GREGORIAN_MONTHS.getValue(AppLanguage.ENGLISH)[idx]
    }

    fun gregorianMonthBadge(monthValue: Int, language: AppLanguage): String {
        val idx = (monthValue - 1).coerceIn(0, 11)
        return if (language == AppLanguage.ENGLISH) {
            GREGORIAN_MONTHS_EN_SHORT[idx]
        } else {
            // Always show the unambiguous full month name for Indic scripts (never "ਦਸ" for Dec)
            gregorianMonthFull(monthValue, language)
        }
    }

    fun applyAppLanguage(context: Context, language: AppLanguage) {
        val locales = LocaleListCompat.forLanguageTags(language.tag)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            localeManager?.applicationLocales = LocaleList.forLanguageTags(language.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun localizedContext(context: Context, language: AppLanguage): Context {
        val locale = Locale.forLanguageTag(language.tag)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLocales(LocaleList(locale))
        return context.createConfigurationContext(config)
    }

    fun stringByKey(context: Context, key: String, fallback: String = key): String {
        val resId = context.resources.getIdentifier(key, "string", context.packageName)
        return if (resId != 0) context.getString(resId) else fallback
    }

    fun tithiName(context: Context, tithi: Tithi): String =
        stringByKey(context, tithi.resourceKey, tithi.name)

    fun pakshaName(context: Context, paksha: Paksha, short: Boolean = false): String = when (paksha) {
        Paksha.SHUKLA -> context.getString(if (short) R.string.paksha_shukla_short else R.string.paksha_shukla)
        Paksha.KRISHNA -> context.getString(if (short) R.string.paksha_krishna_short else R.string.paksha_krishna)
    }

    fun monthName(context: Context, month: LunarMonth, isAdhika: Boolean = false): String {
        val base = stringByKey(context, month.resourceKey, month.name)
        return if (isAdhika) context.getString(R.string.adhika_prefix, base) else base
    }

    fun nakshatraName(context: Context, nakshatra: Nakshatra): String =
        stringByKey(context, nakshatra.resourceKey, nakshatra.name)

    fun yogaName(context: Context, yoga: Yoga): String =
        stringByKey(context, yoga.resourceKey, yoga.name)

    fun holidayTitle(context: Context, item: HolidayItem): String =
        item.titleKey?.let { stringByKey(context, it, item.title) } ?: item.title

    fun formatTime(instant: Instant, zoneId: ZoneId): String =
        DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
            .withZone(zoneId)
            .format(instant)

    fun formatDateLong(date: LocalDate, language: AppLanguage): String =
        "${date.dayOfMonth} ${gregorianMonthBadge(date.monthValue, language)} ${date.year}"

    fun formatDateShort(date: LocalDate, language: AppLanguage): String {
        val dayShort = DateTimeFormatter.ofPattern("EEE", Locale.forLanguageTag(language.tag)).format(date)
        return "$dayShort, ${date.dayOfMonth} ${gregorianMonthBadge(date.monthValue, language)}"
    }

    fun formatDayMonth(date: LocalDate, language: AppLanguage): String =
        "${date.dayOfMonth} ${gregorianMonthBadge(date.monthValue, language)}"

    fun formatDateWithWeekday(date: LocalDate, language: AppLanguage): String {
        val dayShort = DateTimeFormatter.ofPattern("EEE", Locale.forLanguageTag(language.tag)).format(date)
        return "$dayShort, ${date.dayOfMonth} ${gregorianMonthFull(date.monthValue, language)} ${date.year}"
    }

    fun formatWeekday(date: LocalDate, language: AppLanguage): String =
        DateTimeFormatter.ofPattern("EEEE", Locale.forLanguageTag(language.tag)).format(date)

    fun formatMonthYear(date: LocalDate, language: AppLanguage): String =
        "${gregorianMonthFull(date.monthValue, language)} ${date.year}"
}

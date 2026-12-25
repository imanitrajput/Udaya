package com.samsara.udaya.domain.engine

import com.samsara.udaya.domain.model.DailyPanchang
import com.samsara.udaya.domain.model.HolidayCategory
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.domain.model.MonthSystem
import com.samsara.udaya.domain.model.Tithi

/**
 * Generates Tithi-driven recurring Hindu Vrats dynamically from the computed [DailyPanchang].
 */
object HolidayResolver {

    fun dynamicVratsFor(panchang: DailyPanchang, monthSystem: MonthSystem): List<HolidayItem> {
        val month = panchang.lunarMonthFor(monthSystem)
        val monthPrefix = month.name.lowercase().replaceFirstChar { it.uppercase() }
        val date = panchang.date
        val tithi = panchang.tithi

        return when (tithi) {
            Tithi.SHUKLA_EKADASHI -> listOf(
                HolidayItem(
                    id = "vrat_shukla_ekadashi_$date",
                    title = "$monthPrefix Shukla Ekadashi",
                    titleKey = "vrat_ekadashi",
                    subtitle = "$monthPrefix · Shukla Ekadashi",
                    date = date,
                    category = HolidayCategory.HINDU_VRAT,
                    isDynamicVrat = true
                )
            )
            Tithi.KRISHNA_EKADASHI -> listOf(
                HolidayItem(
                    id = "vrat_krishna_ekadashi_$date",
                    title = "$monthPrefix Krishna Ekadashi",
                    titleKey = "vrat_ekadashi",
                    subtitle = "$monthPrefix · Krishna Ekadashi",
                    date = date,
                    category = HolidayCategory.HINDU_VRAT,
                    isDynamicVrat = true
                )
            )
            Tithi.SHUKLA_TRAYODASHI, Tithi.KRISHNA_TRAYODASHI -> listOf(
                HolidayItem(
                    id = "vrat_pradosh_$date",
                    title = "Pradosh Vrat",
                    titleKey = "vrat_pradosh",
                    subtitle = "$monthPrefix · ${tithi.paksha.name.lowercase().replaceFirstChar { it.uppercase() }} Trayodashi",
                    date = date,
                    category = HolidayCategory.HINDU_VRAT,
                    isDynamicVrat = true
                )
            )
            Tithi.KRISHNA_CHATURTHI -> listOf(
                HolidayItem(
                    id = "vrat_sankashti_$date",
                    title = "Sankashti Chaturthi",
                    titleKey = "vrat_sankashti",
                    subtitle = "$monthPrefix · Krishna Chaturthi",
                    date = date,
                    category = HolidayCategory.HINDU_VRAT,
                    isDynamicVrat = true
                )
            )
            Tithi.SHUKLA_SHASHTHI -> listOf(
                HolidayItem(
                    id = "vrat_skanda_shashthi_$date",
                    title = "Skanda Shashthi Vrat",
                    titleKey = "vrat_skanda_shashthi",
                    subtitle = "$monthPrefix · Shukla Shashthi",
                    date = date,
                    category = HolidayCategory.HINDU_VRAT,
                    isDynamicVrat = true
                )
            )
            Tithi.KRISHNA_CHATURDASHI -> listOf(
                HolidayItem(
                    id = "vrat_masik_shivratri_$date",
                    title = "Masik Shivratri",
                    titleKey = "vrat_masik_shivratri",
                    subtitle = "$monthPrefix · Krishna Chaturdashi",
                    date = date,
                    category = HolidayCategory.HINDU_VRAT,
                    isDynamicVrat = true
                )
            )
            Tithi.PURNIMA -> listOf(
                HolidayItem(
                    id = "vrat_purnima_$date",
                    title = "$monthPrefix Purnima",
                    titleKey = "vrat_purnima",
                    subtitle = "$monthPrefix · Full Moon Vrat",
                    date = date,
                    category = HolidayCategory.HINDU_VRAT,
                    isDynamicVrat = true
                )
            )
            Tithi.AMAVASYA -> listOf(
                HolidayItem(
                    id = "vrat_amavasya_$date",
                    title = "$monthPrefix Amavasya",
                    titleKey = "vrat_amavasya",
                    subtitle = "$monthPrefix · New Moon Day",
                    date = date,
                    category = HolidayCategory.HINDU_VRAT,
                    isDynamicVrat = true
                )
            )
            else -> emptyList()
        }
    }
}

package com.samsara.udaya.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MonthSystem {
    PURNIMANTA,
    AMANTA
}

@Serializable
enum class SunriseConvention {
    UPPER_LIMB,
    DISK_CENTER
}

@Serializable
enum class Paksha {
    SHUKLA,
    KRISHNA
}

@Serializable
enum class DataSource {
    SYNCED,
    CACHED,
    LOCAL
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

@Serializable
enum class HolidayCategory {
    HINDU_VRAT,
    HINDU_FESTIVAL,
    INDIA_NATIONAL,
    INDIA_REGIONAL,
    GLOBAL_PUBLIC
}

/**
 * 1..15 = Shukla Pratipada..Purnima
 * 16..30 = Krishna Pratipada..Amavasya
 */
enum class Tithi(
    val number: Int,
    val paksha: Paksha,
    val pakshaNumber: Int,
    val shortCode: String,
    val resourceKey: String
) {
    SHUKLA_PRATIPADA(1, Paksha.SHUKLA, 1, "S.1", "tithi_pratipada"),
    SHUKLA_DWITIYA(2, Paksha.SHUKLA, 2, "S.2", "tithi_dwitiya"),
    SHUKLA_TRITIYA(3, Paksha.SHUKLA, 3, "S.3", "tithi_tritiya"),
    SHUKLA_CHATURTHI(4, Paksha.SHUKLA, 4, "S.4", "tithi_chaturthi"),
    SHUKLA_PANCHAMI(5, Paksha.SHUKLA, 5, "S.5", "tithi_panchami"),
    SHUKLA_SHASHTHI(6, Paksha.SHUKLA, 6, "S.6", "tithi_shashthi"),
    SHUKLA_SAPTAMI(7, Paksha.SHUKLA, 7, "S.7", "tithi_saptami"),
    SHUKLA_ASHTAMI(8, Paksha.SHUKLA, 8, "S.8", "tithi_ashtami"),
    SHUKLA_NAVAMI(9, Paksha.SHUKLA, 9, "S.9", "tithi_navami"),
    SHUKLA_DASHAMI(10, Paksha.SHUKLA, 10, "S.10", "tithi_dashami"),
    SHUKLA_EKADASHI(11, Paksha.SHUKLA, 11, "S.11", "tithi_ekadashi"),
    SHUKLA_DWADASHI(12, Paksha.SHUKLA, 12, "S.12", "tithi_dwadashi"),
    SHUKLA_TRAYODASHI(13, Paksha.SHUKLA, 13, "S.13", "tithi_trayodashi"),
    SHUKLA_CHATURDASHI(14, Paksha.SHUKLA, 14, "S.14", "tithi_chaturdashi"),
    PURNIMA(15, Paksha.SHUKLA, 15, "Pur", "tithi_purnima"),
    KRISHNA_PRATIPADA(16, Paksha.KRISHNA, 1, "K.1", "tithi_pratipada"),
    KRISHNA_DWITIYA(17, Paksha.KRISHNA, 2, "K.2", "tithi_dwitiya"),
    KRISHNA_TRITIYA(18, Paksha.KRISHNA, 3, "K.3", "tithi_tritiya"),
    KRISHNA_CHATURTHI(19, Paksha.KRISHNA, 4, "K.4", "tithi_chaturthi"),
    KRISHNA_PANCHAMI(20, Paksha.KRISHNA, 5, "K.5", "tithi_panchami"),
    KRISHNA_SHASHTHI(21, Paksha.KRISHNA, 6, "K.6", "tithi_shashthi"),
    KRISHNA_SAPTAMI(22, Paksha.KRISHNA, 7, "K.7", "tithi_saptami"),
    KRISHNA_ASHTAMI(23, Paksha.KRISHNA, 8, "K.8", "tithi_ashtami"),
    KRISHNA_NAVAMI(24, Paksha.KRISHNA, 9, "K.9", "tithi_navami"),
    KRISHNA_DASHAMI(25, Paksha.KRISHNA, 10, "K.10", "tithi_dashami"),
    KRISHNA_EKADASHI(26, Paksha.KRISHNA, 11, "K.11", "tithi_ekadashi"),
    KRISHNA_DWADASHI(27, Paksha.KRISHNA, 12, "K.12", "tithi_dwadashi"),
    KRISHNA_TRAYODASHI(28, Paksha.KRISHNA, 13, "K.13", "tithi_trayodashi"),
    KRISHNA_CHATURDASHI(29, Paksha.KRISHNA, 14, "K.14", "tithi_chaturdashi"),
    AMAVASYA(30, Paksha.KRISHNA, 15, "Ama", "tithi_amavasya");

    val isPurnima: Boolean get() = this == PURNIMA
    val isAmavasya: Boolean get() = this == AMAVASYA
    val isEkadashi: Boolean get() = this == SHUKLA_EKADASHI || this == KRISHNA_EKADASHI

    companion object {
        fun fromNumber(number: Int): Tithi {
            val wrapped = ((number - 1) % 30 + 30) % 30 + 1
            return entries[wrapped - 1]
        }
    }
}

enum class LunarMonth(val index: Int, val resourceKey: String) {
    CHAITRA(0, "month_chaitra"),
    VAISHAKHA(1, "month_vaishakha"),
    JYESHTHA(2, "month_jyeshtha"),
    ASHADHA(3, "month_ashadha"),
    SHRAVANA(4, "month_shravana"),
    BHADRAPADA(5, "month_bhadrapada"),
    ASHWIN(6, "month_ashwin"),
    KARTIKA(7, "month_kartika"),
    MARGASHIRSHA(8, "month_margashirsha"),
    PAUSHA(9, "month_pausha"),
    MAGHA(10, "month_magha"),
    PHALGUNA(11, "month_phalguna");

    companion object {
        fun fromIndex(index: Int): LunarMonth = entries[((index % 12) + 12) % 12]
    }
}

enum class Nakshatra(val index: Int, val resourceKey: String) {
    ASHWINI(0, "nak_ashwini"),
    BHARANI(1, "nak_bharani"),
    KRITTIKA(2, "nak_krittika"),
    ROHINI(3, "nak_rohini"),
    MRIGASHIRA(4, "nak_mrigashira"),
    ARDRA(5, "nak_ardra"),
    PUNARVASU(6, "nak_punarvasu"),
    PUSHYA(7, "nak_pushya"),
    ASHLESHA(8, "nak_ashlesha"),
    MAGHA(9, "nak_magha"),
    PURVA_PHALGUNI(10, "nak_purva_phalguni"),
    UTTARA_PHALGUNI(11, "nak_uttara_phalguni"),
    HASTA(12, "nak_hasta"),
    CHITRA(13, "nak_chitra"),
    SWATI(14, "nak_swati"),
    VISHAKHA(15, "nak_vishakha"),
    ANURADHA(16, "nak_anuradha"),
    JYESHTHA(17, "nak_jyeshtha"),
    MULA(18, "nak_mula"),
    PURVA_ASHADHA(19, "nak_purva_ashadha"),
    UTTARA_ASHADHA(20, "nak_uttara_ashadha"),
    SHRAVANA(21, "nak_shravana"),
    DHANISHTHA(22, "nak_dhanishtha"),
    SHATABHISHA(23, "nak_shatabhisha"),
    PURVA_BHADRAPADA(24, "nak_purva_bhadrapada"),
    UTTARA_BHADRAPADA(25, "nak_uttara_bhadrapada"),
    REVATI(26, "nak_revati");

    companion object {
        fun fromIndex(index: Int): Nakshatra = entries[((index % 27) + 27) % 27]
    }
}

enum class Yoga(val index: Int, val resourceKey: String) {
    VISHKAMBHA(0, "yoga_vishkambha"),
    PRITI(1, "yoga_priti"),
    AYUSHMAN(2, "yoga_ayushman"),
    SAUBHAGYA(3, "yoga_saubhagya"),
    SHOBHANA(4, "yoga_shobhana"),
    ATIGANDA(5, "yoga_atiganda"),
    SUKARMA(6, "yoga_sukarma"),
    DHRITI(7, "yoga_dhriti"),
    SHULA(8, "yoga_shula"),
    GANDA(9, "yoga_ganda"),
    VRIDDHI(10, "yoga_vriddhi"),
    DHRUVA(11, "yoga_dhruva"),
    VYAGHATA(12, "yoga_vyaghata"),
    HARSHANA(13, "yoga_harshana"),
    VAJRA(14, "yoga_vajra"),
    SIDDHI(15, "yoga_siddhi"),
    VYATIPATA(16, "yoga_vyatipata"),
    VARIYAN(17, "yoga_variyan"),
    PARIGHA(18, "yoga_parigha"),
    SHIVA(19, "yoga_shiva"),
    SIDDHA(20, "yoga_siddha"),
    SADHYA(21, "yoga_sadhya"),
    SHUBHA(22, "yoga_shubha"),
    SHUKLA(23, "yoga_shukla"),
    BRAHMA(24, "yoga_brahma"),
    INDRA(25, "yoga_indra"),
    VAIDHRITI(26, "yoga_vaidhriti");

    companion object {
        fun fromIndex(index: Int): Yoga = entries[((index % 27) + 27) % 27]
    }
}

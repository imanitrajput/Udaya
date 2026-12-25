package com.samsara.udaya.data.repository

import android.content.Context
import com.samsara.udaya.data.local.db.HolidayDao
import com.samsara.udaya.data.local.db.HolidayEntity
import com.samsara.udaya.data.remote.HolidayRemoteDataSource
import com.samsara.udaya.domain.engine.HolidayResolver
import com.samsara.udaya.domain.engine.MeeusPanchangEngine
import com.samsara.udaya.domain.model.HolidayCategory
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.domain.model.LocationConfig
import com.samsara.udaya.domain.model.MonthSystem
import com.samsara.udaya.domain.model.SunriseConvention
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate

@Serializable
private data class SeedHolidayDto(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val date: String,
    val category: String,
    val regionCode: String? = null,
    val isMajor: Boolean = false
)

class HolidayRepository(
    private val context: Context,
    private val holidayDao: HolidayDao,
    private val remoteDataSource: HolidayRemoteDataSource
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (holidayDao.count() > 0) return@withContext
        val raw = runCatching {
            context.assets.open("holidays.json").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return@withContext

        val seeds = runCatching {
            json.decodeFromString<List<SeedHolidayDto>>(raw)
        }.getOrDefault(emptyList())

        val entities = seeds.mapNotNull { dto ->
            val date = runCatching { LocalDate.parse(dto.date) }.getOrNull() ?: return@mapNotNull null
            HolidayEntity(
                id = dto.id,
                title = dto.title,
                titleKey = null,
                subtitle = dto.subtitle,
                subtitleKey = null,
                dateEpochDay = date.toEpochDay(),
                category = dto.category,
                regionCode = dto.regionCode,
                isRemoteSynced = false,
                isMajor = dto.isMajor
            )
        }
        if (entities.isNotEmpty()) {
            holidayDao.upsertAll(entities)
        }
    }

    suspend fun syncRemoteHolidays(year: Int, location: LocationConfig): Boolean = withContext(Dispatchers.IO) {
        val result = remoteDataSource.fetchPublicHolidays(year, location)
        val items = result.getOrNull() ?: return@withContext false
        if (items.isNotEmpty()) {
            holidayDao.upsertAll(items.map { HolidayEntity.fromDomain(it, isRemoteSynced = true) })
        }
        true
    }

    fun observeAllStaticHolidays(): Flow<List<HolidayItem>> =
        holidayDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getHolidaysForDate(
        date: LocalDate,
        location: LocationConfig,
        monthSystem: MonthSystem,
        convention: SunriseConvention,
        enabledCategories: Set<HolidayCategory>
    ): List<HolidayItem> = withContext(Dispatchers.Default) {
        ensureSeeded()
        val staticItems = holidayDao.getRange(date.toEpochDay(), date.toEpochDay()).map { it.toDomain() }
        val panchang = MeeusPanchangEngine.calculate(date, location, convention)
        val vrats = HolidayResolver.dynamicVratsFor(panchang, monthSystem)
        (staticItems + vrats)
            .filter { item -> matchesLocationAndCategory(item, location, enabledCategories) }
            .distinctBy { "${it.date}_${it.title.lowercase()}" }
    }

    suspend fun getHolidaysForRange(
        start: LocalDate,
        end: LocalDate,
        location: LocationConfig,
        monthSystem: MonthSystem,
        convention: SunriseConvention,
        enabledCategories: Set<HolidayCategory>
    ): List<HolidayItem> = withContext(Dispatchers.Default) {
        ensureSeeded()
        val staticItems = holidayDao.getRange(start.toEpochDay(), end.toEpochDay()).map { it.toDomain() }
        val dynamicVrats = mutableListOf<HolidayItem>()
        if (HolidayCategory.HINDU_VRAT in enabledCategories) {
            var cursor = start
            while (!cursor.isAfter(end)) {
                val p = MeeusPanchangEngine.calculate(cursor, location, convention)
                dynamicVrats.addAll(HolidayResolver.dynamicVratsFor(p, monthSystem))
                cursor = cursor.plusDays(1)
            }
        }
        val merged = (staticItems + dynamicVrats)
            .filter { item -> matchesLocationAndCategory(item, location, enabledCategories) }
            .sortedWith(compareBy<HolidayItem> { it.date }.thenByDescending { it.isMajor })
            .distinctBy { "${it.date}_${it.title.lowercase()}" }

        // Avoid repeating the same dynamic vrat across two consecutive sunrise days (e.g., long Amavasya/Ekadashi)
        val deduped = mutableListOf<HolidayItem>()
        for (item in merged) {
            val isDuplicateConsecutiveVrat = item.isDynamicVrat && item.titleKey != null && deduped.any { prev ->
                prev.isDynamicVrat &&
                    prev.titleKey == item.titleKey &&
                    prev.date == item.date.minusDays(1)
            }
            if (!isDuplicateConsecutiveVrat) {
                deduped.add(item)
            }
        }
        deduped
    }

    /**
     * Shows:
     * - All enabled Hindu Vrats & Festivals
     * - All enabled India National & Regional observances
     * - Public Holidays that are truly global (regionCode == null) OR match the active location's country/region
     */
    private fun matchesLocationAndCategory(
        item: HolidayItem,
        location: LocationConfig,
        enabledCategories: Set<HolidayCategory>
    ): Boolean {
        if (item.category !in enabledCategories) return false
        if (item.category == HolidayCategory.GLOBAL_PUBLIC) {
            val code = item.regionCode ?: return true
            return code.equals(location.countryCode, ignoreCase = true) ||
                code.equals(location.regionCode, ignoreCase = true)
        }
        return true
    }
}

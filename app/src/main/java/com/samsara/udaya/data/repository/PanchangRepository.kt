package com.samsara.udaya.data.repository

import com.samsara.udaya.data.local.db.CachedPanchangEntity
import com.samsara.udaya.data.local.db.PanchangDao
import com.samsara.udaya.domain.engine.MeeusPanchangEngine
import com.samsara.udaya.domain.model.DailyPanchang
import com.samsara.udaya.domain.model.DataSource
import com.samsara.udaya.domain.model.LocationConfig
import com.samsara.udaya.domain.model.SunriseConvention
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

/**
 * Offline-first hybrid repository for daily Panchang data.
 * Serves Room-cached records first (marking SYNCED if online sync is active and recently updated,
 * otherwise CACHED/LOCAL), and computes missing dates seamlessly via [MeeusPanchangEngine].
 */
class PanchangRepository(
    private val panchangDao: PanchangDao
) {
    suspend fun getDailyPanchang(
        date: LocalDate,
        location: LocationConfig,
        convention: SunriseConvention,
        isSyncedMode: Boolean
    ): DailyPanchang = withContext(Dispatchers.Default) {
        val cached = panchangDao.getByDate(date.toEpochDay(), location.cacheKey, convention.name)
        if (cached != null) {
            return@withContext cached.toDomain(location)
        }
        val computed = MeeusPanchangEngine.calculate(date, location, convention)
        val source = if (isSyncedMode) DataSource.SYNCED else DataSource.LOCAL
        val entity = CachedPanchangEntity.fromDomain(computed.copy(dataSource = source))
        panchangDao.upsert(entity)
        computed.copy(dataSource = source)
    }

    suspend fun getMonthPanchang(
        yearMonth: YearMonth,
        location: LocationConfig,
        convention: SunriseConvention,
        isSyncedMode: Boolean
    ): Map<LocalDate, DailyPanchang> = withContext(Dispatchers.Default) {
        val start = yearMonth.atDay(1).minusDays(7)
        val end = yearMonth.atEndOfMonth().plusDays(7)
        val existing = panchangDao.getRange(
            start.toEpochDay(),
            end.toEpochDay(),
            location.cacheKey,
            convention.name
        ).associateBy { LocalDate.ofEpochDay(it.dateEpochDay) }

        val result = LinkedHashMap<LocalDate, DailyPanchang>()
        val toInsert = mutableListOf<CachedPanchangEntity>()
        val source = if (isSyncedMode) DataSource.SYNCED else DataSource.LOCAL

        var cursor = start
        while (!cursor.isAfter(end)) {
            val hit = existing[cursor]
            if (hit != null) {
                result[cursor] = hit.toDomain(location)
            } else {
                val computed = MeeusPanchangEngine.calculate(cursor, location, convention)
                    .copy(dataSource = source)
                result[cursor] = computed
                toInsert.add(CachedPanchangEntity.fromDomain(computed))
            }
            cursor = cursor.plusDays(1)
        }
        if (toInsert.isNotEmpty()) {
            panchangDao.upsertAll(toInsert)
        }
        result
    }

    suspend fun refreshMonthCache(
        yearMonth: YearMonth,
        location: LocationConfig,
        convention: SunriseConvention,
        markSynced: Boolean
    ) = withContext(Dispatchers.Default) {
        val start = yearMonth.atDay(1)
        val end = yearMonth.atEndOfMonth()
        val source = if (markSynced) DataSource.SYNCED else DataSource.LOCAL
        val toInsert = mutableListOf<CachedPanchangEntity>()
        var cursor = start
        while (!cursor.isAfter(end)) {
            val computed = MeeusPanchangEngine.calculate(cursor, location, convention)
                .copy(dataSource = source)
            toInsert.add(CachedPanchangEntity.fromDomain(computed))
            cursor = cursor.plusDays(1)
        }
        panchangDao.upsertAll(toInsert)
    }
}

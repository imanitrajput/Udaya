package com.samsara.udaya.data.local.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.samsara.udaya.domain.model.DailyPanchang
import com.samsara.udaya.domain.model.DataSource
import com.samsara.udaya.domain.model.HolidayCategory
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.domain.model.LocationConfig
import com.samsara.udaya.domain.model.LunarMonth
import com.samsara.udaya.domain.model.Nakshatra
import com.samsara.udaya.domain.model.SunriseConvention
import com.samsara.udaya.domain.model.TimeWindow
import com.samsara.udaya.domain.model.Tithi
import com.samsara.udaya.domain.model.Yoga
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "cached_panchang",
    primaryKeys = ["dateEpochDay", "locationKey", "sunriseConvention"]
)
data class CachedPanchangEntity(
    val dateEpochDay: Long,
    val locationKey: String,
    val sunriseConvention: String,
    val sunriseMs: Long,
    val sunsetMs: Long,
    val moonriseMs: Long? = null,
    val moonsetMs: Long? = null,
    val brahmaStartMs: Long,
    val brahmaEndMs: Long,
    val sandhyaStartMs: Long,
    val sandhyaEndMs: Long,
    val rahuStartMs: Long,
    val rahuEndMs: Long,
    val abhijitStartMs: Long,
    val abhijitEndMs: Long,
    val tithiNumber: Int,
    val tithiEndsAtMs: Long?,
    val nextTithiNumber: Int,
    val nakshatraIndex: Int,
    val nakshatraEndsAtMs: Long?,
    val yogaIndex: Int,
    val yogaEndsAtMs: Long?,
    val amantaMonthIndex: Int,
    val purnimantaMonthIndex: Int,
    val isAdhikaMonth: Boolean,
    val vikramSamvat: Int,
    val shakaYear: Int,
    val moonIlluminationPercent: Int,
    val isWaxing: Boolean,
    val source: String,
    val updatedAtMs: Long
) {
    fun toDomain(location: LocationConfig): DailyPanchang = DailyPanchang(
        date = LocalDate.ofEpochDay(dateEpochDay),
        location = location,
        sunrise = Instant.ofEpochMilli(sunriseMs),
        sunset = Instant.ofEpochMilli(sunsetMs),
        moonrise = moonriseMs?.let(Instant::ofEpochMilli),
        moonset = moonsetMs?.let(Instant::ofEpochMilli),
        brahmaMuhurta = TimeWindow(Instant.ofEpochMilli(brahmaStartMs), Instant.ofEpochMilli(brahmaEndMs)),
        pratahSandhya = TimeWindow(Instant.ofEpochMilli(sandhyaStartMs), Instant.ofEpochMilli(sandhyaEndMs)),
        rahuKaal = TimeWindow(Instant.ofEpochMilli(rahuStartMs), Instant.ofEpochMilli(rahuEndMs)),
        abhijitMuhurat = TimeWindow(Instant.ofEpochMilli(abhijitStartMs), Instant.ofEpochMilli(abhijitEndMs)),
        tithi = Tithi.fromNumber(tithiNumber),
        tithiEndsAt = tithiEndsAtMs?.let(Instant::ofEpochMilli),
        nextTithi = Tithi.fromNumber(nextTithiNumber),
        nakshatra = Nakshatra.fromIndex(nakshatraIndex),
        nakshatraEndsAt = nakshatraEndsAtMs?.let(Instant::ofEpochMilli),
        yoga = Yoga.fromIndex(yogaIndex),
        yogaEndsAt = yogaEndsAtMs?.let(Instant::ofEpochMilli),
        amantaMonth = LunarMonth.fromIndex(amantaMonthIndex),
        purnimantaMonth = LunarMonth.fromIndex(purnimantaMonthIndex),
        isAdhikaMonth = isAdhikaMonth,
        vikramSamvat = vikramSamvat,
        shakaYear = shakaYear,
        moonIlluminationPercent = moonIlluminationPercent,
        isWaxing = isWaxing,
        dataSource = runCatching { DataSource.valueOf(source) }.getOrDefault(DataSource.CACHED),
        sunriseConvention = runCatching { SunriseConvention.valueOf(sunriseConvention) }
            .getOrDefault(SunriseConvention.UPPER_LIMB)
    )

    companion object {
        fun fromDomain(p: DailyPanchang, updatedAtMs: Long = System.currentTimeMillis()): CachedPanchangEntity =
            CachedPanchangEntity(
                dateEpochDay = p.date.toEpochDay(),
                locationKey = p.location.cacheKey,
                sunriseConvention = p.sunriseConvention.name,
                sunriseMs = p.sunrise.toEpochMilli(),
                sunsetMs = p.sunset.toEpochMilli(),
                moonriseMs = p.moonrise?.toEpochMilli(),
                moonsetMs = p.moonset?.toEpochMilli(),
                brahmaStartMs = p.brahmaMuhurta.start.toEpochMilli(),
                brahmaEndMs = p.brahmaMuhurta.end.toEpochMilli(),
                sandhyaStartMs = p.pratahSandhya.start.toEpochMilli(),
                sandhyaEndMs = p.pratahSandhya.end.toEpochMilli(),
                rahuStartMs = p.rahuKaal.start.toEpochMilli(),
                rahuEndMs = p.rahuKaal.end.toEpochMilli(),
                abhijitStartMs = p.abhijitMuhurat.start.toEpochMilli(),
                abhijitEndMs = p.abhijitMuhurat.end.toEpochMilli(),
                tithiNumber = p.tithi.number,
                tithiEndsAtMs = p.tithiEndsAt?.toEpochMilli(),
                nextTithiNumber = p.nextTithi.number,
                nakshatraIndex = p.nakshatra.index,
                nakshatraEndsAtMs = p.nakshatraEndsAt?.toEpochMilli(),
                yogaIndex = p.yoga.index,
                yogaEndsAtMs = p.yogaEndsAt?.toEpochMilli(),
                amantaMonthIndex = p.amantaMonth.index,
                purnimantaMonthIndex = p.purnimantaMonth.index,
                isAdhikaMonth = p.isAdhikaMonth,
                vikramSamvat = p.vikramSamvat,
                shakaYear = p.shakaYear,
                moonIlluminationPercent = p.moonIlluminationPercent,
                isWaxing = p.isWaxing,
                source = p.dataSource.name,
                updatedAtMs = updatedAtMs
            )
    }
}

@Entity(tableName = "holidays")
data class HolidayEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleKey: String?,
    val subtitle: String,
    val subtitleKey: String?,
    val dateEpochDay: Long,
    val category: String,
    val regionCode: String?,
    val isRemoteSynced: Boolean = false,
    val isMajor: Boolean = false
) {
    fun toDomain(): HolidayItem = HolidayItem(
        id = id,
        title = title,
        titleKey = titleKey,
        subtitle = subtitle,
        subtitleKey = subtitleKey,
        date = LocalDate.ofEpochDay(dateEpochDay),
        category = runCatching { HolidayCategory.valueOf(category) }.getOrDefault(HolidayCategory.GLOBAL_PUBLIC),
        regionCode = regionCode,
        isMajor = isMajor
    )

    companion object {
        fun fromDomain(h: HolidayItem, isRemoteSynced: Boolean = false): HolidayEntity = HolidayEntity(
            id = h.id,
            title = h.title,
            titleKey = h.titleKey,
            subtitle = h.subtitle,
            subtitleKey = h.subtitleKey,
            dateEpochDay = h.date.toEpochDay(),
            category = h.category.name,
            regionCode = h.regionCode,
            isRemoteSynced = isRemoteSynced,
            isMajor = h.isMajor
        )
    }
}

@Dao
interface PanchangDao {
    @Query(
        "SELECT * FROM cached_panchang WHERE dateEpochDay = :epochDay AND locationKey = :locationKey AND sunriseConvention = :convention LIMIT 1"
    )
    suspend fun getByDate(epochDay: Long, locationKey: String, convention: String): CachedPanchangEntity?

    @Query(
        "SELECT * FROM cached_panchang WHERE dateEpochDay BETWEEN :startDay AND :endDay AND locationKey = :locationKey AND sunriseConvention = :convention ORDER BY dateEpochDay ASC"
    )
    suspend fun getRange(startDay: Long, endDay: Long, locationKey: String, convention: String): List<CachedPanchangEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CachedPanchangEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CachedPanchangEntity)
}

@Dao
interface HolidayDao {
    @Query("SELECT COUNT(*) FROM holidays")
    suspend fun count(): Int

    @Query("SELECT * FROM holidays WHERE dateEpochDay BETWEEN :startDay AND :endDay ORDER BY dateEpochDay ASC")
    fun observeRange(startDay: Long, endDay: Long): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays WHERE dateEpochDay BETWEEN :startDay AND :endDay ORDER BY dateEpochDay ASC")
    suspend fun getRange(startDay: Long, endDay: Long): List<HolidayEntity>

    @Query("SELECT * FROM holidays ORDER BY dateEpochDay ASC")
    fun observeAll(): Flow<List<HolidayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<HolidayEntity>)
}

@Database(
    entities = [CachedPanchangEntity::class, HolidayEntity::class],
    version = 2,
    exportSchema = false
)
abstract class UdayaDatabase : RoomDatabase() {
    abstract fun panchangDao(): PanchangDao
    abstract fun holidayDao(): HolidayDao

    companion object {
        @Volatile
        private var instance: UdayaDatabase? = null

        fun getInstance(context: Context): UdayaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    UdayaDatabase::class.java,
                    "udaya_panchang.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}

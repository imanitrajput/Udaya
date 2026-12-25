package com.samsara.udaya.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.samsara.udaya.domain.model.AppLanguage
import com.samsara.udaya.domain.model.HolidayCategory
import com.samsara.udaya.domain.model.LocationConfig
import com.samsara.udaya.domain.model.MonthSystem
import com.samsara.udaya.domain.model.SunriseConvention
import com.samsara.udaya.domain.model.ThemeMode
import com.samsara.udaya.domain.model.WidgetThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.udayaDataStore: DataStore<Preferences> by preferencesDataStore(name = "udaya_prefs")

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val useDynamicColor: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val widgetThemeMode: WidgetThemeMode = WidgetThemeMode.DARK,
    val location: LocationConfig = LocationConfig.INDIA_DEFAULT,
    val savedDetectedLocation: LocationConfig? = null,
    val monthSystem: MonthSystem = MonthSystem.PURNIMANTA,
    val sunriseConvention: SunriseConvention = SunriseConvention.UPPER_LIMB,
    val onlineSyncEnabled: Boolean = true,
    val enabledCategories: Set<HolidayCategory> = HolidayCategory.entries.toSet(),
    val lastSyncedEpochMs: Long? = null
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_tag")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WIDGET_THEME_MODE = stringPreferencesKey("widget_theme_mode")
        val MONTH_SYSTEM = stringPreferencesKey("month_system")
        val SUNRISE_CONVENTION = stringPreferencesKey("sunrise_convention")
        val ONLINE_SYNC_ENABLED = booleanPreferencesKey("online_sync_enabled")
        val ENABLED_CATEGORIES = stringSetPreferencesKey("enabled_categories")
        val LAST_SYNCED_MS = longPreferencesKey("last_synced_ms")

        val LOC_ID = stringPreferencesKey("loc_id")
        val LOC_NAME = stringPreferencesKey("loc_name")
        val LOC_REGION_LABEL = stringPreferencesKey("loc_region_label")
        val LOC_COUNTRY = stringPreferencesKey("loc_country")
        val LOC_REGION_CODE = stringPreferencesKey("loc_region_code")
        val LOC_LAT = doublePreferencesKey("loc_lat")
        val LOC_LON = doublePreferencesKey("loc_lon")
        val LOC_ZONE = stringPreferencesKey("loc_zone")
        val LOC_AUTO = booleanPreferencesKey("loc_auto")

        val SAVED_LOC_ID = stringPreferencesKey("saved_loc_id")
        val SAVED_LOC_NAME = stringPreferencesKey("saved_loc_name")
        val SAVED_LOC_REGION_LABEL = stringPreferencesKey("saved_loc_region_label")
        val SAVED_LOC_COUNTRY = stringPreferencesKey("saved_loc_country")
        val SAVED_LOC_REGION_CODE = stringPreferencesKey("saved_loc_region_code")
        val SAVED_LOC_LAT = doublePreferencesKey("saved_loc_lat")
        val SAVED_LOC_LON = doublePreferencesKey("saved_loc_lon")
        val SAVED_LOC_ZONE = stringPreferencesKey("saved_loc_zone")
    }

    val preferencesFlow: Flow<UserPreferences> = context.udayaDataStore.data.map { prefs ->
        val defaultLoc = LocationConfig.INDIA_DEFAULT
        val loc = LocationConfig(
            id = prefs[Keys.LOC_ID] ?: defaultLoc.id,
            name = prefs[Keys.LOC_NAME] ?: defaultLoc.name,
            regionLabel = prefs[Keys.LOC_REGION_LABEL] ?: defaultLoc.regionLabel,
            countryCode = prefs[Keys.LOC_COUNTRY] ?: defaultLoc.countryCode,
            regionCode = prefs[Keys.LOC_REGION_CODE] ?: defaultLoc.regionCode,
            latitude = prefs[Keys.LOC_LAT] ?: defaultLoc.latitude,
            longitude = prefs[Keys.LOC_LON] ?: defaultLoc.longitude,
            zoneId = prefs[Keys.LOC_ZONE] ?: defaultLoc.zoneId,
            isAutoDetected = prefs[Keys.LOC_AUTO] ?: false
        )

        val savedDetected = if (prefs[Keys.SAVED_LOC_ID] != null && prefs[Keys.SAVED_LOC_LAT] != null && prefs[Keys.SAVED_LOC_LON] != null) {
            LocationConfig(
                id = prefs[Keys.SAVED_LOC_ID]!!,
                name = prefs[Keys.SAVED_LOC_NAME] ?: "Saved Location",
                regionLabel = prefs[Keys.SAVED_LOC_REGION_LABEL].orEmpty(),
                countryCode = prefs[Keys.SAVED_LOC_COUNTRY] ?: "IN",
                regionCode = prefs[Keys.SAVED_LOC_REGION_CODE] ?: "IN",
                latitude = prefs[Keys.SAVED_LOC_LAT]!!,
                longitude = prefs[Keys.SAVED_LOC_LON]!!,
                zoneId = prefs[Keys.SAVED_LOC_ZONE] ?: defaultLoc.zoneId,
                isAutoDetected = true
            )
        } else null

        val categories = prefs[Keys.ENABLED_CATEGORIES]?.mapNotNull { name ->
            runCatching { HolidayCategory.valueOf(name) }.getOrNull()
        }?.toSet() ?: HolidayCategory.entries.toSet()

        UserPreferences(
            language = AppLanguage.fromTag(prefs[Keys.LANGUAGE]),
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: true,
            themeMode = runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: "DARK") }
                .getOrDefault(ThemeMode.DARK),
            widgetThemeMode = runCatching { WidgetThemeMode.valueOf(prefs[Keys.WIDGET_THEME_MODE] ?: "DARK") }
                .getOrDefault(WidgetThemeMode.DARK),
            location = loc,
            savedDetectedLocation = savedDetected,
            monthSystem = runCatching { MonthSystem.valueOf(prefs[Keys.MONTH_SYSTEM] ?: "PURNIMANTA") }
                .getOrDefault(MonthSystem.PURNIMANTA),
            sunriseConvention = runCatching {
                SunriseConvention.valueOf(prefs[Keys.SUNRISE_CONVENTION] ?: "UPPER_LIMB")
            }.getOrDefault(SunriseConvention.UPPER_LIMB),
            onlineSyncEnabled = prefs[Keys.ONLINE_SYNC_ENABLED] ?: true,
            enabledCategories = categories,
            lastSyncedEpochMs = prefs[Keys.LAST_SYNCED_MS]
        )
    }

    suspend fun currentPreferences(): UserPreferences = preferencesFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.udayaDataStore.edit { it[Keys.LANGUAGE] = language.tag }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.udayaDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.udayaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setWidgetThemeMode(mode: WidgetThemeMode) {
        context.udayaDataStore.edit { it[Keys.WIDGET_THEME_MODE] = mode.name }
    }

    suspend fun setMonthSystem(system: MonthSystem) {
        context.udayaDataStore.edit { it[Keys.MONTH_SYSTEM] = system.name }
    }

    suspend fun setSunriseConvention(convention: SunriseConvention) {
        context.udayaDataStore.edit { it[Keys.SUNRISE_CONVENTION] = convention.name }
    }

    suspend fun setOnlineSyncEnabled(enabled: Boolean) {
        context.udayaDataStore.edit { it[Keys.ONLINE_SYNC_ENABLED] = enabled }
    }

    suspend fun toggleCategory(category: HolidayCategory, enabled: Boolean) {
        context.udayaDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_CATEGORIES]?.toMutableSet()
                ?: HolidayCategory.entries.map { it.name }.toMutableSet()
            if (enabled) current.add(category.name) else current.remove(category.name)
            prefs[Keys.ENABLED_CATEGORIES] = current
        }
    }

    suspend fun setLocation(location: LocationConfig) {
        context.udayaDataStore.edit { prefs ->
            prefs[Keys.LOC_ID] = location.id
            prefs[Keys.LOC_NAME] = location.name
            prefs[Keys.LOC_REGION_LABEL] = location.regionLabel
            prefs[Keys.LOC_COUNTRY] = location.countryCode
            prefs[Keys.LOC_REGION_CODE] = location.regionCode
            prefs[Keys.LOC_LAT] = location.latitude
            prefs[Keys.LOC_LON] = location.longitude
            prefs[Keys.LOC_ZONE] = location.zoneId
            prefs[Keys.LOC_AUTO] = location.isAutoDetected
            if (location.isAutoDetected) {
                prefs[Keys.SAVED_LOC_ID] = location.id
                prefs[Keys.SAVED_LOC_NAME] = location.name
                prefs[Keys.SAVED_LOC_REGION_LABEL] = location.regionLabel
                prefs[Keys.SAVED_LOC_COUNTRY] = location.countryCode
                prefs[Keys.SAVED_LOC_REGION_CODE] = location.regionCode
                prefs[Keys.SAVED_LOC_LAT] = location.latitude
                prefs[Keys.SAVED_LOC_LON] = location.longitude
                prefs[Keys.SAVED_LOC_ZONE] = location.zoneId
            }
        }
    }

    suspend fun setLastSynced(epochMs: Long) {
        context.udayaDataStore.edit { it[Keys.LAST_SYNCED_MS] = epochMs }
    }
}

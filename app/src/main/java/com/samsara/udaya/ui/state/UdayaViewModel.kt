package com.samsara.udaya.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.samsara.udaya.UdayaApplication
import com.samsara.udaya.data.local.prefs.UserPreferences
import com.samsara.udaya.domain.model.AppLanguage
import com.samsara.udaya.domain.model.DailyPanchang
import com.samsara.udaya.domain.model.HolidayCategory
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.domain.model.LocationConfig
import com.samsara.udaya.domain.model.MonthSystem
import com.samsara.udaya.domain.model.SunriseConvention
import com.samsara.udaya.domain.model.ThemeMode
import com.samsara.udaya.domain.model.WidgetThemeMode
import com.samsara.udaya.util.LocaleHelper
import com.samsara.udaya.widget.WidgetUpdateScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class UdayaUiState(
    val prefs: UserPreferences = UserPreferences(),
    val todayPanchang: DailyPanchang? = null,
    val todayObservances: List<HolidayItem> = emptyList(),
    val selectedMonth: YearMonth = YearMonth.now(),
    val monthPanchang: Map<LocalDate, DailyPanchang> = emptyMap(),
    val monthHolidays: Map<LocalDate, List<HolidayItem>> = emptyMap(),
    val selectedDate: LocalDate = LocalDate.now(),
    val yearlyHolidays: List<HolidayItem> = emptyList(),
    val bundledCities: List<LocationConfig> = emptyList(),
    val isSyncing: Boolean = false,
    val showCityPicker: Boolean = false,
    val locationPermissionDenied: Boolean = false
)

class UdayaViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as UdayaApplication
    private val container = app.container
    private val prefsRepo = container.preferencesRepository
    private val panchangRepo = container.panchangRepository
    private val holidayRepo = container.holidayRepository
    private val locationRepo = container.locationRepository

    private val _uiState = MutableStateFlow(UdayaUiState())
    val uiState: StateFlow<UdayaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val cities = locationRepo.getBundledCities()
            _uiState.update { it.copy(bundledCities = cities) }
        }
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                val today = LocalDate.now(prefs.location.javaZoneId)
                _uiState.update { state ->
                    state.copy(
                        prefs = prefs,
                        selectedDate = if (state.todayPanchang == null) today else state.selectedDate
                    )
                }
                loadAllData(prefs)
            }
        }
    }

    private suspend fun loadAllData(prefs: UserPreferences) {
        val zone = prefs.location.javaZoneId
        val today = LocalDate.now(zone)
        val isSyncedMode = prefs.onlineSyncEnabled && prefs.lastSyncedEpochMs != null

        val todayPanchang = panchangRepo.getDailyPanchang(
            date = today,
            location = prefs.location,
            convention = prefs.sunriseConvention,
            isSyncedMode = isSyncedMode
        )

        val upcomingObservances = holidayRepo.getHolidaysForRange(
            start = today,
            end = today.plusDays(40),
            location = prefs.location,
            monthSystem = prefs.monthSystem,
            convention = prefs.sunriseConvention,
            enabledCategories = prefs.enabledCategories
        ).take(8)

        val month = _uiState.value.selectedMonth
        val monthMap = panchangRepo.getMonthPanchang(
            yearMonth = month,
            location = prefs.location,
            convention = prefs.sunriseConvention,
            isSyncedMode = isSyncedMode
        )
        val monthHolidays = holidayRepo.getHolidaysForRange(
            start = month.atDay(1).minusDays(7),
            end = month.atEndOfMonth().plusDays(7),
            location = prefs.location,
            monthSystem = prefs.monthSystem,
            convention = prefs.sunriseConvention,
            enabledCategories = prefs.enabledCategories
        ).groupBy { it.date }

        val yearStart = today.minusMonths(1).withDayOfMonth(1)
        val yearEnd = yearStart.plusMonths(13).withDayOfMonth(1).minusDays(1)
        val yearly = holidayRepo.getHolidaysForRange(
            start = yearStart,
            end = yearEnd,
            location = prefs.location,
            monthSystem = prefs.monthSystem,
            convention = prefs.sunriseConvention,
            enabledCategories = prefs.enabledCategories
        )

        _uiState.update {
            it.copy(
                todayPanchang = todayPanchang,
                todayObservances = upcomingObservances,
                monthPanchang = monthMap,
                monthHolidays = monthHolidays,
                yearlyHolidays = yearly
            )
        }
    }

    fun selectMonth(yearMonth: YearMonth) {
        _uiState.update { it.copy(selectedMonth = yearMonth) }
        viewModelScope.launch {
            val prefs = _uiState.value.prefs
            val isSyncedMode = prefs.onlineSyncEnabled && prefs.lastSyncedEpochMs != null
            val monthMap = panchangRepo.getMonthPanchang(
                yearMonth = yearMonth,
                location = prefs.location,
                convention = prefs.sunriseConvention,
                isSyncedMode = isSyncedMode
            )
            val holidays = holidayRepo.getHolidaysForRange(
                start = yearMonth.atDay(1).minusDays(7),
                end = yearMonth.atEndOfMonth().plusDays(7),
                location = prefs.location,
                monthSystem = prefs.monthSystem,
                convention = prefs.sunriseConvention,
                enabledCategories = prefs.enabledCategories
            ).groupBy { it.date }
            _uiState.update { it.copy(monthPanchang = monthMap, monthHolidays = holidays) }
        }
    }

    fun selectDate(date: LocalDate) {
        val targetMonth = YearMonth.from(date)
        val needsMonthLoad = targetMonth != _uiState.value.selectedMonth
        _uiState.update { it.copy(selectedDate = date, selectedMonth = targetMonth) }
        if (needsMonthLoad) {
            selectMonth(targetMonth)
        }
    }

    fun toggleMonthSystem() {
        val next = if (_uiState.value.prefs.monthSystem == MonthSystem.PURNIMANTA) {
            MonthSystem.AMANTA
        } else {
            MonthSystem.PURNIMANTA
        }
        setMonthSystem(next)
    }

    fun setMonthSystem(system: MonthSystem) {
        viewModelScope.launch {
            prefsRepo.setMonthSystem(system)
            WidgetUpdateScheduler.updateWidgetsNow(app)
        }
    }

    fun setSunriseConvention(convention: SunriseConvention) {
        viewModelScope.launch {
            prefsRepo.setSunriseConvention(convention)
            WidgetUpdateScheduler.updateWidgetsNow(app)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
            LocaleHelper.applyAppLanguage(app, language)
            WidgetUpdateScheduler.updateWidgetsNow(app)
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUseDynamicColor(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setWidgetThemeMode(mode: WidgetThemeMode) {
        viewModelScope.launch {
            prefsRepo.setWidgetThemeMode(mode)
            WidgetUpdateScheduler.updateWidgetsNow(app)
        }
    }

    fun cycleThemeQuick() {
        val current = _uiState.value.prefs.themeMode
        val next = if (current == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun setOnlineSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setOnlineSyncEnabled(enabled)
            if (enabled) syncNow()
        }
    }

    fun toggleCategory(category: HolidayCategory, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.toggleCategory(category, enabled)
            WidgetUpdateScheduler.updateWidgetsNow(app)
        }
    }

    fun setCityPickerVisible(visible: Boolean) {
        _uiState.update { it.copy(showCityPicker = visible, locationPermissionDenied = false) }
    }

    fun selectCity(city: LocationConfig) {
        _uiState.update { it.copy(showCityPicker = false, locationPermissionDenied = false) }
        viewModelScope.launch {
            prefsRepo.setLocation(city)
            WidgetUpdateScheduler.updateWidgetsNow(app)
            WidgetUpdateScheduler.scheduleNext(app)
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (!granted) {
            _uiState.update { it.copy(locationPermissionDenied = true) }
            return
        }
        viewModelScope.launch {
            val detected = locationRepo.detectCoarseLocation()
            if (detected != null) {
                prefsRepo.setLocation(detected)
                _uiState.update { it.copy(showCityPicker = false, locationPermissionDenied = false) }
                if (prefsRepo.currentPreferences().onlineSyncEnabled) {
                    syncNow()
                }
                WidgetUpdateScheduler.updateWidgetsNow(app)
                WidgetUpdateScheduler.scheduleNext(app)
            } else {
                _uiState.update { it.copy(locationPermissionDenied = true) }
            }
        }
    }

    fun syncNow() {
        if (_uiState.value.isSyncing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val prefs = _uiState.value.prefs
            val year = LocalDate.now(prefs.location.javaZoneId).year
            val syncedCurrent = holidayRepo.syncRemoteHolidays(year, prefs.location)
            val syncedNext = holidayRepo.syncRemoteHolidays(year + 1, prefs.location)
            val success = syncedCurrent || syncedNext
            if (success) {
                prefsRepo.setLastSynced(System.currentTimeMillis())
            }
            panchangRepo.refreshMonthCache(
                yearMonth = _uiState.value.selectedMonth,
                location = prefs.location,
                convention = prefs.sunriseConvention,
                markSynced = success
            )
            loadAllData(prefsRepo.currentPreferences())
            WidgetUpdateScheduler.updateWidgetsNow(app)
            _uiState.update { it.copy(isSyncing = false) }
        }
    }
}

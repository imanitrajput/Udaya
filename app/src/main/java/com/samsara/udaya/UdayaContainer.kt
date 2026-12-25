package com.samsara.udaya

import android.content.Context
import com.samsara.udaya.data.local.db.UdayaDatabase
import com.samsara.udaya.data.local.prefs.UserPreferencesRepository
import com.samsara.udaya.data.remote.NagerDateHolidayClient
import com.samsara.udaya.data.repository.HolidayRepository
import com.samsara.udaya.data.repository.LocationRepository
import com.samsara.udaya.data.repository.PanchangRepository

class UdayaContainer(context: Context) {
    private val appContext = context.applicationContext
    val database = UdayaDatabase.getInstance(appContext)
    val preferencesRepository = UserPreferencesRepository(appContext)
    val locationRepository = LocationRepository(appContext)
    val panchangRepository = PanchangRepository(database.panchangDao())
    val holidayRepository = HolidayRepository(
        context = appContext,
        holidayDao = database.holidayDao(),
        remoteDataSource = NagerDateHolidayClient()
    )
}

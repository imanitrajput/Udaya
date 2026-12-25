package com.samsara.udaya

import android.app.Application
import com.samsara.udaya.widget.WidgetUpdateScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class UdayaApplication : Application() {

    lateinit var container: UdayaContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = UdayaContainer(this)
        appScope.launch {
            container.holidayRepository.ensureSeeded()
            WidgetUpdateScheduler.scheduleNext(this@UdayaApplication)
        }
    }
}

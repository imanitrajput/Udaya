package com.samsara.udaya.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.samsara.udaya.UdayaApplication
import com.samsara.udaya.domain.engine.MeeusPanchangEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class WidgetUpdateWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        WidgetUpdateScheduler.updateWidgetsNow(applicationContext)
        WidgetUpdateScheduler.scheduleNext(applicationContext)
        return Result.success()
    }
}

object WidgetUpdateScheduler {
    private const val UNIQUE_WORK_NAME = "udaya_widget_refresh"

    suspend fun updateWidgetsNow(context: Context) {
        runCatching { CompactTithiWidget().updateAll(context) }
        runCatching { DailyPanchangWidget().updateAll(context) }
        runCatching { SunMoonStripWidget().updateAll(context) }
        runCatching { PanchangForecastWidget().updateAll(context) }
    }

    /**
     * Schedules the next widget refresh right after the earlier of:
     * - local midnight + 1 minute
     * - local sunrise + 2 minutes (today or tomorrow)
     */
    suspend fun scheduleNext(context: Context) {
        val app = context.applicationContext as? UdayaApplication ?: return
        val prefs = app.container.preferencesRepository.currentPreferences()
        val zone = prefs.location.javaZoneId
        val now = Instant.now()
        val today = LocalDate.now(zone)

        val todaySunrise = MeeusPanchangEngine
            .calculate(today, prefs.location, prefs.sunriseConvention)
            .sunrise
            .plus(Duration.ofMinutes(2))

        val tomorrowMidnight = today.plusDays(1)
            .atStartOfDay(zone)
            .toInstant()
            .plus(Duration.ofMinutes(1))

        val nextTrigger = listOf(todaySunrise, tomorrowMidnight)
            .filter { it.isAfter(now.plusSeconds(30)) }
            .minOrNull()
            ?: now.plus(Duration.ofHours(6))

        val delayMinutes = Duration.between(now, nextTrigger).toMinutes().coerceAtLeast(1L)

        val request = OneTimeWorkRequestBuilder<WidgetUpdateWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}

class WidgetSystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WidgetUpdateScheduler.updateWidgetsNow(context)
                WidgetUpdateScheduler.scheduleNext(context)
            } finally {
                pending.finish()
            }
        }
    }
}

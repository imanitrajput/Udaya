package com.samsara.udaya.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import com.samsara.udaya.MainActivity
import com.samsara.udaya.R
import com.samsara.udaya.UdayaApplication
import com.samsara.udaya.domain.model.WidgetThemeMode
import com.samsara.udaya.ui.components.lunarPhaseDrawableRes
import com.samsara.udaya.util.LocaleHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

internal enum class WidgetKind {
    STRIP_4X1,
    COMPACT_2X2,
    DAILY_4X2,
    FORECAST_4X3
}

private data class NativeWidgetColors(
    val bgRes: Int,
    val tileRes: Int,
    val badgeRes: Int,
    val primary: Int,
    val onSurface: Int,
    val onSurfaceVariant: Int,
    val badgeText: Int
)

private fun nativeColorsFor(mode: WidgetThemeMode): NativeWidgetColors = when (mode) {
    WidgetThemeMode.LIGHT -> NativeWidgetColors(
        bgRes = R.drawable.widget_bg_light,
        tileRes = R.drawable.widget_tile_light,
        badgeRes = R.drawable.widget_badge_light,
        primary = Color.parseColor("#954A16"),
        onSurface = Color.parseColor("#221A16"),
        onSurfaceVariant = Color.parseColor("#54433A"),
        badgeText = Color.parseColor("#4A2916")
    )
    WidgetThemeMode.DARK -> NativeWidgetColors(
        bgRes = R.drawable.widget_bg_dark,
        tileRes = R.drawable.widget_tile_dark,
        badgeRes = R.drawable.widget_badge_dark,
        primary = Color.parseColor("#FFC5A6"),
        onSurface = Color.parseColor("#FFF1E6"),
        onSurfaceVariant = Color.parseColor("#DAC2B6"),
        badgeText = Color.parseColor("#FFD6A5")
    )
    WidgetThemeMode.TRANSPARENT -> NativeWidgetColors(
        bgRes = R.drawable.widget_bg_transparent,
        tileRes = R.drawable.widget_tile_transparent,
        badgeRes = R.drawable.widget_badge_transparent,
        primary = Color.parseColor("#FFE0BE"),
        onSurface = Color.WHITE,
        onSurfaceVariant = Color.parseColor("#F5F0EC"),
        badgeText = Color.WHITE
    )
}

internal object WidgetRenderer {

    suspend fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        listOf(
            SunMoonStripWidgetReceiver::class.java to WidgetKind.STRIP_4X1,
            CompactTithiWidgetReceiver::class.java to WidgetKind.COMPACT_2X2,
            DailyPanchangWidgetReceiver::class.java to WidgetKind.DAILY_4X2,
            PanchangForecastWidgetReceiver::class.java to WidgetKind.FORECAST_4X3
        ).forEach { (cls, kind) ->
            val ids = manager.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                updateIds(context, manager, ids, kind)
            }
        }
    }

    suspend fun updateIds(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray,
        kind: WidgetKind
    ) {
        val app = context.applicationContext as? UdayaApplication ?: return
        val prefs = app.container.preferencesRepository.currentPreferences()
        val lang = resolveWidgetLanguage(prefs.language)
        val lCtx = LocaleHelper.localizedContext(context, lang)
        val zone = prefs.location.javaZoneId
        val today = LocalDate.now(zone)
        val mode = prefs.widgetThemeMode
        val isTransparent = mode == WidgetThemeMode.TRANSPARENT
        val c = nativeColorsFor(mode)

        val panchang = app.container.panchangRepository.getDailyPanchang(
            date = today,
            location = prefs.location,
            convention = prefs.sunriseConvention,
            isSyncedMode = prefs.onlineSyncEnabled && prefs.lastSyncedEpochMs != null
        )

        val tithiLabel = LocaleHelper.tithiName(lCtx, panchang.tithi)
        val monthLabel = LocaleHelper.monthName(
            lCtx,
            panchang.lunarMonthFor(prefs.monthSystem),
            panchang.isAdhikaMonth
        )
        val moonRes = lunarPhaseDrawableRes(panchang.moonIlluminationPercent, panchang.isWaxing)
        val noMoon = lCtx.getString(R.string.no_moon_event)
        val sunriseText = LocaleHelper.formatTime(panchang.sunrise, zone)
        val sunsetText = LocaleHelper.formatTime(panchang.sunset, zone)
        val moonriseText = panchang.moonrise?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon
        val moonsetText = panchang.moonset?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            kind.ordinal,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val rv = when (kind) {
            WidgetKind.STRIP_4X1 -> {
                val layoutId = if (isTransparent) {
                    R.layout.widget_sun_moon_strip_transparent
                } else {
                    R.layout.widget_sun_moon_strip
                }
                RemoteViews(context.packageName, layoutId).apply {
                    setInt(R.id.widget_root, "setBackgroundResource", c.bgRes)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    setImageViewResource(R.id.widget_moon_icon, moonRes)
                    setTextViewText(R.id.widget_tithi, tithiLabel)
                    setTextColor(R.id.widget_tithi, c.onSurface)
                    setTextViewText(R.id.widget_date, LocaleHelper.formatDateShort(panchang.date, lang))
                    setTextColor(R.id.widget_date, c.onSurfaceVariant)
                    setTextViewText(R.id.widget_sunrise, "☀ $sunriseText")
                    setTextColor(R.id.widget_sunrise, c.primary)
                    setTextViewText(R.id.widget_moonrise, "☽ $moonriseText")
                    setTextColor(R.id.widget_moonrise, c.onSurfaceVariant)
                }
            }

            WidgetKind.COMPACT_2X2 -> {
                val layoutId = if (isTransparent) {
                    R.layout.widget_compact_tithi_transparent
                } else {
                    R.layout.widget_compact_tithi
                }
                RemoteViews(context.packageName, layoutId).apply {
                    setInt(R.id.widget_root, "setBackgroundResource", c.bgRes)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    setImageViewResource(R.id.widget_moon_icon, moonRes)
                    setTextViewText(R.id.widget_date, LocaleHelper.formatDateShort(panchang.date, lang))
                    setTextColor(R.id.widget_date, c.primary)
                    setTextViewText(R.id.widget_month, monthLabel)
                    setTextColor(R.id.widget_month, c.onSurfaceVariant)
                    setTextViewText(R.id.widget_tithi, tithiLabel)
                    setTextColor(R.id.widget_tithi, c.onSurface)
                }
            }

            WidgetKind.DAILY_4X2 -> {
                val observances = app.container.holidayRepository.getHolidaysForDate(
                    date = today,
                    location = prefs.location,
                    monthSystem = prefs.monthSystem,
                    convention = prefs.sunriseConvention,
                    enabledCategories = prefs.enabledCategories
                )
                val badgeTitle = observances.firstOrNull()?.let { LocaleHelper.holidayTitle(lCtx, it) }
                val endsText = panchang.tithiEndsAt?.let {
                    lCtx.getString(R.string.ends_at, LocaleHelper.formatTime(it, zone))
                }.orEmpty()
                val layoutId = if (isTransparent) {
                    R.layout.widget_daily_panchang_transparent
                } else {
                    R.layout.widget_daily_panchang
                }
                RemoteViews(context.packageName, layoutId).apply {
                    setInt(R.id.widget_root, "setBackgroundResource", c.bgRes)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    setTextViewText(
                        R.id.widget_date,
                        "${LocaleHelper.formatDateLong(panchang.date, lang)} · ${prefs.location.name}"
                    )
                    setTextColor(R.id.widget_date, c.primary)
                    setTextViewText(R.id.widget_tithi, tithiLabel)
                    setTextColor(R.id.widget_tithi, c.onSurface)
                    setTextViewText(R.id.widget_ends, endsText)
                    setTextColor(R.id.widget_ends, c.onSurfaceVariant)
                    setViewVisibility(R.id.widget_ends, if (endsText.isNotBlank()) View.VISIBLE else View.GONE)
                    setTextViewText(R.id.widget_month, monthLabel)
                    setTextColor(R.id.widget_month, c.onSurfaceVariant)
                    setTextViewText(R.id.widget_sun_range, "☀ $sunriseText – $sunsetText")
                    setTextColor(R.id.widget_sun_range, c.onSurfaceVariant)
                    if (!badgeTitle.isNullOrBlank()) {
                        setViewVisibility(R.id.widget_badge, View.VISIBLE)
                        setInt(R.id.widget_badge, "setBackgroundResource", c.badgeRes)
                        setTextViewText(R.id.widget_badge, badgeTitle)
                        setTextColor(R.id.widget_badge, c.badgeText)
                    } else {
                        setViewVisibility(R.id.widget_badge, View.GONE)
                    }
                }
            }

            WidgetKind.FORECAST_4X3 -> {
                val upcoming = app.container.holidayRepository.getHolidaysForRange(
                    start = today,
                    end = today.plusDays(30),
                    location = prefs.location,
                    monthSystem = prefs.monthSystem,
                    convention = prefs.sunriseConvention,
                    enabledCategories = prefs.enabledCategories
                ).take(2)
                val rahuLine = "${lCtx.getString(R.string.rahu_kaal)}: ${
                    LocaleHelper.formatTime(panchang.rahuKaal.start, zone)
                }–${LocaleHelper.formatTime(panchang.rahuKaal.end, zone)}"
                val layoutId = if (isTransparent) {
                    R.layout.widget_panchang_forecast_transparent
                } else {
                    R.layout.widget_panchang_forecast
                }
                RemoteViews(context.packageName, layoutId).apply {
                    setInt(R.id.widget_root, "setBackgroundResource", c.bgRes)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    setInt(R.id.widget_tile, "setBackgroundResource", c.tileRes)
                    setImageViewResource(R.id.widget_moon_icon, moonRes)
                    setTextViewText(
                        R.id.widget_date,
                        "${LocaleHelper.formatDateLong(today, lang)} · ${prefs.location.name}"
                    )
                    setTextColor(R.id.widget_date, c.primary)
                    setTextViewText(R.id.widget_tithi, tithiLabel)
                    setTextColor(R.id.widget_tithi, c.onSurface)
                    setTextViewText(R.id.widget_month, monthLabel)
                    setTextColor(R.id.widget_month, c.onSurfaceVariant)
                    setTextViewText(R.id.widget_sun_line, "☀ $sunriseText – $sunsetText")
                    setTextColor(R.id.widget_sun_line, c.onSurface)
                    setTextViewText(R.id.widget_moon_line, "☽ $moonriseText · $moonsetText")
                    setTextColor(R.id.widget_moon_line, c.onSurfaceVariant)
                    setTextViewText(R.id.widget_rahu, rahuLine)
                    setTextColor(R.id.widget_rahu, c.onSurfaceVariant)

                    val row1 = upcoming.getOrNull(0)
                    if (row1 != null) {
                        val star = if (row1.isMajor) "★ " else ""
                        val d = if (row1.date == today) lCtx.getString(R.string.today_label)
                        else LocaleHelper.formatDayMonth(row1.date, lang)
                        setViewVisibility(R.id.widget_upcoming_1, View.VISIBLE)
                        setTextViewText(R.id.widget_upcoming_1_title, "$star${LocaleHelper.holidayTitle(lCtx, row1)}")
                        setTextColor(R.id.widget_upcoming_1_title, c.onSurface)
                        setTextViewText(R.id.widget_upcoming_1_date, d)
                        setTextColor(R.id.widget_upcoming_1_date, c.primary)
                    } else {
                        setViewVisibility(R.id.widget_upcoming_1, View.GONE)
                    }

                    val row2 = upcoming.getOrNull(1)
                    if (row2 != null) {
                        val star = if (row2.isMajor) "★ " else ""
                        val d = if (row2.date == today) lCtx.getString(R.string.today_label)
                        else LocaleHelper.formatDayMonth(row2.date, lang)
                        setViewVisibility(R.id.widget_upcoming_2, View.VISIBLE)
                        setTextViewText(R.id.widget_upcoming_2_title, "$star${LocaleHelper.holidayTitle(lCtx, row2)}")
                        setTextColor(R.id.widget_upcoming_2_title, c.onSurface)
                        setTextViewText(R.id.widget_upcoming_2_date, d)
                        setTextColor(R.id.widget_upcoming_2_date, c.primary)
                    } else {
                        setViewVisibility(R.id.widget_upcoming_2, View.GONE)
                    }
                }
            }
        }

        ids.forEach { widgetId ->
            runCatching { manager.updateAppWidget(widgetId, rv) }
        }
    }
}

internal abstract class UdayaBaseWidgetReceiver(private val kind: WidgetKind) : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WidgetRenderer.updateIds(context, appWidgetManager, appWidgetIds, kind)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
    }
}

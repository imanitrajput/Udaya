package com.samsara.udaya.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.samsara.udaya.MainActivity
import com.samsara.udaya.R
import com.samsara.udaya.UdayaApplication
import com.samsara.udaya.ui.components.lunarPhaseDrawableRes
import com.samsara.udaya.util.LocaleHelper
import java.time.LocalDate

class PanchangForecastWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as UdayaApplication
        val prefs = app.container.preferencesRepository.currentPreferences()
        val lang = resolveWidgetLanguage(prefs.language)
        val lCtx = LocaleHelper.localizedContext(context, lang)
        val palette = WidgetThemeHelper.paletteFor(prefs.widgetThemeMode)
        val zone = prefs.location.javaZoneId
        val today = LocalDate.now(zone)

        val panchang = app.container.panchangRepository.getDailyPanchang(
            date = today,
            location = prefs.location,
            convention = prefs.sunriseConvention,
            isSyncedMode = prefs.onlineSyncEnabled && prefs.lastSyncedEpochMs != null
        )
        val upcoming = app.container.holidayRepository.getHolidaysForRange(
            start = today,
            end = today.plusDays(30),
            location = prefs.location,
            monthSystem = prefs.monthSystem,
            convention = prefs.sunriseConvention,
            enabledCategories = prefs.enabledCategories
        ).take(2)

        val monthLabel = LocaleHelper.monthName(lCtx, panchang.lunarMonthFor(prefs.monthSystem), panchang.isAdhikaMonth)
        val pakshaShort = LocaleHelper.pakshaName(lCtx, panchang.tithi.paksha, short = true)
        val tithiLabel = LocaleHelper.tithiName(lCtx, panchang.tithi)
        val nakLabel = LocaleHelper.nakshatraName(lCtx, panchang.nakshatra)
        val moonRes = lunarPhaseDrawableRes(panchang.moonIlluminationPercent, panchang.isWaxing)
        val noMoon = lCtx.getString(R.string.no_moon_event)

        val sunLine = "☀ ${LocaleHelper.formatTime(panchang.sunrise, zone)} – ${LocaleHelper.formatTime(panchang.sunset, zone)}"
        val moonLine = "☽ ${panchang.moonrise?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon} · ${
            panchang.moonset?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon
        }"
        val rahuLine = "${lCtx.getString(R.string.rahu_kaal)}: ${LocaleHelper.formatTime(panchang.rahuKaal.start, zone)}–${
            LocaleHelper.formatTime(panchang.rahuKaal.end, zone)
        }"

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(palette.background)
                        .cornerRadius(24.dp)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(16.dp),
                    verticalAlignment = Alignment.Vertical.Top
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = "${LocaleHelper.formatDateLong(today, lang)} · ${prefs.location.name}",
                                style = TextStyle(
                                    color = palette.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "$pakshaShort $tithiLabel",
                                style = TextStyle(
                                    color = palette.onSurface,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "$monthLabel · $nakLabel",
                                style = TextStyle(
                                    color = palette.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Image(
                            provider = ImageProvider(moonRes),
                            contentDescription = tithiLabel,
                            modifier = GlanceModifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(10.dp))

                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(palette.surfaceTile)
                            .cornerRadius(14.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = sunLine,
                                style = TextStyle(
                                    color = palette.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = moonLine,
                                style = TextStyle(
                                    color = palette.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    Text(
                        text = rahuLine,
                        style = TextStyle(
                            color = palette.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.SansSerif
                        ),
                        maxLines = 1
                    )

                    if (upcoming.isNotEmpty()) {
                        Spacer(modifier = GlanceModifier.height(8.dp))
                        upcoming.forEach { item ->
                            val label = if (item.date == today) {
                                lCtx.getString(R.string.today_label)
                            } else {
                                LocaleHelper.formatDayMonth(item.date, lang)
                            }
                            val star = if (item.isMajor) "★ " else ""
                            Row(
                                modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Vertical.CenterVertically
                            ) {
                                Text(
                                    text = "$star${LocaleHelper.holidayTitle(lCtx, item)}",
                                    style = TextStyle(
                                        color = palette.onSurface,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = FontFamily.SansSerif
                                    ),
                                    maxLines = 1,
                                    modifier = GlanceModifier.defaultWeight()
                                )
                                Text(
                                    text = label,
                                    style = TextStyle(
                                        color = palette.primary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = FontFamily.SansSerif
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

class PanchangForecastWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PanchangForecastWidget()
}

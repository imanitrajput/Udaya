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
import com.samsara.udaya.util.LocaleHelper
import java.time.LocalDate

class DailyPanchangWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as UdayaApplication
        val prefs = app.container.preferencesRepository.currentPreferences()
        val effectiveLanguage = resolveWidgetLanguage(prefs.language)
        val localizedCtx = LocaleHelper.localizedContext(context, effectiveLanguage)
        val palette = WidgetThemeHelper.paletteFor(prefs.widgetThemeMode)
        val zone = prefs.location.javaZoneId

        val today = LocalDate.now(zone)
        val panchang = app.container.panchangRepository.getDailyPanchang(
            date = today,
            location = prefs.location,
            convention = prefs.sunriseConvention,
            isSyncedMode = prefs.onlineSyncEnabled && prefs.lastSyncedEpochMs != null
        )
        val observances = app.container.holidayRepository.getHolidaysForDate(
            date = today,
            location = prefs.location,
            monthSystem = prefs.monthSystem,
            convention = prefs.sunriseConvention,
            enabledCategories = prefs.enabledCategories
        )

        val dateHeader = "${LocaleHelper.formatDateLong(panchang.date, effectiveLanguage)} · ${prefs.location.name}"
        val pakshaShort = LocaleHelper.pakshaName(localizedCtx, panchang.tithi.paksha, short = true)
        val tithiLabel = LocaleHelper.tithiName(localizedCtx, panchang.tithi)
        val nakLabel = LocaleHelper.nakshatraName(localizedCtx, panchang.nakshatra)
        val monthLabel = "${
            LocaleHelper.monthName(
                localizedCtx,
                panchang.lunarMonthFor(prefs.monthSystem),
                panchang.isAdhikaMonth
            )
        } ${localizedCtx.getString(R.string.month_unit)}"

        val detailLine = panchang.tithiEndsAt?.let { end ->
            "${localizedCtx.getString(R.string.ends_at, LocaleHelper.formatTime(end, zone))} · $nakLabel"
        } ?: nakLabel

        val sunRange = "${localizedCtx.getString(R.string.sunrise)} ${
            LocaleHelper.formatTime(panchang.sunrise, zone)
        } · ${localizedCtx.getString(R.string.sunset)} ${
            LocaleHelper.formatTime(panchang.sunset, zone)
        }"

        val badgeTitle = observances.firstOrNull()?.let { LocaleHelper.holidayTitle(localizedCtx, it) }

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(palette.background)
                        .cornerRadius(24.dp)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(16.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Vertical.Top
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = dateHeader,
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
                                text = detailLine,
                                style = TextStyle(
                                    color = palette.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(8.dp))

                        Column(horizontalAlignment = Alignment.Horizontal.End) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_widget_dawn),
                                contentDescription = monthLabel,
                                modifier = GlanceModifier.size(28.dp)
                            )
                            Text(
                                text = monthLabel,
                                style = TextStyle(
                                    color = palette.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Text(
                            text = sunRange,
                            style = TextStyle(
                                color = palette.onSurfaceVariant,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.SansSerif
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight()
                        )
                        if (!badgeTitle.isNullOrBlank()) {
                            Spacer(modifier = GlanceModifier.width(8.dp))
                            Text(
                                text = badgeTitle,
                                style = TextStyle(
                                    color = palette.badgeContent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                maxLines = 1,
                                modifier = GlanceModifier
                                    .background(palette.badgeContainer)
                                    .cornerRadius(12.dp)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

class DailyPanchangWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyPanchangWidget()
}

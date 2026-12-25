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

class SunMoonStripWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as UdayaApplication
        val prefs = app.container.preferencesRepository.currentPreferences()
        val lang = resolveWidgetLanguage(prefs.language)
        val lCtx = LocaleHelper.localizedContext(context, lang)
        val palette = WidgetThemeHelper.paletteFor(prefs.widgetThemeMode)
        val zone = prefs.location.javaZoneId

        val panchang = app.container.panchangRepository.getDailyPanchang(
            date = LocalDate.now(zone),
            location = prefs.location,
            convention = prefs.sunriseConvention,
            isSyncedMode = prefs.onlineSyncEnabled && prefs.lastSyncedEpochMs != null
        )

        val pakshaShort = LocaleHelper.pakshaName(lCtx, panchang.tithi.paksha, short = true)
        val tithiLabel = LocaleHelper.tithiName(lCtx, panchang.tithi)
        val nakLabel = LocaleHelper.nakshatraName(lCtx, panchang.nakshatra)
        val moonRes = lunarPhaseDrawableRes(panchang.moonIlluminationPercent, panchang.isWaxing)
        val riseText = LocaleHelper.formatTime(panchang.sunrise, zone)
        val moonRiseText = panchang.moonrise?.let { LocaleHelper.formatTime(it, zone) }
            ?: lCtx.getString(R.string.no_moon_event)

        provideContent {
            GlanceTheme {
                Row(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(palette.background)
                        .cornerRadius(24.dp)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(moonRes),
                        contentDescription = tithiLabel,
                        modifier = GlanceModifier.size(24.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "$pakshaShort $tithiLabel",
                            style = TextStyle(
                                color = palette.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "${LocaleHelper.formatDateShort(panchang.date, lang)} · $nakLabel",
                            style = TextStyle(
                                color = palette.onSurfaceVariant,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.SansSerif
                            ),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.Horizontal.End) {
                        Text(
                            text = "☀ $riseText",
                            style = TextStyle(
                                color = palette.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "☽ $moonRiseText",
                            style = TextStyle(
                                color = palette.onSurfaceVariant,
                                fontSize = 11.sp,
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

class SunMoonStripWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SunMoonStripWidget()
}

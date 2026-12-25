package com.samsara.udaya.widget

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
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
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.samsara.udaya.MainActivity
import com.samsara.udaya.UdayaApplication
import com.samsara.udaya.domain.model.AppLanguage
import com.samsara.udaya.ui.components.lunarPhaseDrawableRes
import com.samsara.udaya.util.LocaleHelper
import java.time.LocalDate

class CompactTithiWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as UdayaApplication
        val prefs = app.container.preferencesRepository.currentPreferences()
        val effectiveLanguage = resolveWidgetLanguage(prefs.language)
        val localizedCtx = LocaleHelper.localizedContext(context, effectiveLanguage)
        val palette = WidgetThemeHelper.paletteFor(prefs.widgetThemeMode)

        val today = LocalDate.now(prefs.location.javaZoneId)
        val panchang = app.container.panchangRepository.getDailyPanchang(
            date = today,
            location = prefs.location,
            convention = prefs.sunriseConvention,
            isSyncedMode = prefs.onlineSyncEnabled && prefs.lastSyncedEpochMs != null
        )

        val dateText = LocaleHelper.formatDateShort(panchang.date, effectiveLanguage)
        val monthText = LocaleHelper.monthName(
            localizedCtx,
            panchang.lunarMonthFor(prefs.monthSystem),
            panchang.isAdhikaMonth
        )
        val pakshaText = LocaleHelper.pakshaName(localizedCtx, panchang.tithi.paksha, short = true)
        val tithiText = LocaleHelper.tithiName(localizedCtx, panchang.tithi)
        val moonIconRes = lunarPhaseDrawableRes(panchang.moonIlluminationPercent, panchang.isWaxing)

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(palette.background)
                        .cornerRadius(24.dp)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(14.dp),
                    verticalAlignment = Alignment.Vertical.Top,
                    horizontalAlignment = Alignment.Horizontal.Start
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Text(
                            text = dateText,
                            style = TextStyle(
                                color = palette.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Image(
                            provider = ImageProvider(moonIconRes),
                            contentDescription = tithiText,
                            modifier = GlanceModifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = GlanceModifier.defaultWeight())

                    Text(
                        text = "$monthText · $pakshaText",
                        style = TextStyle(
                            color = palette.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.SansSerif
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = tithiText,
                        style = TextStyle(
                            color = palette.onSurface,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

class CompactTithiWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactTithiWidget()
}

internal fun resolveWidgetLanguage(stored: AppLanguage): AppLanguage {
    val appLocales = AppCompatDelegate.getApplicationLocales()
    val tag = appLocales[0]?.language
    return if (!tag.isNullOrBlank()) AppLanguage.fromTag(tag) else stored
}

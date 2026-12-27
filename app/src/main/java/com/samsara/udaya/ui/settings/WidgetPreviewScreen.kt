package com.samsara.udaya.ui.settings

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.udaya.R
import com.samsara.udaya.domain.model.WidgetThemeMode
import com.samsara.udaya.ui.components.LunarPhaseIcon
import com.samsara.udaya.ui.state.UdayaUiState
import com.samsara.udaya.util.LocaleHelper
import com.samsara.udaya.widget.CompactTithiWidgetReceiver
import com.samsara.udaya.widget.DailyPanchangWidgetReceiver
import com.samsara.udaya.widget.PanchangForecastWidgetReceiver
import com.samsara.udaya.widget.SunMoonStripWidgetReceiver

private data class PreviewColors(
    val cardBg: Color,
    val tileBg: Color,
    val primary: Color,
    val onSurface: Color,
    val onVariant: Color,
    val badgeBg: Color,
    val badgeFg: Color,
    val showBackdrop: Boolean,
    val textShadow: Shadow?
)

@Composable
fun WidgetPreviewScreen(
    state: UdayaUiState,
    onWidgetThemeSelect: (WidgetThemeMode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val panchang = state.todayPanchang
    val prefs = state.prefs
    val mode = prefs.widgetThemeMode

    val pc = when (mode) {
        WidgetThemeMode.LIGHT -> PreviewColors(
            cardBg = Color(0xFFFFF8F6),
            tileBg = Color(0xFFF5E5DD),
            primary = Color(0xFF954A16),
            onSurface = Color(0xFF221A16),
            onVariant = Color(0xFF54433A),
            badgeBg = Color(0xFFFDC6A8),
            badgeFg = Color(0xFF4A2916),
            showBackdrop = false,
            textShadow = null
        )
        WidgetThemeMode.DARK -> PreviewColors(
            cardBg = Color(0xFF1A1F33),
            tileBg = Color(0xFF24293D),
            primary = Color(0xFFFFC5A6),
            onSurface = Color(0xFFFFF1E6),
            onVariant = Color(0xFFDAC2B6),
            badgeBg = Color(0xFF4E3222),
            badgeFg = Color(0xFFFFD6A5),
            showBackdrop = false,
            textShadow = null
        )
        WidgetThemeMode.TRANSPARENT -> PreviewColors(
            cardBg = Color.Transparent,
            tileBg = Color(0x40000000),
            primary = Color(0xFFFFE0BE),
            onSurface = Color.White,
            onVariant = Color(0xFFF5F0EC),
            badgeBg = Color(0x66000000),
            badgeFg = Color.White,
            showBackdrop = true,
            textShadow = Shadow(
                color = Color(0xD9000000),
                offset = Offset(0f, 2f),
                blurRadius = 6f
            )
        )
    }

    fun requestPin(receiverClass: Class<*>) {
        val manager = AppWidgetManager.getInstance(context)
        if (manager.isRequestPinAppWidgetSupported) {
            val provider = ComponentName(context, receiverClass)
            manager.requestPinAppWidget(provider, null, null)
        } else {
            Toast.makeText(context, context.getString(R.string.widget_pin_unsupported), Toast.LENGTH_SHORT).show()
        }
    }

    @Composable
    fun WidgetPreviewContainer(
        modifier: Modifier = Modifier,
        content: @Composable () -> Unit
    ) {
        // Identical bounds across Light, Dark, and Transparent (no extra padding on Transparent)
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(20.dp))
                .then(
                    if (pc.showBackdrop) {
                        Modifier.background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF23304A), Color(0xFF3E2D4C), Color(0xFF5A3B37))
                            )
                        )
                    } else {
                        Modifier.background(pc.cardBg)
                    }
                )
        ) {
            content()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = stringResource(R.string.widget_preview_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Widget Background Selector (Light / Dark / Transparent)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.widget_bg_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            WidgetThemeMode.LIGHT to R.string.widget_bg_light,
                            WidgetThemeMode.DARK to R.string.widget_bg_dark,
                            WidgetThemeMode.TRANSPARENT to R.string.widget_bg_transparent
                        ).forEach { (theme, labelRes) ->
                            val selected = theme == mode
                            Surface(
                                onClick = { onWidgetThemeSelect(theme) },
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (panchang != null) {
            val zone = panchang.location.javaZoneId
            val month = panchang.lunarMonthFor(prefs.monthSystem)
            val monthLabel = LocaleHelper.monthName(context, month, panchang.isAdhikaMonth)
            val tithiLabel = LocaleHelper.tithiName(context, panchang.tithi)
            val noMoon = context.getString(R.string.no_moon_event)

            // 1) 4x1 Slim Sun & Moon Strip (Brief: Lunar Phase + Tithi + Date + Sunrise/Moonrise)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${stringResource(R.string.widget_strip_title)} · 4×1",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    WidgetPreviewContainer(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LunarPhaseIcon(
                                illuminationPercent = panchang.moonIlluminationPercent,
                                isWaxing = panchang.isWaxing,
                                size = 28.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tithiLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        shadow = pc.textShadow
                                    ),
                                    color = pc.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = LocaleHelper.formatDateShort(panchang.date, prefs.language),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.sp,
                                        shadow = pc.textShadow
                                    ),
                                    color = pc.onVariant,
                                    maxLines = 1
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Outlined.WbSunny, null, tint = pc.primary, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = LocaleHelper.formatTime(panchang.sunrise, zone),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 13.sp,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.primary,
                                        maxLines = 1
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Outlined.NightsStay, null, tint = pc.onVariant, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = panchang.moonrise?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.sp,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.onVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { requestPin(SunMoonStripWidgetReceiver::class.java) },
                        shape = CircleShape
                    ) { Text(stringResource(R.string.widget_pin_button)) }
                }
            }

            // 2) 2x2 Compact Tithi Widget (Brief: Date + Moon + Month + Tithi)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${stringResource(R.string.widget_compact_title)} · 2×2",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    WidgetPreviewContainer(modifier = Modifier.widthIn(min = 165.dp, max = 185.dp)) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = LocaleHelper.formatDateShort(panchang.date, prefs.language),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 14.sp,
                                        shadow = pc.textShadow
                                    ),
                                    color = pc.primary,
                                    maxLines = 1
                                )
                                LunarPhaseIcon(
                                    illuminationPercent = panchang.moonIlluminationPercent,
                                    isWaxing = panchang.isWaxing,
                                    size = 24.dp
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = monthLabel,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        shadow = pc.textShadow
                                    ),
                                    color = pc.onVariant,
                                    maxLines = 1
                                )
                                Text(
                                    text = tithiLabel,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        shadow = pc.textShadow
                                    ),
                                    color = pc.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { requestPin(CompactTithiWidgetReceiver::class.java) },
                        shape = CircleShape
                    ) { Text(stringResource(R.string.widget_pin_button)) }
                }
            }

            // 3) 4x2 Daily Panchang Widget (Brief: Date + Tithi + Ends + Sunrise/Sunset + Badge)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${stringResource(R.string.widget_daily_title)} · 4×2",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    WidgetPreviewContainer(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${LocaleHelper.formatDateLong(panchang.date, prefs.language)} · ${prefs.location.name}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 13.sp,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.primary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = tithiLabel,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.onSurface,
                                        maxLines = 1
                                    )
                                    panchang.tithiEndsAt?.let { end ->
                                        Text(
                                            text = stringResource(R.string.ends_at, LocaleHelper.formatTime(end, zone)),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 13.sp,
                                                shadow = pc.textShadow
                                            ),
                                            color = pc.onVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Icon(
                                        imageVector = Icons.Outlined.WbTwilight,
                                        contentDescription = null,
                                        tint = pc.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = monthLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 12.sp,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.onVariant
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "☀ ${LocaleHelper.formatTime(panchang.sunrise, zone)} – ${
                                        LocaleHelper.formatTime(panchang.sunset, zone)
                                    }",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.sp,
                                        shadow = pc.textShadow
                                    ),
                                    color = pc.onVariant,
                                    maxLines = 1
                                )
                                val badge = state.todayObservances.firstOrNull { it.date == panchang.date }
                                if (badge != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = pc.badgeBg
                                    ) {
                                        Text(
                                            text = LocaleHelper.holidayTitle(context, badge),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 12.sp,
                                                shadow = pc.textShadow
                                            ),
                                            color = pc.badgeFg,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { requestPin(DailyPanchangWidgetReceiver::class.java) },
                        shape = CircleShape
                    ) { Text(stringResource(R.string.widget_pin_button)) }
                }
            }

            // 4) 4x3 Almanac & Upcoming Widget (Brief: no Paksha, no Nakshatra)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${stringResource(R.string.widget_almanac_title)} · 4×3",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    WidgetPreviewContainer(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${LocaleHelper.formatDateLong(panchang.date, prefs.language)} · ${prefs.location.name}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 13.sp,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.primary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = tithiLabel,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = monthLabel,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.sp,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.onVariant,
                                        maxLines = 1
                                    )
                                }
                                LunarPhaseIcon(
                                    illuminationPercent = panchang.moonIlluminationPercent,
                                    isWaxing = panchang.isWaxing,
                                    size = 34.dp
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = pc.tileBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.WbSunny, null, tint = pc.primary, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "${LocaleHelper.formatTime(panchang.sunrise, zone)} – ${LocaleHelper.formatTime(panchang.sunset, zone)}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                shadow = pc.textShadow
                                            ),
                                            color = pc.onSurface
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.NightsStay, null, tint = pc.onVariant, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "${panchang.moonrise?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon} – ${
                                                panchang.moonset?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon
                                            }",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 13.sp,
                                                shadow = pc.textShadow
                                            ),
                                            color = pc.onVariant
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "${stringResource(R.string.rahu_kaal)}: ${
                                    LocaleHelper.formatTime(panchang.rahuKaal.start, zone)
                                } – ${LocaleHelper.formatTime(panchang.rahuKaal.end, zone)}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.sp,
                                    shadow = pc.textShadow
                                ),
                                color = pc.onVariant
                            )

                            state.todayObservances.take(2).forEach { obs ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (obs.isMajor) {
                                            Icon(Icons.Filled.Star, null, tint = pc.primary, modifier = Modifier.size(13.dp))
                                        }
                                        Text(
                                            text = LocaleHelper.holidayTitle(context, obs),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                shadow = pc.textShadow
                                            ),
                                            color = pc.onSurface
                                        )
                                    }
                                    Text(
                                        text = if (obs.date == panchang.date) stringResource(R.string.today_label)
                                        else LocaleHelper.formatDayMonth(obs.date, prefs.language),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.sp,
                                            shadow = pc.textShadow
                                        ),
                                        color = pc.primary
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { requestPin(PanchangForecastWidgetReceiver::class.java) },
                        shape = CircleShape
                    ) { Text(stringResource(R.string.widget_pin_button)) }
                }
            }
        }
    }
}

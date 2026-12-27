package com.samsara.udaya.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.samsara.udaya.R
import com.samsara.udaya.domain.model.AppLanguage
import com.samsara.udaya.domain.model.DailyPanchang
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.domain.model.MonthSystem
import com.samsara.udaya.ui.components.CategoryPill
import com.samsara.udaya.ui.components.CelestialHorizonGraphic
import com.samsara.udaya.ui.components.LunarPhaseIcon
import com.samsara.udaya.ui.components.UdayaTopBar
import com.samsara.udaya.ui.components.categoryAccentColor
import com.samsara.udaya.ui.state.UdayaUiState
import com.samsara.udaya.ui.theme.LocalUdayaAccents
import com.samsara.udaya.util.LocaleHelper
import java.time.Duration
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: UdayaUiState,
    onCityClick: () -> Unit,
    onSyncClick: () -> Unit,
    onThemeToggle: () -> Unit,
    onSettingsClick: () -> Unit,
    onViewAllHolidays: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panchang = state.todayPanchang
    val context = LocalContext.current
    val prefs = state.prefs
    val hindiCtx = remember(context) { LocaleHelper.localizedContext(context, AppLanguage.HINDI) }
    var showDawnWindows by remember { mutableStateOf(false) }

    PullToRefreshBox(
        isRefreshing = state.isSyncing,
        onRefresh = onSyncClick,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                UdayaTopBar(
                    cityLabel = prefs.location.displayName,
                    dataSource = panchang?.dataSource ?: com.samsara.udaya.domain.model.DataSource.LOCAL,
                    isSyncing = state.isSyncing,
                    showThemeToggle = true,
                    onCityClick = onCityClick,
                    onSyncClick = onSyncClick,
                    onThemeToggle = onThemeToggle,
                    onSettingsClick = onSettingsClick
                )
            }

            if (panchang != null) {
                item {
                    HeroPanchangCard(
                        panchang = panchang,
                        monthSystem = prefs.monthSystem,
                        language = prefs.language,
                        hindiContext = hindiCtx
                    )
                }

                item {
                    PanchangDetailsSection(
                        panchang = panchang,
                        monthSystem = prefs.monthSystem,
                        language = prefs.language,
                        hindiContext = hindiCtx,
                        expanded = showDawnWindows,
                        onToggleExpanded = { showDawnWindows = !showDawnWindows }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.upcoming_festivals_fasts),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.view_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onViewAllHolidays)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (state.todayObservances.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.no_observances),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(state.todayObservances, key = { it.id }) { item ->
                    ObservanceRow(
                        item = item,
                        todayDate = panchang?.date ?: java.time.LocalDate.now(prefs.location.javaZoneId),
                        language = prefs.language
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroPanchangCard(
    panchang: DailyPanchang,
    monthSystem: MonthSystem,
    language: AppLanguage,
    hindiContext: android.content.Context
) {
    val context = LocalContext.current
    val zone = panchang.location.javaZoneId
    val accents = LocalUdayaAccents.current
    val now = Instant.now()
    val daySpan = Duration.between(panchang.sunrise, panchang.sunset).toMillis().coerceAtLeast(1L)
    val dayProgress = (Duration.between(panchang.sunrise, now).toMillis().toFloat() / daySpan.toFloat())
        .coerceIn(0f, 1f)

    val month = panchang.lunarMonthFor(monthSystem)
    val primaryMonth = LocaleHelper.monthName(context, month, panchang.isAdhikaMonth)
    val primaryPaksha = LocaleHelper.pakshaName(context, panchang.tithi.paksha)
    val primaryTithi = LocaleHelper.tithiName(context, panchang.tithi)
    val nextTithi = LocaleHelper.tithiName(context, panchang.nextTithi)

    val showDevanagariSub = language == AppLanguage.ENGLISH
    val subMonth = LocaleHelper.monthName(hindiContext, month, panchang.isAdhikaMonth)
    val subPaksha = LocaleHelper.pakshaName(hindiContext, panchang.tithi.paksha)
    val subTithi = LocaleHelper.tithiName(hindiContext, panchang.tithi)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = LocaleHelper.formatWeekday(panchang.date, language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = LocaleHelper.formatDateLong(panchang.date, language),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.vikram_shaka, panchang.vikramSamvat, panchang.shakaYear),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    LunarPhaseIcon(
                        illuminationPercent = panchang.moonIlluminationPercent,
                        isWaxing = panchang.isWaxing,
                        size = 44.dp
                    )
                    Text(
                        text = stringResource(
                            if (panchang.isWaxing) R.string.waxing_percent else R.string.waning_percent,
                            panchang.moonIlluminationPercent
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Nested Tithi block
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$primaryMonth · $primaryPaksha",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (showDevanagariSub) {
                            Text(
                                text = "$subMonth · $subPaksha",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = primaryTithi,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (showDevanagariSub) {
                            Text(
                                text = subTithi,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    panchang.tithiEndsAt?.let { endInstant ->
                        Text(
                            text = stringResource(
                                R.string.ends_today_next,
                                LocaleHelper.formatTime(endInstant, zone),
                                nextTithi
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Sunrise & Sunset Timeline
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = accents.sunArc,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.sunrise),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = LocaleHelper.formatTime(panchang.sunrise, zone),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                CelestialHorizonGraphic(
                    dayProgress = dayProgress,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.sunset),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = LocaleHelper.formatTime(panchang.sunset, zone),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.WbTwilight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Moonrise & Moonset Row with accurate Lunar Phase Icon
            val noMoon = stringResource(R.string.no_moon_event)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LunarPhaseIcon(
                        illuminationPercent = panchang.moonIlluminationPercent,
                        isWaxing = panchang.isWaxing,
                        size = 20.dp,
                        tint = accents.moonGlow,
                        shadowColor = accents.moonGlow.copy(alpha = 0.16f),
                        borderColor = accents.moonGlow.copy(alpha = 0.4f)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.moonrise),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = panchang.moonrise?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.moonset),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = panchang.moonset?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.NightsStay,
                        contentDescription = null,
                        tint = accents.moonGlow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PanchangDetailsSection(
    panchang: DailyPanchang,
    monthSystem: MonthSystem,
    language: AppLanguage,
    hindiContext: android.content.Context,
    expanded: Boolean,
    onToggleExpanded: () -> Unit
) {
    val context = LocalContext.current
    val zone = panchang.location.javaZoneId
    val showSub = language == AppLanguage.ENGLISH

    val nakText = LocaleHelper.nakshatraName(context, panchang.nakshatra)
    val nakSub = buildString {
        if (showSub) append(LocaleHelper.nakshatraName(hindiContext, panchang.nakshatra))
        panchang.nakshatraEndsAt?.let {
            if (isNotEmpty()) append(" · ")
            append(LocaleHelper.formatTime(it, zone))
        }
    }
    val yogaText = LocaleHelper.yogaName(context, panchang.yoga)
    val yogaSub = buildString {
        if (showSub) append(LocaleHelper.yogaName(hindiContext, panchang.yoga))
        panchang.yogaEndsAt?.let {
            if (isNotEmpty()) append(" · ")
            append(LocaleHelper.formatTime(it, zone))
        }
    }
    val rahuRange = "${LocaleHelper.formatTime(panchang.rahuKaal.start, zone).replace(' ', '\u00A0')} – ${
        LocaleHelper.formatTime(panchang.rahuKaal.end, zone).replace(' ', '\u00A0')
    }"
    val abhijitRange = "${LocaleHelper.formatTime(panchang.abhijitMuhurat.start, zone).replace(' ', '\u00A0')} – ${
        LocaleHelper.formatTime(panchang.abhijitMuhurat.end, zone).replace(' ', '\u00A0')
    }"

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .clickable(onClick = onToggleExpanded)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.panchang_details),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(
                        if (monthSystem == MonthSystem.PURNIMANTA) R.string.purnimanta else R.string.amanta
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DetailTile(
                label = stringResource(R.string.nakshatra),
                value = nakText,
                subtitle = nakSub,
                modifier = Modifier.weight(1f)
            )
            DetailTile(
                label = stringResource(R.string.yoga),
                value = yogaText,
                subtitle = yogaSub,
                modifier = Modifier.weight(1f)
            )
        }

        val accents = LocalUdayaAccents.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DetailTile(
                label = stringResource(R.string.rahu_kaal),
                value = rahuRange,
                subtitle = stringResource(R.string.rahu_kaal_hint),
                containerColor = accents.cautionContainer,
                contentColor = accents.onCautionContainer,
                compactValue = true,
                modifier = Modifier.weight(1f)
            )
            DetailTile(
                label = stringResource(R.string.abhijit_muhurat),
                value = abhijitRange,
                subtitle = stringResource(R.string.abhijit_hint),
                containerColor = accents.auspiciousContainer,
                contentColor = accents.onAuspiciousContainer,
                compactValue = true,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailTile(
                    label = stringResource(R.string.brahma_muhurta),
                    value = "${LocaleHelper.formatTime(panchang.brahmaMuhurta.start, zone).replace(' ', '\u00A0')} – ${
                        LocaleHelper.formatTime(panchang.brahmaMuhurta.end, zone).replace(' ', '\u00A0')
                    }",
                    subtitle = stringResource(R.string.abhijit_hint),
                    compactValue = true,
                    modifier = Modifier.weight(1f)
                )
                DetailTile(
                    label = stringResource(R.string.pratah_sandhya),
                    value = "${LocaleHelper.formatTime(panchang.pratahSandhya.start, zone).replace(' ', '\u00A0')} – ${
                        LocaleHelper.formatTime(panchang.pratahSandhya.end, zone).replace(' ', '\u00A0')
                    }",
                    subtitle = stringResource(R.string.sunrise),
                    compactValue = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DetailTile(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color? = null,
    contentColor: androidx.compose.ui.graphics.Color? = null,
    compactValue: Boolean = false
) {
    val container = containerColor ?: MaterialTheme.colorScheme.surfaceContainer
    val content = contentColor ?: MaterialTheme.colorScheme.onSurface
    val subColor = if (contentColor != null) {
        contentColor.copy(alpha = 0.80f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = container,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = subColor
            )
            Text(
                text = value,
                style = if (compactValue) {
                    MaterialTheme.typography.labelLarge
                } else {
                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                },
                color = content
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subColor
                )
            }
        }
    }
}

@Composable
private fun ObservanceRow(
    item: HolidayItem,
    todayDate: java.time.LocalDate,
    language: AppLanguage
) {
    val context = LocalContext.current
    val accents = LocalUdayaAccents.current
    val title = LocaleHelper.holidayTitle(context, item)
    val whenLabel = when (item.date) {
        todayDate -> stringResource(R.string.today_label)
        todayDate.plusDays(1) -> stringResource(R.string.tomorrow_label)
        else -> LocaleHelper.formatDayMonth(item.date, language)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (item.isMajor) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                }
            ) {
                Text(
                    text = whenLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (item.isMajor) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (item.isMajor) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = accents.sunArc,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (item.subtitle.isNotBlank()) {
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            CategoryPill(category = item.category)
        }
    }
}

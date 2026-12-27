package com.samsara.udaya.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.udaya.R
import com.samsara.udaya.domain.model.AppLanguage
import com.samsara.udaya.domain.model.DailyPanchang
import com.samsara.udaya.domain.model.DataSource
import com.samsara.udaya.domain.model.HolidayCategory
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.domain.model.MonthSystem
import com.samsara.udaya.ui.components.CategoryPill
import com.samsara.udaya.ui.components.LunarPhaseIcon
import com.samsara.udaya.ui.components.UdayaTopBar
import com.samsara.udaya.ui.components.categoryAccentColor
import com.samsara.udaya.ui.state.UdayaUiState
import com.samsara.udaya.ui.theme.LocalUdayaAccents
import com.samsara.udaya.util.LocaleHelper
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: UdayaUiState,
    onCityClick: () -> Unit,
    onSyncClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onMonthChange: (YearMonth) -> Unit,
    onDateSelect: (LocalDate) -> Unit,
    onToggleMonthSystem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = state.prefs
    val yearMonth = state.selectedMonth
    val today = LocalDate.now(prefs.location.javaZoneId)
    val hindiCtx = remember(context) { LocaleHelper.localizedContext(context, AppLanguage.HINDI) }
    var showDetailSheet by remember { mutableStateOf(false) }

    val gridDates = remember(yearMonth) { buildMonthGridDates(yearMonth) }
    val firstPanchang = state.monthPanchang[yearMonth.atDay(1)]
    val lastPanchang = state.monthPanchang[yearMonth.atEndOfMonth()]
    val lunarSpanText = remember(firstPanchang, lastPanchang, prefs.monthSystem) {
        if (firstPanchang == null || lastPanchang == null) ""
        else {
            val m1 = LocaleHelper.monthName(hindiCtx, firstPanchang.lunarMonthFor(prefs.monthSystem))
            val m2 = LocaleHelper.monthName(hindiCtx, lastPanchang.lunarMonthFor(prefs.monthSystem))
            if (m1 == m2) "$m1 ${lastPanchang.vikramSamvat}" else "$m1 – $m2 ${lastPanchang.vikramSamvat}"
        }
    }

    val selectedPanchang = state.monthPanchang[state.selectedDate] ?: state.todayPanchang
    val selectedHolidays = state.monthHolidays[state.selectedDate].orEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            UdayaTopBar(
                cityLabel = prefs.location.displayName,
                dataSource = state.todayPanchang?.dataSource ?: DataSource.LOCAL,
                isSyncing = state.isSyncing,
                showThemeToggle = false,
                onCityClick = onCityClick,
                onSyncClick = onSyncClick,
                onThemeToggle = {},
                onSettingsClick = onSettingsClick
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = LocaleHelper.formatMonthYear(yearMonth.atDay(1), prefs.language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (lunarSpanText.isNotBlank()) {
                        Text(
                            text = lunarSpanText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isViewingToday = yearMonth == YearMonth.from(today) && state.selectedDate == today
                    if (!isViewingToday) {
                        Surface(
                            onClick = { onDateSelect(today) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Today,
                                    contentDescription = stringResource(R.string.jump_to_today),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = stringResource(R.string.jump_to_today),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = onToggleMonthSystem,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = stringResource(
                                if (prefs.monthSystem == MonthSystem.PURNIMANTA) R.string.purnimanta else R.string.amanta
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(
                        onClick = { onMonthChange(yearMonth.minusMonths(1)) },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month")
                    }
                    IconButton(
                        onClick = { onMonthChange(yearMonth.plusMonths(1)) },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month")
                    }
                }
            }
        }

        // 7-column Dual-Date Month Grid Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val weekdayLabels = listOf(
                        R.string.cal_sun, R.string.cal_mon, R.string.cal_tue,
                        R.string.cal_wed, R.string.cal_thu, R.string.cal_fri, R.string.cal_sat
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdayLabels.forEachIndexed { idx, resId ->
                            Text(
                                text = stringResource(resId),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (idx == 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    gridDates.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { date ->
                                val inMonth = YearMonth.from(date) == yearMonth
                                val dayPanchang = state.monthPanchang[date]
                                val dayHolidays = state.monthHolidays[date].orEmpty()
                                CalendarDayCell(
                                    date = date,
                                    inCurrentMonth = inMonth,
                                    isToday = date == today,
                                    isSelected = date == state.selectedDate,
                                    panchang = dayPanchang,
                                    holidays = dayHolidays,
                                    onClick = {
                                        onDateSelect(date)
                                        showDetailSheet = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    // Legend (two compact scannable rows)
                    val accents = LocalUdayaAccents.current
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFDA8A))
                                        .border(0.75.dp, Color(0xFF9C7228).copy(alpha = 0.45f), CircleShape)
                                )
                                Text(
                                    text = stringResource(R.string.legend_purnima),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .border(1.2.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                                )
                                Text(
                                    text = stringResource(R.string.legend_amavasya),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = accents.sunArc,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = stringResource(R.string.major_festival_legend),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LegendItem(color = accents.vrat, label = stringResource(R.string.legend_vrats))
                            LegendItem(color = accents.india, label = stringResource(R.string.legend_india))
                            LegendItem(color = accents.global, label = stringResource(R.string.legend_global))
                        }
                    }
                }
            }
        }

        // Inline Selected Day Preview Card (mirrors Screen 2 bottom section)
        if (selectedPanchang != null) {
            item {
                SelectedDayPreviewCard(
                    panchang = selectedPanchang,
                    holidays = selectedHolidays,
                    monthSystem = prefs.monthSystem,
                    language = prefs.language,
                    hindiContext = hindiCtx,
                    onClick = { showDetailSheet = true }
                )
            }
        }
    }

    if (showDetailSheet && selectedPanchang != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDetailSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            SelectedDayDetailContent(
                panchang = selectedPanchang,
                holidays = selectedHolidays,
                monthSystem = prefs.monthSystem,
                language = prefs.language,
                hindiContext = hindiCtx
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    inCurrentMonth: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    panchang: DailyPanchang?,
    holidays: List<HolidayItem>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalUdayaAccents.current
    val bgColor = when {
        isToday -> MaterialTheme.colorScheme.primaryContainer
        isSelected -> MaterialTheme.colorScheme.secondaryContainer
        else -> Color.Transparent
    }
    val textColor = when {
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        isSelected -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subColor = when {
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
        isSelected -> MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val distinctCategories = holidays.map { it.category }.distinct().take(2)
    val hasMajorFestival = holidays.any { it.isMajor }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .alpha(if (inCurrentMonth) 1f else 0.45f)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = textColor
        )
        Box(
            modifier = Modifier.height(10.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                panchang?.tithi?.isAmavasya == true -> {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF283044).copy(alpha = 0.22f))
                            .border(1.2.dp, textColor.copy(alpha = 0.85f), CircleShape)
                    )
                }
                panchang?.tithi?.isPurnima == true -> {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDA8A))
                            .border(0.8.dp, Color(0xFF9C7228).copy(alpha = 0.45f), CircleShape)
                    )
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.height(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasMajorFestival) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer else accents.sunArc,
                    modifier = Modifier.size(9.dp)
                )
            }
            distinctCategories.forEach { cat ->
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(categoryAccentColor(cat))
                )
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectedDayPreviewCard(
    panchang: DailyPanchang,
    holidays: List<HolidayItem>,
    monthSystem: MonthSystem,
    language: AppLanguage,
    hindiContext: android.content.Context,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        SelectedDayDetailContent(
            panchang = panchang,
            holidays = holidays,
            monthSystem = monthSystem,
            language = language,
            hindiContext = hindiContext
        )
    }
}

@Composable
private fun SelectedDayDetailContent(
    panchang: DailyPanchang,
    holidays: List<HolidayItem>,
    monthSystem: MonthSystem,
    language: AppLanguage,
    hindiContext: android.content.Context
) {
    val context = LocalContext.current
    val zone = panchang.location.javaZoneId
    val month = panchang.lunarMonthFor(monthSystem)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.selected_day),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = LocaleHelper.formatDateWithWeekday(panchang.date, language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val endPart = panchang.tithiEndsAt?.let {
                    " (${stringResource(R.string.ends_at, LocaleHelper.formatTime(it, zone))})"
                }.orEmpty()
                Text(
                    text = "${LocaleHelper.monthName(context, month, panchang.isAdhikaMonth)} " +
                        "${LocaleHelper.pakshaName(context, panchang.tithi.paksha, short = true)} " +
                        "${LocaleHelper.tithiName(context, panchang.tithi)}$endPart",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (language == AppLanguage.ENGLISH) {
                    Text(
                        text = "${LocaleHelper.monthName(hindiContext, month)} " +
                            "${LocaleHelper.pakshaName(hindiContext, panchang.tithi.paksha, short = true)} " +
                            LocaleHelper.tithiName(hindiContext, panchang.tithi),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LunarPhaseIcon(
                    illuminationPercent = panchang.moonIlluminationPercent,
                    isWaxing = panchang.isWaxing,
                    size = 40.dp
                )
                Text(
                    text = stringResource(
                        if (panchang.isWaxing) R.string.waxing_percent else R.string.waning_percent,
                        panchang.moonIlluminationPercent
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = "${LocaleHelper.formatTime(panchang.sunrise, zone)} – ${
                            LocaleHelper.formatTime(panchang.sunset, zone)
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.nakshatra),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = buildString {
                            append(LocaleHelper.nakshatraName(context, panchang.nakshatra))
                            panchang.nakshatraEndsAt?.let {
                                append(" · ")
                                append(LocaleHelper.formatTime(it, zone))
                            }
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.yoga),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = buildString {
                            append(LocaleHelper.yogaName(context, panchang.yoga))
                            panchang.yogaEndsAt?.let {
                                append(" · ")
                                append(LocaleHelper.formatTime(it, zone))
                            }
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        val noMoon = stringResource(R.string.no_moon_event)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.moonrise),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = panchang.moonrise?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.moonset),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = panchang.moonset?.let { LocaleHelper.formatTime(it, zone) } ?: noMoon,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        val detailAccents = LocalUdayaAccents.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = detailAccents.cautionContainer,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.rahu_kaal),
                        style = MaterialTheme.typography.labelSmall,
                        color = detailAccents.onCautionContainer.copy(alpha = 0.80f)
                    )
                    Text(
                        text = "${LocaleHelper.formatTime(panchang.rahuKaal.start, zone).replace(' ', '\u00A0')} – ${
                            LocaleHelper.formatTime(panchang.rahuKaal.end, zone).replace(' ', '\u00A0')
                        }",
                        style = MaterialTheme.typography.labelMedium,
                        color = detailAccents.onCautionContainer
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = detailAccents.auspiciousContainer,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.abhijit_muhurat),
                        style = MaterialTheme.typography.labelSmall,
                        color = detailAccents.onAuspiciousContainer.copy(alpha = 0.80f)
                    )
                    Text(
                        text = "${LocaleHelper.formatTime(panchang.abhijitMuhurat.start, zone).replace(' ', '\u00A0')} – ${
                            LocaleHelper.formatTime(panchang.abhijitMuhurat.end, zone).replace(' ', '\u00A0')
                        }",
                        style = MaterialTheme.typography.labelMedium,
                        color = detailAccents.onAuspiciousContainer
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.brahma_muhurta),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${LocaleHelper.formatTime(panchang.brahmaMuhurta.start, zone).replace(' ', '\u00A0')} – ${
                            LocaleHelper.formatTime(panchang.brahmaMuhurta.end, zone).replace(' ', '\u00A0')
                        }",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(
                            if (panchang.isWaxing) R.string.waxing_percent else R.string.waning_percent,
                            panchang.moonIlluminationPercent
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.vikram_shaka, panchang.vikramSamvat, panchang.shakaYear),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (holidays.isNotEmpty()) {
            val accents = LocalUdayaAccents.current
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                holidays.forEach { holiday ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (holiday.isMajor) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = accents.sunArc,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = LocaleHelper.holidayTitle(context, holiday),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        CategoryPill(category = holiday.category)
                    }
                }
            }
        }
    }
}

private fun buildMonthGridDates(yearMonth: YearMonth): List<LocalDate> {
    val first = yearMonth.atDay(1)
    // Sunday = 0, Monday = 1, ..., Saturday = 6
    val leadingDays = first.dayOfWeek.value % 7
    val start = first.minusDays(leadingDays.toLong())
    val totalDaysInMonth = yearMonth.lengthOfMonth()
    val totalCells = if (leadingDays + totalDaysInMonth <= 35) 35 else 42
    return (0 until totalCells).map { start.plusDays(it.toLong()) }
}

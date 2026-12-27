package com.samsara.udaya.ui.holidays

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.samsara.udaya.R
import com.samsara.udaya.domain.model.DataSource
import com.samsara.udaya.domain.model.HolidayCategory
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.ui.components.CategoryPill
import com.samsara.udaya.ui.components.UdayaTopBar
import com.samsara.udaya.ui.state.UdayaUiState
import com.samsara.udaya.util.LocaleHelper
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class HolidayFilterChip(val labelRes: Int, val category: HolidayCategory?) {
    ALL(R.string.filter_all, null),
    VRAT(R.string.filter_vrat, HolidayCategory.HINDU_VRAT),
    FESTIVAL(R.string.filter_festival, HolidayCategory.HINDU_FESTIVAL),
    INDIA(R.string.filter_india, HolidayCategory.INDIA_NATIONAL),
    REGIONAL(R.string.filter_regional, HolidayCategory.INDIA_REGIONAL),
    GLOBAL(R.string.filter_global, HolidayCategory.GLOBAL_PUBLIC)
}

@Composable
fun HolidaysScreen(
    state: UdayaUiState,
    onCityClick: () -> Unit,
    onSyncClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onHolidayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = state.prefs
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(HolidayFilterChip.ALL) }

    val grouped = remember(state.yearlyHolidays, query, selectedFilter) {
        state.yearlyHolidays
            .filter { item ->
                val matchesCat = selectedFilter.category == null || item.category == selectedFilter.category
                val matchesQuery = query.isBlank() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.subtitle.contains(query, ignoreCase = true) ||
                    LocaleHelper.holidayTitle(context, item).contains(query, ignoreCase = true)
                matchesCat && matchesQuery
            }
            .groupBy { YearMonth.from(it.date) }
            .toSortedMap()
    }

    val today = remember(prefs.location.javaZoneId) {
        LocalDate.now(prefs.location.javaZoneId)
    }
    val samvatYear = state.todayPanchang?.vikramSamvat ?: (today.year + 57)

    // Find the first list index at or after today so older events stay accessible by scrolling up
    val firstUpcomingIndex = remember(grouped, today) {
        var idx = 0
        var target: Int? = null
        for ((_, list) in grouped) {
            val headerIdx = idx
            idx++ // month header
            for ((itemOffset, item) in list.withIndex()) {
                if (target == null && !item.date.isBefore(today)) {
                    target = if (itemOffset == 0) headerIdx else idx
                }
                idx++
            }
            if (target != null) break
        }
        target ?: 0
    }

    val listState = rememberLazyListState()

    LaunchedEffect(grouped.isNotEmpty(), selectedFilter, query.isBlank()) {
        if (grouped.isNotEmpty()) {
            listState.scrollToItem(if (query.isBlank()) firstUpcomingIndex else 0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.holidays_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "2026–2027 · Vikram Samvat $samvatYear",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.holidays_search_hint)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HolidayFilterChip.entries.forEach { chip ->
                val selected = chip == selectedFilter
                FilterChip(
                    selected = selected,
                    onClick = { selectedFilter = chip },
                    label = { Text(stringResource(chip.labelRes)) },
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    border = null
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (grouped.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.holidays_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                grouped.forEach { (yearMonth, list) ->
                    item(key = "hdr_$yearMonth") {
                        Text(
                            text = LocaleHelper.formatMonthYear(yearMonth.atDay(1), prefs.language),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                        )
                    }
                    items(list, key = { it.id }) { item ->
                        HolidayRowCard(
                            item = item,
                            onClick = { onHolidayClick(item.date) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidayRowCard(
    item: HolidayItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val badgeColors = when (item.category) {
        HolidayCategory.HINDU_VRAT ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        HolidayCategory.HINDU_FESTIVAL ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        HolidayCategory.INDIA_NATIONAL, HolidayCategory.INDIA_REGIONAL ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        HolidayCategory.GLOBAL_PUBLIC ->
            MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val monthAbbr = DateTimeFormatter.ofPattern("MMM", Locale.US).format(item.date).uppercase()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = badgeColors.first,
                modifier = Modifier.size(50.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "%02d".format(item.date.dayOfMonth),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = badgeColors.second
                    )
                    Text(
                        text = monthAbbr,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColors.second
                    )
                }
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
                            tint = com.samsara.udaya.ui.theme.LocalUdayaAccents.current.sunArc,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = LocaleHelper.holidayTitle(context, item),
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

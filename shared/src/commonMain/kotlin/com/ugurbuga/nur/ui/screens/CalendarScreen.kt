package com.ugurbuga.nur.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.nur.data.model.PrayerTimeItem
import com.ugurbuga.nur.ui.components.LocationSelectionBottomSheet
import com.ugurbuga.nur.ui.components.noRippleClickable
import com.ugurbuga.nur.ui.theme.NurTheme
import com.ugurbuga.nur.ui.theme.getCormorantFontFamily
import com.ugurbuga.nur.ui.viewmodel.CalendarUiState
import kotlinx.datetime.LocalDate
import nur.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

fun getMonthNameResource(monthNumber: Int): StringResource {
    return when (monthNumber) {
        1 -> Res.string.month_january
        2 -> Res.string.month_february
        3 -> Res.string.month_march
        4 -> Res.string.month_april
        5 -> Res.string.month_may
        6 -> Res.string.month_june
        7 -> Res.string.month_july
        8 -> Res.string.month_august
        9 -> Res.string.month_september
        10 -> Res.string.month_october
        11 -> Res.string.month_november
        12 -> Res.string.month_december
        else -> Res.string.month_january
    }
}

fun getDaysInMonth(month: Int, year: Int): Int {
    return when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        else -> 30
    }
}

fun getDayOfWeekResource(dayOfWeekOrdinal: Int): StringResource {
    return when (dayOfWeekOrdinal) {
        0 -> Res.string.day_mon
        1 -> Res.string.day_tue
        2 -> Res.string.day_wed
        3 -> Res.string.day_thu
        4 -> Res.string.day_fri
        5 -> Res.string.day_sat
        6 -> Res.string.day_sun
        else -> Res.string.day_mon
    }
}

@Composable
fun CalendarScreen(
    uiState: CalendarUiState = CalendarUiState(),
    onPreviousMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {},
    onMonthSelect: (Int) -> Unit = {},
    onItemSelect: (PrayerTimeItem) -> Unit = {},
    onLocationSelected: (districtId: String, name: String) -> Unit = { _, _ -> }
) {
    val cormorantFont = getCormorantFontFamily()
    var showLocationSheet by remember { mutableStateOf(false) }

    if (showLocationSheet) {
        LocationSelectionBottomSheet(
            onDismiss = { showLocationSheet = false },
            onLocationSelected = { districtId, name ->
                showLocationSheet = false
                onLocationSelected(districtId, name)
            }
        )
    }

    val daysInSelectedMonth = getDaysInMonth(uiState.currentMonth, uiState.currentYear)
    val monthName = stringResource(getMonthNameResource(uiState.currentMonth))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar: "Yıllık takvim" title + Calendar Icon Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.yearly_calendar),
                    fontFamily = cormorantFont,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 32.sp
                )

                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(40.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Month Selector Header: "AY SEÇİN" / "2026"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.select_month),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${uiState.currentYear}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            // 4x3 Month Selector Grid (Ocak..Aralık)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(12) { index ->
                    val mNum = index + 1
                    val isSelected = mNum == uiState.currentMonth
                    val mName = stringResource(getMonthNameResource(mNum))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .noRippleClickable { onMonthSelect(mNum) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFFA5EDC9) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = 0.5.dp,
                            color = if (isSelected) Color(0xFFA5EDC9) else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = mName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color(0xFF0B1310) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Selected Month Header & Location Dropdown Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = monthName,
                        fontFamily = cormorantFont,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 26.sp
                    )
                    Text(
                        text = stringResource(Res.string.month_days_count, daysInSelectedMonth),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                // Location Selection Pill (Shared Location Display)
                Surface(
                    modifier = Modifier.noRippleClickable { showLocationSheet = true },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = uiState.locationName.ifBlank { "İstanbul" },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Prayer Schedule Table Container (Independently Scrollable with weight(1f))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tableHorizontalScrollState = rememberScrollState()
                    val tableVerticalScrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(tableHorizontalScrollState)
                    ) {
                        // Fixed Table Header Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(Res.string.day_column),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(52.dp)
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(Res.string.imsak), fontWeight = FontWeight.Bold, fontSize = 10.5.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                Text(text = stringResource(Res.string.sunrise), fontWeight = FontWeight.Bold, fontSize = 10.5.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                Text(text = stringResource(Res.string.dhuhr), fontWeight = FontWeight.Bold, fontSize = 10.5.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                Text(text = stringResource(Res.string.asr), fontWeight = FontWeight.Bold, fontSize = 10.5.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                Text(text = stringResource(Res.string.maghrib), fontWeight = FontWeight.Bold, fontSize = 10.5.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                Text(text = stringResource(Res.string.isha), fontWeight = FontWeight.Bold, fontSize = 10.5.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Table Data Rows (Independently Scrollable)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(tableVerticalScrollState),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            for (dayNum in 1..daysInSelectedMonth) {
                                val dayStr = if (dayNum < 10) "0$dayNum" else "$dayNum"
                                val monthStr = if (uiState.currentMonth < 10) "0${uiState.currentMonth}" else "${uiState.currentMonth}"
                                val targetDateKisa = "$dayStr.$monthStr.${uiState.currentYear}"

                                val prayerItem = uiState.monthlyPrayerTimes.firstOrNull { it.MiladiTarihKisa == targetDateKisa }
                                val isToday = targetDateKisa == uiState.todayDateStr

                                val dayOfWeekOrdinal = remember(uiState.currentYear, uiState.currentMonth, dayNum) {
                                    try {
                                        LocalDate(uiState.currentYear, uiState.currentMonth, dayNum).dayOfWeek.ordinal
                                    } catch (_: Exception) {
                                        0
                                    }
                                }
                                val dayOfWeekStr = stringResource(getDayOfWeekResource(dayOfWeekOrdinal))

                                val rowBgColor = when {
                                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                    dayNum % 2 == 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                    else -> Color.Transparent
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(4.dp),
                                    color = rowBgColor
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$dayStr $dayOfWeekStr",
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.width(52.dp)
                                        )

                                        Spacer(modifier = Modifier.weight(1f))

                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            val dashFallback = "—"
                                            val cellTextColor = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            val cellFontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal

                                            Text(text = prayerItem?.Imsak?.ifBlank { dashFallback } ?: dashFallback, fontSize = 11.sp, fontWeight = cellFontWeight, color = cellTextColor, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                            Text(text = prayerItem?.Gunes?.ifBlank { dashFallback } ?: dashFallback, fontSize = 11.sp, fontWeight = cellFontWeight, color = cellTextColor, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                            Text(text = prayerItem?.Ogle?.ifBlank { dashFallback } ?: dashFallback, fontSize = 11.sp, fontWeight = cellFontWeight, color = cellTextColor, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                            Text(text = prayerItem?.Ikindi?.ifBlank { dashFallback } ?: dashFallback, fontSize = 11.sp, fontWeight = cellFontWeight, color = cellTextColor, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                            Text(text = prayerItem?.Aksam?.ifBlank { dashFallback } ?: dashFallback, fontSize = 11.sp, fontWeight = cellFontWeight, color = cellTextColor, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                            Text(text = prayerItem?.Yatsi?.ifBlank { dashFallback } ?: dashFallback, fontSize = 11.sp, fontWeight = cellFontWeight, color = cellTextColor, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                                        }
                                    }
                                }

                                if (dayNum < daysInSelectedMonth) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                                        thickness = 0.5.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Table Legend Note
            Text(
                text = stringResource(Res.string.table_scroll_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Calendar Info Banner Card (Matching Mockup 5)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(Res.string.calendar_info_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

fun getSamplePopulatedPrayerTimes(): List<PrayerTimeItem> {
    val sampleList = mutableListOf<PrayerTimeItem>()
    for (day in 1..30) {
        val dayStr = if (day < 10) "0$day" else "$day"
        sampleList.add(
            PrayerTimeItem(
                Imsak = "04:32",
                Gunes = "06:01",
                Ogle = "13:12",
                Ikindi = "16:51",
                Aksam = "20:08",
                Yatsi = "21:30",
                KibleSaati = "11:45",
                MiladiTarihKisa = "$dayStr.09.2026",
                MiladiTarihUzun = "$day Eylül 2026",
                HicriTarihKisa = "19.03.1448",
                HicriTarihUzun = "19 Rebiülevvel 1448"
            )
        )
    }
    return sampleList
}

@Preview(name = "Calendar Screen Populated Light")
@Composable
fun CalendarScreenPopulatedLightPreview() {
    NurTheme(darkTheme = false) {
        CalendarScreen(
            uiState = CalendarUiState(
                monthlyPrayerTimes = getSamplePopulatedPrayerTimes(),
                currentMonth = 9,
                currentYear = 2026,
                todayDateStr = "01.09.2026",
                locationName = "İstanbul"
            )
        )
    }
}

@Preview(name = "Calendar Screen Populated Dark")
@Composable
fun CalendarScreenPopulatedDarkPreview() {
    NurTheme(darkTheme = true) {
        CalendarScreen(
            uiState = CalendarUiState(
                monthlyPrayerTimes = getSamplePopulatedPrayerTimes(),
                currentMonth = 9,
                currentYear = 2026,
                todayDateStr = "01.09.2026",
                locationName = "İstanbul"
            )
        )
    }
}

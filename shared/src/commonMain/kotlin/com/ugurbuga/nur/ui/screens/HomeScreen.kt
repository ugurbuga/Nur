package com.ugurbuga.nur.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ugurbuga.nur.data.model.PrayerTimeItem
import com.ugurbuga.nur.ui.components.CircularCountdownRing
import com.ugurbuga.nur.ui.components.LocationSelectionBottomSheet
import com.ugurbuga.nur.ui.components.noRippleClickable
import com.ugurbuga.nur.ui.theme.NurTheme
import com.ugurbuga.nur.ui.theme.getCormorantFontFamily
import com.ugurbuga.nur.ui.viewmodel.HomeUiState
import kotlinx.coroutines.delay
import nur.shared.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

data class CalculatedNextPrayer(
    val nameRes: org.jetbrains.compose.resources.StringResource,
    val timeText: String,
    val remainingSeconds: Long,
    val totalDuration: Long,
    val progress: Float,
    val isTomorrow: Boolean
)

fun calculateNextPrayer(
    today: PrayerTimeItem?,
    tomorrow: PrayerTimeItem?
): CalculatedNextPrayer {
    if (today == null || tomorrow == null) {
        return CalculatedNextPrayer(Res.string.imsak, "--:--", 0L, 86400L, 0f, false)
    }

    val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
    val nowSecInDay = ((nowMs / 1000 + 10800) % 86400).toInt() // UTC+3 Turkey timezone

    fun timeToSeconds(timeStr: String): Int {
        val parts = timeStr.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 3600 + m * 60
    }

    val imsakSec = timeToSeconds(today.Imsak)
    val gunesSec = timeToSeconds(today.Gunes)
    val ogleSec = timeToSeconds(today.Ogle)
    val ikindiSec = timeToSeconds(today.Ikindi)
    val aksamSec = timeToSeconds(today.Aksam)
    val yatsiSec = timeToSeconds(today.Yatsi)

    val times = listOf(
        Pair(Res.string.imsak, imsakSec),
        Pair(Res.string.sunrise, gunesSec),
        Pair(Res.string.dhuhr, ogleSec),
        Pair(Res.string.asr, ikindiSec),
        Pair(Res.string.maghrib, aksamSec),
        Pair(Res.string.isha, yatsiSec),
        Pair(Res.string.imsak, timeToSeconds(tomorrow.Imsak) + 86400)
    )

    var prevTime = yatsiSec - 86400
    var nextRes = Res.string.imsak
    var nextTime = imsakSec
    var isTomorrow = false

    for (i in 0 until times.size - 1) {
        val current = times[i]
        val next = times[i+1]
        if (nowSecInDay >= current.second && nowSecInDay < next.second) {
            prevTime = current.second
            nextRes = next.first
            nextTime = next.second
            isTomorrow = next.second > 86400
            break
        }
    }

    if (nowSecInDay < imsakSec) {
        prevTime = yatsiSec - 86400
        nextRes = Res.string.imsak
        nextTime = imsakSec
        isTomorrow = false
    } else if (nowSecInDay >= yatsiSec) {
        prevTime = yatsiSec
        nextRes = Res.string.imsak
        nextTime = timeToSeconds(tomorrow.Imsak) + 86400
        isTomorrow = true
    }

    val effectiveNow = if (isTomorrow && nowSecInDay < imsakSec) nowSecInDay + 86400 else nowSecInDay
    val totalDuration = (nextTime - prevTime).toLong().coerceAtLeast(1L)
    val remainingSeconds = (nextTime - effectiveNow).toLong().coerceAtLeast(0L)
    val progress = (remainingSeconds.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)

    val timeTextStr = if (isTomorrow) tomorrow.Imsak else {
        when (nextRes) {
            Res.string.imsak -> today.Imsak
            Res.string.sunrise -> today.Gunes
            Res.string.dhuhr -> today.Ogle
            Res.string.asr -> today.Ikindi
            Res.string.maghrib -> today.Aksam
            Res.string.isha -> today.Yatsi
            else -> today.Imsak
        }
    }

    return CalculatedNextPrayer(
        nameRes = nextRes,
        timeText = timeTextStr,
        remainingSeconds = remainingSeconds,
        totalDuration = totalDuration,
        progress = progress,
        isTomorrow = isTomorrow
    )
}

fun formatSecondsToCountdown(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    val hStr = if (hrs < 10) "0$hrs" else "$hrs"
    val mStr = if (mins < 10) "0$mins" else "$mins"
    val sStr = if (secs < 10) "0$secs" else "$secs"
    return "$hStr:$mStr:$sStr"
}

@Composable
fun HomeScreen(
    uiState: HomeUiState = HomeUiState(),
    onOpenSettings: () -> Unit = {},
    onLocationSelected: (districtId: String, name: String) -> Unit = { _, _ -> },
    onQuickActionClick: (Int) -> Unit = {}
) {
    val prayerTimes = uiState.todayPrayerTimes
    val tomorrowPrayerTimes = uiState.tomorrowPrayerTimes
    val scrollState = rememberScrollState()
    val cormorantFont = getCormorantFontFamily()

    var showLocationSheet by remember {
        mutableStateOf(false)
    }

    var nextPrayerInfo by remember(prayerTimes, tomorrowPrayerTimes) {
        mutableStateOf(calculateNextPrayer(prayerTimes, tomorrowPrayerTimes))
    }

    LaunchedEffect(prayerTimes, tomorrowPrayerTimes) {
        while (true) {
            nextPrayerInfo = calculateNextPrayer(prayerTimes, tomorrowPrayerTimes)
            delay(1000)
        }
    }

    if (showLocationSheet) {
        LocationSelectionBottomSheet(
            onDismiss = { showLocationSheet = false },
            onLocationSelected = { districtId, name ->
                showLocationSheet = false
                onLocationSelected(districtId, name)
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top Header: "Nûr" title with serif font + Location Dropdown on right + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "✨",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Nûr",
                        fontFamily = cormorantFont,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 32.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Location Pill Dropdown matching Mockup 1
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .noRippleClickable { showLocationSheet = true },
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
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
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = uiState.locationName.ifBlank { stringResource(Res.string.default_city) },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(Res.string.settings),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (uiState.selectedDistrictId.isNullOrEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .noRippleClickable { showLocationSheet = true },
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = stringResource(Res.string.select_location),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(Res.string.select_location_prompt_msg),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { showLocationSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = stringResource(Res.string.select_location),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            } else {
                // Hero Next Prayer Card (Dark Emerald Gradient with Nested Arches SVG Background touching right & bottom edges)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.Unspecified
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF0F362A),
                                        Color(0xFF1B6B55),
                                        Color(0xFF267A62)
                                    )
                                ),
                                shape = RoundedCornerShape(28.dp)
                            )
                    ) {
                        // Nested Arches SVG Artwork touching bottom and right edges
                        Image(
                            painter = painterResource(Res.drawable.ic_nested_arches),
                            contentDescription = null,
                            modifier = Modifier
                                .size(180.dp)
                                .align(Alignment.BottomEnd)
                        )

                        // Content Box with padding
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.next_prayer).uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = stringResource(nextPrayerInfo.nameRes),
                                        fontFamily = cormorantFont,
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        fontSize = 42.sp
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = formatSecondsToCountdown(nextPrayerInfo.remainingSeconds),
                                            style = MaterialTheme.typography.displayLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 32.sp
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFF1D382F)
                                        ) {
                                            Text(
                                                text = nextPrayerInfo.timeText,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF65B99A),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(Res.string.time_to_prayer),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                    HorizontalDivider(
                                        color = Color.White.copy(alpha = 0.3f),
                                        thickness = 1.dp,
                                        modifier = Modifier
                                            .width(160.dp)
                                            .padding(vertical = 2.dp)
                                    )
                                    Text(
                                        text = prayerTimes?.MiladiTarihUzun ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Prayer Times Section Header ("Namaz Vakitleri" with sample data removed)
            val isTomorrowMode = nextPrayerInfo.isTomorrow

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.prayer_times),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Prayer Times Horizontal Strip (6-item for today, 12-item two-row view for tomorrow mode)
            PrayerTimesSection(
                prayerTimes = prayerTimes,
                tomorrowPrayerTimes = tomorrowPrayerTimes,
                isTomorrowMode = isTomorrowMode,
                nextPrayerNameRes = nextPrayerInfo.nameRes
            )

            // Günün Ayeti Card with Spread Lines Pattern Background & Arabic Text Display
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                    .noRippleClickable { onQuickActionClick(1) },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Spread lines pattern watermark across entire card
                    Image(
                        painter = painterResource(Res.drawable.ic_card_lines_pattern),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(Res.string.daily_verse).uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = uiState.dailyVerse?.reference ?: stringResource(Res.string.default_verse_reference),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (uiState.isLoading && uiState.dailyVerse == null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(28.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else {
                                if (!uiState.dailyVerse?.arabicText.isNullOrEmpty()) {
                                    Text(
                                        text = uiState.dailyVerse?.arabicText ?: "",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                }

                                val isTurkish = androidx.compose.ui.text.intl.Locale.current.language.startsWith("tr", ignoreCase = true)
                                val dailyVerseTranslation = if (isTurkish) {
                                    uiState.dailyVerse?.turkishText?.ifBlank { uiState.dailyVerse?.englishText }
                                } else {
                                    uiState.dailyVerse?.englishText?.ifBlank { uiState.dailyVerse?.turkishText }
                                }

                                Text(
                                    text = dailyVerseTranslation?.let { "“$it”" } ?: stringResource(Res.string.default_verse_translation),
                                    fontFamily = cormorantFont,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PrayerTimesSection(
    prayerTimes: PrayerTimeItem?,
    tomorrowPrayerTimes: PrayerTimeItem?,
    isTomorrowMode: Boolean,
    nextPrayerNameRes: org.jetbrains.compose.resources.StringResource
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Islamic geometric pattern watermark touching bottom-end
            Image(
                painter = painterResource(Res.drawable.ic_prayer_card_pattern),
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.BottomEnd)
            )

            if (isTomorrowMode) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.today),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val todayItems = listOf(
                            Triple(stringResource(Res.string.imsak), prayerTimes?.Imsak ?: "--:--", Icons.Default.DarkMode),
                            Triple(stringResource(Res.string.sunrise), prayerTimes?.Gunes ?: "--:--", Icons.Default.WbSunny),
                            Triple(stringResource(Res.string.dhuhr), prayerTimes?.Ogle ?: "--:--", Icons.Default.LightMode),
                            Triple(stringResource(Res.string.asr), prayerTimes?.Ikindi ?: "--:--", Icons.Default.BrightnessMedium),
                            Triple(stringResource(Res.string.maghrib), prayerTimes?.Aksam ?: "--:--", Icons.Default.WbTwilight),
                            Triple(stringResource(Res.string.isha), prayerTimes?.Yatsi ?: "--:--", Icons.Default.NightsStay)
                        )
                        todayItems.forEach { (name, time, icon) ->
                            PrayerTimeCell(title = name, time = time, icon = icon, isHighlighted = false)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text(
                        text = stringResource(Res.string.tomorrow),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tomorrowItems = listOf(
                            Triple(stringResource(Res.string.imsak), tomorrowPrayerTimes?.Imsak ?: "--:--", Icons.Default.DarkMode),
                            Triple(stringResource(Res.string.sunrise), tomorrowPrayerTimes?.Gunes ?: "--:--", Icons.Default.WbSunny),
                            Triple(stringResource(Res.string.dhuhr), tomorrowPrayerTimes?.Ogle ?: "--:--", Icons.Default.LightMode),
                            Triple(stringResource(Res.string.asr), tomorrowPrayerTimes?.Ikindi ?: "--:--", Icons.Default.BrightnessMedium),
                            Triple(stringResource(Res.string.maghrib), tomorrowPrayerTimes?.Aksam ?: "--:--", Icons.Default.WbTwilight),
                            Triple(stringResource(Res.string.isha), tomorrowPrayerTimes?.Yatsi ?: "--:--", Icons.Default.NightsStay)
                        )
                        tomorrowItems.forEach { (name, time, icon) ->
                            val isNext = name == stringResource(Res.string.imsak) && nextPrayerNameRes == Res.string.imsak
                            PrayerTimeCell(title = name, time = time, icon = icon, isHighlighted = isNext)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val items = listOf(
                        Triple(stringResource(Res.string.imsak), prayerTimes?.Imsak ?: "05:13", Icons.Default.DarkMode),
                        Triple(stringResource(Res.string.sunrise), prayerTimes?.Gunes ?: "06:43", Icons.Default.WbSunny),
                        Triple(stringResource(Res.string.dhuhr), prayerTimes?.Ogle ?: "13:04", Icons.Default.LightMode),
                        Triple(stringResource(Res.string.asr), prayerTimes?.Ikindi ?: "16:31", Icons.Default.BrightnessMedium),
                        Triple(stringResource(Res.string.maghrib), prayerTimes?.Aksam ?: "19:12", Icons.Default.WbTwilight),
                        Triple(stringResource(Res.string.isha), prayerTimes?.Yatsi ?: "20:34", Icons.Default.NightsStay)
                    )

                    items.forEach { (name, time, icon) ->
                        val isNext = when (name) {
                            stringResource(Res.string.imsak) -> nextPrayerNameRes == Res.string.imsak
                            stringResource(Res.string.sunrise) -> nextPrayerNameRes == Res.string.sunrise
                            stringResource(Res.string.dhuhr) -> nextPrayerNameRes == Res.string.dhuhr
                            stringResource(Res.string.asr) -> nextPrayerNameRes == Res.string.asr
                            stringResource(Res.string.maghrib) -> nextPrayerNameRes == Res.string.maghrib
                            stringResource(Res.string.isha) -> nextPrayerNameRes == Res.string.isha
                            else -> false
                        }

                        PrayerTimeCell(
                            title = name,
                            time = time,
                            icon = icon,
                            isHighlighted = isNext
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrayerTimeCell(
    title: String,
    time: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isHighlighted: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Text(
                text = time,
                style = MaterialTheme.typography.bodySmall,
                color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(name = "Home Screen Light")
@Composable
fun HomeScreenLightPreview() {
    NurTheme(darkTheme = false) {
        HomeScreen(
            uiState = HomeUiState(
                locationName = "İstanbul, Fatih",
                selectedDistrictId = "9541"
            )
        )
    }
}

@Preview(name = "Home Screen Dark")
@Composable
fun HomeScreenDarkPreview() {
    NurTheme(darkTheme = true) {
        HomeScreen(
            uiState = HomeUiState(
                locationName = "İstanbul, Fatih",
                selectedDistrictId = "9541"
            )
        )
    }
}

@Preview(name = "Home Screen No Location Light")
@Composable
fun HomeScreenNoLocationLightPreview() {
    NurTheme(darkTheme = false) {
        HomeScreen(uiState = HomeUiState(selectedDistrictId = null))
    }
}

@Preview(name = "Home Screen No Location Dark")
@Composable
fun HomeScreenNoLocationDarkPreview() {
    NurTheme(darkTheme = true) {
        HomeScreen(uiState = HomeUiState(selectedDistrictId = null))
    }
}

@Preview(name = "Home Screen Tomorrow Light")
@Composable
fun HomeScreenTomorrowLightPreview() {
    val sampleToday = PrayerTimeItem(
        MiladiTarihKisa = "08.12.2026",
        MiladiTarihUzun = "08 Aralık 2026 Salı",
        HicriTarihKisa = "18-06-1448",
        HicriTarihUzun = "Cemaziyelevvel 1448",
        Imsak = "01:00",
        Gunes = "02:00",
        Ogle = "03:00",
        Ikindi = "04:00",
        Aksam = "05:00",
        Yatsi = "06:00",
        KibleSaati = "11:01",
        AyinSekliURL = ""
    )
    val sampleTomorrow = sampleToday.copy(
        MiladiTarihKisa = "09.12.2026",
        MiladiTarihUzun = "09 Aralık 2026 Çarşamba",
        Imsak = "06:38",
        Gunes = "08:10",
        Ogle = "13:02",
        Ikindi = "15:23",
        Aksam = "17:44",
        Yatsi = "19:10"
    )
    val sampleState = HomeUiState(
        locationName = "İstanbul, Fatih",
        selectedDistrictId = "9541",
        todayPrayerTimes = sampleToday,
        tomorrowPrayerTimes = sampleTomorrow
    )
    NurTheme(darkTheme = false) {
        HomeScreen(uiState = sampleState)
    }
}

@Preview(name = "Home Screen Tomorrow Dark")
@Composable
fun HomeScreenTomorrowDarkPreview() {
    val sampleToday = PrayerTimeItem(
        MiladiTarihKisa = "08.12.2026",
        MiladiTarihUzun = "08 Aralık 2026 Salı",
        HicriTarihKisa = "18-06-1448",
        HicriTarihUzun = "Cemaziyelevvel 1448",
        Imsak = "01:00",
        Gunes = "02:00",
        Ogle = "03:00",
        Ikindi = "04:00",
        Aksam = "05:00",
        Yatsi = "06:00",
        KibleSaati = "11:01",
        AyinSekliURL = ""
    )
    val sampleTomorrow = sampleToday.copy(
        MiladiTarihKisa = "09.12.2026",
        MiladiTarihUzun = "09 Aralık 2026 Çarşamba",
        Imsak = "06:38",
        Gunes = "08:10",
        Ogle = "13:02",
        Ikindi = "15:23",
        Aksam = "17:44",
        Yatsi = "19:10"
    )
    val sampleState = HomeUiState(
        locationName = "İstanbul, Fatih",
        selectedDistrictId = "9541",
        todayPrayerTimes = sampleToday,
        tomorrowPrayerTimes = sampleTomorrow
    )
    NurTheme(darkTheme = true) {
        HomeScreen(uiState = sampleState)
    }
}

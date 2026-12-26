package com.ugurbuga.nur.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import kotlinx.datetime.Clock
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ugurbuga.nur.data.model.PrayerTimeItem
import com.ugurbuga.nur.ui.components.LocationSelectionBottomSheet
import com.ugurbuga.nur.ui.components.noRippleClickable
import com.ugurbuga.nur.ui.theme.NurTheme
import com.ugurbuga.nur.ui.theme.getCormorantFontFamily
import com.ugurbuga.nur.ui.viewmodel.HomeUiState
import kotlinx.coroutines.delay
import nur.shared.generated.resources.Res
import nur.shared.generated.resources.asr
import nur.shared.generated.resources.daily_verse
import nur.shared.generated.resources.default_city
import nur.shared.generated.resources.dhuhr
import nur.shared.generated.resources.ic_app_logo
import nur.shared.generated.resources.ic_card_lines_pattern
import nur.shared.generated.resources.ic_nested_arches
import nur.shared.generated.resources.ic_prayer_card_pattern
import nur.shared.generated.resources.imsak
import nur.shared.generated.resources.isha
import nur.shared.generated.resources.maghrib
import nur.shared.generated.resources.next_prayer
import nur.shared.generated.resources.prayer_times
import nur.shared.generated.resources.select_location
import nur.shared.generated.resources.select_location_prompt_msg
import nur.shared.generated.resources.settings
import nur.shared.generated.resources.sunrise
import nur.shared.generated.resources.time_to_prayer
import nur.shared.generated.resources.today
import nur.shared.generated.resources.tomorrow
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
        return CalculatedNextPrayer(Res.string.imsak, "", 0L, 86400L, 0f, false)
    }

    val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
    val nowSecInDay = ((nowMs / 1000 + 10800) % 86400).toInt() // UTC+3 Turkey timezone

    fun timeToSeconds(timeStr: String): Int {
        val parts = timeStr.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 3600 + m * 60
    }

    val imsakSec = timeToSeconds(today.fajr)
    val gunesSec = timeToSeconds(today.sunrise)
    val ogleSec = timeToSeconds(today.dhuhr)
    val ikindiSec = timeToSeconds(today.asr)
    val aksamSec = timeToSeconds(today.maghrib)
    val yatsiSec = timeToSeconds(today.isha)

    val times = listOf(
        Pair(Res.string.imsak, imsakSec),
        Pair(Res.string.sunrise, gunesSec),
        Pair(Res.string.dhuhr, ogleSec),
        Pair(Res.string.asr, ikindiSec),
        Pair(Res.string.maghrib, aksamSec),
        Pair(Res.string.isha, yatsiSec),
        Pair(Res.string.imsak, timeToSeconds(tomorrow.fajr) + 86400)
    )

    var prevTime = yatsiSec - 86400
    var nextRes = Res.string.imsak
    var nextTime = imsakSec
    var isTomorrow = false

    for (i in 0 until times.size - 1) {
        val current = times[i]
        val next = times[i + 1]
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
        nextTime = timeToSeconds(tomorrow.fajr) + 86400
        isTomorrow = true
    }

    val effectiveNow =
        if (isTomorrow && nowSecInDay < imsakSec) nowSecInDay + 86400 else nowSecInDay
    val totalDuration = (nextTime - prevTime).toLong().coerceAtLeast(1L)
    val remainingSeconds = (nextTime - effectiveNow).toLong().coerceAtLeast(0L)
    val progress = (remainingSeconds.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)

    val timeTextStr = if (isTomorrow) tomorrow.fajr else {
        when (nextRes) {
            Res.string.imsak -> today.fajr
            Res.string.sunrise -> today.sunrise
            Res.string.dhuhr -> today.dhuhr
            Res.string.asr -> today.asr
            Res.string.maghrib -> today.maghrib
            Res.string.isha -> today.isha
            else -> today.fajr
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
    onNavigateToVerse: (Int, Int) -> Unit = { _, _ -> }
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
            HomeTopBar(
                locationName = uiState.locationName,
                onLocationClick = { showLocationSheet = true },
                onOpenSettings = onOpenSettings,
                cormorantFont = cormorantFont
            )

            if (uiState.selectedDistrictId.isNullOrEmpty()) {
                NoLocationCard(onSelectLocation = { showLocationSheet = true })
            } else {
                HeroNextPrayerCard(
                    nextPrayerInfo = nextPrayerInfo,
                    prayerTimes = prayerTimes,
                    cormorantFont = cormorantFont
                )
            }

            if (!uiState.selectedDistrictId.isNullOrEmpty()) {
                val isTomorrowMode = nextPrayerInfo.isTomorrow

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.prayer_times),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                PrayerTimesSection(
                    prayerTimes = prayerTimes,
                    tomorrowPrayerTimes = tomorrowPrayerTimes,
                    isTomorrowMode = isTomorrowMode,
                    nextPrayerNameRes = nextPrayerInfo.nameRes
                )
            }

            // Günün Ayeti Card with Spread Lines Pattern Background & Arabic Text Display
            DailyVerseCard(
                uiState = uiState,
                cormorantFont = cormorantFont,
                onClick = {
                    val dailyVerse = uiState.dailyVerse
                    val sNum = dailyVerse?.surahNumber
                    val aNum = dailyVerse?.ayahNumber
                    if (sNum != null && aNum !=null) {
                        onNavigateToVerse(sNum, aNum)
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HomeTopBar(
    locationName: String,
    onLocationClick: () -> Unit,
    onOpenSettings: () -> Unit,
    cormorantFont: FontFamily
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_app_logo),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }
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
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .noRippleClickable(onLocationClick),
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
                        text = locationName.ifBlank { stringResource(Res.string.select_location) },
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
}

@Composable
fun NoLocationCard(onSelectLocation: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onSelectLocation),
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
                onClick = onSelectLocation,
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
}

@Composable
fun HeroNextPrayerCard(
    nextPrayerInfo: CalculatedNextPrayer,
    prayerTimes: PrayerTimeItem?,
    cormorantFont: FontFamily
) {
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
            Image(
                painter = painterResource(Res.drawable.ic_nested_arches),
                contentDescription = null,
                modifier = Modifier
                    .size(180.dp)
                    .align(Alignment.BottomEnd)
            )

            if (!prayerTimes?.moonPhaseUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = prayerTimes.moonPhaseUrl,
                    contentDescription = "Moon Phase",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .size(42.dp)
                        .clip(CircleShape),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }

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
                            text = prayerTimes?.gregorianDateLong.orEmpty(),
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

@Composable
fun DailyVerseCard(
    uiState: HomeUiState,
    cormorantFont: FontFamily,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .noRippleClickable(onClick),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_card_lines_pattern),
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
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
                            text = uiState.dailyVerse?.reference.orEmpty(),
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
                                text = uiState.dailyVerse?.arabicText.orEmpty(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        val isTurkish =
                            androidx.compose.ui.text.intl.Locale.current.language.startsWith(
                                "tr",
                                ignoreCase = true
                            )
                        val dailyVerseTranslation = if (isTurkish) {
                            uiState.dailyVerse?.turkishText?.ifBlank { uiState.dailyVerse?.englishText }
                        } else {
                            uiState.dailyVerse?.englishText?.ifBlank { uiState.dailyVerse?.turkishText }
                        }

                        Text(
                            text = dailyVerseTranslation?.let { "“$it”" }.orEmpty(),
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
}

@Composable
fun PrayerTimesSection(
    prayerTimes: PrayerTimeItem?,
    tomorrowPrayerTimes: PrayerTimeItem?,
    isTomorrowMode: Boolean,
    nextPrayerNameRes: org.jetbrains.compose.resources.StringResource
) {
    if (isTomorrowMode) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PrayerTimesCard(
                title = stringResource(Res.string.today),
                prayerTimes = prayerTimes,
                nextPrayerNameRes = null
            )
            PrayerTimesCard(
                title = stringResource(Res.string.tomorrow),
                prayerTimes = tomorrowPrayerTimes,
                nextPrayerNameRes = nextPrayerNameRes
            )
        }
    } else {
        PrayerTimesCard(
            title = null,
            prayerTimes = prayerTimes,
            nextPrayerNameRes = nextPrayerNameRes
        )
    }
}

@Composable
fun PrayerTimesCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    prayerTimes: PrayerTimeItem?,
    nextPrayerNameRes: org.jetbrains.compose.resources.StringResource? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(Res.drawable.ic_prayer_card_pattern),
                    contentDescription = null,
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.BottomEnd)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val items = listOf(
                        Triple(
                            stringResource(Res.string.imsak),
                            prayerTimes?.fajr.orEmpty(),
                            Icons.Default.DarkMode
                        ),
                        Triple(
                            stringResource(Res.string.sunrise),
                            prayerTimes?.sunrise.orEmpty(),
                            Icons.Default.WbSunny
                        ),
                        Triple(
                            stringResource(Res.string.dhuhr),
                            prayerTimes?.dhuhr.orEmpty(),
                            Icons.Default.LightMode
                        ),
                        Triple(
                            stringResource(Res.string.asr),
                            prayerTimes?.asr.orEmpty(),
                            Icons.Default.BrightnessMedium
                        ),
                        Triple(
                            stringResource(Res.string.maghrib),
                            prayerTimes?.maghrib.orEmpty(),
                            Icons.Default.WbTwilight
                        ),
                        Triple(
                            stringResource(Res.string.isha),
                            prayerTimes?.isha.orEmpty(),
                            Icons.Default.NightsStay
                        )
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
    icon: ImageVector,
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

val previewSampleToday = PrayerTimeItem(
    gregorianDateShort = "08.12.2026",
    gregorianDateLong = "08 Aralık 2026 Salı",
    hijriDateShort = "18-06-1448",
    hijriDateLong = "Cemaziyelevvel 1448",
    fajr = "01:00",
    sunrise = "02:00",
    dhuhr = "03:00",
    asr = "04:00",
    maghrib = "05:00",
    isha = "06:00",
    qiblaTime = "11:01",
    moonPhaseUrl = "https://namazvakti.diyanet.gov.tr/images/r6.gif"
)

val previewSampleTomorrow = previewSampleToday.copy(
    gregorianDateShort = "09.12.2026",
    gregorianDateLong = "09 Aralık 2026 Çarşamba",
    fajr = "06:38",
    sunrise = "08:10",
    dhuhr = "13:02",
    asr = "15:23",
    maghrib = "17:44",
    isha = "19:10"
)

@Preview(name = "Home Screen Light")
@Composable
fun HomeScreenLightPreview() {
    NurTheme(darkTheme = false) {
        HomeScreen(
            uiState = HomeUiState(
                locationName = "İstanbul, Fatih",
                selectedDistrictId = "9541",
                todayPrayerTimes = previewSampleToday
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
                selectedDistrictId = "9541",
                todayPrayerTimes = previewSampleToday
            )
        )
    }
}

@Preview(name = "Home Screen No Location Light")
@Composable
fun HomeScreenNoLocationLightPreview() {
    NurTheme(darkTheme = false) {
        HomeScreen(uiState = HomeUiState(todayPrayerTimes = previewSampleToday))
    }
}

@Preview(name = "Home Screen No Location Dark")
@Composable
fun HomeScreenNoLocationDarkPreview() {
    NurTheme(darkTheme = true) {
        HomeScreen(uiState = HomeUiState(todayPrayerTimes = previewSampleToday))
    }
}

@Preview(name = "Home Screen Tomorrow Light")
@Composable
fun HomeScreenTomorrowLightPreview() {
    val sampleState = HomeUiState(
        locationName = "İstanbul, Fatih",
        selectedDistrictId = "9541",
        todayPrayerTimes = previewSampleToday,
        tomorrowPrayerTimes = previewSampleTomorrow
    )
    NurTheme(darkTheme = false) {
        HomeScreen(uiState = sampleState)
    }
}

@Preview(name = "Home Screen Tomorrow Dark")
@Composable
fun HomeScreenTomorrowDarkPreview() {
    val sampleState = HomeUiState(
        locationName = "İstanbul, Fatih",
        selectedDistrictId = "9541",
        todayPrayerTimes = previewSampleToday,
        tomorrowPrayerTimes = previewSampleTomorrow
    )
    NurTheme(darkTheme = true) {
        HomeScreen(uiState = sampleState)
    }
}

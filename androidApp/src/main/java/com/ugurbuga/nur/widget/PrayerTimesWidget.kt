package com.ugurbuga.nur.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.ugurbuga.nur.MainActivity
import com.ugurbuga.nur.R
import com.ugurbuga.nur.data.model.PrayerTimeItem
import com.ugurbuga.nur.data.repository.PrayerRepository
import com.ugurbuga.nur.ui.screens.calculateNextPrayer
import com.ugurbuga.nur.ui.screens.formatSecondsToCountdown
import com.ugurbuga.nur.util.LocalSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import com.ugurbuga.nur.util.AndroidContext
import com.ugurbuga.nur.util.SettingsKeys

data class WidgetPrayerItem(
    val name: String,
    val time: String,
    val iconRes: Int
)

suspend fun refreshPrayerTimesData(context: Context? = null) {
    try {
        if (context != null) {
            AndroidContext.context = context.applicationContext
        }
        val settings = LocalSettings()
        val districtId = settings.getString(SettingsKeys.KEY_SELECTED_DISTRICT_ID)
        if (!districtId.isNullOrEmpty()) {
            val repository = PrayerRepository()
            val timesList = repository.getPrayerTimes(districtId)
            if (timesList.isNotEmpty()) {
                val jsonFormatter = Json { ignoreUnknownKeys = true; isLenient = true }
                val jsonStr = jsonFormatter.encodeToString(ListSerializer(PrayerTimeItem.serializer()), timesList)
                settings.putString(SettingsKeys.getCachedPrayerTimesKey(districtId), jsonStr)
            }
        }
    } catch (_: Exception) {}
}

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        AndroidContext.context = context.applicationContext
        refreshPrayerTimesData(context)
        PrayerTimesWidget().update(context, glanceId)
        PrayerTimesWidget().updateAll(context)
    }
}

class PrayerTimesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PrayerTimesWidget()

    override fun onReceive(context: Context, intent: Intent) {
        AndroidContext.context = context.applicationContext
        super.onReceive(context, intent)
        if (intent.action == "com.ugurbuga.nur.action.UPDATE_PRAYER_WIDGET" || intent.action == "com.ugurbuga.nur.action.REFRESH_PRAYER_WIDGET") {
            CoroutineScope(Dispatchers.IO).launch {
                refreshPrayerTimesData(context)
                PrayerTimesWidget().updateAll(context)
            }
        }
    }
}

class PrayerTimesWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        AndroidContext.context = context.applicationContext
        val settings = LocalSettings()
        val districtId = settings.getString(SettingsKeys.KEY_SELECTED_DISTRICT_ID)
        val locationName = settings.getString(SettingsKeys.KEY_SELECTED_LOCATION_NAME) ?: ""

        var todayItem: PrayerTimeItem? = null
        var tomorrowItem: PrayerTimeItem? = null

        if (!districtId.isNullOrEmpty()) {
            var cachedJson = settings.getString(SettingsKeys.getCachedPrayerTimesKey(districtId))
            val jsonFormatter = Json { ignoreUnknownKeys = true; isLenient = true }
            var timesList: List<PrayerTimeItem> = emptyList()

            if (!cachedJson.isNullOrEmpty()) {
                try {
                    timesList = jsonFormatter.decodeFromString(ListSerializer(PrayerTimeItem.serializer()), cachedJson)
                } catch (_: Exception) {}
            }

            val localDate = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            val d = if (localDate.day < 10) "0${localDate.day}" else localDate.day.toString()
            val m = if (localDate.month.ordinal + 1 < 10) "0${localDate.month.ordinal + 1}" else (localDate.month.ordinal + 1).toString()
            val todayStr = "$d.$m.${localDate.year}"

            todayItem = timesList.firstOrNull { it.gregorianDateShort == todayStr }

            if (todayItem == null) {
                val repository = PrayerRepository()
                val freshTimesList = repository.getPrayerTimes(districtId)
                if (freshTimesList.isNotEmpty()) {
                    timesList = freshTimesList
                    try {
                        cachedJson = jsonFormatter.encodeToString(ListSerializer(PrayerTimeItem.serializer()), timesList)
                        settings.putString(SettingsKeys.getCachedPrayerTimesKey(districtId), cachedJson)
                    } catch (_: Exception) {}
                    todayItem = timesList.firstOrNull { it.gregorianDateShort == todayStr } ?: timesList.firstOrNull()
                }
            }

            if (todayItem != null && timesList.isNotEmpty()) {
                val itemIndex = timesList.indexOf(todayItem)
                if (itemIndex in 0 until timesList.size - 1) {
                    tomorrowItem = timesList[itemIndex + 1]
                }
            }
        }

        if (todayItem != null) {
            val nextInfo = calculateNextPrayer(todayItem, tomorrowItem)
            val triggerMs = System.currentTimeMillis() + (nextInfo.remainingSeconds * 1000) + 1500L
            scheduleNextPrayerAlarm(context, triggerMs)
        }

        provideContent {
            GlanceTheme {
                WidgetContent(
                    context = context,
                    locationName = locationName,
                    hasLocation = !districtId.isNullOrEmpty(),
                    todayItem = todayItem,
                    tomorrowItem = tomorrowItem,
                    isPreview = false
                )
            }
        }
    }

    private fun scheduleNextPrayerAlarm(context: Context, triggerAtMs: Long) {
        if (triggerAtMs <= System.currentTimeMillis()) return

        val intent = Intent(context, PrayerTimesWidgetReceiver::class.java).apply {
            action = "com.ugurbuga.nur.action.UPDATE_PRAYER_WIDGET"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            val showIntent = Intent(context, MainActivity::class.java)
            val showPendingIntent = PendingIntent.getActivity(
                context,
                0,
                showIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMs, showPendingIntent),
                pendingIntent
            )
        } catch (_: Exception) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            } catch (_: Exception) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        }
    }
}

@Composable
fun WidgetContent(
    context: Context,
    locationName: String,
    hasLocation: Boolean,
    todayItem: PrayerTimeItem?,
    tomorrowItem: PrayerTimeItem?,
    isPreview: Boolean = false
) {
    val darkEmerald = Color(0xFF0F362A)
    val lightEmerald = Color(0xFF1B6B55)
    val accentGold = Color(0xFFA5EDC9)
    val textColor = Color.White

    val fontCormorant = FontFamily.Serif
    val fontOutfitMedium = FontFamily.SansSerif
    val fontOutfitBold = FontFamily.SansSerif

    val baseModifier = GlanceModifier
        .fillMaxSize()
        .background(ColorProvider(day = darkEmerald, night = darkEmerald))
        .cornerRadius(24.dp)
        .padding(16.dp)

    val rootModifier = if (!isPreview) {
        baseModifier.clickable(actionStartActivity<MainActivity>())
    } else {
        baseModifier
    }

    Box(
        modifier = rootModifier,
        contentAlignment = Alignment.TopStart
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✨ Nûr",
                        style = TextStyle(
                            color = ColorProvider(day = accentGold, night = accentGold),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontCormorant
                        )
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = locationName.ifBlank { "Konum Seç" },
                        style = TextStyle(
                            color = ColorProvider(day = textColor.copy(alpha = 0.85f), night = textColor.copy(alpha = 0.85f)),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontOutfitMedium
                        )
                    )
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    val refreshModifier = if (!isPreview) {
                        GlanceModifier
                            .size(20.dp)
                            .clickable(actionRunCallback<RefreshWidgetAction>())
                    } else {
                        GlanceModifier.size(20.dp)
                    }
                    Image(
                        provider = ImageProvider(R.drawable.ic_refresh),
                        contentDescription = "Yenile",
                        modifier = refreshModifier,
                        colorFilter = ColorFilter.tint(ColorProvider(day = textColor.copy(alpha = 0.85f), night = textColor.copy(alpha = 0.85f)))
                    )
                }

                Spacer(modifier = GlanceModifier.defaultWeight())

                if (!hasLocation || todayItem == null) {
                    Box(
                        modifier = GlanceModifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Vakitleri görmek için dokunup bir konum seçin",
                                style = TextStyle(
                                    color = ColorProvider(day = textColor, night = textColor),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontOutfitMedium
                                )
                            )
                            if (!isPreview) {
                                Spacer(modifier = GlanceModifier.height(8.dp))
                                Row(
                                    modifier = GlanceModifier
                                        .background(ColorProvider(day = lightEmerald, night = lightEmerald))
                                        .cornerRadius(8.dp)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .clickable(actionRunCallback<RefreshWidgetAction>()),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        provider = ImageProvider(R.drawable.ic_refresh),
                                        contentDescription = "Yenile",
                                        modifier = GlanceModifier.size(16.dp),
                                        colorFilter = ColorFilter.tint(ColorProvider(day = accentGold, night = accentGold))
                                    )
                                    Spacer(modifier = GlanceModifier.width(6.dp))
                                    Text(
                                        text = "Yenile",
                                        style = TextStyle(
                                            color = ColorProvider(day = accentGold, night = accentGold),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = fontOutfitBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val nextInfo = calculateNextPrayer(todayItem, tomorrowItem)
                    val baseTimeMs = SystemClock.elapsedRealtime() + (nextInfo.remainingSeconds * 1000)
                    val nextPrayerNameStr = when (nextInfo.timeText) {
                        todayItem.fajr -> "İmsak"
                        todayItem.sunrise -> "Güneş"
                        todayItem.dhuhr -> "Öğle"
                        todayItem.asr -> "İkindi"
                        todayItem.maghrib -> "Akşam"
                        todayItem.isha -> "Yatsı"
                        else -> "Sıradaki Vakit"
                    }

                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SIRADAKİ VAKİT",
                                style = TextStyle(
                                    color = ColorProvider(day = textColor.copy(alpha = 0.7f), night = textColor.copy(alpha = 0.7f)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = fontOutfitBold
                                )
                            )
                            Text(
                                text = nextPrayerNameStr,
                                style = TextStyle(
                                    color = ColorProvider(day = textColor, night = textColor),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = fontCormorant
                                )
                            )
                        }

                        Spacer(modifier = GlanceModifier.defaultWeight())

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "KALAN SÜRE",
                                style = TextStyle(
                                    color = ColorProvider(day = textColor.copy(alpha = 0.7f), night = textColor.copy(alpha = 0.7f)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = fontOutfitBold
                                )
                            )
                            if (isPreview) {
                                Text(
                                    text = formatSecondsToCountdown(nextInfo.remainingSeconds),
                                    style = TextStyle(
                                        color = ColorProvider(day = accentGold, night = accentGold),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = fontOutfitBold
                                    )
                                )
                            } else {
                                AndroidRemoteViews(
                                    remoteViews = RemoteViews(context.packageName, R.layout.widget_chronometer).apply {
                                        setChronometer(R.id.widget_chronometer, baseTimeMs, null, true)
                                        setChronometerCountDown(R.id.widget_chronometer, true)
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = GlanceModifier.defaultWeight())
                }
            }

            if (hasLocation && todayItem != null) {
                val nextInfo = calculateNextPrayer(todayItem, tomorrowItem)
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val timesList = listOf(
                        WidgetPrayerItem("İmsak", todayItem.fajr, R.drawable.ic_prayer_imsak),
                        WidgetPrayerItem("Güneş", todayItem.sunrise, R.drawable.ic_prayer_gunes),
                        WidgetPrayerItem("Öğle", todayItem.dhuhr, R.drawable.ic_prayer_ogle),
                        WidgetPrayerItem("İkindi", todayItem.asr, R.drawable.ic_prayer_ikindi),
                        WidgetPrayerItem("Akşam", todayItem.maghrib, R.drawable.ic_prayer_aksam),
                        WidgetPrayerItem("Yatsı", todayItem.isha, R.drawable.ic_prayer_yatsi)
                    )

                    timesList.forEach { (name, time, iconRes) ->
                        val isNext = time == nextInfo.timeText
                        val bg = if (isNext) lightEmerald else darkEmerald
                        val fg = if (isNext) accentGold else textColor.copy(alpha = 0.8f)
                        val mainFg = if (isNext) accentGold else textColor

                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .background(ColorProvider(day = bg, night = bg))
                                .cornerRadius(8.dp)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    provider = ImageProvider(iconRes),
                                    contentDescription = name,
                                    modifier = GlanceModifier.size(16.dp),
                                    colorFilter = ColorFilter.tint(ColorProvider(day = fg, night = fg))
                                )
                                Spacer(modifier = GlanceModifier.height(3.dp))
                                Text(
                                    text = name,
                                    style = TextStyle(
                                        color = ColorProvider(day = fg, night = fg),
                                        fontSize = 10.sp,
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                        fontFamily = fontOutfitMedium
                                    )
                                )
                                Text(
                                    text = time,
                                    style = TextStyle(
                                        color = ColorProvider(day = mainFg, night = mainFg),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = fontOutfitBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 340, heightDp = 180)
@Composable
fun PrayerTimesWidgetLightPreview() {
    val sampleToday = PrayerTimeItem(
        gregorianDateShort = "08.12.2026",
        gregorianDateLong = "08 Aralık 2026 Salı",
        hijriDateShort = "18-06-1448",
        hijriDateLong = "Cemaziyelevvel 1448",
        fajr = "05:13",
        sunrise = "06:43",
        dhuhr = "13:04",
        asr = "16:31",
        maghrib = "19:12",
        isha = "20:34",
        qiblaTime = "11:01",
        moonPhaseUrl = ""
    )
    val sampleTomorrow = sampleToday.copy(
        gregorianDateShort = "09.12.2026",
        fajr = "05:12",
        sunrise = "06:42",
        dhuhr = "13:04",
        asr = "16:32",
        maghrib = "19:13",
        isha = "20:35"
    )
    GlanceTheme {
        WidgetContent(
            context = LocalContext.current,
            locationName = "İstanbul, Fatih",
            hasLocation = true,
            todayItem = sampleToday,
            tomorrowItem = sampleTomorrow,
            isPreview = true
        )
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 340, heightDp = 180)
@Composable
fun PrayerTimesWidgetDarkPreview() {
    val sampleToday = PrayerTimeItem(
        gregorianDateShort = "08.12.2026",
        gregorianDateLong = "08 Aralık 2026 Salı",
        hijriDateShort = "18-06-1448",
        hijriDateLong = "Cemaziyelevvel 1448",
        fajr = "05:13",
        sunrise = "06:43",
        dhuhr = "13:04",
        asr = "16:31",
        maghrib = "19:12",
        isha = "20:34",
        qiblaTime = "11:01",
        moonPhaseUrl = ""
    )
    val sampleTomorrow = sampleToday.copy(
        gregorianDateShort = "09.12.2026",
        fajr = "05:12",
        sunrise = "06:42",
        dhuhr = "13:04",
        asr = "16:32",
        maghrib = "19:13",
        isha = "20:35"
    )
    GlanceTheme {
        WidgetContent(
            context = LocalContext.current,
            locationName = "İstanbul, Fatih",
            hasLocation = true,
            todayItem = sampleToday,
            tomorrowItem = sampleTomorrow,
            isPreview = true
        )
    }
}

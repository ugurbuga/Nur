package com.ugurbuga.nur.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Country(
    val UlkeAdi: String,
    val UlkeAdiEn: String,
    val UlkeID: String
)

@Serializable
data class City(
    val SehirAdi: String,
    val SehirAdiEn: String,
    val SehirID: String
)

@Serializable
data class District(
    val IlceAdi: String,
    val IlceAdiEn: String,
    val IlceID: String
)

@Serializable
data class PrayerTimeItem(
    @SerialName("MiladiTarihKisa") val gregorianDateShort: String,
    @SerialName("MiladiTarihUzun") val gregorianDateLong: String,
    @SerialName("MiladiTarihUzunIso8601") val gregorianDateIso8601: String? = null,
    @SerialName("HicriTarihKisa") val hijriDateShort: String,
    @SerialName("HicriTarihUzun") val hijriDateLong: String,
    @SerialName("Imsak") val fajr: String,
    @SerialName("Gunes") val sunrise: String,
    @SerialName("Ogle") val dhuhr: String,
    @SerialName("Ikindi") val asr: String,
    @SerialName("Aksam") val maghrib: String,
    @SerialName("Yatsi") val isha: String,
    @SerialName("KibleSaati") val qiblaTime: String,
    @SerialName("AyinSekliURL") val moonPhaseUrl: String? = null
)

@Serializable
data class YearlyPrayerTimesDto(
    @SerialName("imsak") val fajr: String = "",
    @SerialName("gunes") val sunrise: String = "",
    @SerialName("ogle") val dhuhr: String = "",
    @SerialName("ikindi") val asr: String = "",
    @SerialName("aksam") val maghrib: String = "",
    @SerialName("yatsi") val isha: String = ""
)

@Serializable
data class YearlyHijriDateDto(
    @SerialName("full_date") val fullDate: String = ""
)

@Serializable
data class YearlyPrayerItemDto(
    @SerialName("date") val date: String = "",
    @SerialName("hijri_date") val hijriDate: YearlyHijriDateDto? = null,
    @SerialName("times") val times: YearlyPrayerTimesDto? = null
)

fun YearlyPrayerItemDto.toPrayerTimeItem(): PrayerTimeItem {
    val dateParts = date.take(10).split("-")
    val year = dateParts.getOrNull(0) ?: "2026"
    val month = dateParts.getOrNull(1) ?: "01"
    val day = dateParts.getOrNull(2) ?: "01"
    val shortDate = "$day.$month.$year"

    return PrayerTimeItem(
        gregorianDateShort = shortDate,
        gregorianDateLong = shortDate,
        gregorianDateIso8601 = date,
        hijriDateShort = hijriDate?.fullDate.orEmpty(),
        hijriDateLong = hijriDate?.fullDate.orEmpty(),
        fajr = times?.fajr.orEmpty(),
        sunrise = times?.sunrise.orEmpty(),
        dhuhr = times?.dhuhr.orEmpty(),
        asr = times?.asr.orEmpty(),
        maghrib = times?.maghrib.orEmpty(),
        isha = times?.isha.orEmpty(),
        qiblaTime = ""
    )
}

@Serializable
data class ImsakiyemYearlyResponse(
    val success: Boolean = false,
    val data: List<YearlyPrayerItemDto> = emptyList()
)

data class LastReadPosition(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val progressPercentage: Int
)

enum class DailyContentType {
    VERSE, DUA
}

@Serializable
data class DailyContent(
    val id: String,
    val type: DailyContentType,
    val title: String,
    val arabicText: String,
    val transliteration: String? = null,
    val turkishText: String,
    val englishText: String,
    val source: String? = null,
    val reference: String? = null,
    val date: String? = null,
    val category: String? = null,
    val surahNumber: Int? = null,
    val ayahNumber: Int? = null
)

@Serializable
data class DuaItem(
    val id: String,
    val title: String,
    val category: String,
    val arabicText: String,
    val transliteration: String,
    val turkishText: String,
    val englishText: String,
    val source: String
)

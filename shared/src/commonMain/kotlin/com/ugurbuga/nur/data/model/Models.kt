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
data class ImsakiyemYearlyResponse(
    val success: Boolean = false,
    val data: List<PrayerTimeItem> = emptyList()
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
    val category: String? = null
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

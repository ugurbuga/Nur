package com.ugurbuga.nur.data.model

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
    val MiladiTarihKisa: String,
    val MiladiTarihUzun: String,
    val MiladiTarihUzunIso8601: String? = null,
    val HicriTarihKisa: String,
    val HicriTarihUzun: String,
    val Imsak: String,
    val Gunes: String,
    val Ogle: String,
    val Ikindi: String,
    val Aksam: String,
    val Yatsi: String,
    val KibleSaati: String,
    val AyinSekliURL: String? = null
)

@Serializable
data class ImsakiyemYearlyResponse(
    val success: Boolean = false,
    val code: Int = 200,
    val message: String? = null,
    val data: List<ImsakiyemYearlyItem> = emptyList()
)

@Serializable
data class ImsakiyemYearlyItem(
    val _id: String? = null,
    val date: String,
    val hijri_date: ImsakiyemHijriDate? = null,
    val times: ImsakiyemTimesDto
)

@Serializable
data class ImsakiyemHijriDate(
    val day: Int? = null,
    val month: Int? = null,
    val month_name: String? = null,
    val month_name_en: String? = null,
    val year: Int? = null,
    val full_date: String? = null
)

@Serializable
data class ImsakiyemTimesDto(
    val imsak: String,
    val gunes: String,
    val ogle: String,
    val ikindi: String,
    val aksam: String,
    val yatsi: String
)

fun ImsakiyemYearlyItem.toPrayerTimeItem(): PrayerTimeItem {
    val datePart = date.take(10)
    val parts = datePart.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
    val m = parts.getOrNull(1)?.toIntOrNull() ?: 1
    val d = parts.getOrNull(2)?.toIntOrNull() ?: 1

    val dStr = if (d < 10) "0$d" else "$d"
    val mStr = if (m < 10) "0$m" else "$m"
    val miladiKisa = "$dStr.$mStr.$y"

    val localDate = kotlinx.datetime.LocalDate(y, m, d)
    val dayNameStr = when (localDate.dayOfWeek) {
        kotlinx.datetime.DayOfWeek.MONDAY -> "Pazartesi"
        kotlinx.datetime.DayOfWeek.TUESDAY -> "Salı"
        kotlinx.datetime.DayOfWeek.WEDNESDAY -> "Çarşamba"
        kotlinx.datetime.DayOfWeek.THURSDAY -> "Perşembe"
        kotlinx.datetime.DayOfWeek.FRIDAY -> "Cuma"
        kotlinx.datetime.DayOfWeek.SATURDAY -> "Cumartesi"
        kotlinx.datetime.DayOfWeek.SUNDAY -> "Pazar"
        else -> ""
    }
    val monthNameStr = when (m) {
        1 -> "Ocak"; 2 -> "Şubat"; 3 -> "Mart"; 4 -> "Nisan"; 5 -> "Mayıs"; 6 -> "Haziran"
        7 -> "Temmuz"; 8 -> "Ağustos"; 9 -> "Eylül"; 10 -> "Ekim"; 11 -> "Kasım"; 12 -> "Aralık"
        else -> ""
    }
    val miladiUzun = "$dStr $monthNameStr $y $dayNameStr"

    val hicriUzun = hijri_date?.full_date ?: ""
    val hicriKisa = if (hijri_date != null && hijri_date.day != null && hijri_date.month != null && hijri_date.year != null) {
        "${hijri_date.day}-${hijri_date.month}-${hijri_date.year}"
    } else ""

    return PrayerTimeItem(
        MiladiTarihKisa = miladiKisa,
        MiladiTarihUzun = miladiUzun,
        MiladiTarihUzunIso8601 = date,
        HicriTarihKisa = hicriKisa,
        HicriTarihUzun = hicriUzun,
        Imsak = times.imsak,
        Gunes = times.gunes,
        Ogle = times.ogle,
        Ikindi = times.ikindi,
        Aksam = times.aksam,
        Yatsi = times.yatsi,
        KibleSaati = "--:--"
    )
}

enum class DailyContentType {
    VERSE, DUA, HADITH, MEANING
}

data class DailyContent(
    val id: String,
    val type: DailyContentType,
    val title: String,
    val arabicText: String?,
    val transliteration: String?,
    val turkishText: String?,
    val englishText: String?,
    val source: String?,
    val reference: String?,
    val date: String?,
    val category: String?
)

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

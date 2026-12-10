package com.ugurbuga.nur.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

@Serializable
data class AyahEditionDto(
    val number: Int,
    val audio: String? = null,
    val audioSecondary: List<String>? = null,
    val text: String,
    val numberInSurah: Int,
    val juz: Int,
    val manzil: Int? = null,
    val page: Int? = null,
    val ruku: Int? = null,
    val hizbQuarter: Int? = null
)

@Serializable
data class SurahDetailEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AyahEditionDto>,
    val edition: EditionInfo
)

@Serializable
data class RandomAyahEditionDto(
    val number: Int,
    val text: String,
    val edition: EditionInfo,
    val surah: SurahDto? = null,
    val numberInSurah: Int,
    val juz: Int? = null,
    val manzil: Int? = null,
    val page: Int? = null,
    val ruku: Int? = null,
    val hizbQuarter: Int? = null
)

@Serializable
data class EditionInfo(
    val identifier: String,
    val language: String,
    val name: String,
    val englishName: String,
    val format: String,
    val type: String,
    val direction: String? = null
)

@Serializable
data class AlQuranResponse<T>(
    val code: Int,
    val status: String,
    val data: T
)

// UI / Domain Models
data class Surah(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val translationName: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

data class Ayah(
    val numberInSurah: Int,
    val arabicText: String,
    val transliteration: String = "",
    val turkishTranslation: String,
    val englishTranslation: String,
    val audioUrl: String? = null,
    val isFavorite: Boolean = false
)

data class SurahDetail(
    val surah: Surah,
    val ayahs: List<Ayah>
)

data class LastReadPosition(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val progressPercentage: Int
)

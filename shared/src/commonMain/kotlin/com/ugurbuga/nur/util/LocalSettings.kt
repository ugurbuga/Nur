package com.ugurbuga.nur.util

expect class LocalSettings() {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}

object SettingsKeys {
    const val KEY_SELECTED_DISTRICT_ID = "selected_district_id"
    const val KEY_SELECTED_LOCATION_NAME = "selected_location_name"
    const val KEY_CACHED_PRAYER_TIMES_PREFIX = "cached_prayer_times_"
    const val KEY_CACHED_YEARLY_PRAYER_TIMES_PREFIX = "cached_yearly_prayer_times_"

    const val KEY_DAILY_VERSE_DATE = "daily_verse_date"
    const val KEY_DAILY_VERSE_ID = "daily_verse_id"
    const val KEY_DAILY_VERSE_TITLE = "daily_verse_title"
    const val KEY_DAILY_VERSE_SOURCE = "daily_verse_source"
    const val KEY_DAILY_VERSE_ARABIC = "daily_verse_arabic"
    const val KEY_DAILY_VERSE_TURKISH = "daily_verse_turkish"
    const val KEY_DAILY_VERSE_ENGLISH = "daily_verse_english"
    const val KEY_DAILY_VERSE_REFERENCE = "daily_verse_reference"
    const val KEY_DAILY_VERSE_SURAH_NUM = "daily_verse_surah_num"
    const val KEY_DAILY_VERSE_AYAH_NUM = "daily_verse_ayah_num"

    const val KEY_FAVORITE_SURAH_NUMBERS = "favorite_surah_numbers"

    fun getCachedPrayerTimesKey(districtId: String): String = "$KEY_CACHED_PRAYER_TIMES_PREFIX$districtId"
    fun getCachedYearlyPrayerTimesKey(districtId: String): String = "$KEY_CACHED_YEARLY_PRAYER_TIMES_PREFIX$districtId"
}

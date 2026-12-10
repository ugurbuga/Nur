package com.ugurbuga.nur.data.repository

import com.ugurbuga.nur.data.model.*
import com.ugurbuga.nur.data.remote.EzanVaktiApi

class PrayerRepository(
    private val api: EzanVaktiApi = EzanVaktiApi()
) {
    suspend fun getPrayerTimes(districtId: String): List<PrayerTimeItem> {
        return try {
            api.getPrayerTimes(districtId)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getYearlyPrayerTimes(districtId: String): List<PrayerTimeItem> {
        return try {
            api.getYearlyPrayerTimes(districtId)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchCountries(): List<Country> {
        return try {
            api.getCountries()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchCities(countryId: String): List<City> {
        return try {
            api.getCities(countryId)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchDistricts(cityId: String): List<District> {
        return try {
            api.getDistricts(cityId)
        } catch (e: Exception) {
            emptyList()
        }
    }
}

package com.ugurbuga.nur.data.remote

import com.ugurbuga.inspecto.InspectoKtorLogging
import com.ugurbuga.nur.data.model.City
import com.ugurbuga.nur.data.model.Country
import com.ugurbuga.nur.data.model.District
import com.ugurbuga.nur.data.model.ImsakiyemYearlyResponse
import com.ugurbuga.nur.data.model.PrayerTimeItem
import com.ugurbuga.nur.data.model.toPrayerTimeItem
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class EzanVaktiApi {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(InspectoKtorLogging)
    }

    private val baseUrl = "https://ezanvakti.emushaf.net"

    suspend fun getCountries(): List<Country> {
        return client.get("$baseUrl/ulkeler").body()
    }

    suspend fun getCities(countryId: String): List<City> {
        return client.get("$baseUrl/sehirler/$countryId").body()
    }

    suspend fun getDistricts(cityId: String): List<District> {
        return client.get("$baseUrl/ilceler/$cityId").body()
    }

    suspend fun getPrayerTimes(districtId: String): List<PrayerTimeItem> {
        return client.get("$baseUrl/vakitler/$districtId").body()
    }

    suspend fun getYearlyPrayerTimes(districtId: String): List<PrayerTimeItem> {
        return try {
            val response: ImsakiyemYearlyResponse = client
                .get("https://ezanvakti.imsakiyem.com/api/prayer-times/$districtId/yearly")
                .body()
            response.data.map { it.toPrayerTimeItem() }
        } catch (e: Exception) {
            emptyList()
        }
    }
}

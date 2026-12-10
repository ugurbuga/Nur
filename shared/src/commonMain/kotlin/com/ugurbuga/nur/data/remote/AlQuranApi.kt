package com.ugurbuga.nur.data.remote

import com.ugurbuga.inspecto.InspectoKtorLogging
import com.ugurbuga.nur.data.model.AlQuranResponse
import com.ugurbuga.nur.data.model.RandomAyahEditionDto
import com.ugurbuga.nur.data.model.SurahDetailEditionDto
import com.ugurbuga.nur.data.model.SurahDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class AlQuranApi {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(InspectoKtorLogging)
    }

    private val baseUrl = "https://api.alquran.cloud/v1"

    suspend fun getSurahs(): List<SurahDto> {
        val response: AlQuranResponse<List<SurahDto>> = client.get("$baseUrl/surah").body()
        return response.data
    }

    suspend fun getSurahDetailWithEditions(
        surahNumber: Int,
        editions: String = "quran-uthmani,en.transliteration,tr.diyanet,en.sahih"
    ): List<SurahDetailEditionDto> {
        val response: AlQuranResponse<List<SurahDetailEditionDto>> = client
            .get("$baseUrl/surah/$surahNumber/editions/$editions")
            .body()
        return response.data
    }

    suspend fun getRandomAyahWithEditions(
        editions: String = "quran-uthmani,tr.diyanet,en.sahih"
    ): List<RandomAyahEditionDto> {
        val response: AlQuranResponse<List<RandomAyahEditionDto>> = client
            .get("$baseUrl/ayah/random/editions/$editions")
            .body()
        return response.data
    }

    suspend fun getAyahWithEditions(
        reference: String,
        editions: String = "quran-uthmani,tr.diyanet,en.sahih"
    ): List<RandomAyahEditionDto> {
        val response: AlQuranResponse<List<RandomAyahEditionDto>> = client
            .get("$baseUrl/ayah/$reference/editions/$editions")
            .body()
        return response.data
    }
}

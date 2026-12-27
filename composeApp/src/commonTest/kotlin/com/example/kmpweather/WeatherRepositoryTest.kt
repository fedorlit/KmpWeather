package com.example.kmpweather

import com.example.kmpweather.data.local.WeatherLocalDataSource
import com.example.kmpweather.data.remote.WeatherApi
import com.example.kmpweather.data.remote.createHttpClient
import com.example.kmpweather.data.repository.WeatherRepositoryImpl
import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.WeatherCondition
import com.russhwolf.settings.MapSettings
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WeatherRepositoryTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val local = WeatherLocalDataSource(MapSettings(), json)

    private fun repo(engine: MockEngine) =
        WeatherRepositoryImpl(WeatherApi(createHttpClient(json, engine)), local)

    private val okEngine = MockEngine {
        respond(forecastJson, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
    }
    private val failingEngine = MockEngine { respond("", HttpStatusCode.InternalServerError) }

    @Test
    fun mapsRemoteResponseAndDropsPastHours() = runTest {
        val report = repo(okEngine).getWeather(City.Default).getOrThrow()
        assertEquals(WeatherCondition.CLEAR, report.current.condition)
        assertEquals(listOf("13:00", "14:00"), report.hourly.map { it.time })
        assertEquals(1, report.daily.size)
        assertFalse(report.isStale)
    }

    @Test
    fun fallsBackToCacheWhenNetworkFails() = runTest {
        repo(okEngine).getWeather(City.Default) // llena la caché
        val report = repo(failingEngine).getWeather(City.Default).getOrThrow()
        assertTrue(report.isStale)
    }

    @Test
    fun failsWhenNoNetworkAndNoCache() = runTest {
        assertTrue(repo(failingEngine).getWeather(City.Default).isFailure)
    }
}

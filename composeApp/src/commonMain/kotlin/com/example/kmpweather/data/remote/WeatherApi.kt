package com.example.kmpweather.data.remote

import com.example.kmpweather.data.remote.dto.ForecastResponse
import com.example.kmpweather.data.remote.dto.GeocodingResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/** API gratuita y sin clave: https://open-meteo.com */
class WeatherApi(private val client: HttpClient) {

    suspend fun searchCities(query: String): GeocodingResponse =
        client.get("https://geocoding-api.open-meteo.com/v1/search") {
            parameter("name", query)
            parameter("count", 8)
            parameter("language", "es")
            parameter("format", "json")
        }.body()

    suspend fun forecast(latitude: Double, longitude: Double): ForecastResponse =
        client.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("current", "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,is_day")
            parameter("hourly", "temperature_2m,weather_code,is_day")
            parameter("daily", "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max")
            parameter("forecast_days", 7)
            parameter("timezone", "auto")
        }.body()
}

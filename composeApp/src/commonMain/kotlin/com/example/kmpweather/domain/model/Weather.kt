package com.example.kmpweather.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class City(
    val name: String,
    val country: String,
    val region: String? = null,
    val latitude: Double,
    val longitude: Double,
) {
    val subtitle: String
        get() = listOfNotNull(region, country).filter { it.isNotBlank() }.joinToString(", ")

    companion object {
        val Default = City("Alicante", "España", "Comunidad Valenciana", 38.3452, -0.4810)
    }
}

@Serializable
data class CurrentWeather(
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val condition: WeatherCondition,
    val isDay: Boolean,
)

@Serializable
data class HourlyForecast(
    val time: String, // "HH:mm" en la hora local de la ciudad
    val temperature: Double,
    val condition: WeatherCondition,
    val isDay: Boolean,
)

@Serializable
data class DailyForecast(
    val date: LocalDate,
    val min: Double,
    val max: Double,
    val rainProbability: Int,
    val condition: WeatherCondition,
)

@Serializable
data class WeatherReport(
    val city: City,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    /** true cuando no hay red y se muestran los últimos datos guardados. */
    val isStale: Boolean = false,
)

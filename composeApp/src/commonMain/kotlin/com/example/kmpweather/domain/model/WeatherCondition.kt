package com.example.kmpweather.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class WeatherCondition(val label: String, private val dayIcon: String, private val nightIcon: String) {
    CLEAR("Despejado", "☀️", "🌙"),
    PARTLY_CLOUDY("Parcialmente nublado", "⛅", "☁️"),
    CLOUDY("Nublado", "☁️", "☁️"),
    FOG("Niebla", "🌫️", "🌫️"),
    DRIZZLE("Llovizna", "🌦️", "🌧️"),
    RAIN("Lluvia", "🌧️", "🌧️"),
    SNOW("Nieve", "❄️", "❄️"),
    THUNDERSTORM("Tormenta", "⛈️", "⛈️");

    fun icon(isDay: Boolean): String = if (isDay) dayIcon else nightIcon

    companion object {
        /** Códigos WMO usados por Open-Meteo. */
        fun fromWmo(code: Int): WeatherCondition = when (code) {
            0 -> CLEAR
            1, 2 -> PARTLY_CLOUDY
            3 -> CLOUDY
            45, 48 -> FOG
            in 51..57 -> DRIZZLE
            in 61..67, in 80..82 -> RAIN
            in 71..77, 85, 86 -> SNOW
            95, 96, 99 -> THUNDERSTORM
            else -> CLOUDY
        }
    }
}

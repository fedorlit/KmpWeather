package com.example.kmpweather.data.mapper

import com.example.kmpweather.data.remote.dto.ForecastResponse
import com.example.kmpweather.data.remote.dto.GeoResultDto
import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.CurrentWeather
import com.example.kmpweather.domain.model.DailyForecast
import com.example.kmpweather.domain.model.HourlyForecast
import com.example.kmpweather.domain.model.WeatherCondition
import com.example.kmpweather.domain.model.WeatherReport
import kotlinx.datetime.LocalDate

fun GeoResultDto.toDomain() = City(
    name = name,
    country = country.orEmpty(),
    region = admin1,
    latitude = latitude,
    longitude = longitude,
)

fun ForecastResponse.toDomain(city: City): WeatherReport {
    // "2025-06-01T13:45" -> "2025-06-01T13": las horas pasadas se descartan.
    val currentHour = current.time.take(13)

    val hours = hourly.time.indices
        .filter { hourly.time[it].take(13) >= currentHour }
        .take(24)
        .map { i ->
            HourlyForecast(
                time = hourly.time[i].substring(11, 16),
                temperature = hourly.temperature[i],
                condition = WeatherCondition.fromWmo(hourly.weatherCode[i]),
                isDay = hourly.isDay[i] == 1,
            )
        }

    val days = daily.time.indices.map { i ->
        DailyForecast(
            date = LocalDate.parse(daily.time[i]),
            min = daily.min[i],
            max = daily.max[i],
            rainProbability = daily.precipitationProbability.getOrNull(i) ?: 0,
            condition = WeatherCondition.fromWmo(daily.weatherCode[i]),
        )
    }

    return WeatherReport(
        city = city,
        current = CurrentWeather(
            temperature = current.temperature,
            feelsLike = current.apparentTemperature,
            humidity = current.humidity,
            windSpeed = current.windSpeed,
            condition = WeatherCondition.fromWmo(current.weatherCode),
            isDay = current.isDay == 1,
        ),
        hourly = hours,
        daily = days,
    )
}

package com.example.kmpweather

import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.CurrentWeather
import com.example.kmpweather.domain.model.WeatherCondition
import com.example.kmpweather.domain.model.WeatherReport

val sampleReport = WeatherReport(
    city = City.Default,
    current = CurrentWeather(21.0, 20.0, 55, 12.0, WeatherCondition.CLEAR, isDay = true),
    hourly = emptyList(),
    daily = emptyList(),
)

const val forecastJson = """
{
  "current": {"time":"2026-10-30T13:45","temperature_2m":21.4,"relative_humidity_2m":55,"apparent_temperature":20.1,
              "weather_code":0,"wind_speed_10m":11.2,"is_day":1},
  "hourly": {"time":["2026-10-30T12:00","2026-10-30T13:00","2026-10-30T14:00"],
             "temperature_2m":[20.0,21.0,22.0],"weather_code":[0,0,2],"is_day":[1,1,1]},
  "daily": {"time":["2026-10-30"],"weather_code":[0],"temperature_2m_max":[23.0],"temperature_2m_min":[15.0],
            "precipitation_probability_max":[null]}
}
"""

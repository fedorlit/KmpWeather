package com.example.kmpweather.domain.repository

import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.WeatherReport

interface WeatherRepository {
    suspend fun searchCities(query: String): Result<List<City>>
    suspend fun getWeather(city: City): Result<WeatherReport>
    fun getLastCity(): City?
}

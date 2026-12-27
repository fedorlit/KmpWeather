package com.example.kmpweather.domain.usecase

import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.WeatherReport
import com.example.kmpweather.domain.repository.WeatherRepository

class SearchCitiesUseCase(private val repository: WeatherRepository) {
    suspend operator fun invoke(query: String): Result<List<City>> =
        repository.searchCities(query.trim())
}

class GetWeatherUseCase(private val repository: WeatherRepository) {
    suspend operator fun invoke(city: City): Result<WeatherReport> = repository.getWeather(city)
}

class GetInitialCityUseCase(private val repository: WeatherRepository) {
    operator fun invoke(): City = repository.getLastCity() ?: City.Default
}

package com.example.kmpweather

import com.example.kmpweather.domain.model.AppException
import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.WeatherReport
import com.example.kmpweather.domain.repository.WeatherRepository
import com.example.kmpweather.domain.usecase.GetInitialCityUseCase
import com.example.kmpweather.domain.usecase.GetWeatherUseCase
import com.example.kmpweather.domain.usecase.SearchCitiesUseCase
import com.example.kmpweather.ui.WeatherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeRepository(var weather: Result<WeatherReport>) : WeatherRepository {
    override suspend fun searchCities(query: String) = Result.success(listOf(City.Default))
    override suspend fun getWeather(city: City) = weather
    override fun getLastCity(): City? = null
}

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(repo: WeatherRepository) = WeatherViewModel(
        GetInitialCityUseCase(repo), GetWeatherUseCase(repo), SearchCitiesUseCase(repo),
    )

    @Test
    fun loadsWeatherForDefaultCityOnStart() {
        val state = viewModel(FakeRepository(Result.success(sampleReport))).state.value
        assertFalse(state.isLoading)
        assertEquals(sampleReport, state.report)
        assertNull(state.error)
    }

    @Test
    fun exposesErrorWhenRepositoryFails() {
        val state = viewModel(FakeRepository(Result.failure(AppException.Network()))).state.value
        assertFalse(state.isLoading)
        assertNull(state.report)
        assertTrue(state.error is AppException.Network)
    }
}

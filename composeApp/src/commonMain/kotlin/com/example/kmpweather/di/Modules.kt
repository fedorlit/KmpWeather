package com.example.kmpweather.di

import com.example.kmpweather.data.local.WeatherLocalDataSource
import com.example.kmpweather.data.remote.WeatherApi
import com.example.kmpweather.data.remote.createHttpClient
import com.example.kmpweather.data.repository.WeatherRepositoryImpl
import com.example.kmpweather.domain.repository.WeatherRepository
import com.example.kmpweather.domain.usecase.GetInitialCityUseCase
import com.example.kmpweather.domain.usecase.GetWeatherUseCase
import com.example.kmpweather.domain.usecase.SearchCitiesUseCase
import com.example.kmpweather.ui.WeatherViewModel
import com.russhwolf.settings.Settings
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val dataModule = module {
    single { Json { ignoreUnknownKeys = true; isLenient = true } }
    single { createHttpClient(get()) }
    single { Settings() }
    single { WeatherApi(get()) }
    single { WeatherLocalDataSource(get(), get()) }
    single<WeatherRepository> { WeatherRepositoryImpl(get(), get()) }
}

val domainModule = module {
    factory { SearchCitiesUseCase(get()) }
    factory { GetWeatherUseCase(get()) }
    factory { GetInitialCityUseCase(get()) }
}

val presentationModule = module {
    viewModelOf(::WeatherViewModel)
}

val appModules = listOf(dataModule, domainModule, presentationModule)

fun initKoin(config: KoinAppDeclaration? = null) = startKoin {
    config?.invoke(this)
    modules(appModules)
}

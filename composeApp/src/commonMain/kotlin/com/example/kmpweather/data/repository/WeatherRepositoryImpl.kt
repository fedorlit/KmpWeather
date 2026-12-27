package com.example.kmpweather.data.repository

import com.example.kmpweather.data.local.WeatherLocalDataSource
import com.example.kmpweather.data.mapper.toDomain
import com.example.kmpweather.data.remote.WeatherApi
import com.example.kmpweather.domain.model.AppException
import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.WeatherReport
import com.example.kmpweather.domain.repository.WeatherRepository
import io.ktor.client.plugins.ResponseException
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException

class WeatherRepositoryImpl(
    private val api: WeatherApi,
    private val local: WeatherLocalDataSource,
) : WeatherRepository {

    override suspend fun searchCities(query: String): Result<List<City>> = safeCall {
        api.searchCities(query).results.map { it.toDomain() }
    }

    /** Red primero; si falla, se recurre a la caché (marcada como `isStale`). */
    override suspend fun getWeather(city: City): Result<WeatherReport> =
        safeCall { api.forecast(city.latitude, city.longitude).toDomain(city) }
            .onSuccess { local.saveReport(it) }
            .recoverCatching { error ->
                local.getReport(city)?.copy(isStale = true) ?: throw error
            }

    override fun getLastCity(): City? = local.getLastCity()

    private inline fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: ResponseException) {
        Result.failure(AppException.Server(e.response.status.value))
    } catch (e: SerializationException) {
        Result.failure(AppException.Unknown())
    } catch (e: Throwable) {
        Result.failure(AppException.Network())
    }
}

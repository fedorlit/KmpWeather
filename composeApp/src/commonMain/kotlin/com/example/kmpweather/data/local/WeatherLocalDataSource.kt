package com.example.kmpweather.data.local

import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.WeatherReport
import com.russhwolf.settings.Settings
import kotlinx.serialization.json.Json

/** Caché offline: guarda el último informe de cada ciudad y la última ciudad usada. */
class WeatherLocalDataSource(
    private val settings: Settings,
    private val json: Json,
) {
    fun saveReport(report: WeatherReport) {
        settings.putString(reportKey(report.city), json.encodeToString(WeatherReport.serializer(), report))
        settings.putString(LAST_CITY_KEY, json.encodeToString(City.serializer(), report.city))
    }

    fun getReport(city: City): WeatherReport? =
        settings.getStringOrNull(reportKey(city))?.let {
            runCatching { json.decodeFromString(WeatherReport.serializer(), it) }.getOrNull()
        }

    fun getLastCity(): City? =
        settings.getStringOrNull(LAST_CITY_KEY)?.let {
            runCatching { json.decodeFromString(City.serializer(), it) }.getOrNull()
        }

    private fun reportKey(city: City) = "report_${city.latitude}_${city.longitude}"

    private companion object {
        const val LAST_CITY_KEY = "last_city"
    }
}

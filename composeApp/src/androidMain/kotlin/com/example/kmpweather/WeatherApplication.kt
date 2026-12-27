package com.example.kmpweather

import android.app.Application
import com.example.kmpweather.di.initKoin
import org.koin.android.ext.koin.androidContext

class WeatherApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@WeatherApplication) }
    }
}

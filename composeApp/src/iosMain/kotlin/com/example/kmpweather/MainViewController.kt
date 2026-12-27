
package com.example.kmpweather

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kmpweather.di.initKoin
import com.example.kmpweather.ui.App

private var koinStarted = false

fun MainViewController() = ComposeUIViewController(
    configure = {
        if (!koinStarted) {
            initKoin()
            koinStarted = true
        }
    },
) { App() }

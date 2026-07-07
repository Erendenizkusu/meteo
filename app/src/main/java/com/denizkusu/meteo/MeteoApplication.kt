package com.denizkusu.meteo

import android.app.Application
import com.denizkusu.meteo.di.AppContainer

class MeteoApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

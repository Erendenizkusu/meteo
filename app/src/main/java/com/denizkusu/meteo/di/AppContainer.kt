package com.denizkusu.meteo.di

import android.content.Context
import androidx.room.Room
import com.denizkusu.meteo.data.local.MeteoDatabase
import com.denizkusu.meteo.data.remote.OpenMeteoApi
import com.denizkusu.meteo.data.repository.WeatherRepositoryImpl
import com.denizkusu.meteo.domain.repository.WeatherRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Manual dependency container — lightweight DI without a framework.
 * Wired once in [com.denizkusu.meteo.MeteoApplication] and shared across the app.
 */
class AppContainer(context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        )
        .build()

    private val api: OpenMeteoApi = Retrofit.Builder()
        .baseUrl(OpenMeteoApi.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(OpenMeteoApi::class.java)

    private val database = Room.databaseBuilder(
        context.applicationContext,
        MeteoDatabase::class.java,
        "meteo.db",
    ).build()

    val weatherRepository: WeatherRepository = WeatherRepositoryImpl(api, database.forecastDao())
}

package com.denizkusu.meteo.data.repository

import com.denizkusu.meteo.data.local.ForecastDao
import com.denizkusu.meteo.data.remote.OpenMeteoApi
import com.denizkusu.meteo.domain.model.City
import com.denizkusu.meteo.domain.model.Forecast
import com.denizkusu.meteo.domain.repository.WeatherRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class WeatherRepositoryImpl(
    private val api: OpenMeteoApi,
    private val dao: ForecastDao,
    private val json: Json = Json { ignoreUnknownKeys = true },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val now: () -> Long = { System.currentTimeMillis() },
) : WeatherRepository {

    override suspend fun searchCities(query: String): Result<List<City>> =
        withContext(ioDispatcher) {
            runCatching {
                if (query.isBlank()) return@runCatching emptyList()
                api.searchCity(name = query.trim()).results.orEmpty().map { it.toCity() }
            }
        }

    override fun observeCachedForecast(): Flow<Forecast?> =
        dao.observeMostRecent().map { entity -> entity?.toForecast(json) }

    override suspend fun getForecast(city: City): Result<Forecast> =
        withContext(ioDispatcher) {
            runCatching {
                val timestamp = now()
                val forecast = api
                    .getForecast(city.latitude, city.longitude)
                    .toForecast(city, timestamp)
                dao.upsert(forecast.toEntity(json, lastViewedAt = timestamp))
                forecast
            }
        }
}

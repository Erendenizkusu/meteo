package com.denizkusu.meteo.domain.repository

import com.denizkusu.meteo.domain.model.City
import com.denizkusu.meteo.domain.model.Forecast
import kotlinx.coroutines.flow.Flow

/** Abstraction over the weather data sources (network + cache). */
interface WeatherRepository {

    /** Search locations by name. Returns an empty list for a blank query. */
    suspend fun searchCities(query: String): Result<List<City>>

    /** The last-viewed forecast from the local cache, or null if none has been stored. */
    fun observeCachedForecast(): Flow<Forecast?>

    /** Fetch the forecast for [city] from the network and update the cache. */
    suspend fun getForecast(city: City): Result<Forecast>
}

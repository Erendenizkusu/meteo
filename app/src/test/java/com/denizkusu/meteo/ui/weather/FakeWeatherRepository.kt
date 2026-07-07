package com.denizkusu.meteo.ui.weather

import com.denizkusu.meteo.domain.model.City
import com.denizkusu.meteo.domain.model.Forecast
import com.denizkusu.meteo.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Configurable test double for [WeatherRepository]. */
class FakeWeatherRepository(
    var searchResult: Result<List<City>> = Result.success(emptyList()),
    var forecastResult: Result<Forecast>? = null,
    private val cached: Forecast? = null,
) : WeatherRepository {

    var lastSearchedQuery: String? = null
    var lastRequestedCity: City? = null

    override suspend fun searchCities(query: String): Result<List<City>> {
        lastSearchedQuery = query
        return searchResult
    }

    override fun observeCachedForecast(): Flow<Forecast?> = flowOf(cached)

    override suspend fun getForecast(city: City): Result<Forecast> {
        lastRequestedCity = city
        return forecastResult ?: error("forecastResult not set")
    }
}

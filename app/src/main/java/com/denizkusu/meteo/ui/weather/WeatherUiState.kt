package com.denizkusu.meteo.ui.weather

import com.denizkusu.meteo.domain.model.City
import com.denizkusu.meteo.domain.model.Forecast

/** State for the main weather screen. */
sealed interface WeatherUiState {
    data object Empty : WeatherUiState
    data object Loading : WeatherUiState
    data class Success(val forecast: Forecast) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

/** State for the city-search screen. */
data class SearchUiState(
    val query: String = "",
    val results: List<City> = emptyList(),
    val isSearching: Boolean = false,
    val error: String? = null,
)

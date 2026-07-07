package com.denizkusu.meteo.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.denizkusu.meteo.MeteoApplication
import com.denizkusu.meteo.domain.model.City
import com.denizkusu.meteo.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class WeatherViewModel(
    private val repository: WeatherRepository,
) : ViewModel() {

    private val _weather = MutableStateFlow<WeatherUiState>(WeatherUiState.Empty)
    val weather: StateFlow<WeatherUiState> = _weather.asStateFlow()

    private val _search = MutableStateFlow(SearchUiState())
    val search: StateFlow<SearchUiState> = _search.asStateFlow()

    init {
        // Restore the last-viewed location from cache so the app opens on it, even offline.
        viewModelScope.launch {
            repository.observeCachedForecast().collect { cached ->
                if (cached != null && _weather.value is WeatherUiState.Empty) {
                    _weather.value = WeatherUiState.Success(cached)
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        _search.update { it.copy(query = query, error = null) }
    }

    fun search() {
        val query = _search.value.query.trim()
        if (query.isBlank()) return
        viewModelScope.launch {
            _search.update { it.copy(isSearching = true, error = null) }
            repository.searchCities(query)
                .onSuccess { cities ->
                    _search.update {
                        it.copy(
                            isSearching = false,
                            results = cities,
                            error = if (cities.isEmpty()) "No matching city found" else null,
                        )
                    }
                }
                .onFailure { throwable ->
                    _search.update { it.copy(isSearching = false, error = throwable.toUserMessage()) }
                }
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch {
            _weather.value = WeatherUiState.Loading
            repository.getForecast(city)
                .onSuccess { _weather.value = WeatherUiState.Success(it) }
                .onFailure { _weather.value = WeatherUiState.Error(it.toUserMessage()) }
            _search.update { SearchUiState() }
        }
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is IOException -> "No internet connection. Please try again."
        else -> message ?: "Something went wrong. Please try again."
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MeteoApplication
                WeatherViewModel(app.container.weatherRepository)
            }
        }
    }
}

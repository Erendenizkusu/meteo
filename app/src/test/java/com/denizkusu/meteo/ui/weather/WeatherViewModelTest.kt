package com.denizkusu.meteo.ui.weather

import com.denizkusu.meteo.domain.model.City
import com.denizkusu.meteo.domain.model.CurrentWeather
import com.denizkusu.meteo.domain.model.DailyWeather
import com.denizkusu.meteo.domain.model.Forecast
import com.denizkusu.meteo.domain.model.WeatherCondition
import com.denizkusu.meteo.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val city = City(1, "Rotterdam", "Netherlands", "South Holland", 51.92, 4.47)
    private val forecast = Forecast(
        city = city,
        current = CurrentWeather(18, 17, 60, 12, WeatherCondition.PARTLY_CLOUDY, "2026-07-07T12:00"),
        daily = listOf(DailyWeather("2026-07-07", WeatherCondition.PARTLY_CLOUDY, 20, 12)),
        updatedAt = 123L,
    )

    @Test
    fun `cached forecast is restored on init`() = runTest {
        val repo = FakeWeatherRepository(cached = forecast)
        val viewModel = WeatherViewModel(repo)

        advanceUntilIdle()

        val state = viewModel.weather.value
        assertTrue(state is WeatherUiState.Success)
        assertEquals(forecast, (state as WeatherUiState.Success).forecast)
    }

    @Test
    fun `successful search populates results`() = runTest {
        val repo = FakeWeatherRepository(searchResult = Result.success(listOf(city)))
        val viewModel = WeatherViewModel(repo)

        viewModel.onQueryChange("rotterdam")
        viewModel.search()
        advanceUntilIdle()

        val state = viewModel.search.value
        assertEquals(listOf(city), state.results)
        assertNull(state.error)
        assertTrue(!state.isSearching)
        assertEquals("rotterdam", repo.lastSearchedQuery)
    }

    @Test
    fun `empty search results produce a not-found message`() = runTest {
        val repo = FakeWeatherRepository(searchResult = Result.success(emptyList()))
        val viewModel = WeatherViewModel(repo)

        viewModel.onQueryChange("zzzz")
        viewModel.search()
        advanceUntilIdle()

        assertEquals("No matching city found", viewModel.search.value.error)
    }

    @Test
    fun `network failure during search shows offline message`() = runTest {
        val repo = FakeWeatherRepository(searchResult = Result.failure(IOException()))
        val viewModel = WeatherViewModel(repo)

        viewModel.onQueryChange("rotterdam")
        viewModel.search()
        advanceUntilIdle()

        assertEquals("No internet connection. Please try again.", viewModel.search.value.error)
    }

    @Test
    fun `selecting a city loads its forecast`() = runTest {
        val repo = FakeWeatherRepository(forecastResult = Result.success(forecast))
        val viewModel = WeatherViewModel(repo)

        viewModel.selectCity(city)
        advanceUntilIdle()

        val state = viewModel.weather.value
        assertTrue(state is WeatherUiState.Success)
        assertEquals(forecast, (state as WeatherUiState.Success).forecast)
        assertEquals(city, repo.lastRequestedCity)
    }

    @Test
    fun `forecast load failure surfaces an error state`() = runTest {
        val repo = FakeWeatherRepository(forecastResult = Result.failure(IOException()))
        val viewModel = WeatherViewModel(repo)

        viewModel.selectCity(city)
        advanceUntilIdle()

        val state = viewModel.weather.value
        assertTrue(state is WeatherUiState.Error)
        assertEquals("No internet connection. Please try again.", (state as WeatherUiState.Error).message)
    }
}

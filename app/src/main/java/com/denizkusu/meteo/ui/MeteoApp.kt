package com.denizkusu.meteo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.denizkusu.meteo.ui.search.SearchScreen
import com.denizkusu.meteo.ui.weather.WeatherScreen
import com.denizkusu.meteo.ui.weather.WeatherViewModel

private object Route {
    const val WEATHER = "weather"
    const val SEARCH = "search"
}

@Composable
fun MeteoApp() {
    val navController = rememberNavController()
    // Shared across both destinations so the picked city flows back to the weather screen.
    val viewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.Factory)

    NavHost(navController = navController, startDestination = Route.WEATHER) {
        composable(Route.WEATHER) {
            val state by viewModel.weather.collectAsStateWithLifecycle()
            WeatherScreen(
                state = state,
                onSearchClick = { navController.navigate(Route.SEARCH) },
            )
        }
        composable(Route.SEARCH) {
            val state by viewModel.search.collectAsStateWithLifecycle()
            SearchScreen(
                state = state,
                onQueryChange = viewModel::onQueryChange,
                onSearch = viewModel::search,
                onCityPicked = { city ->
                    viewModel.selectCity(city)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
            )
        }
    }
}

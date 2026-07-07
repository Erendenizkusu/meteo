package com.denizkusu.meteo.ui.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.denizkusu.meteo.domain.model.DailyWeather
import com.denizkusu.meteo.domain.model.Forecast
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    state: WeatherUiState,
    onSearchClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meteo") },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Filled.Search, contentDescription = "Search for a city")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                WeatherUiState.Empty -> CenteredMessage(
                    title = "No location yet",
                    subtitle = "Tap the search icon to pick a city.",
                )
                WeatherUiState.Loading -> CircularProgressIndicator()
                is WeatherUiState.Success -> ForecastContent(state.forecast)
                is WeatherUiState.Error -> CenteredMessage(
                    title = "Couldn't load weather",
                    subtitle = state.message,
                )
            }
        }
    }
}

@Composable
private fun ForecastContent(forecast: Forecast) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = forecast.city.displayName,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(text = forecast.current.condition.emoji, style = MaterialTheme.typography.displayLarge)
        Text(
            text = "${forecast.current.temperature}°",
            style = MaterialTheme.typography.displayLarge,
        )
        Text(
            text = forecast.current.condition.label,
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(24.dp))
        DetailRow(forecast)
        Spacer(Modifier.height(24.dp))
        DailyForecastCard(forecast.daily)
    }
}

@Composable
private fun DetailRow(forecast: Forecast) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            DetailItem("Feels like", "${forecast.current.apparentTemperature}°")
            DetailItem("Humidity", "${forecast.current.humidity}%")
            DetailItem("Wind", "${forecast.current.windSpeed} km/h")
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DailyForecastCard(days: List<DailyWeather>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${days.size}-day forecast",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            days.forEachIndexed { index, day ->
                DailyRow(day = day, index = index)
                if (index != days.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun DailyRow(day: DailyWeather, index: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatDay(day.date, index),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(text = day.condition.emoji, style = MaterialTheme.typography.titleMedium)
        Text(
            text = "  ${day.tempMax}° / ${day.tempMin}°",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun CenteredMessage(title: String, subtitle: String) {
    Column(
        modifier = Modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private val dayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)

private fun formatDay(iso: String, index: Int): String {
    if (index == 0) return "Today"
    return runCatching { LocalDate.parse(iso).format(dayFormatter) }.getOrDefault(iso)
}

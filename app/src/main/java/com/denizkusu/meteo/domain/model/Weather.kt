package com.denizkusu.meteo.domain.model

/** Current conditions for a location. */
data class CurrentWeather(
    val temperature: Int,
    val apparentTemperature: Int,
    val humidity: Int,
    val windSpeed: Int,
    val condition: WeatherCondition,
    val time: String,
)

/** A single day in the multi-day forecast. */
data class DailyWeather(
    val date: String,
    val condition: WeatherCondition,
    val tempMax: Int,
    val tempMin: Int,
)

/** Everything the UI needs to render a location's weather. */
data class Forecast(
    val city: City,
    val current: CurrentWeather,
    val daily: List<DailyWeather>,
    val updatedAt: Long,
)

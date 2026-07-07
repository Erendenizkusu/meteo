package com.denizkusu.meteo.domain.model

/**
 * Human-readable weather conditions, mapped from WMO weather-interpretation codes.
 * See https://open-meteo.com/en/docs (WMO Weather interpretation codes).
 */
enum class WeatherCondition(val label: String, val emoji: String) {
    CLEAR_SKY("Clear sky", "☀️"),
    MAINLY_CLEAR("Mainly clear", "🌤️"),
    PARTLY_CLOUDY("Partly cloudy", "⛅"),
    OVERCAST("Overcast", "☁️"),
    FOG("Fog", "🌫️"),
    DRIZZLE("Drizzle", "🌦️"),
    FREEZING_DRIZZLE("Freezing drizzle", "🌧️"),
    RAIN("Rain", "🌧️"),
    FREEZING_RAIN("Freezing rain", "🌧️"),
    SNOW("Snow", "🌨️"),
    SNOW_GRAINS("Snow grains", "🌨️"),
    RAIN_SHOWERS("Rain showers", "🌦️"),
    SNOW_SHOWERS("Snow showers", "🌨️"),
    THUNDERSTORM("Thunderstorm", "⛈️"),
    THUNDERSTORM_HAIL("Thunderstorm with hail", "⛈️"),
    UNKNOWN("Unknown", "❓"),
}

/** Maps raw WMO codes to a [WeatherCondition]. Pure logic — heavily unit-tested. */
object WeatherCodes {
    fun fromCode(code: Int): WeatherCondition = when (code) {
        0 -> WeatherCondition.CLEAR_SKY
        1 -> WeatherCondition.MAINLY_CLEAR
        2 -> WeatherCondition.PARTLY_CLOUDY
        3 -> WeatherCondition.OVERCAST
        45, 48 -> WeatherCondition.FOG
        51, 53, 55 -> WeatherCondition.DRIZZLE
        56, 57 -> WeatherCondition.FREEZING_DRIZZLE
        61, 63, 65 -> WeatherCondition.RAIN
        66, 67 -> WeatherCondition.FREEZING_RAIN
        71, 73, 75 -> WeatherCondition.SNOW
        77 -> WeatherCondition.SNOW_GRAINS
        80, 81, 82 -> WeatherCondition.RAIN_SHOWERS
        85, 86 -> WeatherCondition.SNOW_SHOWERS
        95 -> WeatherCondition.THUNDERSTORM
        96, 99 -> WeatherCondition.THUNDERSTORM_HAIL
        else -> WeatherCondition.UNKNOWN
    }
}

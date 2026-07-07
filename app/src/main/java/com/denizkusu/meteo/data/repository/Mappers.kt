package com.denizkusu.meteo.data.repository

import com.denizkusu.meteo.data.local.CachedForecastEntity
import com.denizkusu.meteo.data.local.DailyCacheDto
import com.denizkusu.meteo.data.remote.dto.ForecastResponseDto
import com.denizkusu.meteo.data.remote.dto.GeoResultDto
import com.denizkusu.meteo.domain.model.City
import com.denizkusu.meteo.domain.model.CurrentWeather
import com.denizkusu.meteo.domain.model.DailyWeather
import com.denizkusu.meteo.domain.model.Forecast
import com.denizkusu.meteo.domain.model.WeatherCodes
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

fun GeoResultDto.toCity() = City(
    id = id,
    name = name,
    country = country.orEmpty(),
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
)

fun ForecastResponseDto.toForecast(city: City, updatedAt: Long): Forecast {
    val currentWeather = CurrentWeather(
        temperature = current.temperature.roundToInt(),
        apparentTemperature = current.apparentTemperature.roundToInt(),
        humidity = current.humidity,
        windSpeed = current.windSpeed.roundToInt(),
        condition = WeatherCodes.fromCode(current.weatherCode),
        time = current.time,
    )
    val days = daily.time.indices.map { i ->
        DailyWeather(
            date = daily.time[i],
            condition = WeatherCodes.fromCode(daily.weatherCode[i]),
            tempMax = daily.tempMax[i].roundToInt(),
            tempMin = daily.tempMin[i].roundToInt(),
        )
    }
    return Forecast(city = city, current = currentWeather, daily = days, updatedAt = updatedAt)
}

fun Forecast.toEntity(json: Json, lastViewedAt: Long): CachedForecastEntity {
    val dailyDtos = daily.map { DailyCacheDto(it.date, it.condition.let { c -> conditionCode(c) }, it.tempMax, it.tempMin) }
    return CachedForecastEntity(
        cityId = city.id,
        cityName = city.name,
        country = city.country,
        admin1 = city.admin1,
        latitude = city.latitude,
        longitude = city.longitude,
        temperature = current.temperature,
        apparentTemperature = current.apparentTemperature,
        humidity = current.humidity,
        windSpeed = current.windSpeed,
        conditionCode = conditionCode(current.condition),
        currentTime = current.time,
        dailyJson = json.encodeToString(dailyDtos),
        updatedAt = updatedAt,
        lastViewedAt = lastViewedAt,
    )
}

fun CachedForecastEntity.toForecast(json: Json): Forecast {
    val days = json.decodeFromString<List<DailyCacheDto>>(dailyJson).map {
        DailyWeather(
            date = it.date,
            condition = WeatherCodes.fromCode(it.code),
            tempMax = it.max,
            tempMin = it.min,
        )
    }
    return Forecast(
        city = City(cityId, cityName, country, admin1, latitude, longitude),
        current = CurrentWeather(
            temperature = temperature,
            apparentTemperature = apparentTemperature,
            humidity = humidity,
            windSpeed = windSpeed,
            condition = WeatherCodes.fromCode(conditionCode),
            time = currentTime,
        ),
        daily = days,
        updatedAt = updatedAt,
    )
}

/** Round-trips a [com.denizkusu.meteo.domain.model.WeatherCondition] through its representative WMO code. */
private fun conditionCode(condition: com.denizkusu.meteo.domain.model.WeatherCondition): Int =
    REPRESENTATIVE_CODES[condition] ?: -1

private val REPRESENTATIVE_CODES = mapOf(
    com.denizkusu.meteo.domain.model.WeatherCondition.CLEAR_SKY to 0,
    com.denizkusu.meteo.domain.model.WeatherCondition.MAINLY_CLEAR to 1,
    com.denizkusu.meteo.domain.model.WeatherCondition.PARTLY_CLOUDY to 2,
    com.denizkusu.meteo.domain.model.WeatherCondition.OVERCAST to 3,
    com.denizkusu.meteo.domain.model.WeatherCondition.FOG to 45,
    com.denizkusu.meteo.domain.model.WeatherCondition.DRIZZLE to 51,
    com.denizkusu.meteo.domain.model.WeatherCondition.FREEZING_DRIZZLE to 56,
    com.denizkusu.meteo.domain.model.WeatherCondition.RAIN to 61,
    com.denizkusu.meteo.domain.model.WeatherCondition.FREEZING_RAIN to 66,
    com.denizkusu.meteo.domain.model.WeatherCondition.SNOW to 71,
    com.denizkusu.meteo.domain.model.WeatherCondition.SNOW_GRAINS to 77,
    com.denizkusu.meteo.domain.model.WeatherCondition.RAIN_SHOWERS to 80,
    com.denizkusu.meteo.domain.model.WeatherCondition.SNOW_SHOWERS to 85,
    com.denizkusu.meteo.domain.model.WeatherCondition.THUNDERSTORM to 95,
    com.denizkusu.meteo.domain.model.WeatherCondition.THUNDERSTORM_HAIL to 96,
    com.denizkusu.meteo.domain.model.WeatherCondition.UNKNOWN to -1,
)

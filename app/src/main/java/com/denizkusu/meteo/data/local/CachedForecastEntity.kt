package com.denizkusu.meteo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/** The most-recently viewed forecast per city, cached for offline display. */
@Entity(tableName = "cached_forecast")
data class CachedForecastEntity(
    @PrimaryKey val cityId: Long,
    val cityName: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
    val temperature: Int,
    val apparentTemperature: Int,
    val humidity: Int,
    val windSpeed: Int,
    val conditionCode: Int,
    val currentTime: String,
    val dailyJson: String,
    val updatedAt: Long,
    val lastViewedAt: Long,
)

/** Compact representation of a forecast day, stored as JSON in [CachedForecastEntity.dailyJson]. */
@Serializable
data class DailyCacheDto(
    val date: String,
    val code: Int,
    val max: Int,
    val min: Int,
)

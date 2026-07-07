package com.denizkusu.meteo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CachedForecastEntity::class], version = 1, exportSchema = true)
abstract class MeteoDatabase : RoomDatabase() {
    abstract fun forecastDao(): ForecastDao
}

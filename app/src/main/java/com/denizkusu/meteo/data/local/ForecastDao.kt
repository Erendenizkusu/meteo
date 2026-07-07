package com.denizkusu.meteo.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ForecastDao {

    /** Emits the last location the user looked at, so the app opens on it (even offline). */
    @Query("SELECT * FROM cached_forecast ORDER BY lastViewedAt DESC LIMIT 1")
    fun observeMostRecent(): Flow<CachedForecastEntity?>

    @Query("SELECT * FROM cached_forecast WHERE cityId = :cityId")
    suspend fun getByCity(cityId: Long): CachedForecastEntity?

    @Upsert
    suspend fun upsert(entity: CachedForecastEntity)
}

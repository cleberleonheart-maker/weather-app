package com.cleberleonheart.weatherapp.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

@Entity(tableName = "forecast_cache")
data class ForecastCacheEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val payload: String,
    val temperatureUnit: String?,
    val windSpeedUnit: String?,
    val savedAt: Long
) {
    companion object {
        const val SINGLE_ROW_ID = 1
    }
}

@Dao
interface ForecastCacheDao {

    @Query("SELECT * FROM forecast_cache WHERE id = :id LIMIT 1")
    suspend fun get(id: Int = ForecastCacheEntity.SINGLE_ROW_ID): ForecastCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ForecastCacheEntity)

    @Query("DELETE FROM forecast_cache")
    suspend fun clear()
}
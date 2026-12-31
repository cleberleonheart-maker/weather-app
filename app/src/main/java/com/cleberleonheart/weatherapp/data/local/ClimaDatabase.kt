package com.cleberleonheart.weatherapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ForecastCacheEntity::class, FavoritePlaceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ClimaDatabase : RoomDatabase() {

    abstract fun forecastCacheDao(): ForecastCacheDao

    abstract fun favoritePlaceDao(): FavoritePlaceDao

    companion object {
        const val NAME = "clima.db"
    }
}
package com.cleberleonheart.weatherapp.data

import com.cleberleonheart.weatherapp.data.local.ForecastCacheDao
import com.cleberleonheart.weatherapp.data.local.ForecastCacheEntity

/**
 * In-memory [ForecastCacheDao] for JVM unit tests, mirroring the single-row behaviour of the Room
 * table.
 */
class FakeForecastCacheDao : ForecastCacheDao {

    private var row: ForecastCacheEntity? = null

    override suspend fun get(id: Int): ForecastCacheEntity? =
        row?.takeIf { it.id == id }

    override suspend fun upsert(entity: ForecastCacheEntity) {
        row = entity
    }

    override suspend fun clear() {
        row = null
    }
}
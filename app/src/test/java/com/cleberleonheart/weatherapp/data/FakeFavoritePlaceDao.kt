package com.cleberleonheart.weatherapp.data

import com.cleberleonheart.weatherapp.data.local.FavoritePlaceDao
import com.cleberleonheart.weatherapp.data.local.FavoritePlaceEntity

/** In-memory [FavoritePlaceDao] for JVM unit tests. */
class FakeFavoritePlaceDao : FavoritePlaceDao {

    private val rows = mutableListOf<FavoritePlaceEntity>()
    private var nextId = 1L

    override suspend fun getAll(): List<FavoritePlaceEntity> = rows.toList()

    override suspend fun count(): Int = rows.size

    override suspend fun insert(place: FavoritePlaceEntity): Long {
        val id = nextId++
        rows += place.copy(id = id)
        return id
    }

    override suspend fun deleteById(id: Long) {
        rows.removeAll { it.id == id }
    }

    override suspend fun clear() {
        rows.clear()
    }
}
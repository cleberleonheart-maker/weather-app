package com.cleberleonheart.weatherapp.data

import com.cleberleonheart.weatherapp.data.local.FavoritePlaceDao
import com.cleberleonheart.weatherapp.data.local.FavoritePlaceEntity
import com.cleberleonheart.weatherapp.settings.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepository @Inject constructor(
    private val dao: FavoritePlaceDao,
    private val legacyStore: LegacyFavoritesStore
) {

    private val _favorites = MutableStateFlow<List<Place>>(emptyList())
    val favorites: StateFlow<List<Place>> = _favorites.asStateFlow()

    /**
     * Loads favorites from the local database, importing any favorites left behind by older
     * versions (which stored them in SharedPreferences) the first time they are seen.
     */
    suspend fun refresh() {
        if (dao.count() == 0) {
            legacyStore.consumeLegacyFavorites().forEach { place ->
                dao.insert(place.toEntity())
            }
        }
        _favorites.value = dao.getAll().map { it.toPlace() }
    }

    suspend fun toggle(place: Place) {
        val existing = dao.getAll().firstOrNull { it.toPlace().sameLocationAs(place) }
        if (existing != null) {
            dao.deleteById(existing.id)
        } else {
            dao.insert(place.toEntity())
        }
        _favorites.value = dao.getAll().map { it.toPlace() }
    }

    suspend fun remove(place: Place) {
        val existing = dao.getAll().firstOrNull { it.toPlace().sameLocationAs(place) }
        if (existing != null) {
            dao.deleteById(existing.id)
            _favorites.value = dao.getAll().map { it.toPlace() }
        }
    }

    suspend fun clearAll() {
        dao.clear()
        _favorites.value = emptyList()
    }

    fun isFavorite(place: Place): Boolean =
        _favorites.value.any { it.sameLocationAs(place) }
}

/**
 * Reads (and clears) the favorites stored by versions prior to the Room database, so they can
 * be migrated into [FavoritesRepository] exactly once.
 */
interface LegacyFavoritesStore {
    suspend fun consumeLegacyFavorites(): List<Place>
}

internal fun Place.toEntity(): FavoritePlaceEntity = FavoritePlaceEntity(
    name = name,
    admin = admin,
    country = country,
    latitude = latitude,
    longitude = longitude
)

internal fun FavoritePlaceEntity.toPlace(): Place = Place(
    id = id,
    name = name,
    admin = admin,
    country = country,
    latitude = latitude,
    longitude = longitude
)
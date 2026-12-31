package com.cleberleonheart.weatherapp.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoritesRepositoryTest {

    private fun place(
        name: String = "São Paulo",
        latitude: Double = -23.55,
        longitude: Double = -46.63
    ) = Place(
        id = 0,
        name = name,
        admin = "São Paulo",
        country = "Brasil",
        latitude = latitude,
        longitude = longitude
    )

    private class FakeLegacyStore(private var items: List<Place> = emptyList()) :
        LegacyFavoritesStore {

        var consumeCount = 0
            private set

        override suspend fun consumeLegacyFavorites(): List<Place> {
            consumeCount++
            val out = items
            items = emptyList()
            return out
        }
    }

    @Test
    fun refreshImportsLegacyFavoritesExactlyOnce() = runBlocking {
        val legacy = FakeLegacyStore(listOf(place(), place("Rio de Janeiro", -22.9, -43.2)))
        val repo = FavoritesRepository(FakeFavoritePlaceDao(), legacy)

        repo.refresh()
        assertEquals(2, repo.favorites.value.size)
        assertEquals(1, legacy.consumeCount)

        repo.refresh()
        assertEquals(2, repo.favorites.value.size)
        assertEquals(1, legacy.consumeCount)
    }

    @Test
    fun toggleAddsAndRemovesFavorite() = runBlocking {
        val repo = FavoritesRepository(FakeFavoritePlaceDao(), FakeLegacyStore())
        repo.refresh()

        repo.toggle(place())
        assertTrue(repo.isFavorite(place()))
        assertEquals(1, repo.favorites.value.size)

        repo.toggle(place())
        assertFalse(repo.isFavorite(place()))
        assertTrue(repo.favorites.value.isEmpty())
    }

    @Test
    fun toggleTreatsSameCoordinatesAsSamePlace() = runBlocking {
        val repo = FavoritesRepository(FakeFavoritePlaceDao(), FakeLegacyStore())
        repo.refresh()

        repo.toggle(place())
        repo.toggle(place(name = "SP"))

        assertTrue(repo.favorites.value.isEmpty())
        assertFalse(repo.isFavorite(place()))
    }

    @Test
    fun removeDeletesExistingFavoriteOnly() = runBlocking {
        val repo = FavoritesRepository(FakeFavoritePlaceDao(), FakeLegacyStore())
        repo.refresh()
        repo.toggle(place())

        repo.remove(place("Outra Cidade", -15.79, -47.88))
        assertEquals(1, repo.favorites.value.size)

        repo.remove(place())
        assertTrue(repo.favorites.value.isEmpty())
    }

    @Test
    fun clearAllEmptiesFavorites() = runBlocking {
        val dao = FakeFavoritePlaceDao()
        val repo = FavoritesRepository(
            dao,
            FakeLegacyStore(listOf(place(), place("Rio de Janeiro", -22.9, -43.2)))
        )
        repo.refresh()
        assertEquals(2, repo.favorites.value.size)

        repo.clearAll()

        assertTrue(repo.favorites.value.isEmpty())
        assertEquals(0, dao.count())
    }
}
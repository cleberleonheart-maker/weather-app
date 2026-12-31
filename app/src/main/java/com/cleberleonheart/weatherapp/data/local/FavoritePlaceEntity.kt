package com.cleberleonheart.weatherapp.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query

@Entity(tableName = "favorite_places")
data class FavoritePlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val admin: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

@Dao
interface FavoritePlaceDao {

    @Query("SELECT * FROM favorite_places ORDER BY id")
    suspend fun getAll(): List<FavoritePlaceEntity>

    @Query("SELECT COUNT(*) FROM favorite_places")
    suspend fun count(): Int

    @Insert
    suspend fun insert(place: FavoritePlaceEntity): Long

    @Query("DELETE FROM favorite_places WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM favorite_places")
    suspend fun clear()
}
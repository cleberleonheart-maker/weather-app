package com.cleberleonheart.weatherapp.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.cleberleonheart.weatherapp.data.LegacyFavoritesStore
import com.cleberleonheart.weatherapp.data.WeatherApi
import com.cleberleonheart.weatherapp.data.WeatherRepository
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.data.local.ClimaDatabase
import com.cleberleonheart.weatherapp.data.local.FavoritePlaceDao
import com.cleberleonheart.weatherapp.data.local.ForecastCacheDao
import com.cleberleonheart.weatherapp.location.LocationProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ClimaDatabase =
        Room.databaseBuilder(context, ClimaDatabase::class.java, ClimaDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideForecastCacheDao(database: ClimaDatabase): ForecastCacheDao =
        database.forecastCacheDao()

    @Provides
    @Singleton
    fun provideFavoritePlaceDao(database: ClimaDatabase): FavoritePlaceDao =
        database.favoritePlaceDao()

    @Provides
    @Singleton
    fun provideLastPlacePrefs(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(WeatherRepository.PREFS_NAME, Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun provideWeatherApi(): WeatherApi = WeatherApi()

    @Provides
    @Singleton
    fun provideWeatherRepository(
        prefs: SharedPreferences,
        forecastCacheDao: ForecastCacheDao,
        api: WeatherApi
    ): WeatherRepository = WeatherRepository(prefs, forecastCacheDao, api)

    @Provides
    @Singleton
    fun provideLocationProvider(@ApplicationContext context: Context): LocationProvider =
        LocationProvider(context)

    @Provides
    @Singleton
    fun provideLegacyFavoritesStore(): LegacyFavoritesStore =
        object : LegacyFavoritesStore {
            override suspend fun consumeLegacyFavorites() = AppSettings.consumeLegacyFavorites()
        }
}
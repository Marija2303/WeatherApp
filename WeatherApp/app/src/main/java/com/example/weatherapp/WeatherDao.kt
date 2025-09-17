package com.example.weatherapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface WeatherDao {

    // -------------------------------
    // Weather-related operations
    // -------------------------------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: WeatherResponse)

    @Query("SELECT * FROM WeatherResponse WHERE name = :cityName LIMIT 1")
    suspend fun getWeatherByCity(cityName: String): WeatherResponse?

    @Query("SELECT * FROM WeatherResponse")
    suspend fun getAllWeather(): List<WeatherResponse>


    // -------------------------------
    // City-related operations
    // -------------------------------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: SavedCity)

    @Update
    suspend fun updateCity(city: SavedCity)

    @Query("SELECT * FROM cities WHERE name = :cityName LIMIT 1")
    suspend fun getCityByName(cityName: String): SavedCity?

    @Query("SELECT * FROM cities WHERE isLastSelected = 1 LIMIT 1")
    suspend fun getLastSelectedCity(): SavedCity?

    @Query("UPDATE cities SET isLastSelected = 0 WHERE isLastSelected = 1")
    suspend fun clearLastSelectedFlag()

    @Query("SELECT * FROM cities")
    suspend fun getAllCities(): List<SavedCity>

    @Query("DELETE FROM cities")
    suspend fun deleteCities()
}

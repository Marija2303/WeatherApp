package com.example.weatherapp

import android.util.Log

/**
 * Repository responsible for handling weather data.
 */
class WeatherRepository(private val api: WeatherApi, private val weatherDao: WeatherDao) {
    private val apiKey = "5a91c4ec66305b6ef322e8096c9f8a7f"

    /**
     * Fetches weather data for a city.
     *
     * - Tries API first.
     * - On success, caches result into database.
     * - On failure, falls back to cached data from the database.
     *
     * @param city The name of the city.
     * @return [WeatherResponse] if found (API or cache), null otherwise.
     */
    suspend fun getWeather(city: String): WeatherResponse? {
        return try {
            val response = api.getCurrentWeather(city, apiKey)
            if (response.isSuccessful) {
                response.body()?.also {
                    weatherDao.insertWeather(it)
                }
            } else {
                Log.e("WeatherRepository", "Error: The response is not successful")
                weatherDao.getWeatherByCity(city)
            }
        } catch (e: Exception) {
            weatherDao.getWeatherByCity(city)
        }
    }

    /**
     * Saves a city into the database.
     *
     * @param name The city name.
     * @param isLastSelected Whether this city is marked as the last selected.
     */
    suspend fun saveCity(name: String, isLastSelected: Boolean) {
        weatherDao.insertCity(SavedCity(name = name, isLastSelected = isLastSelected))
    }

    /**
     * Updates an existing city entry in the database.
     *
     * @param name The city name.
     * @param isLastSelected Whether this city should be marked as last selected.
     */
    suspend fun updateCity(name: String, isLastSelected: Boolean) {
        val city = weatherDao.getCityByName(name)
        val updatedCity = city?.copy(isLastSelected = isLastSelected)
        updatedCity?.let { weatherDao.updateCity(updatedCity) }
    }

    /** Returns all saved cities. */
    suspend fun getAllSavedCities(): List<SavedCity> {
        return weatherDao.getAllCities()
    }

    /** Returns the last selected city, or null if none is marked. */
    suspend fun getLastSelectedCity(): SavedCity? {
        return weatherDao.getLastSelectedCity()
    }

    /** Clears the last selected flag for all cities. */
    suspend fun clearLastSelectedFlag() {
        weatherDao.clearLastSelectedFlag()
    }

    /** Deletes all cities from the database. */
    suspend fun deleteAllCities() {
        weatherDao.deleteCities()
    }
}

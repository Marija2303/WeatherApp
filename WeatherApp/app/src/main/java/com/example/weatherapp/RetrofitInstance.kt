package com.example.weatherapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton object that provides a configured Retrofit instance
 * for making network requests to the OpenWeatherMap API.
 *
 * - Base URL points to the OpenWeatherMap REST API.
 * - Uses [GsonConverterFactory] to automatically parse JSON responses
 *   into Kotlin data classes.
 *
 * Access the API service via [api].
 */
object RetrofitInstance {
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: WeatherApi by lazy {
        retrofit.create(WeatherApi::class.java)
    }
}

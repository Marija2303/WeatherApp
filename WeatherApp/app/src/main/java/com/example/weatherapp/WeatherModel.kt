package com.example.weatherapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class WeatherResponse(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val main: Main,
    val weather: List<Weather>
)

data class Main(
    val temp: Float,
    val feels_like: Float,
    val temp_min: Float,
    val temp_max: Float,
    val humidity: Int
)

data class Weather(
    val main: String,
    val description: String,
    val icon: String
)

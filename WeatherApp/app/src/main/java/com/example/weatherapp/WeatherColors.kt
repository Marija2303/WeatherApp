package com.example.weatherapp

import androidx.compose.ui.graphics.Color

data class WeatherColors (
    val background: Color,
    val fabContainer: Color,
    val fabContent: Color
)

fun getWeatherColors(response: WeatherResponse?, isDay: Boolean): WeatherColors =
    when {
        response == null -> WeatherColors(
            background = Color(0xFFF4C2C2),
            fabContainer = Color(0xFFD48C8C),
            fabContent = Color(0xFFF4C2C2)
        )
        isDay -> WeatherColors(
            background = Color(0xFF87CEEB),
            fabContainer = Color(0xFF4682B4),
            fabContent = Color(0xFF87CEEB)
        )
        else -> WeatherColors(
            background = Color(0xFF001F3F),
            fabContainer = Color(0xFF003366),
            fabContent = Color(0xFF001F3F)
        )
    }

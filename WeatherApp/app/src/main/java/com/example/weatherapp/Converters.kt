package com.example.weatherapp

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Converters class used by Room to store complex objects
 * (like [Main] and [Weather]) as JSON strings in the database.
 */
class Converters {
    private val gson = Gson()

    /**
     * Converts a [Main] object into a JSON string.
     *
     * Called automatically by Room when saving a [Main] object
     * into the database.
     *
     * @param main The [Main] object to convert.
     * @return JSON string representation of the object.
     */
    @TypeConverter
    fun fromMain(main: Main): String = gson.toJson(main)

    /**
     * Converts a JSON string back into a [Main] object.
     *
     * Called automatically by Room when reading data
     * from the database.
     *
     * @param data JSON string representing a [Main] object.
     * @return A [Main] instance.
     */
    @TypeConverter
    fun toMain(data: String): Main = gson.fromJson(data, Main::class.java)

    @TypeConverter
    fun fromWeatherList(list: List<Weather>): String = gson.toJson(list)

    @TypeConverter
    fun toWeatherList(data: String): List<Weather> {
        val type = object : TypeToken<List<Weather>>() {}.type
        return gson.fromJson(data, type)
    }
}

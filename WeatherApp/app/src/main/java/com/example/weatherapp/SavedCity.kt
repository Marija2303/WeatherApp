package com.example.weatherapp

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity that stores the cities added by the user.
 *
 * @param id Auto-generated primary key for each saved city.
 * @param name The name of the city.
 * @param isLastSelected Indicates whether this city was the last one selected by the user.
 */
@Entity(tableName = "cities")
data class SavedCity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val isLastSelected: Boolean = false
)

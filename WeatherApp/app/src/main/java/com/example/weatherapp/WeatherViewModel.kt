package com.example.weatherapp

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {
    private val _weatherState = mutableStateOf<WeatherResponse?>(null)
    val weatherState: State<WeatherResponse?> = _weatherState

    /** One city that we select for checking the weather */
    private val _selectedCity = mutableStateOf<String?>(null)
    val selectedCity: State<String?> = _selectedCity

    /** List of the cities */
    private val _cityList = mutableStateListOf<String>()
    val cityList: List<String> = _cityList

    init {
        loadSavedCities()
    }

    fun saveCity(city: String, isLastSelected: Boolean) {
        viewModelScope.launch {
            _cityList.add(city)
            repository.saveCity(city, isLastSelected)
        }
    }

    fun loadSavedCities() {
        viewModelScope.launch {
            _cityList.clear()
            _cityList.addAll(repository.getAllSavedCities().map {it.name})

            val lastCity = repository.getLastSelectedCity()
            lastCity?.let {
                _selectedCity.value = it.name
                loadWeather(it.name)
            }
        }
    }

    fun onCitySelected(city: String) {
        viewModelScope.launch {
            repository.clearLastSelectedFlag()
            repository.updateCity(city, true)

            if (!_cityList.contains(city)) {
                _cityList.add(city)
            }

            _selectedCity.value = city
            loadWeather(city)
        }
    }

     fun loadWeather(city: String) {
         viewModelScope.launch {
             _weatherState.value = repository.getWeather(city)
         }
    }

    fun clearHistory() {
        viewModelScope.launch {
            _cityList.clear()
            repository.deleteAllCities()
        }
    }
}

package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.weatherapp.ui.theme.WeatherAppTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                val database = WeatherDatabase.getDatabase(applicationContext)
                val dao = database.weatherDao()
                val repository = WeatherRepository(RetrofitInstance.api, dao)
                val weatherViewModel: WeatherViewModel by viewModels {
                    WeatherViewModelFactory(repository)
                }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WeatherScreen(modifier = Modifier.padding(innerPadding), viewModel = weatherViewModel)
                }
            }
        }
    }
}

@Composable
fun WeatherScreen(modifier: Modifier = Modifier, viewModel: WeatherViewModel) {
    val response = viewModel.weatherState.value
    val selectedCity = viewModel.selectedCity.value
    val isDay = response?.weather?.firstOrNull()?.icon?.contains("d") == true
    val weatherColors = getWeatherColors(response, isDay)

    var showDialog by remember { mutableStateOf(false) }

    Scaffold (
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = weatherColors.fabContainer,
                contentColor = weatherColors.fabContent
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add city",
                    tint = Color.White
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(weatherColors.background)
                .padding(innerPadding)
                .padding(top = 80.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            AddCityButton(
                showDialog,
                onConfirmedClick = {
                    showDialog = false
                    viewModel.saveCity(it, isLastSelected = false)
                    viewModel.onCitySelected(it)
                },
                onDismissDialog = { showDialog = false },
                cityList = viewModel.cityList
            )

            if (selectedCity == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Choose your weather", color = Color.White)
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.arrow),
                            contentDescription = "Arrow pointing to FAB",
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(x = 100.dp, y = (-15).dp)
                                .size(80.dp)
                        )
                    }
                }
            } else if (response != null) {
                ScreenElements(
                    response,
                    onCitySelected = {viewModel.onCitySelected(it)},
                    viewModel.cityList,
                    onClearHistory = { viewModel.clearHistory() }
                )
            } else {
                Text(
                    text = "Loading...",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White,
                        fontSize = 20.sp
                    ),
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

/**
 * Composable that shows a dialog for adding a new city to the list.
 * The dialog contains a text field and two buttons (OK / Cancel).
 *
 * @param showDialog Controls whether the dialog is visible.
 * @param onConfirmedClick Callback when user confirms with OK (returns the city name).
 * @param onDismissDialog Callback when user dismisses the dialog.
 * @param cityList Current list of cities, used to check for duplicates.
 */
@Composable
fun AddCityButton(
    showDialog: Boolean,
    onConfirmedClick : (String) -> Unit,
    onDismissDialog: () -> Unit,
    cityList: List<String>
) {
    var textFieldValue by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialog,
            title = { Text("Add a city") },
            text = {
                OutlinedTextField(
                    value = textFieldValue,
                    onValueChange = { textFieldValue = it },
                    label = { Text("City name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onConfirmedClick(textFieldValue.trim())
                    textFieldValue = ""
                },
                    enabled = textFieldValue.isNotBlank() &&   // button enabled only if input is not empty (or whitespace)
                            cityList.none { it.equals(textFieldValue.trim(), ignoreCase = true) }   // button enabled only if the city does not already exist in the list
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDialog) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ScreenElements(
    response: WeatherResponse,
    onCitySelected: (String) -> Unit,
    cityList: List<String>,
    onClearHistory: () -> Unit
) {
    val iconUrl = "https://openweathermap.org/img/wn/${response.weather.firstOrNull()?.icon}@2x.png"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        /** City name */
        Text(
            text = response.name.ifBlank { "Unknown" },
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )

        /** Temperature and weather icon */
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = iconUrl,
                contentDescription = "Weather icon",
                modifier = Modifier.size(100.dp)
            )
            Text(
                text = "${response.main.temp.toInt()}°C",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 72.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )
        }

        /** Weather description */
        Text(
            text = response.weather.firstOrNull()?.main ?: "N/A",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 28.sp,
                color = Color.White
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.padding(32.dp))
        CityDropdownMenu(cityList, onCitySelected, onClearHistory)
    }
}

/**
 * Composable that displays a dropdown menu for selecting a city.
 *
 * - Shows a [TextField] with the currently selected city (or the last one from the list initially).
 * - Expands into a dropdown menu with all available cities.
 * - Calls [onCitySelected] when the user selects a city.
 *
 * @param cityList List of cities to display in the dropdown.
 * @param onCitySelected Callback triggered when a city is selected.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityDropdownMenu(cityList: List<String>, onCitySelected: (String) -> Unit, onClearHistory: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var showLast by remember { mutableStateOf(true) }
    var selectedText by remember {  mutableStateOf<String?>(null) }

    /** By default, show the last city in the list (only once, until the user changes it). */
    if (showLast && cityList.isNotEmpty()) {
        selectedText = cityList.last()
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.width(200.dp)
    ) {
        TextField(
            value = selectedText ?: "",
            onValueChange = {},
            singleLine = true,
            readOnly = true,
            label = { Text("Choose a city") },
            colors = TextFieldDefaults.colors(
                focusedLabelColor = Color.Black,
                focusedIndicatorColor = Color.DarkGray
            ),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier.menuAnchor()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            cityList.forEach { city ->
                DropdownMenuItem(
                    text = { Text(city) },
                    onClick = {
                        showLast = false
                        selectedText = city
                        expanded = false
                        onCitySelected(city)
                    }
                )
            }

            if (cityList.isNotEmpty()) {
                DropdownMenuItem(
                    text = { Text("Clear history", color = Color.Red) },
                    onClick = {
                        onClearHistory()
                        expanded = false
                        selectedText = ""
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherAppPreview() {
    WeatherAppTheme {
        val listWeather = listOf(Weather("Clouds", "","04n"))
        val main = Main(19.0f,0.0f,0.0f,0.0f,0)
        val response  = WeatherResponse(0, "Beograd", main, listWeather)
        Scaffold (
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { TODO() },
                    containerColor = Color(0xFF4facfe),
                    contentColor = Color.White
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add city",
                        tint = Color.White
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF4facfe),
                                Color(0xFF3C9298)
                            )
                        )
                    )
                    .padding(innerPadding)
                    .padding(top = 80.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                ScreenElements(response, {}, mutableListOf(), {})
            }
        }
    }
}

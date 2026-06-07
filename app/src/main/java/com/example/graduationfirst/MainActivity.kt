package com.example.graduationfirst

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.graduationfirst.network.TransGuideApiClient
import com.example.graduationfirst.ui.theme.GraduationFirstTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GraduationFirstTheme {
                JournyScreen()
            }
        }
    }
}

@Composable
fun JournyScreen() {

    var fromText by remember { mutableStateOf("") }
    var toText by remember { mutableStateOf("") }
    var routesUiState by remember { mutableStateOf<RoutesUiState>(RoutesUiState.Idle) }
    val routesRepository = remember { TransGuideApiClient.routesRepository }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF59b484)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // الجزء العلوي الثابت
        Column(
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth(0.9f)
                .height(340.dp)
                .padding(10.dp)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(15.dp)
                ),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            OutlinedTextField(
                value = fromText,
                onValueChange = { fromText = it },
                label = { Text("From") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .padding(start = 25.dp, top = 10.dp),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Text
                )
            )

            Image(
                painter = painterResource(id = R.drawable.arrowtransfer),
                contentDescription = "Arrow",
                modifier = Modifier
                    .size(70.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 10.dp)
            )

            OutlinedTextField(
                value = toText,
                onValueChange = { toText = it },
                label = { Text("To") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .padding(start = 25.dp),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Text
                )
            )

            Button(
                onClick = {
                    coroutineScope.launch {
                        routesUiState = RoutesUiState.Loading
                        val result = routesRepository.searchRoutes(
                            userLocation = fromText,
                            destination = toText
                        )
                        routesUiState = result.fold(
                            onSuccess = { RoutesUiState.Success(it) },
                            onFailure = {
                                RoutesUiState.Error(it.localizedMessage ?: "Unable to load routes")
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .padding(start = 25.dp, top = 12.dp)
            ) {
                Text("Search")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .weight(1f)
                .padding(bottom = 16.dp)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(15.dp)
                )
                .padding(top = 10.dp)
        ) {
            when (val state = routesUiState) {
                RoutesUiState.Idle -> RoutesMessage("Enter your trip and tap Search")
                RoutesUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
                is RoutesUiState.Error -> RoutesMessage(state.message)
                is RoutesUiState.Success -> {
                    if (state.routes.isEmpty()) {
                        RoutesMessage("No routes found")
                    } else {
                        RoutesList(state.routes)
                    }
                }
            }
        }
    }
}

@Composable
fun RoutesList(listInfo: List<Bus>) {
    LazyColumn {
        items(listInfo) { bus ->
            RouteCard(bus)
        }
    }
}

@Composable
fun RouteCard(bus: Bus) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = bus.busNumber, color = Color.DarkGray)
                Text(
                    text = bus.ticketPrice?.let { "$it EGP" } ?: "N/A",
                    color = Color.White,
                    modifier = Modifier
                        .background(
                            Color(0xFFFF9800),
                            shape = RoundedCornerShape(3.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Text(text = bus.vehicleType, color = Color.DarkGray)
                Text(text = bus.lastStation, color = Color.DarkGray)
            }

            bus.routeName?.let {
                Text(text = it, color = Color.DarkGray, modifier = Modifier.padding(top = 8.dp))
            }

            if (bus.startPoint != null || bus.endPoint != null) {
                Text(
                    text = listOfNotNull(bus.startPoint, bus.endPoint).joinToString(" -> "),
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            bus.averageTimeInMinutes?.let {
                Text(
                    text = "Average time: $it min",
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun RoutesMessage(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, color = Color.Gray)
    }
}

private sealed interface RoutesUiState {
    data object Idle : RoutesUiState
    data object Loading : RoutesUiState
    data class Success(val routes: List<Bus>) : RoutesUiState
    data class Error(val message: String) : RoutesUiState
}

@Preview(showSystemUi = true)
@Composable
fun PreviewUi() {
    JournyScreen()
}

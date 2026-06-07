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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.graduationfirst.ui.JourneyUiState
import com.example.graduationfirst.ui.JourneyViewModel
import com.example.graduationfirst.ui.theme.GraduationFirstTheme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GraduationFirstTheme {
                JourneyRoute()
            }
        }
    }
}

@Composable
fun JourneyRoute(viewModel: JourneyViewModel = viewModel()) {
    var fromText by rememberSaveable { mutableStateOf("") }
    var toText by rememberSaveable { mutableStateOf("") }

    JourneyScreen(
        fromText = fromText,
        toText = toText,
        uiState = viewModel.uiState,
        onFromChange = { fromText = it },
        onToChange = { toText = it },
        onSearch = { viewModel.searchBuses(from = fromText, to = toText) },
        onRetry = { viewModel.searchBuses(from = fromText, to = toText) }
    )
}

@Composable
fun JourneyScreen(
    fromText: String,
    toText: String,
    uiState: JourneyUiState,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onSearch: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF59b484)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Find your bus",
                color = Color(0xFF1E3A2C),
                fontSize = 22.sp,
                modifier = Modifier.padding(top = 12.dp)
            )

            OutlinedTextField(
                value = fromText,
                onValueChange = onFromChange,
                label = { Text("From") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .padding(horizontal = 20.dp),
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
                onValueChange = onToChange,
                label = { Text("To") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .padding(horizontal = 20.dp),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Text
                )
            )

            Button(
                onClick = onSearch,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .padding(top = 8.dp)
            ) {
                Text(text = "Search")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(650.dp)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(15.dp)
                )
                .padding(top = 10.dp)
        ) {
            JourneyContent(uiState = uiState, onRetry = onRetry)
        }
    }
}

@Composable
fun JourneyContent(uiState: JourneyUiState, onRetry: () -> Unit) {
    when (uiState) {
        JourneyUiState.Empty -> MessageState(
            message = "No buses found for this route.",
            actionText = "Search again",
            onAction = onRetry
        )

        is JourneyUiState.Error -> MessageState(
            message = uiState.message,
            actionText = "Retry",
            onAction = onRetry
        )

        JourneyUiState.Loading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFF59b484))
        }

        is JourneyUiState.Success -> BusList(uiState.buses)
    }
}

@Composable
fun MessageState(
    message: String,
    actionText: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = message, color = Color.DarkGray)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onAction) {
            Text(text = actionText)
        }
    }
}

@Composable
fun BusList(listInfo: List<Bus>) {
    LazyColumn {
        items(listInfo) { bus ->
            BusCard(bus)
        }
    }
}

@Composable
fun BusCard(bus: Bus) {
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
                    text = "${bus.ticketPrice} EGP",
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
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun PreviewUi() {
    JourneyScreen(
        fromText = "Station A",
        toText = "Station B",
        uiState = JourneyUiState.Success(
            listOf(
                Bus("Bus 1", 10, "Bus", "Station B"),
                Bus("Bus 2", 12, "Mini bus", "Station C")
            )
        ),
        onFromChange = {},
        onToChange = {},
        onSearch = {},
        onRetry = {}
    )
}

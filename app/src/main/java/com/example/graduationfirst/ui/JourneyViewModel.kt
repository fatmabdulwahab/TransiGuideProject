package com.example.graduationfirst.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.graduationfirst.data.BusRepository
import kotlinx.coroutines.launch

class JourneyViewModel(
    private val repository: BusRepository
) : ViewModel() {
    constructor() : this(BusRepository())

    var uiState: JourneyUiState by mutableStateOf(JourneyUiState.Loading)
        private set

    init {
        searchBuses()
    }

    fun searchBuses(from: String = "", to: String = "") {
        viewModelScope.launch {
            uiState = JourneyUiState.Loading

            repository.searchBuses(from = from, to = to)
                .onSuccess { buses ->
                    uiState = if (buses.isEmpty()) {
                        JourneyUiState.Empty
                    } else {
                        JourneyUiState.Success(buses)
                    }
                }
                .onFailure { throwable ->
                    uiState = JourneyUiState.Error(
                        throwable.message ?: "Unable to load buses. Please try again."
                    )
                }
        }
    }
}

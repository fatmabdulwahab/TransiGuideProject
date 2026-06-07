package com.example.graduationfirst.ui

import com.example.graduationfirst.Bus

sealed interface JourneyUiState {
    data object Loading : JourneyUiState
    data object Empty : JourneyUiState
    data class Success(val buses: List<Bus>) : JourneyUiState
    data class Error(val message: String) : JourneyUiState
}

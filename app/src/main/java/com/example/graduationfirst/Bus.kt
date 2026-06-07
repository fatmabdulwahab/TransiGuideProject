package com.example.graduationfirst

data class Bus(
    val busNumber: String,
    val ticketPrice: Int?,
    val vehicleType: String,
    val lastStation: String,
    val routeName: String? = null,
    val startPoint: String? = null,
    val endPoint: String? = null,
    val averageTimeInMinutes: Int? = null
)
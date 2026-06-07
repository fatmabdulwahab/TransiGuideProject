package com.example.graduationfirst.network

data class RouteSearchRequest(
    val userLocation: String,
    val userLatitude: Double,
    val userLongitude: Double,
    val destination: String,
    val destinationLatitude: Double,
    val destinationLongitude: Double
)

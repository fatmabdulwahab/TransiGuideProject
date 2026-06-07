package com.example.graduationfirst.network

import com.example.graduationfirst.Bus
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoutesRepository(
    private val apiService: TransGuideApiService
) {
    suspend fun searchRoutes(
        userLocation: String,
        destination: String,
        pageIndex: Int = 1,
        pageSize: Int = 10
    ): Result<List<Bus>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = RouteSearchRequest(
                userLocation = userLocation.ifBlank { DEFAULT_USER_LOCATION },
                userLatitude = DEFAULT_USER_LATITUDE,
                userLongitude = DEFAULT_USER_LONGITUDE,
                destination = destination.ifBlank { DEFAULT_DESTINATION },
                destinationLatitude = DEFAULT_DESTINATION_LATITUDE,
                destinationLongitude = DEFAULT_DESTINATION_LONGITUDE
            )

            val response = apiService.searchRoutes(pageIndex, pageSize, request)
            if (!response.isSuccessful) {
                throw IOException("Search failed with status ${response.code()}")
            }

            response.body()?.toBusList().orEmpty()
        }
    }

    private fun JsonElement.toBusList(): List<Bus> {
        return routeElements().mapIndexedNotNull { index, element ->
            element.asJsonObjectOrNull()?.toBus(index)
        }
    }

    private fun JsonElement.routeElements(): List<JsonElement> {
        if (isJsonArray) return asJsonArray.map { it }
        if (!isJsonObject) return emptyList()

        val jsonObject = asJsonObject
        for (key in ROUTE_LIST_KEYS) {
            val child = jsonObject.get(key) ?: continue
            val nestedRoutes = child.routeElements()
            if (nestedRoutes.isNotEmpty()) return nestedRoutes
        }

        if (jsonObject.looksLikeRoute()) return listOf(this)

        return jsonObject.entrySet()
            .asSequence()
            .map { it.value.routeElements() }
            .firstOrNull { it.isNotEmpty() }
            .orEmpty()
    }

    private fun JsonObject.toBus(index: Int): Bus {
        val startPoint = firstString("startPoint", "from", "source")
        val endPoint = firstString("endPoint", "destination", "to", "lastStation")
        val routeName = firstString("routeName", "name", "title")
        val ticketPrice = firstInt("ticketPrice", "price", "fare", "cost")

        return Bus(
            busNumber = firstString("busNumber", "busNo", "routeNumber", "vehicleNumber", "id")
                ?: routeName
                ?: "Route ${index + 1}",
            ticketPrice = ticketPrice,
            vehicleType = firstString("vehicleType", "transportType", "type", "region") ?: "Route",
            lastStation = endPoint ?: routeName ?: "Unknown station",
            routeName = routeName,
            startPoint = startPoint,
            endPoint = endPoint,
            averageTimeInMinutes = firstInt("averageTimeInMinutes", "durationInMinutes", "duration")
        )
    }

    private fun JsonElement.asJsonObjectOrNull(): JsonObject? {
        return if (isJsonObject) asJsonObject else null
    }

    private fun JsonObject.looksLikeRoute(): Boolean {
        return ROUTE_FIELD_KEYS.any { has(it) }
    }

    private fun JsonObject.firstString(vararg keys: String): String? {
        for (key in keys) {
            val value = get(key) ?: continue
            if (value.isJsonPrimitive) {
                return value.asJsonPrimitive.asString.takeIf { it.isNotBlank() }
            }
        }
        return null
    }

    private fun JsonObject.firstInt(vararg keys: String): Int? {
        for (key in keys) {
            val value = get(key) ?: continue
            if (value.isJsonPrimitive && value.asJsonPrimitive.isNumber) {
                return value.asInt
            }
        }
        return null
    }

    private companion object {
        const val DEFAULT_USER_LOCATION = "Fifth Settlement"
        const val DEFAULT_DESTINATION = "Cairo"
        const val DEFAULT_USER_LATITUDE = 30.0173
        const val DEFAULT_USER_LONGITUDE = 31.5015
        const val DEFAULT_DESTINATION_LATITUDE = 30.0444
        const val DEFAULT_DESTINATION_LONGITUDE = 31.2357

        val ROUTE_LIST_KEYS = listOf("data", "items", "routes", "result", "results", "records", "value")
        val ROUTE_FIELD_KEYS = listOf(
            "busNumber",
            "busNo",
            "routeNumber",
            "vehicleNumber",
            "ticketPrice",
            "startPoint",
            "endPoint",
            "vehicleType",
            "averageTimeInMinutes"
        )
    }
}

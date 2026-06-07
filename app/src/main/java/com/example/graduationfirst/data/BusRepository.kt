package com.example.graduationfirst.data

import com.example.graduationfirst.BuildConfig
import com.example.graduationfirst.Bus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class BusRepository(
    private val apiService: BusApiService = BusApiClient.service
) {
    suspend fun searchBuses(from: String, to: String): Result<List<Bus>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = apiService.searchBuses(
                endpoint = BuildConfig.BUS_SEARCH_ENDPOINT,
                from = from.takeIf { it.isNotBlank() },
                to = to.takeIf { it.isNotBlank() }
            )

            parseBuses(response.string())
        }
    }

    internal fun parseBuses(json: String): List<Bus> {
        val busesJson = findBusArray(json)

        return buildList {
            for (index in 0 until busesJson.length()) {
                val item = busesJson.optJSONObject(index) ?: continue
                add(item.toBus())
            }
        }
    }

    private fun findBusArray(json: String): JSONArray {
        val trimmedJson = json.trim()
        if (trimmedJson.isBlank()) return JSONArray()
        if (trimmedJson.startsWith("[")) return JSONArray(trimmedJson)

        val root = JSONObject(trimmedJson)
        val arrayKeys = listOf("buses", "routes", "data", "results", "items")

        for (key in arrayKeys) {
            val array = root.optJSONArray(key)
            if (array != null) return array
        }

        return JSONArray()
    }

    private fun JSONObject.toBus(): Bus {
        return Bus(
            busNumber = firstString("busNumber", "bus_number", "routeNumber", "route_number", "number", "name")
                .ifBlank { "Unknown bus" },
            ticketPrice = firstInt("ticketPrice", "ticket_price", "price", "fare", "cost"),
            vehicleType = firstString("vehicleType", "vehicle_type", "transportType", "transport_type", "type")
                .ifBlank { "Bus" },
            lastStation = firstString(
                "lastStation",
                "last_station",
                "destination",
                "endStation",
                "end_station",
                "to"
            ).ifBlank { "Unknown station" }
        )
    }

    private fun JSONObject.firstString(vararg keys: String): String {
        for (key in keys) {
            if (!isNull(key)) {
                val value = optString(key).trim()
                if (value.isNotBlank()) return value
            }
        }

        return ""
    }

    private fun JSONObject.firstInt(vararg keys: String): Int {
        for (key in keys) {
            if (!isNull(key)) {
                val value = opt(key)
                when (value) {
                    is Number -> return value.toInt()
                    is String -> value.toIntOrNull()?.let { return it }
                }
            }
        }

        return 0
    }
}

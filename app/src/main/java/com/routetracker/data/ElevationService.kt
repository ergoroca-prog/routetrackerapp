package com.routetracker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Service to fetch real elevation from Open Elevation API (free, no key required).
 * Uses the API at https://api.open-elevation.com/api/v1/lookup
 */
object ElevationService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    /**
     * Get elevation for a single lat/lng point.
     * Returns elevation in meters, or the given fallback if API fails.
     */
    suspend fun getElevation(lat: Double, lng: Double, fallback: Double = 0.0): Double {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://api.open-elevation.com/api/v1/lookup?locations=$lat,$lng"
                val request = Request.Builder().url(url).get().build()
                val response = client.newCall(request).execute()
                val body = response.body?.string()

                if (response.isSuccessful && body != null) {
                    val json = JSONObject(body)
                    val results = json.getJSONArray("results")
                    if (results.length() > 0) {
                        val location = results.getJSONObject(0)
                        location.getDouble("elevation")
                    } else {
                        fallback
                    }
                } else {
                    fallback
                }
            } catch (e: Exception) {
                e.printStackTrace()
                fallback
            }
        }
    }
}
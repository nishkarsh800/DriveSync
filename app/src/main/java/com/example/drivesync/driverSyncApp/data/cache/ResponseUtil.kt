package com.example.drivesync.driverSyncApp.data.cache

import com.google.gson.Gson

object ResponseUtil {

    /** Serialises the API [response], stores it in the cache under [url] and returns the JSON. */
    suspend fun <T : Any> computeResponse(response: T, url: String, db: AppDatabase): String {
        val gson = Gson()
        val jsonResponse = gson.toJson(response)
        db.dataCacheDao().insertCache(DataCache(url, jsonResponse, System.currentTimeMillis()))
        return jsonResponse
    }
}

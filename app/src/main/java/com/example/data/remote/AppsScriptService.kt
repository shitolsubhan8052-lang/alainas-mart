package com.example.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object AppsScriptService {
    const val DEFAULT_WEB_APP_URL = "https://script.google.com/macros/s/AKfycby1pRpoGiBwZVFgzgYhzY5joVAda4RaizNOErHyiw-PykXuq9Jql5uA3-SQkMHdS_Vo/exec"
    const val DEPLOYMENT_URL = DEFAULT_WEB_APP_URL

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun checkCloudConnection(url: String = DEFAULT_WEB_APP_URL): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .build()
                val response = client.newCall(request).execute()
                response.isSuccessful
            } catch (e: Exception) {
                Log.e("AppsScriptService", "Connection test failed: ${e.message}")
                false
            }
        }
    }
}

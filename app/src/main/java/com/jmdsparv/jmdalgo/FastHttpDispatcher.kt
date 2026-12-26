package com.jmdsparv.jmdalgo

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

object FastHttpDispatcher {
    private val executor = Executors.newCachedThreadPool()

    fun sendGetAsync(baseUrl: String, title: String, text: String) {
        val cleanUrl = baseUrl.trim()
        if (cleanUrl.isEmpty()) return

        executor.execute {
            try {
                val encodedTitle = URLEncoder.encode(title, "UTF-8")
                val encodedText = URLEncoder.encode(text, "UTF-8")
                val separator = if (cleanUrl.contains("?")) "&" else "?"
                val finalUrl = "$cleanUrl${separator}title=$encodedTitle&text=$encodedText"

                val conn = (URL(finalUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                conn.inputStream.use { }
                conn.disconnect()
            } catch (_: Exception) {
                // Keep background dispatch resilient against transient network errors
            }
        }
    }
}

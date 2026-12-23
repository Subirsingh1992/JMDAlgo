package com.jmdsparv.jmdalgo

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

object FastHttpDispatcher {
    private val executor: ExecutorService = Executors.newCachedThreadPool()

    fun sendGetAsync(baseUrl: String, title: String, text: String) {
        val cleanBase = baseUrl.trim()
        if (cleanBase.isEmpty()) return

        executor.execute {
            var conn: HttpURLConnection? = null
            try {
                val encodedTitle = URLEncoder.encode(title, "UTF-8")
                val encodedText = URLEncoder.encode(text, "UTF-8")
                val separator = if (cleanBase.contains("?")) "&" else "?"
                val finalUrl = "${cleanBase}${separator}title=${encodedTitle}&text=${encodedText}"

                conn = (URL(finalUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 3000
                    readTimeout = 3000
                    useCaches = false
                    setRequestProperty("Connection", "close")
                }
                conn.inputStream.close()
            } catch (_: Exception) {
            } finally {
                conn?.disconnect()
            }
        }
    }
}

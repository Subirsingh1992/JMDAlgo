package com.jmdsparv.jmdalgo

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class JmdNotificationListener : NotificationListenerService() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notificationItem = sbn ?: return
        val prefs = AppPrefs(this)

        if (!prefs.notifEnabled) return
        val targetPackage = prefs.targetPackage.trim()
        val baseForwardUrl = prefs.forwardUrl.trim()

        if (targetPackage.isEmpty() || baseForwardUrl.isEmpty()) return
        if (notificationItem.packageName != targetPackage) return

        val extras = notificationItem.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        executor.execute {
            sendHttpGet(baseForwardUrl, title, text)
        }
    }

    private fun sendHttpGet(baseUrl: String, title: String, text: String) {
        try {
            val encodedTitle = URLEncoder.encode(title, "UTF-8")
            val encodedText = URLEncoder.encode(text, "UTF-8")
            val separator = if (baseUrl.contains("?")) "&" else "?"
            val finalUrl = "$baseUrl${separator}title=$encodedTitle&text=$encodedText"

            val conn = (URL(finalUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }
            conn.inputStream.close()
            conn.disconnect()
        } catch (_: Exception) {
        }
    }
}

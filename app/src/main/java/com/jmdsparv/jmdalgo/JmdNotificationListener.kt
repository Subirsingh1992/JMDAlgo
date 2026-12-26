package com.jmdsparv.jmdalgo

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class JmdNotificationListener : NotificationListenerService() {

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

        FastHttpDispatcher.sendGetAsync(baseForwardUrl, title, text)
    }
}

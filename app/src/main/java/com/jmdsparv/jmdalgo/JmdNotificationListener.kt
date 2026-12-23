package com.jmdsparv.jmdalgo

import android.app.Notification
import android.os.Process
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class JmdNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val item = sbn ?: return
        val prefs = AppPrefs(this)
        if (!prefs.notifEnabled) return

        val targetPkg = prefs.targetPackage.trim()
        val endpoint = prefs.forwardUrl.trim()
        if (targetPkg.isEmpty() || endpoint.isEmpty()) return
        if (item.packageName != targetPkg) return

        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
        } catch (_: Exception) {
        }

        val extras = item.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        FastHttpDispatcher.sendGetAsync(
            baseUrl = endpoint,
            title = title,
            text = text
        )
    }
}

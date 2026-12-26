package com.jmdsparv.jmdalgo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class HeartbeatReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = AppPrefs(context)
        if (!prefs.notifEnabled) return
        val url = prefs.forwardUrl.trim()
        if (url.isEmpty()) return

        FastHttpDispatcher.sendGetAsync(url, "Default", "Testing")
    }
}

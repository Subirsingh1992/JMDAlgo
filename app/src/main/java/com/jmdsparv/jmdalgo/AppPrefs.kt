package com.jmdsparv.jmdalgo

import android.content.Context

class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("jmd_algo_prefs", Context.MODE_PRIVATE)

    var savedUrl: String?
        get() = prefs.getString("saved_url", null)
        set(value) = prefs.edit().putString("saved_url", value).apply()

    var isSetupDone: Boolean
        get() = prefs.getBoolean("setup_done", false)
        set(value) = prefs.edit().putBoolean("setup_done", value).apply()

    var notifEnabled: Boolean
        get() = prefs.getBoolean("notif_enabled", false)
        set(value) = prefs.edit().putBoolean("notif_enabled", value).apply()

    var targetPackage: String
        get() = prefs.getString("target_package", "").orEmpty()
        set(value) = prefs.edit().putString("target_package", value).apply()

    var forwardUrl: String
        get() = prefs.getString("forward_url", "").orEmpty()
        set(value) = prefs.edit().putString("forward_url", value).apply()
}

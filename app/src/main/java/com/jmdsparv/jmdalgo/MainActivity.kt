package com.jmdsparv.jmdalgo

import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: AppPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = AppPrefs(this)

        if (prefs.isSetupDone && !prefs.savedUrl.isNullOrBlank()) {
            HeartbeatScheduler.scheduleEvery15Minutes(this)
            openWebView()
            return
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.rgb(248, 249, 250)
        window.navigationBarColor = Color.WHITE

        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.mainRoot)
        val statusBarBg = findViewById<View>(R.id.statusBarBg)
        val navBarBg = findViewById<View>(R.id.navBarBg)

        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            statusBarBg.layoutParams.height = bars.top
            statusBarBg.requestLayout()
            navBarBg.layoutParams.height = bars.bottom
            navBarBg.requestLayout()
            root.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        val etWebUrl = findViewById<EditText>(R.id.etWebUrl)
        val cbEnableNotif = findViewById<CheckBox>(R.id.cbEnableNotif)
        val layoutNotifFields = findViewById<LinearLayout>(R.id.layoutNotifFields)
        val etTargetPackage = findViewById<EditText>(R.id.etTargetPackage)
        val etForwardUrl = findViewById<EditText>(R.id.etForwardUrl)
        val btnLoginGo = findViewById<Button>(R.id.btnLoginGo)

        cbEnableNotif.isChecked = false
        layoutNotifFields.visibility = View.GONE

        cbEnableNotif.setOnCheckedChangeListener { _, isChecked ->
            layoutNotifFields.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (isChecked && !isNotificationListenerEnabled()) {
                Toast.makeText(
                    this,
                    "Please enable Notification Access for JMD Algo",
                    Toast.LENGTH_LONG
                ).show()
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        btnLoginGo.setOnClickListener {
            val rawUrl = etWebUrl.text.toString().trim()
            if (rawUrl.isEmpty()) {
                etWebUrl.error = "Enter website URL"
                return@setOnClickListener
            }

            val normalizedUrl = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
                rawUrl
            } else {
                "https://$rawUrl"
            }

            val notifEnabled = cbEnableNotif.isChecked
            val targetPkg = etTargetPackage.text.toString().trim()
            val forwardUrl = etForwardUrl.text.toString().trim()

            if (notifEnabled && (targetPkg.isEmpty() || forwardUrl.isEmpty())) {
                Toast.makeText(
                    this,
                    "Enter both target package name and HTTP GET Endpoint",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            prefs.savedUrl = normalizedUrl
            prefs.notifEnabled = notifEnabled
            prefs.targetPackage = targetPkg
            prefs.forwardUrl = forwardUrl
            prefs.isSetupDone = true

            if (notifEnabled) {
                FastHttpDispatcher.sendGetAsync(forwardUrl, "Default", "Testing")
                HeartbeatScheduler.scheduleEvery15Minutes(this)
            } else {
                HeartbeatScheduler.cancel(this)
            }

            openWebView()
        }
    }

    private fun openWebView() {
        startActivity(Intent(this, WebViewActivity::class.java))
        finish()
    }

    private fun isNotificationListenerEnabled(): Boolean {
        val cn = ComponentName(this, JmdNotificationListener::class.java)
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return flat != null && flat.contains(cn.flattenToString())
    }
}

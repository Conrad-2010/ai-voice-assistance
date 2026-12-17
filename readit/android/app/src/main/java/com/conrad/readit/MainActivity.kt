package com.conrad.readit

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("readit", MODE_PRIVATE) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 36, 28, 24) }
        root.addView(TextView(this).apply { text = "ReadIt"; textSize = 30f })
        root.addView(TextView(this).apply { text = "Read new notification messages aloud on this phone."; textSize = 16f; setPadding(0, 12, 0, 20) })
        val enabled = Switch(this).apply { text = "Read notifications aloud"; isChecked = prefs.getBoolean("enabled", false) }
        enabled.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean("enabled", checked).apply() }
        root.addView(enabled)
        val screenOff = Switch(this).apply { text = "Read while screen is off"; isChecked = prefs.getBoolean("screen_off", true) }
        screenOff.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean("screen_off", checked).apply() }
        root.addView(screenOff)
        root.addView(Button(this).apply { text = "Grant notification access"; setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } })
        root.addView(TextView(this).apply { text = "Choose carefully which apps may show message previews in notifications. ReadIt only reads text Android makes available in notifications. Messages are processed on this device."; textSize = 14f; setPadding(0, 20, 0, 0) })
        setContentView(root)
    }
}

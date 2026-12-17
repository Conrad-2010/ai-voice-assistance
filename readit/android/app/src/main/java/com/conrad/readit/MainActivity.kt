package com.conrad.readit

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val prefs by lazy { getSharedPreferences("readit", MODE_PRIVATE) }
    private var testTts: TextToSpeech? = null
    private lateinit var appList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        testTts = TextToSpeech(this, this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFF101827.toInt())
        }
        root.addView(TextView(this).apply {
            text = "ReadIt"; textSize = 32f; setTextColor(0xFFFFFFFF.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Your messages, spoken aloud."; textSize = 16f
            setTextColor(0xFFCBD5E1.toInt()); setPadding(0, 4, 0, 20)
        })
        val enabled = Switch(this).apply {
            text = "Enable message reading"; setTextColor(0xFFFFFFFF.toInt())
            isChecked = prefs.getBoolean("enabled", false)
        }
        enabled.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean("enabled", checked).apply() }
        root.addView(enabled)
        val screenOff = Switch(this).apply {
            text = "Read while screen is off"; setTextColor(0xFFFFFFFF.toInt())
            isChecked = prefs.getBoolean("screen_off", true)
        }
        screenOff.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean("screen_off", checked).apply() }
        root.addView(screenOff)
        root.addView(Button(this).apply {
            text = "Grant notification access"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Test voice"
            setOnClickListener { testTts?.speak("Hello! ReadIt voice is working.", TextToSpeech.QUEUE_FLUSH, null, "readit-test") }
        })
        root.addView(TextView(this).apply {
            text = "Choose apps to read"; textSize = 20f
            setTextColor(0xFFFFFFFF.toInt()); setPadding(0, 22, 0, 8)
        })
        root.addView(TextView(this).apply {
            text = "Only selected apps will be read. Select apps whose notification previews you are comfortable hearing aloud."
            textSize = 13f; setTextColor(0xFFCBD5E1.toInt())
        })
        appList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(appList) },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        loadLaunchableApps()
        setContentView(root)
    }

    private fun loadLaunchableApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
        for (info in apps) {
            val pkg = info.activityInfo.packageName
            if (pkg == packageName) continue
            val check = CheckBox(this).apply {
                text = info.loadLabel(packageManager).toString()
                textSize = 16f; setTextColor(0xFFFFFFFF.toInt())
                isChecked = prefs.getStringSet("allowed_apps", emptySet())?.contains(pkg) == true
                setOnCheckedChangeListener { _, checked ->
                    val current = prefs.getStringSet("allowed_apps", emptySet())?.toMutableSet() ?: mutableSetOf()
                    if (checked) current.add(pkg) else current.remove(pkg)
                    prefs.edit().putStringSet("allowed_apps", current).apply()
                }
            }
            appList.addView(check)
        }
        if (apps.isEmpty()) appList.addView(TextView(this).apply {
            text = "No apps found."; setTextColor(0xFFFFFFFF.toInt())
        })
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) testTts?.language = Locale.getDefault()
    }

    override fun onDestroy() {
        testTts?.stop(); testTts?.shutdown(); testTts = null
        super.onDestroy()
    }
}

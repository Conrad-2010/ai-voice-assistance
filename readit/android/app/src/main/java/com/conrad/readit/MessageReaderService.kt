package com.conrad.readit

import android.os.PowerManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import java.util.Locale

class MessageReaderService : NotificationListenerService(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ready = false
    private val prefs by lazy { getSharedPreferences("readit", MODE_PRIVATE) }
    private val spokenKeys = LinkedHashSet<String>()

    override fun onCreate() { super.onCreate(); tts = TextToSpeech(this, this) }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) { tts?.language = Locale.getDefault(); ready = true }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!prefs.getBoolean("enabled", false) || !ready) return
        if (sbn.packageName == packageName || sbn.isOngoing) return
        val allowed = prefs.getStringSet("allowed_apps", emptySet()) ?: emptySet()
        if (!allowed.contains(sbn.packageName)) return
        val power = getSystemService(POWER_SERVICE) as PowerManager
        if (!prefs.getBoolean("screen_off", true) && !power.isInteractive) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString()?.trim().orEmpty()
        val body = (extras.getCharSequence("android.bigText") ?: extras.getCharSequence("android.text"))
            ?.toString()?.trim().orEmpty()
        if (body.isBlank()) return
        val message = listOf(title, body).filter { it.isNotBlank() }.joinToString(". ")
        if (message.isBlank()) return

        val key = sbn.key + ":" + sbn.postTime
        synchronized(spokenKeys) {
            if (!spokenKeys.add(key)) return
            if (spokenKeys.size > 150) spokenKeys.remove(spokenKeys.first())
        }
        tts?.speak(message, TextToSpeech.QUEUE_ADD, null, key)
    }

    override fun onDestroy() {
        tts?.stop(); tts?.shutdown(); tts = null
        super.onDestroy()
    }
}

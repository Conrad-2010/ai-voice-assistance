package com.conrad.readit

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import android.os.PowerManager
import java.util.Locale

class MessageReaderService : NotificationListenerService(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ready = false
    private val prefs by lazy { getSharedPreferences("readit", MODE_PRIVATE) }
    override fun onCreate() { super.onCreate(); tts = TextToSpeech(this, this) }
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) { tts?.language = Locale.getDefault(); ready = true }
    }
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!prefs.getBoolean("enabled", false) || !ready) return
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        if (!prefs.getBoolean("screen_off", true) && !pm.isInteractive) return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString()?.trim().orEmpty()
        val body = extras.getCharSequence("android.text")?.toString()?.trim().orEmpty()
        if (body.isBlank() || sbn.packageName == packageName) return
        val message = listOf(title, body).filter { it.isNotBlank() }.joinToString(". ")
        if (message.isNotBlank()) tts?.speak(message, TextToSpeech.QUEUE_ADD, null, sbn.key)
    }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); tts = null; super.onDestroy() }
}

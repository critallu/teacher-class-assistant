package com.example.teacherassistant.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "课堂提醒"
        val content = intent.getStringExtra(EXTRA_CONTENT) ?: "到达提醒时间"
        val needVibrate = intent.getBooleanExtra(EXTRA_VIBRATE, true)
        NotificationUtils.notifyReminder(context, title, content)
        if (needVibrate) {
            VibrationUtils.vibrateOnce(context)
        }
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_CONTENT = "extra_content"
        const val EXTRA_VIBRATE = "extra_vibrate"
    }
}

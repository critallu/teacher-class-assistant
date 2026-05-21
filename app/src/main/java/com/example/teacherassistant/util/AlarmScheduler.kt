package com.example.teacherassistant.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.example.teacherassistant.data.entity.CourseEntity
import com.example.teacherassistant.data.entity.ReminderEntity

object AlarmScheduler {
    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) alarmManager.canScheduleExactAlarms() else true
    }

    fun buildExactAlarmPermissionIntent(): Intent {
        return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
    }

    fun scheduleClassAlarms(
        context: Context,
        course: CourseEntity,
        reminders: List<ReminderEntity>,
        startAtMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        reminders.forEach { reminder ->
            val triggerAt = startAtMillis + reminder.minuteOffset * 60_000L
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra(AlarmReceiver.EXTRA_TITLE, "课堂提醒：${course.courseName}")
                putExtra(AlarmReceiver.EXTRA_CONTENT, reminder.title)
                putExtra(AlarmReceiver.EXTRA_VIBRATE, reminder.vibrate)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                (course.id * 1000 + reminder.id).toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            setExactOrFallback(alarmManager, triggerAt, pendingIntent)
        }

        val endAt = startAtMillis + course.durationMinutes * 60_000L
        val endIntent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_TITLE, "课程结束：${course.courseName}")
            putExtra(AlarmReceiver.EXTRA_CONTENT, "本节课已结束")
            putExtra(AlarmReceiver.EXTRA_VIBRATE, true)
        }
        val endPending = PendingIntent.getBroadcast(
            context,
            (course.id * 1000 + 999).toInt(),
            endIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setExactOrFallback(alarmManager, endAt, endPending)
    }

    fun cancelClassAlarms(context: Context, course: CourseEntity, reminders: List<ReminderEntity>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        reminders.forEach { reminder ->
            val intent = Intent(context, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                (course.id * 1000 + reminder.id).toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }
        val endIntent = Intent(context, AlarmReceiver::class.java)
        val endPending = PendingIntent.getBroadcast(
            context,
            (course.id * 1000 + 999).toInt(),
            endIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(endPending)
    }

    private fun setExactOrFallback(alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }
}

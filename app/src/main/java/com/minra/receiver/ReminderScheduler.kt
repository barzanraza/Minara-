package com.minra.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.minra.data.SettingsPreferences
import java.util.Calendar

object ReminderScheduler {
    fun scheduleAllReminders(context: Context) {
        val prefs = SettingsPreferences(context)
        
        if (prefs.isMorningReminderEnabled) {
            scheduleReminder(context, "morning", prefs.morningReminderTime)
        } else {
            cancelReminder(context, "morning")
        }

        if (prefs.isEveningReminderEnabled) {
            scheduleReminder(context, "evening", prefs.eveningReminderTime)
        } else {
            cancelReminder(context, "evening")
        }
    }

    private fun scheduleReminder(context: Context, type: String, timeStr: String) {
        val parts = timeStr.split(":")
        if (parts.size != 2) return
        val hour = parts[0].toIntOrNull() ?: return
        val min = parts[1].toIntOrNull() ?: return

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1) // Set for tomorrow if time has already passed
            }
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("reminder_type", type)
        }
        
        val reqCode = if (type == "morning") 101 else 102
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            }
            Log.d("ReminderScheduler", "Scheduled $type reminder at $timeStr")
        } catch (e: SecurityException) {
            // Safe fallback for lack of exact alarms permission on Android 12+
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            Log.e("ReminderScheduler", "SecurityException fallback used for scheduling $type", e)
        } catch (e: Exception) {
            Log.e("ReminderScheduler", "Failed to schedule alarm", e)
        }
    }

    private fun cancelReminder(context: Context, type: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val reqCode = if (type == "morning") 101 else 102
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d("ReminderScheduler", "Cancelled $type reminder successfully")
        }
    }
}

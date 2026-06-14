package com.minra.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.minra.MainActivity
import com.minra.data.SettingsPreferences

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // If system booted up, reschedule all alarms
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.scheduleAllReminders(context)
            return
        }

        val type = intent.getStringExtra("reminder_type") ?: "morning"
        val prefs = SettingsPreferences(context)
        val lang = prefs.selectedLanguage

        showNotification(context, type, lang)
    }

    private fun showNotification(context: Context, type: String, lang: String) {
        val channelId = "azkar_reminders_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = if (lang == "ku") "ئاگاداری زیکرەکان" else if (lang == "ar") "تنبيهات الأذكار" else "Azkar Reminders"
            val channel = NotificationChannel(channelId, name, NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Daily Islamic Azkar Reminders"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val title: String
        val text: String

        if (type == "morning") {
            when (lang) {
                "ku" -> {
                    title = "زیکری بەیانیان ☀️"
                    text = "کاتی خوێندنی زیکرەکانی بەیانیانە، ڕۆژەکەت بە یادی خوا ڕوون بکەرەوە."
                }
                "ar" -> {
                    title = "أذكار الصباح ☀️"
                    text = "حان الآن وقت أذكار الصباح، نوّر يومك بذكر الله الكافي."
                }
                else -> {
                    title = "Morning Azkar ☀️"
                    text = "It's time for Morning Azkar. Brighten your day with remembrance."
                }
            }
        } else {
            when (lang) {
                "ku" -> {
                    title = "زیکری ئێواران 🌙"
                    text = "کاتی خوێندنی زیکرەکانی ئێوارانە، ڕۆژەکەت بە هێمنی کۆتایی پێ بێنە."
                }
                "ar" -> {
                    title = "أذكار المساء 🌙"
                    text = "حان الآن وقت أذكار المساء، طهّر قلبك وطمئن روحك بذكر الله."
                }
                else -> {
                    title = "Evening Azkar 🌙"
                    text = "It's time for Evening Azkar. Guard your peace of mind."
                }
            }
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("nav_to", type)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            if (type == "morning") 101 else 102,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notificationManager.notify(if (type == "morning") 101 else 102, builder.build())
    }
}

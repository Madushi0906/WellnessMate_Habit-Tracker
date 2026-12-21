package com.example.wellnessmate.ui.hydration

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.wellnessmate.R
import java.util.Calendar

class HydrationReminderReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "hydration_channel"
        const val NOTIFICATION_ID = 1
        const val PREFS_NAME = "hydration_prefs"
        const val KEY_REMINDERS_ENABLED = "reminders_enabled"
        const val KEY_REMINDER_INTERVAL = "reminder_interval"

        fun scheduleNextReminder(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean(KEY_REMINDERS_ENABLED, false)
            if (!enabled) return

            val interval = prefs.getInt(KEY_REMINDER_INTERVAL, 2)
            val nextTime = calculateNextReminderTime(interval)

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, HydrationReminderReceiver::class.java)
            val pendingIntent = android.app.PendingIntent.getBroadcast(
                context,
                0,
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTime, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, nextTime, pendingIntent)
                }
            } catch (e: SecurityException) {
                // Handle case where exact alarms are not allowed
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                    Log.e("HydrationReminder", "Exact alarm permission is not granted. Cannot schedule reminders.")
                    // In a real app, you might show a dialog or a persistent notification to the user, guiding them to the settings.
                }
            }
        }

        fun cancelReminder(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, HydrationReminderReceiver::class.java)
            val pendingIntent = android.app.PendingIntent.getBroadcast(
                context,
                0,
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }

        fun calculateNextReminderTime(interval: Int): Long {
            val now = Calendar.getInstance()
            val startHour = 8
            val endHour = 20

            val currentHour = now.get(Calendar.HOUR_OF_DAY)

            val next = Calendar.getInstance()
            if (currentHour < startHour || currentHour >= endHour) {
                next.add(Calendar.DAY_OF_YEAR, 1)
                next.set(Calendar.HOUR_OF_DAY, startHour)
                next.set(Calendar.MINUTE, 0)
                next.set(Calendar.SECOND, 0)
            } else {
                next.add(Calendar.HOUR_OF_DAY, interval)
                if (next.get(Calendar.HOUR_OF_DAY) >= endHour) {
                    next.add(Calendar.DAY_OF_YEAR, 1)
                    next.set(Calendar.HOUR_OF_DAY, startHour)
                    next.set(Calendar.MINUTE, 0)
                    next.set(Calendar.SECOND, 0)
                }
            }
            return next.timeInMillis
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        showNotification(context)
        scheduleNextReminder(context)
    }

    private fun showNotification(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to stay hydrated"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Use a default icon; replace with your own drawable if available
            .setContentTitle("Hydration Reminder")
            .setContentText("Time to drink a glass of water! Stay healthy.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
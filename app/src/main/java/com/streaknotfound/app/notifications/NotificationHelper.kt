package com.streaknotfound.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.streaknotfound.app.MainActivity
import com.streaknotfound.app.R

object NotificationHelper {

    const val CHANNEL_ID = "streak_reminders"
    private const val DAILY_NOTIF_ID = 1001
    private const val EVENING_NOTIF_ID = 1002
    private const val TEST_NOTIF_ID = 1003

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Streak Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Gentle daily check-in reminders and evening streak nudges"
        }
        manager.createNotificationChannel(channel)
    }

    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDailyReminder(context: Context) {
        postNotification(
            context = context,
            id = DAILY_NOTIF_ID,
            title = "streak not found",
            body = "one block today keeps the streak alive."
        )
    }

    fun showEveningNudge(context: Context) {
        postNotification(
            context = context,
            id = EVENING_NOTIF_ID,
            title = "streak not found",
            body = "night is coming. mobs spawn at dark. check in."
        )
    }

    fun showTestNotification(context: Context): Boolean {
        if (!hasPermission(context)) return false
        postNotification(
            context = context,
            id = TEST_NOTIF_ID,
            title = "streak not found",
            body = "notifications are working. lock in."
        )
        return true
    }

    private fun postNotification(context: Context, id: Int, title: String, body: String) {
        if (!hasPermission(context)) return
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_mascot_main_head)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }
}

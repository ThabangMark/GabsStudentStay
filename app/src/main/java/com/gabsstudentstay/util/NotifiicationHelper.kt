
package com.gabsstudentstay.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.gabsstudentstay.R
import com.gabsstudentstay.ui.student.RoomDetailActivity

object NotificationHelper {

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(Constants.CHANNEL_NEW_ROOM,
                    "New Room Matches", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "Alerts when a matching room is posted" }
            )
            nm.createNotificationChannel(
                NotificationChannel(Constants.CHANNEL_CHAT,
                    "Chat Messages", NotificationManager.IMPORTANCE_HIGH)
                    .apply { description = "Messages from landlords and students" }
            )
            nm.createNotificationChannel(
                NotificationChannel(Constants.CHANNEL_DEPOSIT,
                    "Deposit Updates", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "Payment and booking updates" }
            )
        }
    }

    fun showNewRoomNotification(
        context: Context, roomId: String,
        title: String, area: String, price: Int
    ) {
        val intent = Intent(context, RoomDetailActivity::class.java).apply {
            putExtra(Constants.EXTRA_ROOM_ID, roomId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pi = PendingIntent.getActivity(context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notif = NotificationCompat.Builder(context, Constants.CHANNEL_NEW_ROOM)
            .setSmallIcon(R.drawable.ic_bed)
            .setContentTitle("New match for your alert!")
            .setContentText("$title · $area · P${price}/mo")
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        nm.notify(roomId.hashCode(), notif)
    }

    fun showChatNotification(
        context: Context, senderName: String,
        message: String, chatId: String
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        val notif = NotificationCompat.Builder(context, Constants.CHANNEL_CHAT)
            .setSmallIcon(R.drawable.ic_bed)
            .setContentTitle(senderName)
            .setContentText(message)
            .setAutoCancel(true)
            .build()
        nm.notify(chatId.hashCode(), notif)
    }
}

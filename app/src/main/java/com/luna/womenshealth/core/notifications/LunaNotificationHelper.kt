package com.luna.womenshealth.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.luna.womenshealth.R

object LunaNotificationHelper {

    const val PREGNANCY_CHANNEL_ID = "pregnancy_appointments"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                PREGNANCY_CHANNEL_ID,
                context.getString(R.string.pregnancy_notification_channel),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(
                    R.string.pregnancy_notification_channel_description
                )
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    fun showAppointmentReminder(
        context: Context,
        appointmentId: Long,
        title: String
    ) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        createChannels(context)

        val notification = NotificationCompat.Builder(
            context,
            PREGNANCY_CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(
                context.getString(R.string.pregnancy_appointment_reminder_title)
            )
            .setContentText(
                context.getString(
                    R.string.pregnancy_appointment_reminder_message,
                    title
                )
            )
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    context.getString(
                        R.string.pregnancy_appointment_reminder_message,
                        title
                    )
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            appointmentId.toInt(),
            notification
        )
    }
}
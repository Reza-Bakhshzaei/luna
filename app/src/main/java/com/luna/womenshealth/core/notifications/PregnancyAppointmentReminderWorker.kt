package com.luna.womenshealth.core.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class PregnancyAppointmentReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val appointmentId = inputData.getLong(
            PregnancyAppointmentReminderScheduler.KEY_APPOINTMENT_ID,
            -1L
        )

        val title = inputData.getString(
            PregnancyAppointmentReminderScheduler.KEY_APPOINTMENT_TITLE
        ) ?: return Result.failure()

        if (appointmentId < 0L) {
            return Result.failure()
        }

        return try {
            LunaNotificationHelper.showAppointmentReminder(
                context = applicationContext,
                appointmentId = appointmentId,
                title = title
            )

            Result.success()
        } catch (_: SecurityException) {
            // کاربر ممکن است مجوز اعلان را لغو کرده باشد.
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
package com.luna.womenshealth.core.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.luna.womenshealth.feature.pregnancy.PregnancyAppointment
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PregnancyAppointmentReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun schedule(
        appointmentId: Long,
        title: String,
        date: LocalDate
    ) {
        val reminderDateTime = LocalDateTime.of(
            date.minusDays(1),
            LocalTime.of(9, 0)
        )

        val reminderInstant = reminderDateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()

        val delay = Duration.between(
            java.time.Instant.now(),
            reminderInstant
        ).toMillis().coerceAtLeast(0L)

        val input = Data.Builder()
            .putLong(KEY_APPOINTMENT_ID, appointmentId)
            .putString(KEY_APPOINTMENT_TITLE, title)
            .build()

        val request = OneTimeWorkRequestBuilder<PregnancyAppointmentReminderWorker>()
            .setInputData(input)
            .setInitialDelay(delay, java.util.concurrent.TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(appointmentId),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(appointmentId: Long) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(workName(appointmentId))
    }

    private fun workName(id: Long) = "pregnancy_appointment_reminder_$id"

    companion object {
        const val KEY_APPOINTMENT_ID = "appointment_id"
        const val KEY_APPOINTMENT_TITLE = "appointment_title"
    }
}
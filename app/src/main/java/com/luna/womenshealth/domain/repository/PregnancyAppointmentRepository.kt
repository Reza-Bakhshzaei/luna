package com.luna.womenshealth.domain.repository

import com.luna.womenshealth.data.local.entity.PregnancyAppointment
import kotlinx.coroutines.flow.Flow

interface PregnancyAppointmentRepository {
    fun observeAll(): Flow<List<PregnancyAppointment>>

    suspend fun add(appointment: PregnancyAppointment): Long

    suspend fun update(appointment: PregnancyAppointment)

    suspend fun delete(appointment: PregnancyAppointment)
}

package com.luna.womenshealth.feature.pregnancy

import com.luna.womenshealth.data.local.dao.PregnancyAppointmentDao
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class PregnancyAppointmentRepository @Inject constructor(
    private val appointmentDao: PregnancyAppointmentDao
) {

    fun observeAll(): Flow<List<PregnancyAppointment>> {
        return appointmentDao.observeAll()
    }

    suspend fun add(appointment: PregnancyAppointment): Long {
        return appointmentDao.insert(appointment)
    }

    suspend fun update(appointment: PregnancyAppointment) {
        appointmentDao.update(appointment)
    }

    suspend fun delete(appointment: PregnancyAppointment) {
        appointmentDao.delete(appointment)
    }

    suspend fun deleteById(id: Long) {
        appointmentDao.deleteById(id)
    }
}
package com.luna.womenshealth.data.repository

import com.luna.womenshealth.data.local.dao.PregnancyAppointmentDao
import com.luna.womenshealth.data.local.entity.PregnancyAppointment
import com.luna.womenshealth.domain.repository.PregnancyAppointmentRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class PregnancyAppointmentRepositoryImpl @Inject constructor(
    private val appointmentDao: PregnancyAppointmentDao
) : PregnancyAppointmentRepository {

    override fun observeAll(): Flow<List<PregnancyAppointment>> {
        return appointmentDao.observeAll()
    }

    override suspend fun add(appointment: PregnancyAppointment): Long {
        return appointmentDao.insert(appointment)
    }

    override suspend fun update(appointment: PregnancyAppointment) {
        appointmentDao.update(appointment)
    }

    override suspend fun delete(appointment: PregnancyAppointment) {
        appointmentDao.delete(appointment)
    }

}
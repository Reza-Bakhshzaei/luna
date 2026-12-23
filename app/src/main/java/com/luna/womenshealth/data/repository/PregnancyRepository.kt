
package com.luna.womenshealth.data.repository

import com.luna.womenshealth.data.local.dao.PregnancyDao
import com.luna.womenshealth.data.local.entity.PregnancyProfile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import java.time.LocalDate

@Singleton
class PregnancyRepository @Inject constructor(
    private val pregnancyDao: PregnancyDao
) {

    fun observeProfile(): Flow<PregnancyProfile?> {
        return pregnancyDao.observeProfile()
    }

    suspend fun getProfile(): PregnancyProfile? {
        return pregnancyDao.getProfile()
    }

    suspend fun savePregnancy(
        lastMenstrualPeriod: LocalDate
    ) {
        val dueDate = lastMenstrualPeriod.plusDays(280)

        pregnancyDao.saveProfile(
            PregnancyProfile(
                lastMenstrualPeriod = lastMenstrualPeriod,
                dueDate = dueDate,
                isActive = true
            )
        )
    }

    suspend fun setActive(isActive: Boolean) {
        pregnancyDao.updateActiveStatus(isActive)
    }

    suspend fun deletePregnancy() {
        pregnancyDao.deleteProfile()
    }
}

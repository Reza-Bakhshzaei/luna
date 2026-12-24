
package com.luna.womenshealth.data.repository

import com.luna.womenshealth.data.local.dao.PregnancyDao
import com.luna.womenshealth.data.local.entity.PregnancyProfile
import com.luna.womenshealth.domain.repository.PregnancyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import java.time.LocalDate

class PregnancyRepositoryImpl @Inject constructor(
    private val pregnancyDao: PregnancyDao
) : PregnancyRepository {

    override fun observeProfile(): Flow<PregnancyProfile?> {
        return pregnancyDao.observeProfile()
    }

    override suspend fun savePregnancy(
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

    override suspend fun setActive(isActive: Boolean) {
        pregnancyDao.updateActiveStatus(isActive)
    }

    override suspend fun deletePregnancy() {
        pregnancyDao.deleteProfile()
    }
}

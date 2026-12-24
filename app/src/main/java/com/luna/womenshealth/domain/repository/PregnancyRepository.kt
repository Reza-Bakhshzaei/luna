package com.luna.womenshealth.domain.repository

import com.luna.womenshealth.data.local.entity.PregnancyProfile
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface PregnancyRepository {
    fun observeProfile(): Flow<PregnancyProfile?>

    suspend fun savePregnancy(lastMenstrualPeriod: LocalDate)

    suspend fun setActive(isActive: Boolean)

    suspend fun deletePregnancy()
}

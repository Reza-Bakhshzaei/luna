package com.luna.womenshealth.domain.repository

import com.luna.womenshealth.data.local.entity.CycleRecord
import kotlinx.coroutines.flow.Flow

interface CycleRepository {

    fun observeAllCycles(): Flow<List<CycleRecord>>

    suspend fun insertCycle(cycle: CycleRecord): Long

    suspend fun updateCycle(cycle: CycleRecord)

    suspend fun deleteCycle(cycle: CycleRecord)

}